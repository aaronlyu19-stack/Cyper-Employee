package cn.caijiajia.hbloandeal.service.enjoypay.bank;

import cn.caijiajia.debitaccount.common.constant.DebitAccountChannel;
import cn.caijiajia.debitaccount.common.resp.OpenAccountStepResp;
import cn.caijiajia.debitaccountengine.common.req.AccountQueryReq;
import cn.caijiajia.debitaccountengine.common.resp.AccountQueryResp;
import cn.caijiajia.debitaccountengine.feignclient.DebitAccountEngineFeignClient;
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
public class EnjoyPayForBXBankService {

    @Autowired
    private Configs configs;

    @Autowired
    private EnjoyPaySupportService supportService;

    @Autowired
    private DebitAccountEngineFeignClient debitAccountEngineFeignClient;

    public void buildBXBankAccountPage(String uid, EnjoyPayAccountPageVo enjoyPayAccountPageVo,List<EnjoyPayAccountPageVo.AccountCardInfo> accountCardInfoList,EnjoyPayPayTypeEnum enjoyPayPayTypeEnum){

        EnjoyPayAccountPageVo.AccountCardInfo accountCardInfo = null;

        EnjoyPayAccountConfig accountConfig = configs.getEnjoyPayAccountConfig();

        //判断百信是否开过户
        AccountQueryReq queryReq = new AccountQueryReq();
        queryReq.setUid(uid);
        queryReq.setDebitAccountBank(DebitAccountChannel.BXBANK);
        AccountQueryResp bXAccountResp = debitAccountEngineFeignClient.query(queryReq);

        OpenAccountStepResp openAccountStepResp = new OpenAccountStepResp();
        if (null != bXAccountResp){
            openAccountStepResp.setDebitCardNo(bXAccountResp.getDebitCardNo());
            openAccountStepResp.setName(bXAccountResp.getName());
            switch (bXAccountResp.getOpenStatus()){
                case SUCCESS:
                    accountCardInfo = supportService.buildSuccessAccountPage(enjoyPayPayTypeEnum,accountConfig,openAccountStepResp,bXAccountResp.getOpenStatus().name());
                    break;
                case FAILURE:
                    accountCardInfo = supportService.buildFailedAccountPage(enjoyPayPayTypeEnum,accountConfig,openAccountStepResp,bXAccountResp.getOpenStatus().name());
                    break;
                case PROCESSING:
                    accountCardInfo = supportService.buildProcessAccountPage(enjoyPayPayTypeEnum,accountConfig,openAccountStepResp,bXAccountResp.getOpenStatus().name());
                    break;
                case NONE:
                    accountCardInfo = supportService.buildDefaultAccountPage(enjoyPayPayTypeEnum,accountConfig,openAccountStepResp,bXAccountResp.getOpenStatus().name());
                    break;
                default:
                    //do nothing
                    break;
            }
        }else {
            openAccountStepResp.setDebitCardNo(bXAccountResp.getDebitCardNo());
            openAccountStepResp.setName(bXAccountResp.getName());
            accountCardInfo = supportService.buildDefaultAccountPage(enjoyPayPayTypeEnum,accountConfig,openAccountStepResp,bXAccountResp.getOpenStatus().name());

        }
        accountCardInfoList.add(accountCardInfo);
        enjoyPayAccountPageVo.setAccountCardInfoList(accountCardInfoList);
    }
}
