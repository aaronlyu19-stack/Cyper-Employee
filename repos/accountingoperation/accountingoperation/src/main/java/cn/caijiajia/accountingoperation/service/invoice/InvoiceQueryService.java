package cn.caijiajia.accountingoperation.service.invoice;

import cn.caijiajia.accountingoperation.common.constants.InvoiceCheckResultEnum;
import cn.caijiajia.accountingoperation.common.constants.InvoiceInterceptCodeEnum;
import cn.caijiajia.accountingoperation.common.constants.InvoiceQueryStatusEnum;
import cn.caijiajia.accountingoperation.common.dto.RepayInvoiceDetailDTO;
import cn.caijiajia.accountingoperation.common.req.InvoiceQueryReq;
import cn.caijiajia.accountingoperation.common.resp.InvoiceQueryResp;
import cn.caijiajia.accountingoperation.common.resp.InvoiceResultResp;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.InvoiceCheckRecord;
import cn.caijiajia.accountingoperation.domain.InvoiceQueryRecord;
import cn.caijiajia.accountingoperation.mapper.InvoiceCheckRecordMapper;
import cn.caijiajia.accountingoperation.mapper.InvoiceQueryRecordMapper;
import cn.caijiajia.accountingoperation.proxy.OneServiceProxy;
import cn.caijiajia.accountingoperation.proxy.dto.InvoiceAsyncQueryResult;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.oneservice.common.enums.QueryStatusEnum;
import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 开票信息查询核心逻辑
 * <p>
 * 提供开票信息的异步查询提交和结果查询能力：
 * 1. query: 提交开票查询请求，按联合贷/非联合贷分组异步查询OneService，保存查询记录
 * 2. queryResult: 根据bizSerial查询异步结果，合并返回开票明细
 *
 * @author wangtaotao
 * @date 2026/04/03
 */
@Service
@Slf4j
public class InvoiceQueryService {

    @Autowired
    private InvoiceQueryRecordMapper invoiceQueryRecordMapper;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private LoanRpcService loanRpcService;

    @Autowired
    private SpecialRuleIdentifier specialRuleIdentifier;

    @Autowired
    private OneServiceProxy oneServiceProxy;

    @Autowired
    private InvoiceCheckRecordMapper invoiceCheckRecordMapper;

    /**
     * 开票信息查询提交
     * <p>
     * 流程：幂等检查 → 查询订单信息 → 前置校验 → 按联合贷/非联合贷分组 → 异步提交OneService查询 → 保存查询记录
     *
     * @param req 查询请求，包含bizSerial和orderNos
     * @return 查询响应，包含bizSerial和汇总状态(PROCESSING/FAILED)
     */
    public InvoiceQueryResp submit(InvoiceQueryReq req) {
        String bizSerial = req.getBizSerial();
        String lockKey = "ACCOUNTINGOPERATION:INVOICE_QUERY:" + bizSerial;
        try {
            distributedLock.lock(lockKey);
            return doQuery(req);
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    private InvoiceQueryResp doQuery(InvoiceQueryReq req) {
        String bizSerial = req.getBizSerial();
        List<String> orderNos = req.getOrderNos();

        // 幂等检查
        Condition<InvoiceQueryRecord> idempotentCondition = new Condition<>(InvoiceQueryRecord.class);
        idempotentCondition.and().andEqual(InvoiceQueryRecord::getBizSerial, bizSerial);
        List<InvoiceQueryRecord> existingRecords = invoiceQueryRecordMapper.findAllByCondition(idempotentCondition);
        if (CollectionUtils.isNotEmpty(existingRecords)) {
            log.info("invoiceQuery idempotent hit bizSerial={}", bizSerial);
            String status = existingRecords.get(0).getStatus();
            return InvoiceQueryResp.builder()
                    .bizSerial(bizSerial)
                    .status(status)
                    .build();
        }

        // Step 1: 查询订单信息
        Map<String, LoanInfoNewItemFeignV2> loanInfoMap = loanRpcService.getLoanInfoMapV2(orderNos, req.getUid());

        // Step 2: 前置校验
        validateOrders(orderNos, loanInfoMap);

        // Step 3: 按订单类型分组（联合贷/非联合贷）
        List<String> jointLoanOrders = new ArrayList<>();
        List<String> nonJointLoanOrders = new ArrayList<>();
        for (String orderNo : orderNos) {
            LoanInfoNewItemFeignV2 loanInfo = loanInfoMap.get(orderNo);
            if (Constants.Y.equals(loanInfo.getIsJointLoan())) {
                jointLoanOrders.add(orderNo);
            } else {
                nonJointLoanOrders.add(orderNo);
            }
        }

        // Step 4: 异步查询 oneservice
        InvoiceAsyncQueryResult asyncResult = oneServiceProxy.asyncQueryInvoice(jointLoanOrders, nonJointLoanOrders);

        log.info("invoiceQuery bizSerial={} jointOrders={} nonJointOrders={}",
                bizSerial, jointLoanOrders.size(), nonJointLoanOrders.size());

        // Step 5: 保存查询记录
        String respStatus = saveQueryRecords(bizSerial, orderNos, loanInfoMap, asyncResult);

        // 返回响应
        return InvoiceQueryResp.builder()
                .bizSerial(bizSerial)
                .status(respStatus)
                .build();
    }

    /**
     * 开票信息结果查询
     * <p>
     * 根据bizSerial查询所有记录，按优先级返回状态：PROCESSING > FAILED > SUCCESS
     * 全部成功时合并各订单的开票明细返回
     *
     * @param bizSerial 业务流水号
     * @return 查询结果，包含状态和开票明细列表
     */
    public InvoiceResultResp queryResult(String bizSerial) {
        Condition<InvoiceQueryRecord> condition = new Condition<>(InvoiceQueryRecord.class);
        condition.and().andEqual(InvoiceQueryRecord::getBizSerial, bizSerial);
        List<InvoiceQueryRecord> records = invoiceQueryRecordMapper.findAllByCondition(condition);

        if (CollectionUtils.isEmpty(records)) {
            Checker.throwClientException(InvoiceInterceptCodeEnum.QUERY_RECORD_NOT_FOUND.getDesc() + ": " + bizSerial);
        }

        // 检查是否有处理中的记录
        boolean hasProcessing = records.stream()
                .anyMatch(r -> InvoiceQueryStatusEnum.PROCESSING.name().equals(r.getStatus()));
        if (hasProcessing) {
            return InvoiceResultResp.builder()
                    .bizSerial(bizSerial)
                    .status(InvoiceQueryStatusEnum.PROCESSING.name())
                    .build();
        }

        // 检查是否有失败的记录
        Optional<InvoiceQueryRecord> failedRecord = records.stream()
                .filter(r -> InvoiceQueryStatusEnum.FAILED.name().equals(r.getStatus()))
                .findFirst();
        if (failedRecord.isPresent()) {
            return InvoiceResultResp.builder()
                    .bizSerial(bizSerial)
                    .status(InvoiceQueryStatusEnum.FAILED.name())
                    .failReason(failedRecord.get().getFailReason())
                    .build();
        }

        // 全部成功，合并结果
        List<RepayInvoiceDetailDTO> allDetails = new ArrayList<>();
        for (InvoiceQueryRecord record : records) {
            if (StringUtils.isNotBlank(record.getResult())) {
                List<RepayInvoiceDetailDTO> details = JSON.parseObject(record.getResult(),
                        new TypeReference<List<RepayInvoiceDetailDTO>>() {
                        });
                if (CollectionUtils.isNotEmpty(details)) {
                    allDetails.addAll(details);
                }
            }
        }

        return InvoiceResultResp.builder()
                .bizSerial(bizSerial)
                .status(InvoiceQueryStatusEnum.SUCCESS.name())
                .invoiceDetails(allDetails)
                .build();
    }

    /**
     * 前置校验订单
     * <p>
     * 校验规则：订单存在性、已还金额>0、特殊规则订单应退金额已处理、无未处理的应退未退金额
     *
     * @param orderNos    订单号列表
     * @param loanInfoMap 订单号->订单信息映射
     */
    private void validateOrders(List<String> orderNos, Map<String, LoanInfoNewItemFeignV2> loanInfoMap) {
        for (String orderNo : orderNos) {
            LoanInfoNewItemFeignV2 loanInfo = loanInfoMap.get(orderNo);
            if (loanInfo == null) {
                Checker.throwClientException(InvoiceInterceptCodeEnum.ORDER_NOT_FOUND.getDesc() + ": " + orderNo);
            }
            if (loanInfo.getPaidAmt() == null || loanInfo.getPaidAmt() <= 0) {
                Checker.throwClientException(InvoiceInterceptCodeEnum.PAID_AMOUNT_ZERO.getDesc() + ": " + orderNo);
            }

            // 已通过校验的订单（invoice_check_record中存在NORMAL or REFUND_SUCCESS 记录），跳过后续校验
            if (isCheckNormal(orderNo)) {
                continue;
            }

            String ruleType = specialRuleIdentifier.identify(loanInfo);
            Integer schRefundAmt = Optional.ofNullable(loanInfo.getSchRefundAmt()).orElse(0);
            Integer repayRefundableAmt = Optional.ofNullable(loanInfo.getRepayRefundableAmt()).orElse(0);

            if (ruleType != null && schRefundAmt <= 0) {
                Checker.throwClientException(InvoiceInterceptCodeEnum.SPECIAL_RULE_REFUND_NOT_READY.getDesc() + ": " + orderNo);
            }
            if (ruleType == null && repayRefundableAmt > 0) {
                Checker.throwClientException(InvoiceInterceptCodeEnum.PENDING_REFUND_EXISTS.getDesc() + ": " + orderNo);
            }
        }
    }

    /**
     * 判断订单是否已通过开票校验（invoice_check_record中存在NORMAL状态记录）
     *
     * @param orderNo 订单号
     * @return true-已通过校验，可跳过后续校验
     */
    private boolean isCheckNormal(String orderNo) {
        Condition<InvoiceCheckRecord> condition = new Condition<>(InvoiceCheckRecord.class);
        condition.and()
                .andEqual(InvoiceCheckRecord::getOrderNo, orderNo)
                .andIn(InvoiceCheckRecord::getCheckResult, Arrays.asList(
                        InvoiceCheckResultEnum.NORMAL.name(),
                        InvoiceCheckResultEnum.REFUND_SUCCESS.name()));
        return invoiceCheckRecordMapper.countByCondition(condition) > 0;
    }

    /**
     * 保存查询记录，返回汇总状态
     * <p>
     * 根据异步查询结果为每个订单创建InvoiceQueryRecord，OneService终态失败的标记为FAILED
     *
     * @param bizSerial   业务流水号
     * @param orderNos    订单号列表
     * @param loanInfoMap 订单号->订单信息映射
     * @param asyncResult OneService异步查询结果
     * @return 汇总状态：全部失败返回FAILED，否则返回PROCESSING
     */
    private String saveQueryRecords(String bizSerial, List<String> orderNos,
                                    Map<String, LoanInfoNewItemFeignV2> loanInfoMap,
                                    InvoiceAsyncQueryResult asyncResult) {
        boolean allFailed = true;
        List<InvoiceQueryRecord> records = new ArrayList<>();
        for (String orderNo : orderNos) {
            LoanInfoNewItemFeignV2 loanInfo = loanInfoMap.get(orderNo);
            boolean isJoint = Constants.Y.equals(loanInfo.getIsJointLoan());
            String queryId = isJoint ? asyncResult.getJointQueryId() : asyncResult.getNonJointQueryId();
            QueryStatusEnum queryStatus = isJoint ? asyncResult.getJointQueryStatus() : asyncResult.getNonJointQueryStatus();
            String orderType = isJoint ? Constants.ORDER_TYPE_JOINT : Constants.ORDER_TYPE_NON_JOINT;
            String msg = isJoint ? asyncResult.getJointQueryMsg() : asyncResult.getNonJointQueryMsg();

            boolean isFailed = isTerminalFailStatus(queryStatus);
            String recordStatus = isFailed ? InvoiceQueryStatusEnum.FAILED.name() : InvoiceQueryStatusEnum.PROCESSING.name();
            String failReason = isFailed ? InvoiceInterceptCodeEnum.INVOICE_QUERY_SUBMIT_FAILED.getDesc() + ": " + msg : null;
            if (!isFailed) {
                allFailed = false;
            }

            InvoiceQueryRecord record = InvoiceQueryRecord.builder()
                    .bizSerial(bizSerial)
                    .orderNo(orderNo)
                    .orderType(orderType)
                    .queryId(queryId)
                    .status(recordStatus)
                    .failReason(failReason)
                    .createdAt(new Date())
                    .updatedAt(new Date())
                    .build();
            records.add(record);
        }
        if (CollectionUtils.isNotEmpty(records)) {
            invoiceQueryRecordMapper.saveAll(records);
        }
        return allFailed ? InvoiceQueryStatusEnum.FAILED.name() : InvoiceQueryStatusEnum.PROCESSING.name();
    }

    /**
     * 判断 OneService queryStatus 是否为终态失败（FAIL/CANCEL）
     */
    private boolean isTerminalFailStatus(QueryStatusEnum queryStatus) {
        return queryStatus == null || QueryStatusEnum.FAIL.equals(queryStatus) || QueryStatusEnum.CANCEL.equals(queryStatus);
    }
}
