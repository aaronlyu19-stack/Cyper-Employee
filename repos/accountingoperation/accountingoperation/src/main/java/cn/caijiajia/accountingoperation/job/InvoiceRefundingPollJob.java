package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.common.constants.InvoiceCheckResultEnum;
import cn.caijiajia.accountingoperation.common.constants.InvoiceInterceptCodeEnum;
import cn.caijiajia.accountingoperation.domain.InvoiceCheckRecord;
import cn.caijiajia.accountingoperation.integration.RepayFeignClientProxy;
import cn.caijiajia.accountingoperation.mapper.InvoiceCheckRecordMapper;
import cn.caijiajia.accountingoperation.service.invoice.InvoiceRefundCallbackService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.repayengine.common.enums.RefundStatus;
import cn.caijiajia.repayengine.common.resp.QueryRefundBillResp;
import cn.caijiajia.repayengine.common.vo.RefundBillVo;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 开票校验退款状态轮询Job
 * <p>
 * 定时轮询 invoice_check_record 表中 REFUNDING 状态的记录，
 * 通过退款引擎 queryRefundBillForDataManage 接口主动查询退款结果，
 * 作为 MQ 回调的补偿机制，防止回调丢失导致记录一直处于退款中状态。
 * <ul>
 *     <li>查询退款账单列表，按 refundBillNo startsWith record.refundSerNo 匹配</li>
 *     <li>REFUND_SUCCESS - 更新校验结果为 REFUND_SUCCESS，检查批次完成情况</li>
 *     <li>REFUND_FAILED - 更新校验结果为 REFUND_FAILED，检查批次完成情况</li>
 *     <li>其他中间状态(INIT/PRE_REFUND/REFUNDING) - 跳过，等待下次轮询</li>
 * </ul>
 * <p>
 * Job参数(externalData JSON): {"limit": 100, "pageSize": 200}
 *
 * @author wangtaotao
 * @date 2026/04/08
 */
@Slf4j
@JobInfo
public class InvoiceRefundingPollJob extends JobExecutor {

    private static final int DEFAULT_LIMIT = 100;
    private static final int DEFAULT_PAGE_SIZE = 200;

    @Autowired
    private InvoiceCheckRecordMapper invoiceCheckRecordMapper;

    @Autowired
    private RepayFeignClientProxy repayFeignClientProxy;

    @Autowired
    private InvoiceRefundCallbackService invoiceRefundCallbackService;

    @Override
    public JobResult execute(String externalData) {
        int limit = parseLimit(externalData);
        int pageSize = parsePageSize(externalData);
        try {
            Condition<InvoiceCheckRecord> condition = new Condition<>(InvoiceCheckRecord.class);
            condition.and().andEqual(InvoiceCheckRecord::getCheckResult, InvoiceCheckResultEnum.REFUNDING.name());
            List<InvoiceCheckRecord> records = invoiceCheckRecordMapper.findAllByConditionHints(condition,
                    new Hints<InvoiceCheckRecord>().limit(limit));

            if (CollectionUtils.isEmpty(records)) {
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }

            log.info("InvoiceRefundingPollJob processing records count={}", records.size());

            for (InvoiceCheckRecord record : records) {
                try {
                    pollSingleRecord(record, pageSize);
                } catch (Exception e) {
                    log.error("InvoiceRefundingPollJob pollSingleRecord error orderNo={} refundSerNo={}",
                            record.getOrderNo(), record.getRefundSerNo(), e);
                }
            }

            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.error("InvoiceRefundingPollJob error", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, e.getMessage());
        }
    }

    /**
     * 轮询单条 REFUNDING 记录的退款状态
     * <p>
     * 调用退款引擎查询退款账单列表，按 refundBillNo startsWith refundSerNo 匹配，
     * 根据退款终态更新记录并检查批次完成情况
     *
     * @param record   待轮询的校验记录
     * @param pageSize 查询退款账单的 pageSize
     */
    private void pollSingleRecord(InvoiceCheckRecord record, int pageSize) {
        if (StringUtils.isBlank(record.getRefundSerNo())) {
            log.warn("InvoiceRefundingPollJob skip record with empty refundSerNo id={}", record.getId());
            return;
        }

        QueryRefundBillResp resp = repayFeignClientProxy.queryRefundBillForDataManage(
                record.getUid(), record.getOrderNo(), pageSize);

        if (resp == null || CollectionUtils.isEmpty(resp.getRefundBillVoList())) {
            log.warn("InvoiceRefundingPollJob no refund bill found uid={} orderNo={}", record.getUid(), record.getOrderNo());
            return;
        }

        // 按 refundBillNo startsWith refundSerNo 匹配
        Optional<RefundBillVo> matchedBill = resp.getRefundBillVoList().stream()
                .filter(vo -> vo.getRefundBillNo() != null && vo.getRefundBillNo().startsWith(record.getRefundSerNo()))
                .findFirst();

        if (!matchedBill.isPresent()) {
            log.warn("InvoiceRefundingPollJob no matched refundBill refundSerNo={} orderNo={}",
                    record.getRefundSerNo(), record.getOrderNo());
            return;
        }

        RefundBillVo billVo = matchedBill.get();
        RefundStatus refundStatus = billVo.getRefundStatus();

        if (RefundStatus.REFUND_SUCCESS.equals(refundStatus)) {
            record.setCheckResult(InvoiceCheckResultEnum.REFUND_SUCCESS.name());
            record.setInterceptCode(InvoiceInterceptCodeEnum.REFUND_CALLBACK_SUCCESS.getCode());
            record.setRemark("退款成功(轮询补偿)");
        } else if (RefundStatus.REFUND_FAILED.equals(refundStatus)) {
            record.setCheckResult(InvoiceCheckResultEnum.REFUND_FAILED.name());
            record.setInterceptCode(InvoiceInterceptCodeEnum.REFUND_CALLBACK_FAILED.getCode());
            record.setRemark("退款失败(轮询补偿)");
        } else {
            // 中间状态(INIT/PRE_REFUND/REFUNDING)，等下次轮询
            return;
        }

        record.setUpdatedAt(new Date());
        invoiceCheckRecordMapper.updateByPrimaryKey(record);

        log.info("InvoiceRefundingPollJob updated orderNo={} refundSerNo={} result={}",
                record.getOrderNo(), record.getRefundSerNo(), record.getCheckResult());

        // 检查同批次是否全部完成
        invoiceRefundCallbackService.checkBatchCompletion(record.getBizSerial(), record.getUid());
    }

    private JSONObject parseExternalData(String externalData) {
        if (StringUtils.isNotBlank(externalData)) {
            try {
                return JSON.parseObject(externalData);
            } catch (Exception e) {
                log.warn("InvoiceRefundingPollJob parseExternalData failed externalData={}", externalData, e);
            }
        }
        return new JSONObject();
    }

    private int parseLimit(String externalData) {
        return NumberUtils.toInt(parseExternalData(externalData).getString("limit"), DEFAULT_LIMIT);
    }

    private int parsePageSize(String externalData) {
        return NumberUtils.toInt(parseExternalData(externalData).getString("pageSize"), DEFAULT_PAGE_SIZE);
    }
}
