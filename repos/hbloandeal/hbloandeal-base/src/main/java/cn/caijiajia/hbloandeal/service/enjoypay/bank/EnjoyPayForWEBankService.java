package cn.caijiajia.hbloandeal.service.enjoypay.bank;

import cn.caijiajia.debitaccount.common.constant.DebitAccountChannel;
import cn.caijiajia.debitaccount.common.req.OpenAccountStepReq;
import cn.caijiajia.debitaccount.common.resp.OpenAccountStepResp;
import cn.caijiajia.debitaccount.feignclient.DebitAccountFeignClient;
import cn.caijiajia.hbloandeal.bo.EnjoyPayAccountConfig;
import cn.caijiajia.hbloandeal.common.enums.EnjoyPayPayTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.enjoypay.EnjoyPayAccountPageVo;
import cn.caijiajia.hbloandeal.service.enjoypay.support.EnjoyPaySupportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class EnjoyPayForWEBankService {

    @Autowired
    private Configs configs;

    @Autowired
    private EnjoyPaySupportService supportService;

    @Autowired
    private DebitAccountFeignClient debitAccountFeignClient;

    public void buildWEBankAccountPage(String uid,EnjoyPayAccountPageVo enjoyPayAccountPageVo,List<EnjoyPayAccountPageVo.AccountCardInfo> accountCardInfoList){

        EnjoyPayAccountPageVo.AccountCardInfo accountCardInfo = null;

        EnjoyPayAccountConfig accountConfig = configs.getEnjoyPayAccountConfig();

        OpenAccountStepReq openAccountStepReq = new OpenAccountStepReq();
        openAccountStepReq.setBank(DebitAccountChannel.WEBANK);
        openAccountStepReq.setUid(uid);
//        OpenAccountStepResp openAccountStepResp = debitAccountRpc.openAccountStep(openAccountStepReq);
        OpenAccountStepResp openAccountStepResp = debitAccountFeignClient.openAccountStep(openAccountStepReq);

        if(openAccountStepResp!=null){
            switch (openAccountStepResp.getOpenAccountStep()){
                case DONE:
                    accountCardInfo = supportService.buildSuccessAccountPage(EnjoyPayPayTypeEnum.WE_PAY,accountConfig,openAccountStepResp,openAccountStepResp.getOpenAccountStep().name());
                    break;
                case FAILED:
                    accountCardInfo = supportService.buildFailedAccountPage(EnjoyPayPayTypeEnum.WE_PAY,accountConfig,openAccountStepResp,openAccountStepResp.getOpenAccountStep().name());
                    break;
                case PROCESSING:
                    accountCardInfo = supportService.buildProcessAccountPage(EnjoyPayPayTypeEnum.WE_PAY,accountConfig,openAccountStepResp,openAccountStepResp.getOpenAccountStep().name());
                    break;
                    default:
                        accountCardInfo = supportService.buildDefaultAccountPage(EnjoyPayPayTypeEnum.WE_PAY,accountConfig,openAccountStepResp,openAccountStepResp.getOpenAccountStep().name());
                        break;
            }
        }else{
            accountCardInfo = supportService.buildDefaultAccountPage(EnjoyPayPayTypeEnum.WE_PAY,accountConfig,openAccountStepResp,openAccountStepResp.getOpenAccountStep().name());
        }
        accountCardInfoList.add(accountCardInfo);
        enjoyPayAccountPageVo.setAccountCardInfoList(accountCardInfoList);
    }
}
