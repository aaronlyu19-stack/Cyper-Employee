package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.aibank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * 百信个人信息使用授权书
 */
@Slf4j
@Service
public class AiBankSfzxsqxyESignService implements IESignMsgSendService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    /**
     * 封装ESign消息
     *
     * @param bankESignInfo
     * @return
     */
    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        log.info("AiBankSfzxsqxyESignService{}", JSONObject.toJSONString(lendTransBo));
        LendForm lendForm = lendTransBo.getLendForm();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(lendForm.getStageOrderNo());
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(order.getStageOrderNo())
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();

        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());

        // 模版参数
        Map<String, Object> params = Maps.newHashMap();

        // 借款人姓名
        params.put("userName", userInfo.getName());
        // 身份证号
        params.put("userIdNo", userInfo.getIdentificationNo());
        String now = new SimpleDateFormat("yyyy年MM月dd日").format(new Date());
        // 贷款年月日
        params.put("creditTime", now);

        eSignMsg.setParam(params);

        return eSignMsg;
    }
}
