package cn.caijiajia.fundcore.service.fundcore.repay.repayentrance;

import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * @author 胡彪
 * @date 2020-07-02
 */
@Component
@SupportBank(value = BankEnum.XISHBANK, supportBanks = {BankEnum.QINNOBANK,BankEnum.SHTRUST,BankEnum.DYCCB})
public class XishbankRepayEntranceHandle implements RepayEntranceHandle {

    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private TransLogService transLogService;

    @Override
    public ProcessResult handle(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        String repayApplyNo = sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY);
        repayTransBo.setRepayApplyNo(repayApplyNo);
        saveRepayLog(repayTransBo);
        return AbstractBizFlowProcess.createSuccessProcessResult();
    }


    /**
     * 生成还款log 用于与资方对账
     */
    private void saveRepayLog(RepayTransBo repayTransBo) {

        TransLog oldLog = transLogService.selectTransLogByBizSerial(repayTransBo.getBizSerial());
        List<Integer> stageNoList = repayTransBo.getStageNoList();
        if (oldLog != null) {
            TransLog uploadLog = new TransLog();
            uploadLog.setSerialNo(repayTransBo.getRepayApplyNo());
            uploadLog.setResult(TransResultStatus.UNKNOWN.toString());
            uploadLog.setEndStage(Collections.max(stageNoList));
            uploadLog.setBeginStage(Collections.min(stageNoList));
            uploadLog.setAmount(repayTransBo.getAmount());
            transLogService.updateTransLogByBizSerial(uploadLog, repayTransBo.getBizSerial());
        } else {

            TransLog transLog = new TransLog();
            transLog.setTransSerial(UUID.randomUUID().toString());
            transLog.setBizSerial(repayTransBo.getBizSerial());
            transLog.setSerialNo(repayTransBo.getRepayApplyNo());
            transLog.setUid(repayTransBo.getUid());
            transLog.setEndStage(Collections.max(stageNoList));
            transLog.setBeginStage(Collections.min(stageNoList));
            transLog.setAmount(repayTransBo.getAmount());
            transLog.setStageOrderNo(repayTransBo.getOrderNo());
            transLog.setTransType(TranType.REPAY.toString());
            transLog.setSubTransType("NOTIFY_FUND");
            if (repayTransBo.getIsMargin() != null && repayTransBo.getIsMargin()) {
                transLog.setSubTransType("NOTIFY_FUND_MARGIN");
            }
            transLog.setResult(TransResultStatus.UNKNOWN.toString());
            transLog.setBank(repayTransBo.getBank());
            transLogService.insertTransLog(transLog);
        }
    }
}
