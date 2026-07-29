package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.xwyh;

import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import org.springframework.stereotype.Service;

/**
 * Created by zhanghao on 2019/7/12.
 */
@Service
public class XwyhUserAccountContractService implements IESignMsgSendService {
    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        return EsignMsg.builder().bizSerial(lendTransBo.getLendForm().getStageOrderNo())
                .borrowerUid(lendTransBo.getLendForm().getUid())
                .templateCode(bankESignInfo.getTemplateCode()).repair("false").build();
    }
}
