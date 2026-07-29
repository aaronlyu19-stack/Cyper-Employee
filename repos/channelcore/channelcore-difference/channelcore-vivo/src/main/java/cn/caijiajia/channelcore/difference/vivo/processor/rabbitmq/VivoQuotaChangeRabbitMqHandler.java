package cn.caijiajia.channelcore.difference.vivo.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.entity.mqdto.VivoNotifOutDTO;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.credit.VivoCreditResultNotifyBo;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.credit.VivoCreditResultNotifyRequest;
import cn.caijiajia.channelcore.difference.vivo.util.VivoCreditUtil;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;

import javax.annotation.Resource;
import java.util.*;

@RabbitMqHandler(routeName = VivoSystemConstant.RouteName_Code,routeKey = "channelcore.queue.availableQuota.change",describe = "【消息】VIVO调额通知")
public class VivoQuotaChangeRabbitMqHandler extends AbsRabbitmqHandlerService<AvailableQuotaChangeRabbitMqRequest, RabbitMqProcessResponse> {
	public static final String VALIDATE_TIME = "20990101 000000";
    @Resource
    private CommonService commonService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    
	@Override
	public void verifyParameter(AvailableQuotaChangeRabbitMqRequest request) 
			throws BizException {
	} ;

	@Override
	public RabbitMqProcessResponse handle(AvailableQuotaChangeRabbitMqRequest request) 
			         throws ServiceException {
		logger.info("VIVO调额消息:{}",JSONObject.toJSONString(request));
		//查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(request.getUid()
        		,request.getChannel());
        if(queryCreditResponse==null){
        	logger.info("调额通知:非VIVO授信用户,忽略");
        	return RabbitMqProcessResponse.builder().build();
		}

        if (!RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
        	logger.info("三方进件号:{} 状态不是审核通过，非法!忽略", queryCreditResponse.getApplyNo());
        	throw new BizException("非法的状态!");
        }
        UserApply applyLocalData = userApplyWrapMapper.getUserApply(request.getUid(),request.getChannel());
		UserApply userApply = new UserApply();
		userApply.setId(queryCreditResponse.getUserApplyPrimaryId());
        if (queryCreditResponse.getLimit().intValue() !=
        		applyLocalData.getCreditLimit().intValue()) {
        	userApply.setCreditLimit(queryCreditResponse.getLimit());
			userApply.setAssetLimit(queryCreditResponse.getLimit());
        }
		userApply.setAssetAccountExpireDate(queryCreditResponse.getExpiryTime());
		userApplyWrapMapper.updateByPrimaryKeySelective(userApply);
		
		VivoCreditResultNotifyBo.ProductInfo productInfo=new VivoCreditResultNotifyBo.ProductInfo();
		List<Integer> loanTerms= queryCreditResponse.getLoanTerm();
		List<Float> loanRates= queryCreditResponse.getLoanRate();
		List<Integer> installTotalCnt=new ArrayList<>();
		Map<String,String> dayInterestRateMap=new HashMap<>();
		Map<String,String> monthInterestRateMap=new HashMap<>();
		Map<String,String> yearInterestRateMap=new HashMap<>();
		Map<String,String > periodFeeMap=new HashMap<>();
		Map<String,String> repaymentTypeMap= ImmutableMap.of("PS001","等额本息");
		for(int i=0;i<loanTerms.size();i++){
			Integer loanTerm=loanTerms.get(i);
			Float yearRate=loanRates.get(i);
			installTotalCnt.add(loanTerm);
			dayInterestRateMap.put(String.valueOf(loanTerm),String.format("%.6f",yearRate/360));
			monthInterestRateMap.put(String.valueOf(loanTerm),String.format("%.6f",yearRate/12));
			yearInterestRateMap.put(String.valueOf(loanTerm),String.format("%.6f",yearRate));
			periodFeeMap.put(String.valueOf(loanTerm),String.format("%.6f",yearRate));
		}
		productInfo.setInstallTotalCnt(installTotalCnt);
		productInfo.setDayInterestRateMap(dayInterestRateMap);
		productInfo.setMonthInterestRateMap(monthInterestRateMap);
		productInfo.setYearInterestRateMap(yearInterestRateMap);
		productInfo.setPeriodFeeMap(periodFeeMap);
		productInfo.setRepaymentTypeMap(repaymentTypeMap);

		//loanUserInfo
		Float yearRate=loanRates.get(loanTerms.size()-1);
		VivoCreditResultNotifyBo.LoanUserInfo loanUserInfo=VivoCreditResultNotifyBo.LoanUserInfo.builder()
				.dayInterest(String.format("%.6f",yearRate/360))
				.monthInterest(String.format("%.6f",yearRate/12))
				.yearInterest(String.format("%.6f",yearRate))
				.limitType("1")
				.accountStatus(2)
				.repaymentDateType(1)
				.limitInfo(
						VivoCreditResultNotifyBo.LimitInfo.builder()
								.limitStatus(VivoCreditUtil.getLimitStatus(queryCreditResponse.getExpiryTime()))
								.totalLimit(queryCreditResponse.getLimit())
								.remainLimit(queryCreditResponse.getMaxAmount())
								//1：循环额度   2：非循环额度
								.limitType("1")
								.expireDate(VivoCreditUtil.getCreditExpireDate(queryCreditResponse.getExpiryTime()))
								.updateDate(DateUtil.convert2Str(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT))
								.build()
				)
				.build();

		VivoCreditResultNotifyBo vivoCreditResultNotifyBo = VivoCreditResultNotifyBo.builder()
				.openId(applyLocalData.getCuid())
				.partnerOpenId(applyLocalData.getUid())
				// vivo提交申请时的流水号
				.creditRefNo(queryCreditResponse.getApplyNo())
				// 合作方申请流水号
				.partnerCreditRefNo(queryCreditResponse.getApplyNo())
				//.productInfo(productInfo)
				.partnerBusinessTime(DateUtil.convert2Str(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT))
				.loanUserInfo(loanUserInfo)
				.build();
		VivoCreditResultNotifyRequest vivoCreditResultNotifyRequest=VivoCreditResultNotifyRequest.success(vivoCreditResultNotifyBo);
        //调额通知第三方
		VivoNotifOutDTO notifOut = commonService.egressPost(request.getChannel(), "availableQuotaChangeNotify", vivoCreditResultNotifyRequest, VivoNotifOutDTO.class);
		if (notifOut==null || !"Y".equals(notifOut.getBizContent())) {
			throw new ServiceException(new RuntimeException(notifOut.getErrorMsg()));
		}

		return convertToDto(null);
	}

	private VivoCreditResultNotifyBo.LoanUserInfo transLoanUserInfo(QueryCreditResponse queryCreditResponse){
		AccountsResp accountResp =(AccountsResp)HttpReqContextLocal.getArgs().get("account");
		return VivoCreditResultNotifyBo.LoanUserInfo.builder()
				.accountStatus(2)
				.limitInfo(
						VivoCreditResultNotifyBo.LimitInfo.builder()
								.totalLimit(accountResp.getLimit())
								.remainLimit(accountResp.getAvailableLimit())
								//1：循环额度   2：非循环额度
								.limitType("1")
								.expireDate(VALIDATE_TIME)
								.updateDate(DateUtil.convert2Str(new Date(queryCreditResponse.getApprovalTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT))
								.build()
				)
				.build();
	}

	@Override
	public Object convertToDo(Request request) {
		return null;
	} ;

	@Override
	public RabbitMqProcessResponse convertToDto(Object value) {
		return RabbitMqProcessResponse.builder().build();
	} ;

}
