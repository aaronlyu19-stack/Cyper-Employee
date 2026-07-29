package cn.caijiajia.fundcore.service.fundcore.repay.repayentrance;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.gateway.payment.PaymentAdapter;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.payment.common.resp.PaymentContractNoResp;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@SupportBank(value = BankEnum.SRCBANK)
public class SrcbankRepayEntranceHandle implements RepayEntranceHandle {

    @Autowired
    private TransLogService transLogService;
    @Autowired
    private PaymentAdapter paymentAdapter;
    @Autowired
    private ValidationLogService validationLogService;

    @Override
    public ProcessResult handle(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        //保存流水号
        TransLog uploadLog = new TransLog();
        uploadLog.setSerialNo(repayTransBo.getRepayApplyNo());
        transLogService.updateTransLogByBizSerial(uploadLog, repayTransBo.getBizSerial());

        ValidationLog validationLog = validationLogService.querySuccessValidationLog(repayTransBo.getUid(), repayTransBo.getRepayReq().getCardNo());
        log.info("调用payment获取还款协议号，业务流={}",processContext.getBizSerial());
        //获取扣款渠道及协议号
        PaymentContractNoResp repayContractNo = paymentAdapter.getRepayContractNo(repayTransBo.getRepayReq().getCardNo());
        log.info("调用payment获取还款协议号，响应={}", JSON.toJSONString(repayContractNo));
        repayTransBo.setPaymentContractNoResp(repayContractNo);

        //如果资方绑卡是最新时无需传资方扣款协议号等
        if (validationLog != null && repayContractNo != null) {
            if (validationLog.getUpdatedAt().after(repayContractNo.getCreatedAt())) {
                repayTransBo.setPaymentContractNoResp(null);
            }
        }


        return AbstractBizFlowProcess.createSuccessProcessResult();
    }

}
