package cn.caijiajia.channelcore.difference.zhongan.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.conver.ZhonganGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganResponseBody;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.lend.ZhonganLendQueryRequest;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.lend.ZhonganLendQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import static cn.caijiajia.channelcore.enums.LendOrderStatusEnum.LEND_SUCCESS;

@HttpHandlerConvertor(routeName = ZhonganSystemConstant.RouteName_Code, routeKey = "lendQuery")
public class ZhonganLendQueryConvert extends ZhonganGroovyHttpConvertor {
	@Autowired
	private ILendBasicService lendBasicServiceImpl;
	
	@Override
	public Request convertorToRequest(Object obj) {
		ZhonganLendQueryRequest zhonganLendQueryRequest = JSONObject
				          .parseObject(obj.toString(), ZhonganLendQueryRequest.class);

		HttpReqContextLocal.getArgs().put("zhonganLendQueryRequest",zhonganLendQueryRequest);
		return LendQueryRequest.builder()
				.thirdOrderNo(zhonganLendQueryRequest.getLoanOuterNo())
				.userId(zhonganLendQueryRequest.getThirdUserNo())
				.build();
	}

	@Override
	public Response convertToDto(Object obj) {
		LendQueryResponse resp = (LendQueryResponse)obj ;
		OrdersInfo ordersInfo = (OrdersInfo) HttpReqContextLocal.get().getArguments().get("serviceData");
		LendOrder lendOrder = (LendOrder) HttpReqContextLocal.get().getArguments().get("serviceDataOrder");
//		LendOrderExt lendOrderExt = lendBasicServiceImpl.queryExtBySerialAndChannel(resp.getThirdOrderNo(),
//				HttpReqContextLocal.getChannel());
		ZhonganLendQueryResponse zhonganLendQueryResponse=new ZhonganLendQueryResponse();
		zhonganLendQueryResponse.setLoanOuterNo(lendOrder.getSerial());
		zhonganLendQueryResponse.setStatus(this.getLoanStatus(lendOrder.getLoanStatus()));
		zhonganLendQueryResponse.setLoanAmount(NumberUtil.divide(lendOrder.getAmount(),100));
		zhonganLendQueryResponse.setLoanDate(DateUtil.formatDate(lendOrder.getCreatedAt(),"yyyy-MM-dd HH:mm:ss"));
		zhonganLendQueryResponse.setTotalInstallmentNo(lendOrder.getStage());
		zhonganLendQueryResponse.setRepayWay("20");
		zhonganLendQueryResponse.setWithdrawCardNo(lendOrder.getBankCardNo());
		//借款成功
		if(LEND_SUCCESS.name().equals(lendOrder.getLoanStatus())){
			zhonganLendQueryResponse.setWithdrawAmount(NumberUtil.divide(lendOrder.getAmount(),100));
			zhonganLendQueryResponse.setWithdrawDate(DateUtil.formatDate(lendOrder.getLentTime(),"yyyy-MM-dd HH:mm:ss"));
//			zhonganLendQueryResponse.setFundCode(ordersInfo.getLendFundCode());
			zhonganLendQueryResponse.setInterestRate(NumberUtil.divide(ordersInfo.getAnnualFeeRate(),100,4));
			zhonganLendQueryResponse.setInterestType("1");
		}
		if(LendOrderStatusEnum.SUBMIT_FAIL.name().equals(lendOrder.getLoanStatus())
				||LendOrderStatusEnum.LEND_FAIL.name().equals(lendOrder.getLoanStatus())){
			zhonganLendQueryResponse.setResultCode(ChannelBusinessErrorEnum.LEND_FAIL.getCode());
			zhonganLendQueryResponse.setResultMsg(lendOrder.getMessage());
		}

		ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
		zhonganResponseBody.setResult(zhonganLendQueryResponse);
		return zhonganResponseBody;
	}


	private String getLoanStatus(String loanStatus){
		switch (loanStatus){
			case "LEND_SUCCESS":
				return "3";
			case "LEND_FAIL":
				return "2";
			case "PROCESSING":
				return "1";
			case "CREATED":
				return "1";
			default:
				return "2";
		}
	}


	@Override
	public Response exceptionConvert(Throwable throwable) {
		ZhonganLendQueryRequest zhonganLendQueryRequest =(ZhonganLendQueryRequest) HttpReqContextLocal.getArgs().get("zhonganLendQueryRequest");
//		ZhonganLendQueryResponse zhonganLendQueryResponse=new ZhonganLendQueryResponse();
//		zhonganLendQueryResponse.setLoanOuterNo(zhonganLendQueryRequest.getLoanOuterNo());
//		zhonganLendQueryResponse.setStatus("2");
//		zhonganLendQueryResponse.setRepayWay("20");
//		zhonganLendQueryResponse.setInterestType("1");
		ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
		if (throwable instanceof ServiceException) {
			ServiceException se = (ServiceException) throwable;
			if(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode().equals(se.getErrorCode())){
//				zhonganLendQueryResponse.setResultCode(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode());
//				zhonganLendQueryResponse.setResultMsg(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
				zhonganResponseBody.setRespCode("1006");
				zhonganResponseBody.setRespMsg(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
//				zhonganResponseBody.setResult(zhonganLendQueryResponse);
			}else {
				zhonganResponseBody.setRespCode(ChannelBusinessErrorEnum.LEND_FAIL.getCode());
				zhonganResponseBody.setRespMsg(throwable.getMessage());
			}
		}else {
			zhonganResponseBody.setRespCode(ChannelBusinessErrorEnum.LEND_FAIL.getCode());
			zhonganResponseBody.setRespMsg(throwable.getMessage());
		}
		return zhonganResponseBody;
	}
}
