package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.srcbank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

/**
 * 个人征信授权书-人行
 */
@Slf4j
@Service
public class SrcbankRhGrzxsqsEsignService implements IESignMsgSendService {
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        LendProcessParam lendProcess = lendTransBo.getLendProcess();
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(lendForm.getUid());
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(lendForm.getUid())
                .borrowerUid(lendForm.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();
        Map<String, Object> params = Maps.newHashMap();
        params.put("userIdNo", userInfo.getIdentificationNo());
        params.put("contractNoNew", lendProcess.getCreditApplyNo());
        params.put("userName", userInfo.getName());
        params.put("signDate", DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_CN));
        params.put("signDay", DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_CN));
        eSignMsg.setParam(params);
        return eSignMsg;
    }
}
