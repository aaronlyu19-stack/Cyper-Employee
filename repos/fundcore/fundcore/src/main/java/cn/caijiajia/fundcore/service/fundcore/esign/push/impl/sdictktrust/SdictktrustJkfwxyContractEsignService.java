package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.sdictktrust;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Map;
import static cn.caijiajia.fundcore.constant.ContractConstant.*;

/**
 * 国投泰康信托：数禾服务协议
 */
@Service
public class SdictktrustJkfwxyContractEsignService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;


    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(lendForm.getUid());
        return EsignMsg.builder().bizSerial(lendForm.getStageOrderNo())
                .borrowerUid(lendForm.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false")
                .param(buildParams(lendTransBo, userInfo)).build();
    }

    private Map<String, Object> buildParams(LendTransBo lendTransBo, UserApplyInfoResp userInfo) {
        LendForm lendForm = lendTransBo.getLendForm();
        Map<String, Object> params = Maps.newHashMap();
        params.put(USER_NAME, userInfo.getName());
        params.put(USER_ID_NO, userInfo.getIdentificationNo());
        params.put(USER_MOBILE, userInfo.getMobile());
        params.put(CONTRACT_NO_NEW, lendForm.getStageOrderNo());
        params.put(USER_EMAIL, userInfo.getEmail());
        return params;
    }

}
