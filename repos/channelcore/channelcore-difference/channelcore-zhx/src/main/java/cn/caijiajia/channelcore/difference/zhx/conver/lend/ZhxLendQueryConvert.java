package cn.caijiajia.channelcore.difference.zhx.conver.lend;

import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.conver.ZhxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.lend.ZhxLendQueryRequest;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.lend.ZhxLendQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;

@HttpHandlerConvertor(routeName = ZhxSystemConstant.ROUTENAME_CODE_PREFIX, routeKey = "lendQuery")
public class ZhxLendQueryConvert extends ZhxGroovyHttpConvertor {
	@Override
	public Request convertorToRequest(Object obj) {
		ZhxLendQueryRequest zhxLendQueryRequest = JSONObject.parseObject(obj.toString(), ZhxLendQueryRequest.class);
		ValidateUtil.validate(zhxLendQueryRequest);
		return LendQueryRequest.builder()
				.userId(zhxLendQueryRequest.getUserId())
				.thirdOrderNo(zhxLendQueryRequest.getThirdOrderNo())
				.applyNo(zhxLendQueryRequest.getApplyNo())
				.build();
	}

	@Override
	public Response convertToDto(Object obj) {
		LendQueryResponse lendQueryResponse=(LendQueryResponse) obj;
		ZhxLendQueryResponse zhxLendQueryResponse=new ZhxLendQueryResponse();
		zhxLendQueryResponse.setUserId(lendQueryResponse.getUserId());
		zhxLendQueryResponse.setThirdOrderNo(lendQueryResponse.getThirdOrderNo());
		zhxLendQueryResponse.setUid(lendQueryResponse.getUid());
		zhxLendQueryResponse.setFundsOrderNo(lendQueryResponse.getFundsOrderNo());
		zhxLendQueryResponse.setResultTime(lendQueryResponse.getResultTime());
		zhxLendQueryResponse.setApplyTime(lendQueryResponse.getApplyTime());
		zhxLendQueryResponse.setLoanStatus(LendOrderStatusEnum.valueOf(lendQueryResponse.getLoanStatus()));
		zhxLendQueryResponse.setAuditStatus(lendQueryResponse.getAuditStatus());
		zhxLendQueryResponse.setAmount(lendQueryResponse.getAmount());
		zhxLendQueryResponse.setAnnualFeeRate(lendQueryResponse.getAnnualFeeRate());
		zhxLendQueryResponse.setApplyNo(lendQueryResponse.getApplyNo());
		zhxLendQueryResponse.setBankCardNo(lendQueryResponse.getBankCardNo());
		zhxLendQueryResponse.setBankName(lendQueryResponse.getBankName());
		zhxLendQueryResponse.setAssetBank(lendQueryResponse.getAssetBank());
		zhxLendQueryResponse.setMessage(lendQueryResponse.getMessage());
		zhxLendQueryResponse.setOrderInfo(lendQueryResponse.getOrderInfo());
		return zhxLendQueryResponse;
	}

}
