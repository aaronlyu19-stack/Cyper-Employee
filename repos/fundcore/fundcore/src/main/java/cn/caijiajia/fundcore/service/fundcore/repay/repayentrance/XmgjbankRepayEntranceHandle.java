package cn.caijiajia.fundcore.service.fundcore.repay.repayentrance;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 厦门国际还款入口
 */
@Component
@SupportBank(value = BankEnum.XMGJBANK)
public class XmgjbankRepayEntranceHandle implements RepayEntranceHandle {

    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public ProcessResult handle(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        TransLog transLog = transLogService.selectRepayTransLogByBizSerial(repayTransBo.getBizSerial(),repayTransBo.getBizSupport().toString());
        //还款申请号
        String repayNo = sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY);

        //将还款申请号和trans_log绑定
        if (StringUtils.isNotBlank(repayNo)) {
            TransLog uploadLog = new TransLog();
            uploadLog.setTransSerial(transLog.getTransSerial());
            uploadLog.setSerialNo(repayNo);
            uploadLog.setAmount(Optional.ofNullable(repayTransBo.getRepayTrialResp().getTrialAmount()).map(amount ->
                    amount.intValue()).orElse(null));
            updateTransLog(uploadLog, transLog.getBizSerial(),repayTransBo.getBizSupport().toString());
            repayTransBo.setRepayApplyNo(repayNo);
        }

        //放款申请号
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNoThrowError(repayTransBo.getOrderNo());
        repayTransBo.setRequestNo(stageOrder.getTransSerial());
        return AbstractBizFlowProcess.createSuccessProcessResult();
    }

    public void updateTransLog(TransLog updateTransLog, String bizSerial,String bizSupport) {
        transLogService.updateTransLogByBizSerialAndTransType(updateTransLog, bizSerial, bizSupport);
    }
}
