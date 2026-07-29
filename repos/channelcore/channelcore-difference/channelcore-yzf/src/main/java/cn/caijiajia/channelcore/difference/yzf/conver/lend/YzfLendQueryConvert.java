package cn.caijiajia.channelcore.difference.yzf.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.conver.YzfGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.lend.YzfLendQueryRequest;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.lend.YzfLendQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

@HttpHandlerConvertor(routeName = YzfSystemConstant.RouteName_Code, routeKey = "lendQuery")
public class YzfLendQueryConvert extends YzfGroovyHttpConvertor {
	@Autowired
	private ILendBasicService lendBasicServiceImpl;
	
	@Override
	public Request convertorToRequest(Object obj) {
		YzfLendQueryRequest yzfLendQuery = JSONObject
				          .parseObject(obj.toString(), YzfLendQueryRequest.class);
		return LendQueryRequest.builder()
				.thirdOrderNo(yzfLendQuery.getThirdOrderNo())
				.userId(yzfLendQuery.getUserId())
				.build();
	} ;

	@Override
	public Response convertToDto(Object obj) {
		LendQueryResponse resp = (LendQueryResponse)obj ;
		OrdersInfo ordersInfo = (OrdersInfo) HttpReqContextLocal.get().getArguments().get("serviceData");
		LendOrder lendOrder = (LendOrder) HttpReqContextLocal.get().getArguments().get("serviceDataOrder");
		LendOrderExt lendOrderExt = lendBasicServiceImpl.queryExtBySerialAndChannel(resp.getThirdOrderNo(),
				HttpReqContextLocal.getChannel());

		String assetBank= StringUtils.isBlank(lendOrderExt.getBank())?null:"HUANBEI_"+lendOrderExt.getBank();
		YzfLendQueryResponse response = YzfLendQueryResponse.yzfLendQueryResponseBuilder()
				.userId(resp.getUserId())
				.thirdOrderNo(resp.getThirdOrderNo())
				.assetBank(assetBank)
				.amount(lendOrder.getAmount().intValue())
				.annulFeeRate(ordersInfo != null ? ordersInfo.getAnnualFeeRate().floatValue() : null)
				.resultTime(resp.getResultTime())
				.result(resp.getResult())
				.reasonCode(resp.getReasonCode())
				.reasonMsg(resp.getReasonMsg())
				.build();
		if (ordersInfo != null) {
			if (LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendOrder.getLoanStatus()) && StageOrderStatus.LENDING.name().equalsIgnoreCase(ordersInfo.getLendStatus())) {
				response.setResultTime(resp.getLendSuccessTime());
			}
		}
		return response;
	}

	public static void main(String[] args) {
		YzfLendQueryResponse resp = YzfLendQueryResponse.yzfLendQueryResponseBuilder()
		.result("F").reasonCode("0001")
		.build();
		System.out.println(resp.getResult());
	}
	
}
