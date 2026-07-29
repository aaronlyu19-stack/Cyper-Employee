package cn.caijiajia.channelcore.difference.didi.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.conver.DidiGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.DidiOutDTO;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendTrialRequest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendTrialResponse;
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
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import javax.annotation.Resource;
import javax.validation.Validator;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@HttpHandlerConvertor(routeName = DidiSystemConstant.RouteName_Code, routeKey = "lendTrial")
public class DidiLendTrialConvert extends DidiGroovyHttpConvertor {
    @Autowired
    private Validator validator;

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

	@Override
	public Request convertorToRequest(Object obj) {
		DidiLendTrialRequest didiLendTrialRequest = JSON
                .parseObject(obj.toString(), DidiLendTrialRequest.class);
        ValidateUtil.validate(validator, didiLendTrialRequest);
        String channel = HttpReqContextLocal.getChannel();
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(didiLendTrialRequest.getApplicationId(), channel);
        if (ua == null) {
        	throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(),"平台授信流水号参数不合法");
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(ua).map(UserApply::getUid).orElse(""));
		HttpReqContextLocal.getArgs().put("didiLendTrialRequest",didiLendTrialRequest);
        return LendTrialRequest.builder()
                .amount(didiLendTrialRequest.getLoanAmount())
                .requestNo(UUID.randomUUID().toString())
                .stage(didiLendTrialRequest.getTotalInstallment())
                .termUnit(2)
				.userId(ua.getCuid())
                .build();
	}

	@Override
	public Response convertToDto(Object obj) {
		LendTrialResp trialResp = (LendTrialResp) HttpReqContextLocal.getArgs().get("serviceData");

		DidiLendTrialRequest didiLendTrialRequest =(DidiLendTrialRequest)HttpReqContextLocal.getArgs().get("didiLendTrialRequest");

		List<PlanResp> plans = trialResp.getPlanResps();
		List<DidiLendTrialResponse.RepayPlan> planslist = new ArrayList<>();
		int totalPrincipal = 0 ;
		int totalInterest = 0 ;
		int totalWarrantyFee = 0 ;
		for (PlanResp planResp : plans) {
			planslist.add(
					DidiLendTrialResponse.RepayPlan.builder()
							.loanNumber(planResp.getPeriod())
							.repayPlanBeginDate(new SimpleDateFormat(DateUtil.STANDARD_DATE_FORMAT).format(DateUtil.getDateForMonth(null,planResp.getPeriod()-1)))
							.repayPlanEndDate(new SimpleDateFormat(DateUtil.STANDARD_DATE_FORMAT).format(DateUtil.getLongToDate(planResp.getRepaymentDate())))
							.residualPrincipal(trialResp.getTotalLendAmount()-totalPrincipal)
							.loanAmountInfo(
									DidiLendTrialResponse.AmountInfo.builder()
											.totalAmount(planResp.getAmount())
											.principal(planResp.getPrincipal())
											.interest(planResp.getFee())
											.principalPenalty(0)
											.interestPenalty(0)
											.insuranceFee(0)
											.guaranteeConsultFee(0)
											.guaranteeFee(planResp.getWarrantyFee())
											.build()
							).build()
			);
			totalPrincipal +=planResp.getPrincipal();
			totalInterest += planResp.getFee();
			totalWarrantyFee += planResp.getWarrantyFee();

		}

		DidiLendTrialResponse.AmountInfo totalLoanAmountInfo= DidiLendTrialResponse.AmountInfo.builder()
				.totalAmount(totalPrincipal+totalInterest+totalWarrantyFee)
				.principal(totalPrincipal)
				.interest(totalInterest)
				.principalPenalty(0L)
				.interestPenalty(0L)
				.insuranceFee(0L)
				.guaranteeConsultFee(0L)
				.guaranteeFee(totalWarrantyFee)
				.build();

		return DidiLendTrialResponse.builder()
				.loanOrderId(didiLendTrialRequest.getLoanOrderId())
				//		借款状态   1: 试算成功  2: 试算失败   3: 处理中
				.status(1)
				.totalLoanAmountInfo(totalLoanAmountInfo)
				.repayPlanList(planslist)
				.build();
	}

	@Override
	public Response exceptionConvert(Throwable throwable) {
		return DidiOutDTO.failure(null,throwable.getMessage());
	}
}
