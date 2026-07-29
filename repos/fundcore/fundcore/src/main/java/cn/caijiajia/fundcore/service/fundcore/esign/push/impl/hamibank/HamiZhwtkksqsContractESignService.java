package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.hamibank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Map;

/**
 * 账户委托扣款授权书（数禾通用）
 * Created by huangshimin on 2020-03-04.
 */
@Slf4j
@Service
public class HamiZhwtkksqsContractESignService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainCardService obtainCardService;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);

        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(lendForm.getUid());
        CardVo creditCardVo = obtainCardService.getCardInfo(order.getLendCardNo());
        lendForm.setIdNo(userInfo.getIdentificationNo());
        String bizSerial = lendForm.getStageOrderNo();
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(bizSerial)
                .borrowerUid(lendForm.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();
        Map<String, Object> params = Maps.newHashMap();
        params.put("userName", userInfo.getName());
        params.put("userIdNo", userInfo.getIdentificationNo());
        params.put("repayChannels", "");
        params.put("cardNo", order.getLendCardNo());
        params.put("bankName", creditCardVo == null ? "" : creditCardVo.getBankName());
        params.put("bindTime", new SimpleDateFormat(DateStyle.YYYY_MM_DD_CN.getValue()).format(order.getBizDate()));
        eSignMsg.setParam(params);
        return eSignMsg;
    }
}