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
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * 百信银行保证合同 --aibank_sfbzht_zhx
 */
@Slf4j
@Service
public class AiBankSfbzhtZhxESignService implements IESignMsgSendService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        log.info("AiBankSfbzhtZhxESignService{}",JSONObject.toJSONString(lendTransBo));
        LendForm lendForm = lendTransBo.getLendForm();
        Map<String, String> lendExtParam = lendTransBo.getLendProcess().getLendResult().getLendExtParam();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(lendForm.getStageOrderNo());
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(order.getStageOrderNo())
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("true").build();

        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());

        Map<String, Object> params = Maps.newHashMap();

        // 借款人姓名 --顶部
        params.put("userName", userInfo.getName());
        // 借款人身份证号 --顶部
        params.put("userIdNo", userInfo.getIdentificationNo());
        // 贷款人
        params.put("contributorTotilGuaranteeAlias",lendExtParam.get("contributorTotilGuaranteeAlias"));

        Date signDay = new Date();
        if (order.getBizDate() != null) {
            signDay = order.getBizDate();
        }

        // 个人授信借款合同签署日期         --第一部分
        params.put("loanStartDate", new SimpleDateFormat("yyyy年MM月dd日").format(signDay));
        // 个人授信借款合同编号-授信流水号  --第一部分
        String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
        if (StringUtils.isBlank(creditApplyNo)) {
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(order.getUid()).bank(order.getFund())
                    .assetId(order.getAssetId()).build());
            creditApplyNo = creditInfo.getRsv1();
        }
        params.put("creditApplyNo", creditApplyNo);
        // 个人借款借据凭证编号-用信流水号   --第一部分
        params.put("bizSerial", lendForm.getBizSerial());
        // 借款金额   --第一部分
        BigDecimal amount = new BigDecimal(order.getAmount()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        params.put("principle", amount);

        // 合同签订时间
        params.put("signDate", new SimpleDateFormat("yyyy年MM月dd日").format(signDay));

        eSignMsg.setParam(params);
        return eSignMsg;
    }

}
