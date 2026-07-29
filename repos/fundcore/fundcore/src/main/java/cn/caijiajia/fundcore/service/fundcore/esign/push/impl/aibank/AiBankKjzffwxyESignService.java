package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.aibank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * 快捷支付服务协议
 */
@Slf4j
@Service
public class AiBankKjzffwxyESignService implements IESignMsgSendService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private CreditInfoService creditInfoService;

    /**
     * 封装ESign消息
     *
     * @param bankESignInfo
     * @return
     */
    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        log.info("AiBankKjzffwxyESignService{}", JSONObject.toJSONString(lendTransBo));
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(order.getStageOrderNo())
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();

        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());

        // 模版参数
        Map<String, Object> params = Maps.newHashMap();
        // 合同编号 授信流水号 待定
        String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
        if (StringUtils.isBlank(creditApplyNo)) {
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(order.getUid()).bank(order.getFund())
                    .assetId(order.getAssetId()).build());
            creditApplyNo = creditInfo.getRsv1();
        }
        // 通讯地址
        params.put("contactAddr", StringUtils.isNotBlank(userInfo.getAddress()) ? userInfo.getAddress() : userInfo.getIdentAddress());
        // 借款人邮箱
        params.put("userEmail", userInfo.getEmail());

        params.put("creditApplyNo", creditApplyNo);
        // 借款人姓名 - 第二条 基本信息 借款人姓名
        params.put("userName", userInfo.getName());
        // 二代身份证号 - 第二条 基本信息 证件号码
        params.put("userIdNo", userInfo.getIdentificationNo());
        // 借款人手机号
        params.put("userMobile", userInfo.getMobile());
        // 借款日
        Date signDay = new Date();
        if (order.getBizDate() != null) {
            signDay = order.getBizDate();
        }
        String now = new SimpleDateFormat("yyyy年MM月dd日").format(signDay);
        params.put("signDate", now);
        params.put("signDay", now);

        eSignMsg.setParam(params);

        return eSignMsg;
    }
}
