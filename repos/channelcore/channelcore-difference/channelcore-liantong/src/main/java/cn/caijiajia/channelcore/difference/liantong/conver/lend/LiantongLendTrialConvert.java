package cn.caijiajia.channelcore.difference.liantong.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.conver.LiantongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.lend.LiantongLendTrialRequest;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.lend.LiantongLendTrialResponse;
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
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@HttpHandlerConvertor(routeName = LiantongSystemConstant.RouteName_Code, routeKey = "lendTrial")
public class LiantongLendTrialConvert extends LiantongGroovyHttpConvertor{
    @Autowired
    private Validator validator;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ConfigsUtil configsUtil;
    private Map<String,Object> assetBankMap = ImmutableMap.of("BQDBANK", "青岛银行","JDJR","盛京银行","HTBANK","华通银行");
    
	@Override
	public Request convertorToRequest(Object obj) {
		LiantongLendTrialRequest liantongLendTrialReq = JSON
                .parseObject(obj.toString(), LiantongLendTrialRequest.class);
        ValidateUtil.validate(validator, liantongLendTrialReq);
        String channel = HttpReqContextLocal.getChannel();
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(liantongLendTrialReq.getCreditNo(), channel);
        if (ua == null) {
        	throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(),"平台授信流水号参数不合法");
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(ua).map(UserApply::getUid).orElse(""));
        return LendTrialRequest.builder()
                .amount(Integer.valueOf(liantongLendTrialReq.getLoanAmount()) * 100)
                .requestNo(UUID.randomUUID().toString())
                .stage(Integer.valueOf(liantongLendTrialReq.getInstallmentNo()))
                .termUnit(2).userId(ua.getCuid())
                .build();
	}

	@Override
	public Response convertToDto(Object obj) {
		LendTrialResp trialResp = (LendTrialResp) HttpReqContextLocal.getArgs().get("serviceData");
		List<PlanResp> plans = trialResp.getPlanResps();
		List<LiantongLendTrialResponse.LiantongInstallment> planslist = new ArrayList<>();
		BigDecimal totalPrincipal = new BigDecimal(0) ;
		BigDecimal totalInterest = new BigDecimal(0) ;
		BigDecimal totalWarrantyFee = new BigDecimal(0) ;
		for (PlanResp planResp : plans) {
			BigDecimal principal = NumberUtil.div(planResp.getPrincipal(), Integer.valueOf(100)) ; //元
			BigDecimal interest = NumberUtil.div(planResp.getFee(), Integer.valueOf(100)) ; //元
			BigDecimal warrantyFee = NumberUtil.div(planResp.getWarrantyFee(), Integer.valueOf(100)) ; //元
			totalPrincipal = NumberUtil.add(totalPrincipal, principal);
			totalInterest = NumberUtil.add(totalInterest, interest);
			totalWarrantyFee = NumberUtil.add(totalWarrantyFee, warrantyFee);
			planslist.add(LiantongLendTrialResponse.LiantongInstallment.builder()
			 .principal(String.format("%.2f",principal))
			 .interest(String.format("%.2f",interest))
			 .guFee(String.format("%.2f",warrantyFee))
			 .agreedRepayDate(DateUtil.format(new Date(planResp.getRepaymentDate()), "yyyyMMdd"))
			 .latestRepayDate(DateUtil.format(new Date(planResp.getRepaymentDate()), "yyyyMMdd"))
			 .freePrincipal("0").freeInterest("0").isPreferential("1").charge("0")
			 .installmentNo(String.valueOf(planResp.getPeriod()))
			.build());
		}
		JSONObject channelParam = configsUtil.getChannelParam(HttpReqContextLocal.getChannel());
		JSONObject assetBankMapJson = channelParam.getJSONObject("assetBankMap");
		if (assetBankMapJson != null && !assetBankMapJson.isEmpty()) {
			assetBankMap.putAll(assetBankMapJson.getInnerMap());
		}
		LiantongLendTrialResponse.LiantongLendTrialResponseBuilder trialBuilder = 
				LiantongLendTrialResponse.builder();
		trialBuilder.trialDate(DateUtil.format(new Date(), "yyyyMMdd"))
		.interestRate(String.format("%.4f",trialResp.getRealAnnualFeeRate().doubleValue()))
		.interestType("1").totalPrincipal(String.format("%.2f",totalPrincipal))
		.totalInterest(String.format("%.2f",totalInterest)).totalGuFee(String.format("%.2f",totalWarrantyFee)).payCheckType("2")
		.installmentList(planslist);
		if (StringUtils.isNotBlank(trialResp.getAssetBank()))trialBuilder.realFundName(assetBankMap.get(trialResp.getAssetBank())!=null?
				(String)assetBankMap.get(trialResp.getAssetBank()):"");
		return trialBuilder.build();
	}

}
