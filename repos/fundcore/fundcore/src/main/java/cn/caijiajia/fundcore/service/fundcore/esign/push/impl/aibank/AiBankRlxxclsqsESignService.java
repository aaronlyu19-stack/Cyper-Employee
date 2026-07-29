package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.aibank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * @ClassName aiBankRlxxclsqsESignService
 * @Description 人脸授权协议书
 * @Author wangweiye
 * @Date 2023/7/17 21:37
 * @Version 1.0
 **/
@Slf4j
@Service
public class AiBankRlxxclsqsESignService implements IESignMsgSendService {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(lendForm.getStageOrderNo());
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(order.getStageOrderNo())
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();

        Map<String, Object> params = Maps.newHashMap();
        // 借款人姓名
        params.put("userName", userInfo.getName());
        // 借款人身份证号
        params.put("userIdNo", userInfo.getIdentificationNo());
        // 签署日期
        String now = new SimpleDateFormat("yyyy年MM月dd日").format(new Date());
        params.put("signDay", now);
        eSignMsg.setParam(params);
        return eSignMsg;
    }
}
