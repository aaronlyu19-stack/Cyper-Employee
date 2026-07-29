package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.xwyh;

import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.ContractConstant.*;

/**
 * Created by zhanghao on 2019/8/15.
 */
@Service
public class XwyhLoanContractService implements IESignMsgSendService {
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(lendTransBo.getLendForm().getUid());
        return EsignMsg.builder().bizSerial(lendTransBo.getLendForm().getStageOrderNo())
                .borrowerUid(lendTransBo.getLendForm().getUid())
                .templateCode(bankESignInfo.getTemplateCode()).repair("false")
                .param(buildParams(lendTransBo, userInfo)).build();
    }

    private Map<String,Object> buildParams(LendTransBo lendTransBo, UserApplyInfoResp userInfo) {
        Map<String, Object> params = Maps.newHashMap();
        params.put(USER_NAME, userInfo.getName());
        params.put(SIGN_DAY, DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_CN));
        params.put(USER_ID_NO, userInfo.getIdentificationNo());
        params.put(USER_MOBILE, userInfo.getMobile());
        params.put(CONTRACT_NO_NEW, lendTransBo.getLendForm().getStageOrderNo());
        params.put(USER_EMAIL, userInfo.getEmail());
        return params;
    }
}
