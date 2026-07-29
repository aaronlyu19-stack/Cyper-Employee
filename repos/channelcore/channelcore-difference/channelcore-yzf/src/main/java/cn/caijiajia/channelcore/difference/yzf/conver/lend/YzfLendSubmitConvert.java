package cn.caijiajia.channelcore.difference.yzf.conver.lend;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.conver.YzfGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.lend.YzfLendSumitRequest;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.lend.YzfLendSumitResponse;
import cn.caijiajia.channelcore.difference.yzf.enums.LoanPurposeEnum;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.consts.CertificateType;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.Validator;
import java.util.Optional;

@HttpHandlerConvertor(routeName = YzfSystemConstant.RouteName_Code, routeKey = "lendSubmit")
public class YzfLendSubmitConvert extends YzfGroovyHttpConvertor {
	@Autowired
    private Validator validator;
	@Autowired
	private IBindCardService bindCardServiceImpl;
	@Autowired
	private IUserService userServiceImpl;
	@Autowired
	private ApiLendPurposeDictService apiLendPurposeDictService;
	@Autowired
	private LendTrackingService lendTrackingService;

	@Override
	public Request convertorToRequest(Object obj) {
		YzfLendSumitRequest yzfLendSumit = JSONObject
				.parseObject(obj.toString(), YzfLendSumitRequest.class);
		Long beginTime = System.currentTimeMillis();
		ValidateUtil.validate(validator,yzfLendSumit);
		logger.info("借款提交静态验证成功,cost:{}",new Object[] {System.currentTimeMillis()-beginTime});
		UserInfo userInfo = userServiceImpl
				.queryByCuidAndChannel(yzfLendSumit.getUserId(), HttpReqContextLocal.getChannel());
		if (null == userInfo) {
			logger.warn("合作方userID非法:{}",new Object[] {yzfLendSumit.getUserId()});
			throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),"userId参数非法");
		} 
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(userInfo).map(UserInfo::getUid).orElse(""));
		BindCardInBo bindCard = BindCardInBo.builder().cardType(CardType.DEBIT.name())
					.uid(userInfo.getUid()).name(yzfLendSumit.getUserName()).cardNo(yzfLendSumit.getBankCard())
					.cuid(yzfLendSumit.getUserId()).serial(yzfLendSumit.getThirdOrderNo())
					.certificateNo(yzfLendSumit.getIdNumber()).mobile(yzfLendSumit.getUserMobile())
					.certificateType(CertificateType.ID_CARD.name()).channel(HttpReqContextLocal.getChannel())
		.build() ;

		//绑卡同步协议号并埋点
		lendTrackingService.tracking(bindCard,bindCardServiceImpl::idempCompelBindCard,
				LendBizActionCode.TRADE_APILEND_LEND_CARDBIND,userInfo.getUid(),userInfo.getChannel(),null);

		JSONObject extInfoObj = new JSONObject();
		extInfoObj.put("idNumber", yzfLendSumit.getIdNumber());
		extInfoObj.put("userMobile", yzfLendSumit.getUserMobile());
		extInfoObj.put("userName", yzfLendSumit.getUserName());
        LendSubmitRequest lendSubmitRequest = new LendSubmitRequest();
        lendSubmitRequest.setUserId(yzfLendSumit.getUserId());
        lendSubmitRequest.setThirdOrderNo(yzfLendSumit.getThirdOrderNo());
        lendSubmitRequest.setProductId(null);
        lendSubmitRequest.setAmount(yzfLendSumit.getAmount());
        lendSubmitRequest.setStage(yzfLendSumit.getStage());
        lendSubmitRequest.setTermUnit(yzfLendSumit.getTermUnit());
        lendSubmitRequest.setLoanPurpose(
				apiLendPurposeDictService.apiLendPurpose(YzfSystemConstant.RouteName_Code,
						yzfLendSumit.getLoanPurpose(),
						LoanPurposeEnum.valueOf("PURPOSE"+yzfLendSumit.getLoanPurpose()).getDesc()));
        lendSubmitRequest.setBankCard(yzfLendSumit.getBankCard());
        lendSubmitRequest.setVerifyCode(yzfLendSumit.getVerifyCode());
        lendSubmitRequest.setExtInfo(extInfoObj.toJSONString());
        lendSubmitRequest.setBankArea(yzfLendSumit.getBankArea());
		return lendSubmitRequest;
	} ;

	@Override
	public Response convertToDto(Object obj) {
		cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody resp = 
				(cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody)obj;
		return YzfLendSumitResponse.yzfLendSumitResponseBuilder()
				.result(resp.getResult()).reasonCode(resp.getReasonCode())
				.reasonMsg(resp.getReasonMsg())
				.build();
	}

}
