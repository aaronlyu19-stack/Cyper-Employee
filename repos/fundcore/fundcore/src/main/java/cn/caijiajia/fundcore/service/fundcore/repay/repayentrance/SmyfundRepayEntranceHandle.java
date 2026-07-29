package cn.caijiajia.fundcore.service.fundcore.repay.repayentrance;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createPausedProcessResult;

/**
 * 萨摩耶还款入口
 */
@Component
@SupportBank(value = BankEnum.SMYFUND)
public class SmyfundRepayEntranceHandle implements RepayEntranceHandle {

    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private TransLogService transLogService;

    @Resource
    private ValidationLogService validationLogService;
    @Resource
    private StagePlanService stagePlanService;

    @Override
    public ProcessResult handle(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        TransLog transLog = transLogService.selectRepayTransLogByBizSerial(repayTransBo.getBizSerial(), repayTransBo.getBizSupport().toString());
        //还款申请号
        String repayNo = sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY);
        List<Integer> stageNoList = repayTransBo.getRepayReq().getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayTransBo.getOrderNo(), stageNoList);

        //将还款申请号和trans_log绑定
        if (StringUtils.isNotBlank(repayNo)) {
            TransLog uploadLog = new TransLog();
            uploadLog.setTransSerial(transLog.getTransSerial());
            uploadLog.setSerialNo(repayNo);
            updateTransLog(uploadLog, transLog.getBizSerial(), repayTransBo.getBizSupport().toString());
            repayTransBo.setRepayApplyNo(repayNo);
        }
        ValidationLog validationLog = validationLogService.queryValidationLog(repayTransBo.getUid(), repayTransBo.getRepayReq().getCardNo());
        if (validationLog == null) {
            return createPausedProcessResult("当前卡未绑定");
        }
        repayTransBo.setOpenId(validationLog.getThirdPartyChannel());
        repayTransBo.setStagePlans(stagePlans);
        repayTransBo.setAmount(repayTransBo.getRepayReq().getRepayTotal());
        return AbstractBizFlowProcess.createSuccessProcessResult();
    }

    public void updateTransLog(TransLog updateTransLog, String bizSerial, String bizSupport) {
        transLogService.updateTransLogByBizSerialAndTransType(updateTransLog, bizSerial, bizSupport);

    }
}
