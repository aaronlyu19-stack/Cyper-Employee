package cn.caijiajia.channelcore.difference.jingdong.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.conver.JingdongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRepaymentPlan;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.lend.JingdongLendTrialRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.lend.JingdongLendTrialResponse;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp.PlanResp;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@HttpHandlerConvertor(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "lendTrial")
public class JingdongLendTrialConvert extends JingdongGroovyHttpConvertor implements InitializingBean {

    /**
     * 默认借款试算资方
     */
    private static final String DEFAULT_LEND_TRIAL_LENDER_ID = "defaultLendTrialLenderId";

    @Autowired
    private Validator validator;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ConfigsUtil configsUtil;
    private Map<String, Object> assetBankMap = Maps.newHashMap();

    @Override
    public Request convertorToRequest(Object obj) {
        JingdongLendTrialRequest jingdongLendTrialReq = JSON
                .parseObject(obj.toString(), JingdongLendTrialRequest.class);
        ValidateUtil.validate(jingdongLendTrialReq);
        String channel = HttpReqContextLocal.getChannel();
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(jingdongLendTrialReq.getApplyNo(), channel);
        if (ua == null) {
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "平台授信流水号参数不合法");
        }
        HttpReqContextLocal.getArgs().put("jingdongLendTrialReq", jingdongLendTrialReq);
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
                Optional.ofNullable(ua).map(UserApply::getUid).orElse(""));
        return LendTrialRequest.builder()
                .amount(jingdongLendTrialReq.getPaymentAmount())
                .requestNo(UUID.randomUUID().toString())
                .stage(Integer.valueOf(jingdongLendTrialReq.getLoanPeriod()))
                .termUnit(2).userId(ua.getCuid())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        LendTrialResp trialResp = (LendTrialResp) HttpReqContextLocal.getArgs().get("serviceData");
        List<PlanResp> plans = trialResp.getPlanResps();
        List<JingdongRepaymentPlan> planslist = new ArrayList<>();
        Integer totalPrincipal = 0;
        Integer totalFee = 0;
        Integer totalWarrantyFee = 0;
        for (PlanResp planResp : plans) {
            totalPrincipal = totalPrincipal + planResp.getPrincipal();
            totalFee = totalFee + planResp.getFee();
            totalWarrantyFee = totalWarrantyFee + planResp.getWarrantyFee();
            planslist.add(JingdongRepaymentPlan.builder()
                    .paymentPeriod(String.valueOf(planResp.getPeriod()))
                    //第一期起息日为借款时间，第二期开始起息日为前一期的应还日期+1天
                    .interestStartTime(planResp.getPeriod() == 1 ? DateUtil.convertSimpleTimeString(new Date()) : DateUtil.convertSimpleTimeString(new Date(plans.get(planResp.getPeriod() - 2).getRepaymentDate() + 86400000)))
                    .interestEndTime(DateUtil.convertSimpleTimeString(new Date(planResp.getRepaymentDate())))
                    .repaymentDate(DateUtil.convertSimpleTimeString(new Date(planResp.getRepaymentDate())))
                    .totalAmount(planResp.getAmount())
                    .principalAmount(planResp.getPrincipal())
                    .interestAmount(planResp.getFee())
                    .guaranteeAmt(planResp.getWarrantyFee())
                    .build());
        }
        JSONObject channelParam = configsUtil.getChannelParam(HttpReqContextLocal.getChannel());
        JSONObject assetBankMapJson = channelParam.getJSONObject("assetBankMap");
        if (assetBankMapJson != null && !assetBankMapJson.isEmpty()) {
            assetBankMap.putAll(assetBankMapJson.getInnerMap());
        }
        JingdongLendTrialRequest jingdongLendTrialReq = (JingdongLendTrialRequest) HttpReqContextLocal.getArgs().get("jingdongLendTrialReq");
        JingdongLendTrialResponse.JingdongLendTrialResponseBuilder trialBuilder =
                JingdongLendTrialResponse.builder();
        trialBuilder.applyNo(jingdongLendTrialReq.getApplyNo());
        trialBuilder.repaymentMethod(jingdongLendTrialReq.getRepaymentMethod());
        trialBuilder.interestRate(String.format("%.6f", trialResp.getRealAnnualFeeRate().doubleValue() / 360));
        trialBuilder.annualRate(String.format("%.6f", trialResp.getRealAnnualFeeRate().doubleValue()));
        trialBuilder.repaymentTotalAmount(trialResp.getTotalRepayAmount());
        trialBuilder.principal(totalPrincipal);
        trialBuilder.interest(totalFee);
        trialBuilder.guaranteeAmt(totalWarrantyFee);
        trialBuilder.repaymentPlanList(planslist);
        final String defaultLendTrialLenderId = channelParam.getString(DEFAULT_LEND_TRIAL_LENDER_ID);
        if (StringUtils.isNotBlank(defaultLendTrialLenderId)) {
            trialBuilder.realLenderInfo(ImmutableMap.of("realLenderId", defaultLendTrialLenderId));
        }
        JingdongLendTrialResponse jingdongLendTrialResponse = trialBuilder.build();
        jingdongLendTrialResponse.setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        jingdongLendTrialResponse.setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());
        //封装协议需要的扩展字段
        JSONObject agreeExtData = new JSONObject();
        Calendar cal = Calendar.getInstance();
        agreeExtData.put("_bindTime_", DateUtil.convert2Str(new Date(), DateUtil.CNYR));
        agreeExtData.put("_userEmail_", "");
        agreeExtData.put("_startYear_", String.valueOf(cal.get(Calendar.YEAR)));
        agreeExtData.put("_startMonth_", String.valueOf(cal.get(Calendar.MONTH) + 1));
        agreeExtData.put("_startDay_", String.valueOf(cal.get(Calendar.DATE)));
        agreeExtData.put("_lenderName_", "FOCUS_LOAN".equals(trialResp.getAssetBank()) ? "重庆市分众小额贷款有限公司" : "");
        agreeExtData.put("_lenderLegalRepresentative_", "");
        //只有华通的合同有这个字段并且固定为7.3
        agreeExtData.put("_feeRate_", "7.300000%");
        agreeExtData.put("_interestrate_", "3.70%");
        // 对客协议首期还款日
        final String firstPlanRepayDate = plans.stream()
                .filter(plan -> plan.getPeriod() != null && plan.getRepaymentDate() != null)
                .min(Comparator.comparing(PlanResp::getPeriod)).map(plan -> {
                    final int dayOfMonth = LocalDateTime.ofInstant(Instant.ofEpochMilli(plan.getRepaymentDate()), ZoneId.systemDefault()).getDayOfMonth();
                    return String.format("每月%s日", dayOfMonth);
                }).orElse(StringUtils.EMPTY);
        agreeExtData.put("_bankPlanRepayDate1_", firstPlanRepayDate);
        agreeExtData.put("_loanPayMode_", "自主支付");
        jingdongLendTrialResponse.setAgreeExtData(JSON.toJSONString(agreeExtData));
        if (trialResp.getRealAnnualFeeRate() != null && trialResp.getCapitalIRRPreposition() != null) {
            // 融担费率
            jingdongLendTrialResponse.setGuaranteeAnnualRate(String.format("%.6f", trialResp.getRealAnnualFeeRate().subtract(trialResp.getCapitalIRRPreposition()).doubleValue()));
            // 年化利率（单利）
            jingdongLendTrialResponse.setAnnualRateSingle(String.format("%.6f", trialResp.getCapitalIRRPreposition().doubleValue()));
        }
        return jingdongLendTrialResponse;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        assetBankMap.put("FOCUS_LOAN", "huanbei_001_fz01");
        assetBankMap.put("HTBANK", "huanbei_001_ht01");
        assetBankMap.put("AIBANK","huanbei_001_bx01");
        assetBankMap.put("NJBANK","huanbei_001_nj01");
    }
}
