package cn.caijiajia.fundcore.service.fundcore.esign.push.fumin;

import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.xwyh.XwyhLoanContractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

import static cn.caijiajia.fundcore.constant.ContractConstant.CONTRACT_NO_NEW;
@Service
public class FuminLoanContractService implements IESignMsgSendService {
    @Autowired
    private XwyhLoanContractService loanContractService;
    @Autowired
    private StageOrderService stageOrderService;
    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        EsignMsg esignMsg = loanContractService.encapsulateMsg(bankESignInfo, lendTransBo);
        StageOrder stageOrderNo = stageOrderService.getStageOrderByStageOrderNo(lendTransBo.getLendForm().getStageOrderNo());
        Map <String, Object> param = esignMsg.getParam();
        param.put(CONTRACT_NO_NEW,stageOrderNo.getLoanReceiptNo());
        return esignMsg;
    }
}
