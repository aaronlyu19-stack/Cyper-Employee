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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.ContractConstant.*;

/**
 * 国投泰康信托：百行个人征信授权书
 */
@Service
public class SdictktrustBhgrzxsqsContractEsignService implements IESignMsgSendService {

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
        Map<String, Object> params = Maps.newHashMap();
        params.put(USER_NAME, userInfo.getName());
        params.put(USER_ID_NO, userInfo.getIdentificationNo());
        params.put(SIGN_DAY, new SimpleDateFormat("yyyy年MM月dd日").format(new Date()));
        return params;
    }

}
