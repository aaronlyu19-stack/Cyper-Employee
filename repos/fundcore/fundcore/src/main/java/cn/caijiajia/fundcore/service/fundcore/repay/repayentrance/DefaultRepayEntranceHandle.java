package cn.caijiajia.fundcore.service.fundcore.repay.repayentrance;

import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.SequenceUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * @author 胡彪
 * @date 2020-07-02
 */
@Component
public class DefaultRepayEntranceHandle implements RepayEntranceHandle {

    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;

    @Override
    public ProcessResult handle(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        if (repayTransBo.getRepayReq().getRepayTypeEnum() != null) {
            boolean isOffRepay = RepayTypeEnum.OFFLINE.equals(repayTransBo.getRepayReq().getRepayTypeEnum());
            repayTransBo.getDataJson().put("isOffRepay", isOffRepay);
        }

        RepayReq req = repayTransBo.getRepayReq();
        TransLog transLog = transLogService.findTransLogByBizSerial(req.getBizSerial());
        String repayNo = sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY);
        if (StringUtils.isNotBlank(repayNo)) {
            TransLog uploadLog = new TransLog();
            uploadLog.setTransSerial(transLog.getTransSerial());
            uploadLog.setSerialNo(repayNo);
            transLogService.updateTransLogByBizSerial(uploadLog, transLog.getBizSerial());
            repayTransBo.setRepayApplyNo(repayNo);
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(req.getStagePlans().get(0).getStageOrderNo());
        repayTransBo.setLoanNo(stageOrder.getLoanReceiptNo());
        repayTransBo.setOrderNo(stageOrder.getStageOrderNo());
        repayTransBo.setUid(stageOrder.getUid());
        // 判断是否有逾期标志
        boolean isOverDue = Optional.ofNullable(repayTransBo)
                .map(RepayTransBo::getResultMap)
                .flatMap(checkResult ->
                        checkResult.keySet().stream()
                                .filter(key -> key.matches(RepayCheckEnum.OVERDUE.name()))
                                .findAny()
                )
                .isPresent();
        repayTransBo.setOverDue(isOverDue);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_TYPE, repayTransBo.getRepayReq().getRepayTypeEnum());
        return AbstractBizFlowProcess.createSuccessProcessResult();
    }
}
