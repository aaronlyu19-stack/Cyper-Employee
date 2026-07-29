package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.zjrcbank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 紫金——借款协议
 * Created by huangshimin on 2019-10-29.
 */
@Slf4j
@Service
public class ZjrcLoanContractESignService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;
    @Autowired
    private ConfigurationService configurationService;

    private static final List<String> GREATER_27_DAY = Lists.newArrayList("28日", "29日", "30日", "31日");

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        //List<String> assetZhxList = Lists.newArrayList("ZJRCBANK", "ZJRCBANK_ZHX_FDB");
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        CardVo deditCardVo = obtainCardService.getCardInfo(order.getLendCardNo());

        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(stageOrderNo)
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();
        Map<String, Object> params = Maps.newHashMap();
        BigDecimal amount = new BigDecimal(order.getAmount()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);

        String zjrcRate = configurationService.getInterestRate(lendForm.getBank(), lendForm.getAssetId());
        if (order.getFundInterestRate() != null) {
            zjrcRate = order.getFundInterestRate().toString();
        }
        log.info("紫金资金成本利率:{}", zjrcRate);

        LprQueryResult lprInfo = defaultLprInfoResolveService.getLprInfo(lendForm.getBank());
        if (null == lprInfo || StringUtils.isBlank(lprInfo.getBaseRate())) {
            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, ErrorResponse.CONTRACT_GEN_ERR_MSG);
        }
        String baseRate = lprInfo.getBaseRate();
        BigDecimal lprRate = new BigDecimal(zjrcRate).subtract(new BigDecimal(baseRate).multiply(BigDecimal.valueOf(100)));
        Date currentDate = new Date();
        if (order.getBizDate() != null) {
            currentDate = order.getBizDate();
        }
        params.put("contractNoNew", stageOrderNo);
        params.put("signDay", DateUtils.dateToString(order != null && order.getBizDate() != null ? order.getBizDate() : new Date(), DateStyle.YYYY_MM_DD_CN));
        params.put("userName", userInfo.getName());
        params.put("userIdNo", userInfo.getIdentificationNo());
        params.put("userMobile", userInfo.getMobile());
        params.put("userEmail", userInfo.getEmail());
        params.put("contactAddr", userInfo.getIdentAddress());
        params.put("principle", amount);
        params.put("stage", order.getTotalStage());
        params.put("loanStartDate", new SimpleDateFormat(DateStyle.YYYY_MM_DD_CN.getValue()).format(currentDate));
        String loanEndDate = new SimpleDateFormat(DateStyle.YYYY_MM_DD_CN.getValue()).format(new DateTime(currentDate).plusMonths(order.getTotalStage()).toDate());
        String curDay = loanEndDate.substring(loanEndDate.indexOf("月") + 1);
        if (GREATER_27_DAY.contains(curDay)) {
            loanEndDate = loanEndDate.replace(curDay, "27日");
        }
        params.put("loanEndDate", loanEndDate);
        params.put("interestrate", String.valueOf(lprRate));
        params.put("lendCardName", deditCardVo.getBankName());
        params.put("lendCardNo", deditCardVo.getCardNo());
        // 新增货款利率
        params.put("feeRate", zjrcRate);

        if (Objects.equals(lendForm.getAssetId(), "ZJRCBANK") ||
                Objects.equals(lendForm.getAssetId(), "ZJRCBANK_ZHX_FDB")) {
            params.put("guaranteeCpy", "中禾信融资担保（福建）有限公司");
            params.put("guaranteeCpyAbbr", "中禾信担保");
        }
        if (Objects.equals(lendForm.getAssetId(), "ZJRCBANK_ZSPH")) {
            params.put("guaranteeCpy", "中世普惠融资担保（福建）有限公司");
            params.put("guaranteeCpyAbbr", "中世普惠担保");
        }
        if (Objects.equals(lendForm.getAssetId(), "ZJRCBANK_XAHF")) {
            params.put("guaranteeCpy", "西安鸿飞融资担保有限公司");
            params.put("guaranteeCpyAbbr", "西安鸿飞担保");
        }
        eSignMsg.setParam(params);
        return eSignMsg;
    }
}
