package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.util.AmountUtil;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.accountingoperation.common.constants.InvoiceQueryStatusEnum;
import cn.caijiajia.accountingoperation.common.dto.RepayInvoiceDetailDTO;
import cn.caijiajia.accountingoperation.domain.InvoiceQueryRecord;
import cn.caijiajia.accountingoperation.mapper.InvoiceQueryRecordMapper;
import cn.caijiajia.accountingoperation.proxy.OneServiceProxy;
import cn.caijiajia.accountingoperation.proxy.dto.OneServiceAsyncResult;
import cn.caijiajia.accountingoperation.bo.RefundCompensationBo;
import cn.caijiajia.accountingoperation.service.RefundService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.oneservice.common.enums.QueryStatusEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.feignclient.utils.LoanInfoMapping;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 开票信息查询轮询Job
 * <p>
 * 定时轮询 invoice_query_record 表中 PROCESSING 状态的记录，
 * 通过 OneService fetchData 接口查询异步结果，根据返回状态更新记录：
 * <ul>
 *     <li>SUCCESS - 反序列化开票数据，过滤当前订单对应记录，查询loancore实时退款金额，更新后保存</li>
 *     <li>FAIL/CANCEL/UNKNOWN - 状态更新为 FAILED，记录失败原因</li>
 *     <li>WAIT/RUN 等中间态 - 递增 retryCount，等待下次轮询</li>
 *     <li>retryCount 达到最大重试次数(默认500次，可通过job参数maxRetry配置) - 标记为 FAILED，记录超时原因</li>
 * </ul>
 *
 * @author wangtaotao
 * @date 2026/04/03
 */
@Slf4j
@JobInfo
public class InvoiceQueryPollJob extends JobExecutor {

    private static final int DEFAULT_MAX_RETRY = 500;
    private static final int DEFAULT_LIMIT = 100;

    @Autowired
    private InvoiceQueryRecordMapper invoiceQueryRecordMapper;

    @Autowired
    private OneServiceProxy oneServiceProxy;

    @Autowired
    private RefundService refundService;

    @Override
    public JobResult execute(String externalData) {
        int maxRetry = parseMaxRetry(externalData);
        int limit = parseLimit(externalData);
        try {
            Condition<InvoiceQueryRecord> condition = new Condition<>(InvoiceQueryRecord.class);
            condition.and().andEqual(InvoiceQueryRecord::getStatus, InvoiceQueryStatusEnum.PROCESSING.name());
            List<InvoiceQueryRecord> records = invoiceQueryRecordMapper.findAllByConditionHints(condition, new Hints<InvoiceQueryRecord>().limit(limit));

            if (CollectionUtils.isEmpty(records)) {
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }

            log.info("InvoiceQueryPollJob processing records count={}", records.size());

            for (InvoiceQueryRecord record : records) {
                try {
                    pollSingleRecord(record, maxRetry);
                } catch (Exception e) {
                    log.error("InvoiceQueryPollJob pollSingleRecord error orderNo={}", record.getOrderNo(), e);
                }
            }

            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.error("InvoiceQueryPollJob error", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, e.getMessage());
        }
    }

    /**
     * 轮询单条记录的异步查询结果
     * <p>
     * OneService查询成功时：反序列化jsonData为开票明细列表，按orderNo过滤当前订单数据，
     * 查询loancore实时退款金额更新到termNo最小的分期记录，序列化后存入result字段
     *
     * @param record   待轮询的查询记录
     * @param maxRetry 最大重试次数
     */
    private void pollSingleRecord(InvoiceQueryRecord record, int maxRetry) {
        int retryCount = record.getRetryCount() != null ? record.getRetryCount() : DEFAULT_MAX_RETRY;

        if (retryCount >= maxRetry) {
            log.warn("InvoiceQueryPollJob maxRetry reached orderNo={} retryCount={}", record.getOrderNo(), retryCount);
            record.setStatus(InvoiceQueryStatusEnum.FAILED.name());
            record.setFailReason("查询超时，已达最大重试次数");
            record.setUpdatedAt(new Date());

            Condition<InvoiceQueryRecord> updateCondition = new Condition<>(InvoiceQueryRecord.class);
            updateCondition.and().andEqual(InvoiceQueryRecord::getId, record.getId());
            invoiceQueryRecordMapper.update(record, updateCondition);
            return;
        }

        // 调用 OneService fetchData 查询结果
        try {
            OneServiceAsyncResult result = oneServiceProxy.fetchData(record.getQueryId());
            QueryStatusEnum queryStatus = result.getQueryStatus();

            if (QueryStatusEnum.SUCCESS.equals(queryStatus) && CollectionUtils.isNotEmpty(result.getJsonData())) {
                String jsonDataStr = JSON.toJSONString(result.getJsonData());
                List<RepayInvoiceDetailDTO> allDetails = JSON.parseObject(jsonDataStr,
                        new TypeReference<List<RepayInvoiceDetailDTO>>() {});

                List<RepayInvoiceDetailDTO> filteredDetails = allDetails.stream()
                        .filter(d -> record.getOrderNo().equals(d.getOrderNo()))
                        .collect(Collectors.toList());

                cleanBlankOwnerAmount(filteredDetails);

                updateRefundAmounts(filteredDetails, record.getOrderNo());

                record.setStatus(InvoiceQueryStatusEnum.SUCCESS.name());
                record.setResult(JSON.toJSONString(filteredDetails));
                record.setUpdatedAt(new Date());
            } else if (QueryStatusEnum.FAIL.equals(queryStatus) || QueryStatusEnum.CANCEL.equals(queryStatus)) {
                record.setStatus(InvoiceQueryStatusEnum.FAILED.name());
                record.setFailReason("OneService查询失败: " + queryStatus);
                record.setUpdatedAt(new Date());
            } else {
                // 仍在处理中（WAIT/RUN等），更新重试次数
                updateRetryCount(record, retryCount);
                return;
            }

            Condition<InvoiceQueryRecord> updateCondition = new Condition<>(InvoiceQueryRecord.class);
            updateCondition.and().andEqual(InvoiceQueryRecord::getId, record.getId());
            invoiceQueryRecordMapper.update(record, updateCondition);

        } catch (Exception e) {
            log.error("InvoiceQueryPollJob exception orderNo={} queryId={}", record.getOrderNo(), record.getQueryId(), e);
            updateRetryCount(record, retryCount);
        }
    }

    /**
     * 清洗开票金额：开票主体为空且金额为0时，强制将金额置为null
     * <p>
     * 覆盖字段：
     * - indGuaOwner / indGuaAmt（独立担保）
     * - uniGuaMainOwner / uniGuaMainAmt（联合担保-外部担保）
     * - uniGuaFollowOwner / uniGuaFollowAmt（联合担保-内部担保）
     *
     * @param details 开票明细列表
     */
    private void cleanBlankOwnerAmount(List<RepayInvoiceDetailDTO> details) {
        details.forEach(d -> {
            // 独立担保
            if (StringUtils.isBlank(d.getIndGuaOwner())
                    && d.getIndGuaAmt() != null && d.getIndGuaAmt().compareTo(BigDecimal.ZERO) == 0) {
                d.setIndGuaAmt(null);
            }
            // 联合担保-外部担保
            if (StringUtils.isBlank(d.getUniGuaMainOwner())
                    && d.getUniGuaMainAmt() != null && d.getUniGuaMainAmt().compareTo(BigDecimal.ZERO) == 0) {
                d.setUniGuaMainAmt(null);
            }
            // 联合担保-内部担保
            if (StringUtils.isBlank(d.getUniGuaFollowOwner())
                    && d.getUniGuaFollowAmt() != null && d.getUniGuaFollowAmt().compareTo(BigDecimal.ZERO) == 0) {
                d.setUniGuaFollowAmt(null);
            }
        });
    }

    /**
     * 从loancore查询实时退款金额并更新到开票明细
     * <p>
     * 通过 RefundService.getRefundCompensationWithoutUser 查询loancore实时退款数据，
     * 仅更新termNo最小的分期记录的退款金额（订单级退款金额归属首期）：
     * refundAmt = 还款返现已退(rebateRefundedAmount) + 客户还款已退(repayRefundedAmount) + 优惠返现已退(couponRefundedAmount)
     *
     * @param details 当前订单的开票明细列表
     * @param orderNo 订单号
     */
    private void updateRefundAmounts(List<RepayInvoiceDetailDTO> details, String orderNo) {
        RefundCompensationBo compensationBo;
        try {
            List<RefundCompensationBo> compensationList = refundService.getRefundCompensationWithoutUser(Collections.singletonList(orderNo));
            compensationBo = compensationList.stream()
                    .filter(bo -> bo.getLoanRepaidBo() != null && orderNo.equals(bo.getLoanRepaidBo().getOrderNo()))
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            log.warn("InvoiceQueryPollJob query refund compensation failed orderNo={}, skip refund update", orderNo, e);
            return;
        }
        if (compensationBo == null) {
            throw new CjjServerException(500, "InvoiceQueryPollJob refund compensation not found for orderNo=" + orderNo);
        }

        // 还款返现已退金额（订单实际退款金额）
        BigDecimal rebateRefundedAmount = BigDecimal.valueOf(compensationBo.getRebateRefundedAmount());
        // 客户还款已退金额（累计补偿退款金额）
        BigDecimal repayRefundedAmount = BigDecimal.valueOf(compensationBo.getRepayRefundedAmount());
        // 优惠返现已退金额（分期应已返现总金额）
        BigDecimal couponRefundedAmount = BigDecimal.valueOf(compensationBo.getCouponRefundedAmount());

        // refundAmt = 还款返现已退 + 客户还款已退 + 优惠返现已退
        BigDecimal totalRefundAmt = rebateRefundedAmount.add(repayRefundedAmount).add(couponRefundedAmount);

        // 仅更新termNo最小的分期记录，订单级退款金额归属首期
        details.stream()
                .filter(d -> d.getTermNo() != null)
                .min(Comparator.comparingInt(RepayInvoiceDetailDTO::getTermNo))
                .ifPresent(detail -> detail.setRefundAmt(totalRefundAmt));
    }

    /**
     * 递增重试次数并更新记录
     *
     * @param record     查询记录
     * @param retryCount 当前重试次数
     */
    private void updateRetryCount(InvoiceQueryRecord record, int retryCount) {
        record.setRetryCount(retryCount + 1);
        record.setUpdatedAt(new Date());

        Condition<InvoiceQueryRecord> updateCondition = new Condition<>(InvoiceQueryRecord.class);
        updateCondition.and().andEqual(InvoiceQueryRecord::getId, record.getId());
        invoiceQueryRecordMapper.update(record, updateCondition);

        log.info("InvoiceQueryPollJob polled orderNo={} retryCount={}", record.getOrderNo(), retryCount + 1);
    }

    /**
     * 从 job 参数中解析配置，未传或解析失败返回默认值
     * <p>
     * externalData 格式: {"maxRetry": 100, "limit": 200}
     */
    private JSONObject parseExternalData(String externalData) {
        if (StringUtils.isNotBlank(externalData)) {
            try {
                return JSON.parseObject(externalData);
            } catch (Exception e) {
                log.warn("InvoiceQueryPollJob parseExternalData failed externalData={}", externalData, e);
            }
        }
        return new JSONObject();
    }

    private int parseMaxRetry(String externalData) {
        return NumberUtils.toInt(parseExternalData(externalData).getString("maxRetry"), DEFAULT_MAX_RETRY);
    }

    private int parseLimit(String externalData) {
        return NumberUtils.toInt(parseExternalData(externalData).getString("limit"), DEFAULT_LIMIT);
    }
}
