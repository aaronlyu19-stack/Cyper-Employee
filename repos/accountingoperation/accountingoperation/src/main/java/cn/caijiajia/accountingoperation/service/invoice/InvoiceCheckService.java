package cn.caijiajia.accountingoperation.service.invoice;

import cn.caijiajia.accountingoperation.common.bo.RefundTrialBo;
import cn.caijiajia.accountingoperation.common.constants.InvoiceCheckResultEnum;
import cn.caijiajia.accountingoperation.common.constants.InvoiceInterceptCodeEnum;
import cn.caijiajia.accountingoperation.common.req.InvoiceCheckReq;
import cn.caijiajia.accountingoperation.common.resp.InvoiceCheckResp;
import cn.caijiajia.accountingoperation.common.resp.OrderCheckResult;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.InvoiceCheckRecord;
import cn.caijiajia.accountingoperation.integration.RepayFeignClientProxy;
import cn.caijiajia.accountingoperation.mapper.InvoiceCheckRecordMapper;
import cn.caijiajia.accountingoperation.service.AccountBillWorkShopService;
import cn.caijiajia.accountingoperation.service.RefundOrderTrialV2Service;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.repayengine.common.api.req.BatchRefundApplyReq;
import cn.caijiajia.repayengine.common.api.resp.BatchRefundApplyResp;
import cn.caijiajia.repayengine.common.enums.RefundScene;
import cn.caijiajia.repayengine.common.enums.RefundResultStatus;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 开票信息校验申请核心逻辑
 * <p>
 * 处理流程：
 * 1. 幂等检查 + 退款中订单拦截
 * 2. 批量查询核心订单信息
 * 3. 前置校验 + 特殊规则识别，分类订单
 * 4. 批量退款试算 + 阈值判断
 * 5. 批量发起退款申请
 * 6. 构建结果并持久化校验记录
 *
 * @author wangtaotao
 * @date 2026/04/03
 */
@Service
@Slf4j
public class InvoiceCheckService {

    @Autowired
    private InvoiceCheckRecordMapper invoiceCheckRecordMapper;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private LoanRpcService loanRpcService;

    @Autowired
    private SpecialRuleIdentifier specialRuleIdentifier;

    @Autowired
    private RepayFeignClientProxy repayFeignClientProxy;

    @Autowired
    private AccountBillWorkShopService accountBillWorkShopService;

    @Autowired
    private RefundOrderTrialV2Service refundOrderTrialV2Service;

    /**
     * 开票校验申请入口
     * <p>
     * 支持幂等，相同 bizSerial 直接返回已有记录；
     * 批量处理订单的前置校验、退款试算和退款申请。
     *
     * @param req 开票校验请求（包含 bizSerial、uid、orderNoList）
     * @return 开票校验响应
     */
    public InvoiceCheckResp check(InvoiceCheckReq req) {
        String bizSerial = req.getBizSerial();
        String lockKey = "ACCOUNTINGOPERATION:INVOICE_CHECK:" + bizSerial;
        try {
            distributedLock.lock(lockKey);
            return doCheck(req);
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    private InvoiceCheckResp doCheck(InvoiceCheckReq req) {
        String bizSerial = req.getBizSerial();
        List<String> orderNoList = req.getOrderNoList();

        // Step 0: 幂等检查
        Condition<InvoiceCheckRecord> idempotentCondition = new Condition<>(InvoiceCheckRecord.class);
        idempotentCondition.and().andEqual(InvoiceCheckRecord::getBizSerial, bizSerial);
        List<InvoiceCheckRecord> existingRecords = invoiceCheckRecordMapper.findAllByCondition(idempotentCondition);
        if (CollectionUtils.isNotEmpty(existingRecords)) {
            return buildRespFromRecords(bizSerial, existingRecords);
        }

        try {
            // Step 0: 退款中检查
            checkRefundingOrders(orderNoList);

            // Step 1: 批量查询核心订单信息
            Map<String, LoanInfoNewItemFeignV2> loanInfoMap = loanRpcService.getLoanInfoMapV2(orderNoList, req.getUid());

            // Step 2: 前置校验 + 特殊规则识别，分类订单
            Map<String, OrderCheckResult> resultMap = new LinkedHashMap<>();
            Map<String, LoanInfoNewItemFeignV2> needTrialMap = new LinkedHashMap<>();
            Map<String, Integer> needAutoRefundMap = new LinkedHashMap<>();
            classifyOrders(orderNoList, loanInfoMap, resultMap, needTrialMap, needAutoRefundMap);

            // Step 3~4: 批量退款试算 + 合并自动退款 + 统一批量退款申请
            batchTrialAndRefund(needTrialMap, loanInfoMap, needAutoRefundMap, resultMap, req);

            // Step 5: 按原始订单顺序构建结果 & 批量保存记录
            return buildAndSaveResults(bizSerial, orderNoList, resultMap, req);
        } catch (Exception ex) {
            log.error("doCheck exception, bizSerial={}", bizSerial, ex);
            // catch处理：如果invoice_check_record未落数则先落数
            Condition<InvoiceCheckRecord> checkCondition = new Condition<>(InvoiceCheckRecord.class);
            checkCondition.and().andEqual(InvoiceCheckRecord::getBizSerial, bizSerial);
            List<InvoiceCheckRecord> records = invoiceCheckRecordMapper.findAllByCondition(checkCondition);
            if (CollectionUtils.isEmpty(records)) {
                saveErrorRecords(bizSerial, orderNoList, req, ex);
            }
            // 数据落完后抛出对应异常
            throw ex;
        }
    }

    /**
     * 异常时保存错误校验记录，确保幂等查询可返回结果
     *
     * @param bizSerial   业务流水号
     * @param orderNoList 订单号列表
     * @param req         开票检查请求
     * @param ex          原始异常
     */
    private void saveErrorRecords(String bizSerial, List<String> orderNoList, InvoiceCheckReq req, Exception ex) {
        List<InvoiceCheckRecord> records = new ArrayList<>();
        for (String orderNo : orderNoList) {
            records.add(InvoiceCheckRecord.builder()
                    .bizSerial(bizSerial)
                    .orderNo(orderNo)
                    .uid(req.getUid())
                    .checkResult(InvoiceCheckResultEnum.CHECK_NOT_PASS.name())
                    .interceptCode(InvoiceInterceptCodeEnum.SYSTEM_ERROR.getCode())
                    .remark(ex.getMessage())
                    .createdAt(new Date())
                    .updatedAt(new Date())
                    .build());
        }
        if (CollectionUtils.isNotEmpty(records)) {
            try {
                invoiceCheckRecordMapper.saveAll(records);
            } catch (Exception saveEx) {
                log.error("saveErrorRecords failed, bizSerial={}", bizSerial, saveEx);
            }
        }
    }

    /**
     * 根据业务流水号查询校验结果
     *
     * @param bizSerial 业务流水号
     * @return 开票校验响应，无记录时返回空结果
     */
    public InvoiceCheckResp queryCheckResult(String bizSerial) {
        Condition<InvoiceCheckRecord> condition = new Condition<>(InvoiceCheckRecord.class);
        condition.and().andEqual(InvoiceCheckRecord::getBizSerial, bizSerial);
        List<InvoiceCheckRecord> records = invoiceCheckRecordMapper.findAllByCondition(condition);

        if (CollectionUtils.isEmpty(records)) {
            return InvoiceCheckResp.builder()
                    .bizSerial(bizSerial)
                    .build();
        }

        return buildRespFromRecords(bizSerial, records);
    }

    /**
     * 从已有校验记录构建响应对象
     *
     * @param bizSerial 业务流水号
     * @param records   校验记录列表
     * @return 开票校验响应
     */
    private InvoiceCheckResp buildRespFromRecords(String bizSerial, List<InvoiceCheckRecord> records) {
        List<OrderCheckResult> results = records.stream()
                .map(r -> OrderCheckResult.builder()
                        .orderNo(r.getOrderNo())
                        .checkResult(r.getCheckResult())
                        .interceptCode(r.getInterceptCode())
                        .remark(r.getRemark())
                        .refundAmount(r.getRefundAmount() != null ? r.getRefundAmount().intValue() : null)
                        .refundSerNo(r.getRefundSerNo())
                        .build())
                .collect(Collectors.toList());
        return InvoiceCheckResp.builder()
                .bizSerial(bizSerial)
                .checkResults(results)
                .build();
    }

    /**
     * 构建订单校验结果
     *
     * @param orderNo       订单号
     * @param checkResult   校验结果枚举
     * @param interceptCode 拦截码枚举，可为 null
     * @param remark        备注说明
     * @param refundAmount  退款金额（分），无退款时传 null
     * @param refundSerNo   退款流水号，无退款时传 null
     * @return 订单校验结果
     */
    private OrderCheckResult buildResult(String orderNo, InvoiceCheckResultEnum checkResult,
                                         InvoiceInterceptCodeEnum interceptCode, String remark,
                                         Integer refundAmount, String refundSerNo) {
        return OrderCheckResult.builder()
                .orderNo(orderNo)
                .checkResult(checkResult.name())
                .interceptCode(interceptCode != null ? interceptCode.getCode() : null)
                .remark(remark)
                .refundAmount(refundAmount)
                .refundSerNo(refundSerNo)
                .build();
    }

    private OrderCheckResult buildResult(String orderNo, InvoiceCheckResultEnum checkResult,
                                         InvoiceInterceptCodeEnum interceptCode, String remark) {
        return buildResult(orderNo, checkResult, interceptCode, remark, null, null);
    }

    /**
     * 检查订单列表中是否存在退款中的订单，存在则抛出异常
     *
     * @param orderNoList 订单号列表
     */
    private void checkRefundingOrders(List<String> orderNoList) {
        Condition<InvoiceCheckRecord> refundingCondition = new Condition<>(InvoiceCheckRecord.class);
        refundingCondition.and()
                .andIn(InvoiceCheckRecord::getOrderNo, orderNoList)
                .andEqual(InvoiceCheckRecord::getCheckResult, InvoiceCheckResultEnum.REFUNDING.name());
        List<InvoiceCheckRecord> refundingRecords = invoiceCheckRecordMapper.findAllByCondition(refundingCondition);
        if (CollectionUtils.isNotEmpty(refundingRecords)) {
            String refundingOrders = refundingRecords.stream()
                    .map(InvoiceCheckRecord::getOrderNo)
                    .collect(Collectors.joining(","));
            Checker.throwClientException(InvoiceInterceptCodeEnum.REFUNDING_ORDER_EXISTS.getDesc() + ": " + refundingOrders);
        }
    }

    /**
     * 按原始订单顺序构建响应结果并批量保存校验记录
     *
     * @param bizSerial   业务流水号
     * @param orderNoList 原始订单号列表（保证顺序）
     * @param resultMap   订单号 -> 校验结果
     * @param req         开票检查请求
     * @return 开票校验响应
     */
    private InvoiceCheckResp buildAndSaveResults(String bizSerial, List<String> orderNoList,
                                                 Map<String, OrderCheckResult> resultMap, InvoiceCheckReq req) {
        List<OrderCheckResult> checkResults = new ArrayList<>();
        List<InvoiceCheckRecord> records = new ArrayList<>();
        for (String orderNo : orderNoList) {
            OrderCheckResult result = resultMap.get(orderNo);
            checkResults.add(result);

            InvoiceCheckRecord record = InvoiceCheckRecord.builder()
                    .bizSerial(bizSerial)
                    .orderNo(orderNo)
                    .uid(req.getUid())
                    .checkResult(result.getCheckResult())
                    .interceptCode(result.getInterceptCode())
                    .remark(result.getRemark())
                    .refundAmount(result.getRefundAmount())
                    .refundSerNo(result.getRefundSerNo())
                    .createdAt(new Date())
                    .updatedAt(new Date())
                    .build();
            records.add(record);
        }

        if (CollectionUtils.isNotEmpty(records)) {
            invoiceCheckRecordMapper.saveAll(records);
        }

        return InvoiceCheckResp.builder()
                .bizSerial(bizSerial)
                .checkResults(checkResults)
                .build();
    }

    /**
     * 前置校验 + 特殊规则识别，将订单分为已确定结果、需退款试算和需自动退款三组
     *
     * @param orderNoList       订单号列表
     * @param loanInfoMap       订单号 -> 核心订单信息
     * @param resultMap         已确定结果的订单（直接写入）
     * @param needTrialMap      需要退款试算的订单号 -> loanInfo（直接写入）
     * @param needAutoRefundMap 应退未退需自动退款的订单号 -> 退款金额（直接写入）
     */
    private void classifyOrders(List<String> orderNoList,
                                Map<String, LoanInfoNewItemFeignV2> loanInfoMap,
                                Map<String, OrderCheckResult> resultMap,
                                Map<String, LoanInfoNewItemFeignV2> needTrialMap,
                                Map<String, Integer> needAutoRefundMap) {
        for (String orderNo : orderNoList) {
            LoanInfoNewItemFeignV2 loanInfo = loanInfoMap.get(orderNo);

            if (loanInfo == null) {
                resultMap.put(orderNo, buildResult(orderNo, InvoiceCheckResultEnum.CHECK_NOT_PASS,
                        InvoiceInterceptCodeEnum.ORDER_NOT_FOUND, InvoiceInterceptCodeEnum.ORDER_NOT_FOUND.getDesc()));
                continue;
            }
            if (loanInfo.getPaidAmt() == null || loanInfo.getPaidAmt() <= 0) {
                resultMap.put(orderNo, buildResult(orderNo, InvoiceCheckResultEnum.CHECK_NOT_PASS,
                        InvoiceInterceptCodeEnum.REPAY_AMT_ZERO, InvoiceInterceptCodeEnum.REPAY_AMT_ZERO.getDesc()));
                continue;
            }

            // 特殊订单：需要试算修复应退金额
            String ruleType = specialRuleIdentifier.identify(loanInfo);
            Integer schRefundAmt = Optional.ofNullable(loanInfo.getSchRefundAmt()).orElse(0);
            if (ruleType != null && schRefundAmt <= 0) {
                needTrialMap.put(orderNo, loanInfo);
                continue;
            }

            // 应退未退金额 > 0：自动退款（refundOnly模式）
            Integer pendingRefundAmt = Optional.ofNullable(loanInfo.getRepayRefundableAmt()).orElse(0);
            if (pendingRefundAmt > 0) {
                needAutoRefundMap.put(orderNo, pendingRefundAmt);
                continue;
            }

            resultMap.put(orderNo, buildResult(orderNo, InvoiceCheckResultEnum.NORMAL, null, ""));
        }
    }

    /**
     * 批量退款试算 + 合并自动退款 + 统一批量发起退款申请
     * <p>
     * 特殊订单经试算和阈值判断后，与自动退款订单合并为一次退款请求提交。
     * 批量接口支持仅退款和非仅退款混合处理。
     *
     * @param needTrialMap      需要试算的订单号 -> loanInfo
     * @param loanInfoMap       全量订单号 -> loanInfo
     * @param needAutoRefundMap 需自动退款的订单号 -> 应退未退金额（refundOnly模式）
     * @param resultMap         校验结果集合（直接写入）
     * @param req               开票检查请求
     */
    private void batchTrialAndRefund(Map<String, LoanInfoNewItemFeignV2> needTrialMap,
                                     Map<String, LoanInfoNewItemFeignV2> loanInfoMap,
                                     Map<String, Integer> needAutoRefundMap,
                                     Map<String, OrderCheckResult> resultMap,
                                     InvoiceCheckReq req) {
        List<BatchRefundApplyReq.BatchRefundItem> refundItems = new ArrayList<>();
        Map<String, Integer> allRefundAmountMap = new LinkedHashMap<>();

        // 特殊订单：试算 + 阈值判断
        if (!needTrialMap.isEmpty()) {
            List<RefundTrialBo> trialResults = refundOrderTrialV2Service.refundTrial(
                    new ArrayList<>(needTrialMap.keySet()), needTrialMap);
            Map<String, RefundTrialBo> trialResultMap = new HashMap<>();
            if (CollectionUtils.isNotEmpty(trialResults)) {
                trialResultMap = trialResults.stream()
                        .collect(Collectors.toMap(RefundTrialBo::getOrderNo, v -> v, (v1, v2) -> v1));
            }

            Integer minRefundLimit = accountBillWorkShopService.getMinRefundLimit();

            for (String orderNo : needTrialMap.keySet()) {
                RefundTrialBo trialBo = trialResultMap.get(orderNo);
                int shouldRefundAmount = Optional.ofNullable(trialBo)
                        .map(RefundTrialBo::getShouldRefundAmount)
                        .map(Integer::valueOf)
                        .orElse(0);

                LoanInfoNewItemFeignV2 loanInfo = loanInfoMap.get(orderNo);
                final Integer totalRefundableAmt = Optional.ofNullable(loanInfo.getTotalRefundableAmt()).orElse(0);
                if (shouldRefundAmount > 0 && shouldRefundAmount >= minRefundLimit && shouldRefundAmount <= totalRefundableAmt) {
                    refundItems.add(BatchRefundApplyReq.BatchRefundItem.builder()
                            .orderNo(orderNo)
                            .refundAmount(shouldRefundAmount)
                            .build());
                    allRefundAmountMap.put(orderNo, shouldRefundAmount);
                } else {
                    resultMap.put(orderNo, buildResult(orderNo, InvoiceCheckResultEnum.NORMAL, null, ""));
                }
            }
        }

        // 自动退款订单：refundOnly模式，跳过试算直接退款
        for (Map.Entry<String, Integer> entry : needAutoRefundMap.entrySet()) {
            refundItems.add(BatchRefundApplyReq.BatchRefundItem.builder()
                    .orderNo(entry.getKey())
                    .refundAmount(entry.getValue())
                    .refundOnly(true)
                    .build());
            allRefundAmountMap.put(entry.getKey(), entry.getValue());
        }

        // 统一批量退款申请
        if (!refundItems.isEmpty()) {
            Map<String, OrderCheckResult> refundResults = batchInvokeRefund(refundItems, allRefundAmountMap, req);
            resultMap.putAll(refundResults);
        }
    }

    /**
     * 批量执行退款申请
     *
     * @param refundItems      退款明细列表（支持refundOnly和非refundOnly混合）
     * @param refundAmountMap  订单号 -> 退款金额（用于构建结果）
     * @param req              开票检查请求
     * @return 订单号 -> 校验结果
     */
    private Map<String, OrderCheckResult> batchInvokeRefund(List<BatchRefundApplyReq.BatchRefundItem> refundItems,
                                                             Map<String, Integer> refundAmountMap,
                                                             InvoiceCheckReq req) {
        Map<String, OrderCheckResult> results = new LinkedHashMap<>();
        try {
            BatchRefundApplyReq batchReq = BatchRefundApplyReq.builder()
                    .uid(req.getUid())
                    .refundSerNo(req.getBizSerial())
                    .requestSource(Constants.SYSTEMNAME)
                    .refundScene(RefundScene.INVOICE_QUERY)
                    .refundItems(refundItems)
                    .build();

            BatchRefundApplyResp batchResp = repayFeignClientProxy.batchRefundApply(batchReq);

            if (batchResp != null && CollectionUtils.isNotEmpty(batchResp.getResults())) {
                for (BatchRefundApplyResp.BatchRefundItemResp itemResp : batchResp.getResults()) {
                    String orderNo = itemResp.getOrderNo();
                    Integer refundAmount = refundAmountMap.get(orderNo);
                    if (!RefundResultStatus.FAILURE.equals(itemResp.getRefundResult())) {
                        results.put(orderNo, buildResult(orderNo, InvoiceCheckResultEnum.REFUNDING,
                                InvoiceInterceptCodeEnum.REFUND_PROCESSING, "退款已发起，等待退款结果",
                                refundAmount, req.getBizSerial()));
                    } else {
                        results.put(orderNo, buildResult(orderNo, InvoiceCheckResultEnum.REFUND_FAILED,
                                InvoiceInterceptCodeEnum.REFUND_INVOKE_FAILED, "退款发起失败",
                                refundAmount, req.getBizSerial()));
                    }
                }
            }

            // 补充未在响应中返回的订单
            for (String orderNo : refundAmountMap.keySet()) {
                results.putIfAbsent(orderNo, buildResult(orderNo, InvoiceCheckResultEnum.REFUND_FAILED,
                        InvoiceInterceptCodeEnum.REFUND_INVOKE_FAILED, "退款发起失败",
                        refundAmountMap.get(orderNo), req.getBizSerial()));
            }
        } catch (Exception ex) {
            log.error("batchInvokeRefund failed, orderNos={}", refundAmountMap.keySet(), ex);
            for (String orderNo : refundAmountMap.keySet()) {
                results.putIfAbsent(orderNo, buildResult(orderNo, InvoiceCheckResultEnum.REFUND_FAILED,
                        InvoiceInterceptCodeEnum.REFUND_INVOKE_FAILED, "退款发起失败",
                        refundAmountMap.get(orderNo), req.getBizSerial()));
            }
        }
        return results;
    }
}
