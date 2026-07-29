package cn.caijiajia.channelcore.difference.bairong.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.conver.BairongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongOutDTO;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.lend.BairongLendQueryRequest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.lend.BairongLendQueryResponse;
import cn.caijiajia.channelcore.difference.bairong.enums.RespBairongSysCode;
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
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.hutool.core.util.NumberUtil;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.util.Map;

@HttpHandlerConvertor(routeName = BairongSystemConstant.RouteName_Code, routeKey = "lendQuery")
public class BairongLendQueryConvert extends BairongGroovyHttpConvertor {
	@Autowired
    private Validator validator;
	@Resource
	private ILendBasicService lendBasicService;
	@Autowired
	private ConfigsUtil configsUtil;
	@Override
	public Request convertorToRequest(Object obj) {
		BairongLendQueryRequest bairongLendQuery = JSON
				.parseObject(obj.toString(), BairongLendQueryRequest.class);
		ValidateUtil.validate( bairongLendQuery);
		LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(String.valueOf(bairongLendQuery.getLoanId()), HttpReqContextLocal.getChannel());
		if (lendOrder == null) {
			throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
					ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
		}
		return LendQueryRequest.builder()
				.userId(lendOrder.getCuid())
				.thirdOrderNo(NumberUtil.toStr(bairongLendQuery.getLoanId(), "Null"))
				.build();
	}
	@Override
	public Response convertToDto(Object obj) {
		LendQueryResponse resp = (LendQueryResponse)obj;
		OrdersInfo ordersInfo = (OrdersInfo)HttpReqContextLocal.getArgs().get("serviceData");
		BairongLendQueryResponse.BairongLendQueryResponseBuilder builder = BairongLendQueryResponse.builder();
		if (resp.getResult().equals(RespChannelCoreCode.STATUS_P.getCode())) {
			builder.status(7002).remark("借款处理中");
		} else if (resp.getResult().equals(RespChannelCoreCode.STATUS_F.getCode())) {
			builder.status(7003);
		} else {
			LendOrder lendOrder = (LendOrder)HttpReqContextLocal.getArgs().get("serviceDataOrder");
			builder.loanAmount(lendOrder.getAmount().intValue()).repayAmount(ordersInfo.getOrderAmount())
			.loanDate(lendOrder.getLentTime().getTime())
			.yearRate(String.format("%.4f",ordersInfo.getAnnualFeeRate().doubleValue()))
					.fundName(configsUtil.getAssetBankName(resp.getAssetBank()));
		}
		return builder.build();
	}
	@Override
	public Response exceptionConvert(Throwable throwable) {
		if (throwable instanceof ServiceException) {
			ServiceException serviceE = (ServiceException)throwable;
			if (serviceE.getErrorCode().equals(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode())) {
				return BairongOutDTO.builder()
		                .code(RespBairongSysCode.ERROR_PARAM.getCode())
		                .msg("‘平台借款流水号’参数非法")
		                .build();
			}
		}
		return super.exceptionConvert(throwable);
	}
}
