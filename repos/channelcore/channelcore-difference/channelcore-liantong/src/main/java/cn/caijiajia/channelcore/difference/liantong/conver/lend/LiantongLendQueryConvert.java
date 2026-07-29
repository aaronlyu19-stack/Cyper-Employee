package cn.caijiajia.channelcore.difference.liantong.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.conver.LiantongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.lend.LiantongLendQueryRequest;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.lend.LiantongLendQueryResponse;
import cn.caijiajia.channelcore.difference.liantong.enums.RespLiantongSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.util.Date;

@HttpHandlerConvertor(routeName = LiantongSystemConstant.RouteName_Code, routeKey = "lendQuery")
public class LiantongLendQueryConvert extends LiantongGroovyHttpConvertor{
	@Autowired
    private Validator validator;
	@Resource
	private ILendBasicService lendBasicService;
	
	@Override
	public Request convertorToRequest(Object obj) {
		LiantongLendQueryRequest liantongLendQuery = JSON
				.parseObject(obj.toString(), LiantongLendQueryRequest.class);
		ValidateUtil.validate( liantongLendQuery);
		LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(liantongLendQuery.getLoanNo(),
				HttpReqContextLocal.getChannel());
		if (lendOrder == null) {
			throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
					ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
		}
		return LendQueryRequest.builder()
				.userId(lendOrder.getCuid())
				.thirdOrderNo(liantongLendQuery.getLoanNo())
				.build();
	}

	@Override
	public Response convertToDto(Object obj) {
		LendQueryResponse resp = (LendQueryResponse)obj;
		LendOrder lendOrder = (LendOrder)HttpReqContextLocal.getArgs().get("serviceDataOrder");
		LiantongLendQueryResponse.LiantongLendQueryResponseBuilder builder = LiantongLendQueryResponse.builder();
		if (resp.getResult().equals(RespChannelCoreCode.STATUS_P.getCode())) {
			builder.status("M").resultMsg("借款处理中");
		} else if (resp.getResult().equals(RespChannelCoreCode.STATUS_F.getCode())) {
			builder.status("F").resultMsg((lendOrder == null)?"放款失败":lendOrder.getMessage())
			.loanTime(DateUtil.format(new Date(resp.getResultTime()), "yyyyMMddHHmmss"));
		} else {
			OrdersInfo ordersInfo = (OrdersInfo)HttpReqContextLocal.getArgs().get("serviceData");
			builder.withdrawAmount(String.valueOf(lendOrder.getAmount().intValue()/100))
			.withdrawCardNo(lendOrder.getBankCardNo()).totalInstallmentNo(lendOrder.getStage().toString())
			.interestRate(String.format("%.4f",ordersInfo.getAnnualFeeRate().doubleValue() / 100))
			.realFundName(null).quickLoadFlag(null).resultMsg("借款成功")
			.loanTime(DateUtil.format(lendOrder.getLentTime(), "yyyyMMddHHmmss"));
		}
		builder.loanNo(resp.getThirdOrderNo()).hzfLoanNo(lendOrder.getOrderNo());
		return builder.build();
	}

	public static void main(String[] args) {
		System.out.println(String.format("%.4f",new Double("0.3599000000")));
	}
	
	@Override
	public Response exceptionConvert(Throwable throwable) {
		if (throwable instanceof ServiceException) {
			ServiceException serviceE = (ServiceException)throwable;
			if (serviceE.getErrorCode().equals(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode())) {
				return LiantongOutDTO.builder()
		                .code(RespLiantongSysCode.FAIL.getCode())
		                .msg("‘沃支付借款订单编号’参数非法")
		                .build();
			}
		}
		return super.exceptionConvert(throwable);
	}
}
