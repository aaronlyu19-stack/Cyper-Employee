package cn.caijiajia.repayengine.service.soldrepay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.req.SearchLogForm;
import cn.caijiajia.payment.common.resp.TransLogResp;
import cn.caijiajia.repayengine.client.feign.PaymentClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.req.SoldRepaySubmitReq;
import cn.caijiajia.repayengine.domain.context.SoldRepayFlowContext;
import cn.caijiajia.repayengine.repository.SoldRepayApplyRepository;
import cn.caijiajia.repayengine.repository.dto.TSoldRepayApply;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * PS150001: 出让订单还款轮询Payment结果并处理节点
 * 已合并原 PS160001 的逻辑(处理Payment结果并更新状态)
 *
 * @author Claude Code
 * @date 2026-03-13
 */
@Slf4j
@Service(BizFlowConstants.SOLD_REPAY_APPLY_PROCESS_NODE_PS150001)
public class SoldRepayBizFlowPS150001ServiceImpl extends BaseBizFlowProcess<SoldRepayFlowContext> {

    @Autowired
    private PaymentClient paymentClient;

    @Autowired
    private SoldRepayApplyRepository soldRepayApplyRepository;


    @Override
    public ProcessResult doProcess(ProcessContext<SoldRepayFlowContext> processContext, SoldRepayFlowContext soldRepayFlowContext) {
        SoldRepaySubmitReq req = soldRepayFlowContext.getReq();

        try {
            // 查询最新还款记录
            List<TSoldRepayApply> recordList = soldRepayApplyRepository.findByUidAndBizSerial(
                    req.getUid(), req.getBizSerial());

            if (CollectionUtils.isEmpty(recordList)) {
                return createErrorProcessResult("未查询到还款记录");
            }

            TSoldRepayApply record = recordList.get(0);
            String paymentSerial = record.getPaymentSerial();

            if (paymentSerial == null) {
                return createErrorProcessResult("Payment流水号为空");
            }

            // 使用 searchLogV2 查询 Payment 扣款结果
            SearchLogForm searchLogForm = new SearchLogForm();
            searchLogForm.setBizSerial(paymentSerial);
            searchLogForm.setTransType(TransType.USER_PAY);
            TransLogResp paymentResp = paymentClient.searchLogV2(searchLogForm);

            if (paymentResp == null) {
                // 返回处理中,BizFlow会自动重试
                return createPausedProcessResult("Payment查询结果为空,等待重试");
            }

            // 判断是否已到终态
            String paymentResult = paymentResp.getResult();
            if (RepayQueryResult.RepayResult.SUCCESS.name().equalsIgnoreCase(paymentResult)) {
                // 扣款成功: 更新记录状态为 SUCCESS
                soldRepayApplyRepository.updateRecordStatus(req.getUid(), req.getBizSerial(),
                        RepayStatus.SUCCESS.name(), "还款成功");
                return createSuccessProcessResult();

            } else if (RepayQueryResult.RepayResult.FAILED.name().equalsIgnoreCase(paymentResult)) {
                // 扣款失败: 更新记录状态为 FAILED
                String failureMsg = paymentResp.getMessage() != null ? paymentResp.getMessage() : "扣款失败";
                soldRepayApplyRepository.updateRecordStatus(req.getUid(), req.getBizSerial(),
                        RepayStatus.FAILURE.name(), "还款失败: " + failureMsg);
                return createSuccessProcessResult(); // 失败也是终态,继续执行下一节点

            } else {
                return createPausedProcessResult("Payment仍处理中,等待重试");
            }

        } catch (Exception e) {
            log.error("[PS150001] 轮询Payment结果异常, bizSerial={}", req.getBizSerial(), e);
            // 异常时也返回处理中,等待重试
            return createPausedProcessResult("轮询异常,等待重试:" + e.getMessage());
        }
    }

    @Override
    public String getName() {
        return BizFlowConstants.SOLD_REPAY_APPLY_PROCESS_NODE_PS150001;
    }
}