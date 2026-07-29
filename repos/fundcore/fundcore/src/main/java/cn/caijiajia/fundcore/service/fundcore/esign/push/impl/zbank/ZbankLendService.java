package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.zbank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 众邦借款服务协议
 *
 * @Author wangjingyuan
 * @Date 2019-07-31 14:08
 * @Version 1.0
 **/
@Slf4j
@Service
public class ZbankLendService implements IESignMsgSendService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        UserApplyInfoResp resp = obtainUserInfoService.getUserInfo(order.getUid());
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(order.getStageOrderNo())
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();
        Map<String, Object> params = Maps.newHashMap();
        params.put("contractNoNew", stageOrderNo);
        params.put("userName", resp.getName());
        params.put("userIdNo", resp.getIdentificationNo());
        params.put("userEmail", Strings.isNullOrEmpty(resp.getEmail()) ? "" : resp.getEmail());
        params.put("userMobile", resp.getMobile());
        eSignMsg.setParam(params);
        return eSignMsg;
    }
}
