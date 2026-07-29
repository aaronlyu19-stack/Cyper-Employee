package cn.caijiajia.fundcore.service.fundcore.esign.push;

import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import org.springframework.stereotype.Service;

@Service
public class NullOperationService implements IESignMsgSendService{
    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        return   EsignMsg.builder().bizSerial(lendTransBo.getLendForm().getStageOrderNo())
                .borrowerUid(lendTransBo.getLendForm().getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();
    }

}
