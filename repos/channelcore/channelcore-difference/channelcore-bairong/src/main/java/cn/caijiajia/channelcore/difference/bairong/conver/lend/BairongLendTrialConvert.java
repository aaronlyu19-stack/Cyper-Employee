package cn.caijiajia.channelcore.difference.bairong.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.conver.BairongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.lend.BairongLendTrialRequest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.lend.BairongLendTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp.PlanResp;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@HttpHandlerConvertor(routeName = BairongSystemConstant.RouteName_Code, routeKey = "lendTrial")
public class BairongLendTrialConvert extends BairongGroovyHttpConvertor {
    @Autowired
    private Validator validator;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    
	@Override
	public Request convertorToRequest(Object obj) {
		BairongLendTrialRequest bairongLendTrialReq = JSON
                .parseObject(obj.toString(), BairongLendTrialRequest.class);
        ValidateUtil.validate(validator, bairongLendTrialReq);
        String channel = HttpReqContextLocal.getChannel();
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(bairongLendTrialReq.getApplyId().toString(), channel);
        if (ua == null) {
        	throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(),"平台授信流水号参数不合法");
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(ua).map(UserApply::getUid).orElse(""));
        return LendTrialRequest.builder()
                .amount(bairongLendTrialReq.getLoanAmount().intValue() * 100)
                .requestNo(UUID.randomUUID().toString())
                .stage(bairongLendTrialReq.getLoanPeriod())
                .termUnit(2).userId(ua.getCuid())
                .build();
	}

	@Override
	public Response convertToDto(Object obj) {
		PreconditionUtil.checkArgument(obj instanceof LendTrialResponse, () -> new ServiceException("LendTrialResponse Illegal"));
		LendTrialResponse lendTrialResponse = (LendTrialResponse) obj;
		LendTrialResp trialResp = (LendTrialResp) HttpReqContextLocal.getArgs().get("serviceData");
		List<PlanResp> plans = trialResp.getPlanResps();
		List<BairongLendTrialResponse.BairongLendTrialRepaymentPlan> planslist = new ArrayList<>();
		for (PlanResp planResp : plans) {
			planslist.add(BairongLendTrialResponse.BairongLendTrialRepaymentPlan.builder()
			.periodNo(planResp.getPeriod()).repayPrincipal(planResp.getPrincipal())
			.repayAmount(planResp.getAmount()).repayInterest(planResp.getFee())
			.repayGuaranteeFee(planResp.getWarrantyFee())
			.dueTime(planResp.getRepaymentDate())
			.build());
		}
		BairongLendTrialResponse.BairongLendTrialResponseBuilder trialBuilder = 
				BairongLendTrialResponse.builder();
		trialBuilder.receiveAmount(trialResp.getTotalLendAmount()).
		repayAmount(trialResp.getTotalRepayAmount())
		.yearRate(String.format("%.4f",trialResp.getRealAnnualFeeRate().doubleValue() * 100))
		.repayPlan(planslist)
		.loanAreas(CollectionUtils.isEmpty(lendTrialResponse.getBankAreas())?null:lendTrialResponse.getBankAreas());
		return trialBuilder.build();
	}

}
