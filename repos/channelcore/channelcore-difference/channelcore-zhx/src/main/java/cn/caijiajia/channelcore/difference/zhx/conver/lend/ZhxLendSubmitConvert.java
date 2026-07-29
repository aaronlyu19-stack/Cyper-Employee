package cn.caijiajia.channelcore.difference.zhx.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.zhx.conver.ZhxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.lend.ZhxLendSubmitRequest;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.lend.ZhxLendSubmitResponse;
import cn.caijiajia.channelcore.difference.zhx.enums.LoanPurposeEnum;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Map;

import static cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant.ROUTENAME_CODE_PREFIX;
import static cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant.ROUTENAME_CODE_VIVO;


@HttpHandlerConvertor(routeName = ROUTENAME_CODE_PREFIX, routeKey = "lendSubmit")
public class ZhxLendSubmitConvert extends ZhxGroovyHttpConvertor {
	@Autowired
	private ApiLendPurposeDictService apiLendPurposeDictService;

	@Resource
	private ILendBasicService lendBasicService;

	public static final String ZHX_THIRD_ORDER_NO = "zhx_third_order_no";

	@Override
	public Request convertorToRequest(Object obj) {
		ZhxLendSubmitRequest zhxLendSubmitRequest = JSONObject.parseObject(obj.toString(), ZhxLendSubmitRequest.class);
		ValidateUtil.validate(zhxLendSubmitRequest);
		HttpReqContextLocal.get().refreshArgument(ZHX_THIRD_ORDER_NO, zhxLendSubmitRequest.getThirdOrderNo());
		Map<String,Object> extendInfo=zhxLendSubmitRequest.getExtendInfo();
		LendSubmitRequest lendSubmitRequest= LendSubmitRequest.builder()
				.userId(zhxLendSubmitRequest.getUserId())
				.thirdOrderNo(zhxLendSubmitRequest.getThirdOrderNo())
				.productId(zhxLendSubmitRequest.getProductId())
				.amount(zhxLendSubmitRequest.getAmount())
				.stage(zhxLendSubmitRequest.getStage())
				.termUnit(2)
				.bankCard(zhxLendSubmitRequest.getBankCard())
				.bankCode(zhxLendSubmitRequest.getBankCode())
				.bankName(zhxLendSubmitRequest.getBankName())
				.extInfo(JSONObject.toJSONString(extendInfo))
				.build();

		lendSubmitRequest.setLoanPurpose(
				apiLendPurposeDictService.apiLendPurpose(HttpReqContextLocal.getChannel(),
						zhxLendSubmitRequest.getLoanPurpose(),
						LoanPurposeEnum.getLoanPurposeEnumByCode(zhxLendSubmitRequest.getLoanPurpose()).getDesc()));
		return lendSubmitRequest;
	}

	@Override
	public Response convertToDto(Object var1) {
		String channel = HttpReqContextLocal.getChannel();
		String thirdOrderNo = (String)HttpReqContextLocal.getArgs().get(ZHX_THIRD_ORDER_NO);
		LendOrder lendOrder = lendBasicService
				.queryBySerialAndChannel(thirdOrderNo, channel);
		ZhxLendSubmitResponse zhxLendSubmitResponse = new ZhxLendSubmitResponse();
		zhxLendSubmitResponse.setUserId(lendOrder.getCuid());
		zhxLendSubmitResponse.setThirdOrderNo(lendOrder.getSerial());
		zhxLendSubmitResponse.setLoanStatus(LendOrderStatusEnum.valueOf(lendOrder.getLoanStatus()));
		zhxLendSubmitResponse.setAuditStatus(lendOrder.getAuditStatus());
		zhxLendSubmitResponse.setMessage(lendOrder.getMessage());
		zhxLendSubmitResponse.setApplyTime(lendOrder.getCreatedAt().getTime());
		return zhxLendSubmitResponse;
	}

}
