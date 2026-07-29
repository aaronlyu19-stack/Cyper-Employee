package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.htbank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * @Description: 华通银行-个人信息查询及使用授权书
 * htyh_grxxcxsysqs
 * @Author: zhanghua
 * @CreateDate: 2019-08-07 19:29
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019-08-07 19:29
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@Service
public class HtbankGrxxcxSysqsESignService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        Date signDay = stageOrderService.getBizDate(stageOrderNo);
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(lendForm.getUid());
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(BizSupportEnum.CREDIT_PORTRAIT.equals(lendTransBo.getBizSupport()) ? lendForm.getUid() : stageOrderNo)
                .borrowerUid(lendForm.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();
        Map<String, Object> params = Maps.newHashMap();
        params.put("userIdNo", userInfo.getIdentificationNo());
        params.put("userName", userInfo.getName());
        params.put("signDay", new SimpleDateFormat("yyyy年MM月dd日").format(signDay));
        eSignMsg.setParam(params);
        return eSignMsg;
    }
}
