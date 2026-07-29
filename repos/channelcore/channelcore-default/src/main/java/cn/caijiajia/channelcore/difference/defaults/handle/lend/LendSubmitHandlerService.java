package cn.caijiajia.channelcore.difference.defaults.handle.lend;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.constant.SignCardResultCode;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.req.PreBindDebitCardReq;
import cn.caijiajia.cardengine.common.req.ResumeBindDebitCardReq;
import cn.caijiajia.cardengine.common.resp.PreBindDebitCardResp;
import cn.caijiajia.cardengine.common.resp.ResumeBindDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.*;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.integration.http.feign.payment.PaymentDelegator;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeInBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendSubmitInBo;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.impl.LendSubmitServiceImpl;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.VcodePreFix;
import cn.caijiajia.channelcore.service.defaults.ILendHandlerService;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.localized.BindCardLocalService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import cn.caijiajia.paymentengine.common.enums.VerifyTypeEnum;
import cn.caijiajia.paymentengine.common.request.ConfirmBindCardReq;
import cn.caijiajia.paymentengine.common.request.TryBindCardReq;
import cn.caijiajia.paymentengine.common.response.ConfirmBindCardResp;
import cn.caijiajia.paymentengine.common.response.TryBindCardResp;
import cn.caijiajia.paymentengine.feignclient.BindCardFeignClient;
import cn.caijiajia.redis.client.DistributedLock;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;

@RestFulHandler(name = "lendSubmit", describe = "【接口】借款提交服务")
public class LendSubmitHandlerService extends AbsRestFulHandlerService<LendSubmitRequest, DefaultResponseBody> {
	private static final String CONTEXT_USERINFO = "lendSubmitHandlerService_request_context_userinfo";
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private LendSubmitServiceImpl lendSubmitServiceImpl;
    @Resource
    private IUserService userService;
    @Resource
    private ICardBasicService cardBasicService;
    @Resource
    private IVcodeService vcodeService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private SignDebitCardFeignClient signDebitCardFeignClient;
    @Resource
    private BindCardLocalService bindCardLocalService;
    @Resource
    private AccountServiceImpl accountServiceImpl;
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    @Resource
    private BindCardFeignClient bindCardFeignClient;
    @Resource
    private Configs configs;
    @Resource
    private LoanDelegator loanDelegator;
    @Autowired
    private RiskAccountService riskAccountService;
    @Autowired
    private IBindCardService bindCardService;
    @Autowired
    private PaymentDelegator paymentDelegator;
    @Autowired
    private ILendHandlerService lendHandlerService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private LendTrackingService lendTrackingService;
    @Override
    public void verifyParameter(LendSubmitRequest request) {
    	String channel = HttpReqContextLocal.getChannel();
        UserInfo userInfo = userService.queryByCuidAndChannel(request.getUserId(), channel);
        if (userInfo == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }
        HttpReqContextLocal.get().refreshArgument(CONTEXT_USERINFO, userInfo);
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
                Optional.ofNullable(userInfo).map(UserInfo::getUid).orElse(""));

        //初始化并返回loanLifeToken
        String loanLifeToken = lendTrackingService.trackingInit(userInfo.getUid(), userInfo.getChannel(),
                LendBizActionCode.TRADE_APILEND_LEND_RECEIVE);
        request.setLoanLifeToken(loanLifeToken);
    }

    @Override
    public DefaultResponseBody handle(LendSubmitRequest request) {
        UserInfo userInfo = (UserInfo) HttpReqContextLocal.getArgs().get(CONTEXT_USERINFO);
        //同步提交并埋点
        return lendTrackingService.tracking(request,this::lendSubmitHandle,
                LendBizActionCode.TRADE_APILEND_LEND_RECEIVE,userInfo.getUid(),userInfo.getChannel(),request.getLoanLifeToken());
    }

    private void verify(LendSubmitRequest request){
        UserInfo userInfo = (UserInfo) HttpReqContextLocal.getArgs().get(CONTEXT_USERINFO);
        String channel = HttpReqContextLocal.getChannel();
        List<LendOrder> orders = lendBasicService.queryLendingOrdersByUid(userInfo.getUid());
        do {
            if(CollectionUtils.isEmpty(orders)) continue ;
            ///// 重复的订单
            for (LendOrder lendOrder : orders) {
                if (lendOrder.getSerial()
                        .equals(request.getThirdOrderNo())
                        && lendOrder.getChannel().equals(channel)) {

                    //判断重新路由
                    if(BooleanUtils.isTrue(configsUtil.judgeAgainRoute(lendOrder.getExtInfo(), channel))){
                        logger.info("此订单失败,可重新路由. serial:{} channel:{}", request.getThirdOrderNo(), channel);
                        continue;
                    }

                    ////提交失败的订单可重复提交
                    if( LendOrderStatusEnum.SUBMIT_FAIL.name().equals(lendOrder.getLoanStatus()) ) {
                        logger.info("此订单提交失败,可重新提交. serial:{} channel:{}",request.getThirdOrderNo(),channel);
                        continue ;
                    }
                    logger.info("重复的借款请求 serial:{} , channel:{} ",request.getThirdOrderNo(),channel);
                    throw new ServiceException(ChannelBusinessErrorEnum.REPEAT_ORDER.getCode(),
                            ChannelBusinessErrorEnum.REPEAT_ORDER.getMsg());
                }
                if (lendOrder.getLoanStatus().equals(LendOrderStatusEnum.PROCESSING.name())||lendOrder.getLoanStatus().equals(LendOrderStatusEnum.CREATED.name())) {
                    logger.info("有借款处理中的订单  uid:{} ",lendOrder.getUid());
                    throw new ServiceException(ChannelBusinessErrorEnum.REPEAT_SUBMIT_ERROR.getCode(),
                            ChannelBusinessErrorEnum.REPEAT_SUBMIT_ERROR.getMsg());
                }
            }
        } while (false);

        // 判断是否有管制码
        List<RiskAccountBlockCodeBO> blockCodeBOList = riskAccountService.queryRiskAccountBlockCodeList(userInfo.getUid());
        if (!CollectionUtils.isEmpty(blockCodeBOList)) {
            logger.info("用户被管制  uid:{} ",userInfo.getUid());
            throw new ServiceException(String.valueOf(RejectReasonEnum.BLOCKED.getCode()),
                    RejectReasonEnum.BLOCKED.getDescribe());
        }
        //查询该用户是否存在未还清订单
        StageOrdersResp stageOrderInfoResp = loanDelegator.getOrdersInfo(userInfo.getUid(), null, null, false);
        if (stageOrderInfoResp != null && !CollectionUtils.isEmpty(stageOrderInfoResp.getOrdersInfoList())) {
            stageOrderInfoResp.getOrdersInfoList().sort((o1, o2) -> o1.getCreatedAt().before(o2.getCreatedAt()) ? -1 : 1);
            for (OrdersInfo orderInfoResp : stageOrderInfoResp.getOrdersInfoList()) {
                String status = orderInfoResp.getLendStatus();
                if (status.equalsIgnoreCase(StageOrderStatus.EXCEED.name())) {
                    logger.info("有逾期的订单  uid:{} ",userInfo.getUid());
                    throw new ServiceException(ChannelBusinessErrorEnum.EXCEED_EXIST.getCode(),
                            ChannelBusinessErrorEnum.EXCEED_EXIST.getMsg());
                }
            }
        }
    }

    private void sendSignNote (BizContext bizContext) {
        UserInfo userInfo = bizContext.getUserInfo();
        LendSubmitRequest request = bizContext.getLendSubmitRequest();
        UserTradBusineTypeOutBo userTradBusType = bizContext.getUserTradBusineTypeOutBo();
        LendRouteOutBo lendRouteOutBo = bizContext.getLendRouteOutBo();
        BindCard bindCard = bizContext.getBindCard();
    	JSONObject channelParam = configsUtil.getChannelParam(userInfo.getChannel());
    	if (bindCard == null) {
    		bindCard = assignmentBindCardPersist(userInfo, request, userTradBusType, lendRouteOutBo);
            bindCardLocalService.insertSelective(bindCard);
    	} else {
        	bindCard.setUpdatedAt(new Date());
            bindCard.setSerial(request.getThirdOrderNo());
        	bindCardLocalService.updateByPrimaryKeySelective(bindCard);
    	}
    	String seqNo=null;
        boolean saveSeqNo = true;
    	if (ApiBusinessTypeEnum.API_LIGHT.name().equals(userTradBusType.getBusineType())) {
            TryBindCardReq tryBindCardReq = assignmentTryBindCardReq(userInfo, request, userTradBusType, lendRouteOutBo);
            TryBindCardResp tryBindCardResp = bindCardFeignClient.tryBindCard(tryBindCardReq);
            logger.info("轻资产发送签约短信->用户id:{} 卡号:{} ", userInfo.getUid(), request.getBankCard());
            //如果轻资产不需要第二次短信签约认证，直接刷新签约状态并且继续走借款提交流程
            if (tryBindCardResp != null && TransStatus.ABORT.name().equals(tryBindCardResp.getTransStatus())&&tryBindCardResp.getMessage().contains("P130010")) {
                logger.warn("轻资产不需要第二次发送验证码:{}", JSON.toJSON(tryBindCardResp));
                bindCard.setSignStatus(CardSignStatusEnum.Y.name());
                bindCard.setUpdatedAt(new Date());
                bindCardLocalService.updateByPrimaryKeySelective(bindCard);
                return;
            }

            if (tryBindCardResp == null || !TransStatus.PROCESSING.name().equals(tryBindCardResp.getTransStatus())) {
                logger.warn("轻资产签约发送验证码失败:{}", JSON.toJSON(tryBindCardResp));
                String errMsg = (tryBindCardResp != null ? tryBindCardResp.getMessage() : ChannelBusinessErrorEnum.SINGING_ERROR.getMsg());
                throw new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), errMsg);
            }
            seqNo=tryBindCardResp.getVerifySerial();
            //轻资产额外更新三个需要签约的验证字段
            bindCard.setTransSerial(tryBindCardResp.getTransSerial());
            bindCard.setVerifySerial(tryBindCardResp.getVerifySerial());
            bindCard.setVerifyToken(tryBindCardResp.getVerifyToken());
            bindCardLocalService.updateByPrimaryKeySelective(bindCard);

        } else {
            String channel =userInfo.getChannel();
            String cuid = userInfo.getUid();
            if (configsUtil.inCardSignGrayNew(channel, cuid)) {
                logger.info("lend submot sendCardSigningCode switch to V2 by uid {} and channel {}", cuid, channel);
                seqNo = sendCardSigningCodeV2(userInfo, request, userTradBusType, lendRouteOutBo);
                saveSeqNo = false;
            } else {
                PreBindDebitCardReq preBindDebitCardReq = assignmentPreBinDebitCardReq(userInfo, request, userTradBusType,
                        lendRouteOutBo);
                if (channelParam.containsKey("cardSystemCode") && StringUtils.isNotBlank(channelParam.getString("cardSystemCode"))) {
                    String cardSystemCode = channelParam.getString("cardSystemCode");
                    preBindDebitCardReq.setSystemNo(SystemNoCode.valueOf(cardSystemCode));
                }
                PreBindDebitCardResp preBindDebitCardResp = signDebitCardFeignClient.preBindDebitCard(preBindDebitCardReq);
                logger.info("发送签约短信->用户id:{} 卡号:{} ", userInfo.getUid(), request.getBankCard());
                if (preBindDebitCardResp == null || SignCardResultCode.SUCCESS != preBindDebitCardResp.getStatus()) {
                    logger.info("bincard->用户ID:{}签约失败..", userInfo.getUid());
                    String errMsg = StringUtils.defaultString(
                            (preBindDebitCardResp == null) ? "" : preBindDebitCardResp.getMessage(),
                            ChannelBusinessErrorEnum.SINGING_ERROR.getMsg());
                    throw new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), errMsg);
                }
                seqNo=preBindDebitCardResp.getSeqNo();
            }

    	}
        if (saveSeqNo) {
            //发送短信成功后，插入vcode表，如果渠道需要校验短信发送间隔即可直接校验
            vcodeService.saveSeqNo(request.getMobile(),seqNo, VcodeTemplateEnum.BIND_DEBIT.name(),
                    String.valueOf(bindCard.getId()) ,userInfo.getChannel());
        }
    	//抛出借款需要短信验证码的业务异常
    	throw new ServiceException(ChannelBusinessErrorEnum.LEND_NEED_VCODE.getCode(), ChannelBusinessErrorEnum.LEND_NEED_VCODE.getMsg());
    }

    /**
     * paymentengine发短信
     * @param userInfo
     * @param request
     * @param lendRouteOutBo
     */
    private String sendCardSigningCodeV2(UserInfo userInfo, LendSubmitRequest request, UserTradBusineTypeOutBo userTradBusType, LendRouteOutBo lendRouteOutBo) {
        BindCardInBo bindCardInBo = new BindCardInBo();
        bindCardInBo.setChannel(userInfo.getChannel());
        bindCardInBo.setUid(userInfo.getUid());
        bindCardInBo.setCardNo(request.getBankCard());
        bindCardInBo.setAssetBank(lendRouteOutBo.getAssetBank());
        bindCardInBo.setSerial(request.getThirdOrderNo());
        bindCardInBo.setCertificateNo(request.getCertificateNo());
        bindCardInBo.setMobile(request.getMobile());
        bindCardInBo.setName(request.getName());
        bindCardInBo.setBusinessType(userTradBusType.getBusineType());
        bindCardInBo.setAssetId(lendRouteOutBo.getAssetProductId());
        return bindCardService.sendCardSigningCodeV2(bindCardInBo);
    }

    private BindCard assignmentBindCardPersist(UserInfo userInfo, LendSubmitRequest request,
			UserTradBusineTypeOutBo userTradBusType, LendRouteOutBo lendRouteOutBo) {
		BindCard bindCard;
		BindCard binPer = bindCardWrapMapper
				.findOneByChanAndCidAndBankCnOrderByIdAsc(userInfo.getCuid(), userInfo.getChannel(), request.getBankCard());
		bindCard = new BindCard();
		bindCard.setSerial(request.getThirdOrderNo());
		bindCard.setChannel(userInfo.getChannel());
		bindCard.setCuid(userInfo.getCuid());
		bindCard.setUid(userInfo.getUid());
		bindCard.setIdNo(request.getCertificateNo());
		bindCard.setMobile(request.getMobile());
		bindCard.setName(request.getName());
		bindCard.setBankCardNo(request.getBankCard());
		if (binPer != null) {//// 借款提交不会传 BankCode 取历史第一条
			bindCard.setBankCode(binPer.getBankCode());
		}
		bindCard.setCardType(CardType.DEBIT.name());
		bindCard.setBusType(userTradBusType.getBusineType());
		bindCard.setSignStatus(CardSignStatusEnum.N.name());
		bindCard.setSignNum(0);
		bindCard.setAssetBank(lendRouteOutBo.getAssetBank());
		bindCard.setCreatedAt(new Date());bindCard.setUpdatedAt(bindCard.getCreatedAt());
		return bindCard;
	}

	private PreBindDebitCardReq assignmentPreBinDebitCardReq(UserInfo userInfo, LendSubmitRequest request,
			UserTradBusineTypeOutBo userTradBusType, LendRouteOutBo lendRouteOutBo) {
		//调用cardEngine绑定协议支持自动扣款
		PreBindDebitCardReq preBindDebitCardReq = new PreBindDebitCardReq();
		preBindDebitCardReq.setUid(userInfo.getUid());
		preBindDebitCardReq.setRequestSource(userInfo.getChannel());
		preBindDebitCardReq.setCardNo(request.getBankCard());
		preBindDebitCardReq.setIdNo(request.getCertificateNo());
		preBindDebitCardReq.setMobile(request.getMobile());
		preBindDebitCardReq.setUserName(request.getName());
		preBindDebitCardReq.setDefaultCard(false);
		preBindDebitCardReq.setVCodeLength(6);
		preBindDebitCardReq.setAssetBank(lendRouteOutBo.getAssetBank());
		preBindDebitCardReq.setBizType(BizTypeCode.valueOf(userTradBusType.getBusineType()));
		preBindDebitCardReq.setMustSendVCode(true);
		//如果资方不为空，资方签约需要传递扩展信息
        Map<String, Object> extend = new HashMap<>();
        extend.put("repaymentList", new ArrayList<>());
        extend.put("scene", "LEND_SUBMIT");
        preBindDebitCardReq.setExtend(extend);
		return preBindDebitCardReq;
	}

	//轻资产发送验证码参数封装
    private TryBindCardReq assignmentTryBindCardReq(UserInfo userInfo, LendSubmitRequest request,
                                                        UserTradBusineTypeOutBo userTradBusType, LendRouteOutBo lendRouteOutBo) {
        JSONObject channelParam = configsUtil.getChannelParam(userInfo.getChannel());
        TryBindCardReq tryBindCardReq = new TryBindCardReq();
        tryBindCardReq.setBizSerial(UuidUtil.randomUUID());
        tryBindCardReq.setUid(userInfo.getUid());
        tryBindCardReq.setCardNo(request.getBankCard());
        tryBindCardReq.setCertificateType(CertificateType.ID_CARD);
        tryBindCardReq.setCertificateNo(request.getCertificateNo());
        tryBindCardReq.setBankMobile(request.getMobile());
        tryBindCardReq.setTransType(TransTypeEnum.BIND_CARD);
        tryBindCardReq.setSubTransType(SignCardTypeEnum.AGREEMENT);
        tryBindCardReq.setSceneCode(SceneCodeEnum.LEND);
        //轻资产子场景码支持配置
        tryBindCardReq.setSubSceneCode(StringUtils.defaultIfBlank(channelParam.getString("subSceneCode"),"API_L"));
        tryBindCardReq.setCardChannel(Function.valueOf(userInfo.getChannel()));
        tryBindCardReq.setBusiType(BusinessTypeEnum.valueOf(userTradBusType.getBusineType()));
        tryBindCardReq.setAssetBank(BankEnum.valueOf(lendRouteOutBo.getAssetBank()));
        tryBindCardReq.setAssetId(lendRouteOutBo.getAssetProductId());
        tryBindCardReq.setRequestSource("channelcore");
        tryBindCardReq.setVerifyType(VerifyTypeEnum.SMS_TEXT);
        return tryBindCardReq;
    }
    
    private void verifyVcode(BizContext bizContext) {
        UserInfo userInfo = bizContext.getUserInfo();
        LendSubmitRequest request = bizContext.getLendSubmitRequest();
        UserTradBusineTypeOutBo userTradBusType = bizContext.getUserTradBusineTypeOutBo();
        LendRouteOutBo lendRouteOutBo = bizContext.getLendRouteOutBo();
        String channel =userInfo.getChannel();
        String cuid = userInfo.getUid();
        if (configsUtil.inCardSignGrayNew(channel, cuid)) {
            logger.info("lend Submit verify Vcode switch to V2 by uid {} and channel {}", cuid, channel);
            this.verifyVcodeV2(userInfo, request, userTradBusType, lendRouteOutBo);
            return;
        }
        Vcode vcode = vcodeService.findLastVcodeByMobile(request.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name(),userInfo.getChannel());
        if (vcode == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.VCODE_SEND_NOT_FIND.getCode(), ChannelBusinessErrorEnum.VCODE_SEND_NOT_FIND.getMsg());
        }
        BindCard bindCard = null ;
        if (StringUtils.isNotBlank(vcode.getBindCardId()))  {
            bindCard = bindCardLocalService.selectByPrimaryKey(Long.valueOf(vcode.getBindCardId()));
        } else {
            bindCard = bindCardWrapMapper.findOneByChanAndCidAndBankCnIsNotSignOrderByUpDesc(userInfo.getChannel(),userInfo.getCuid(),request.getBankCard());
        }
        String cardId=null;
        if (ApiBusinessTypeEnum.API_LIGHT.name().equals(userTradBusType.getBusineType())) {
            ConfirmBindCardReq confirmBindCardReq = new ConfirmBindCardReq();
            confirmBindCardReq.setTransSerial(bindCard.getTransSerial());
            confirmBindCardReq.setVerifySerial(bindCard.getVerifySerial());
            confirmBindCardReq.setVerifyToken(bindCard.getVerifyToken());
            confirmBindCardReq.setVerifyValue(request.getVerifyCode());
            ConfirmBindCardResp confirmBindCardResp = bindCardFeignClient.confirmBindCard(confirmBindCardReq);
            logger.info("轻资产签约验证->用户id:{} 卡号:{} ", bindCard.getUid(), request.getBankCard());
            if (confirmBindCardResp == null || !TransStatus.SUCCESS.name().equals(confirmBindCardResp.getTransStatus())) {
                logger.warn("轻资产签约验证失败:{}", JSON.toJSON(confirmBindCardResp));
                String errMsg = StringUtils.defaultString((confirmBindCardResp == null) ? "" : confirmBindCardResp.getMessage(),
                        ChannelBusinessErrorEnum.SINGING_ERROR.getMsg());
                throw new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), errMsg);
            }
            cardId = confirmBindCardResp.getCardId();
        }else{
            ResumeBindDebitCardReq resumeBindDebitCardReq = new ResumeBindDebitCardReq();
            resumeBindDebitCardReq.setUid(userInfo.getUid());
            resumeBindDebitCardReq.setRequestSource(userInfo.getChannel());
            resumeBindDebitCardReq.setSeqNo(vcode.getSeqNo());
            resumeBindDebitCardReq.setVcode(request.getVerifyCode());
            ResumeBindDebitCardResp resumeBindDebitCardResp;
            try {
                resumeBindDebitCardResp = signDebitCardFeignClient.resumeBindDebitCard(resumeBindDebitCardReq);
                if (resumeBindDebitCardResp == null || SignCardResultCode.SUCCESS != resumeBindDebitCardResp.getStatus()) {
                    logger.info("cardSigning->用户ID:{} 卡签约失败..", userInfo.getUid());
                    String errMsg = StringUtils.defaultString(
                            (resumeBindDebitCardResp == null) ? "" : resumeBindDebitCardResp.getMessage(),
                            ChannelBusinessErrorEnum.SINGING_ERROR.getMsg());
                    throw new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(), errMsg);
                }
            } catch (HttpClientException hce) {
                logger.error("验卡异常", hce);
                throw new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(), "服务繁忙,请稍后再试");
            }
            cardId=resumeBindDebitCardResp.getCardId();
        }

        if (bindCard == null) {
        	BindCard binPer = bindCardWrapMapper
        			.findOneByChanAndCidAndBankCnOrderByIdAsc(userInfo.getCuid(), userInfo.getChannel(), request.getBankCard());
        	bindCard = new BindCard();
        	bindCard.setSerial(vcode.getSeqNo());
        	bindCard.setChannel(userInfo.getChannel());
        	bindCard.setCuid(userInfo.getCuid());
        	bindCard.setUid(userInfo.getUid());
        	bindCard.setIdNo(request.getCertificateNo());
        	bindCard.setMobile(request.getMobile());
        	bindCard.setName(request.getName());
        	bindCard.setBankCardNo(request.getBankCard());
        	if (binPer != null) {//// 借款提交不会传 BankCode 取历史第一条
        		bindCard.setBankCode(binPer.getBankCardNo());
        	}
        	bindCard.setCardId(cardId);
        	bindCard.setCardType(CardType.DEBIT.name());
        	bindCard.setSignStatus(CardSignStatusEnum.Y.name());
        	bindCard.setSignNum(1);
    		bindCard.setAssetBank(lendRouteOutBo.getAssetBank());
    		bindCard.setCreatedAt(new Date());bindCard.setUpdatedAt(bindCard.getCreatedAt());
    		logger.info("开始插入绑卡记录：{}", JSON.toJSON(bindCard));
    		bindCardLocalService.insertSelective(bindCard);
        } else {
        	bindCard.setCardId(cardId);
        	bindCard.setSignNum(bindCard.getSignNum()+1);
        	bindCard.setUpdatedAt(new Date());
        	bindCardLocalService.updateByPrimaryKeySelective(bindCard);
        }

        //签约成功以后获取资方签约次数判断是否需要走多次签约
        List<Map<String, String>> channelcoreBindcardSignNum = configs.getChannelcoreBindcardSignNum();
        BindCard finalBindCard = bindCard;
        Optional<Map<String, String>> optional = channelcoreBindcardSignNum.stream().filter(assetBank -> assetBank.get("assetBank").equals(finalBindCard.getAssetBank())).findFirst();
        if (optional.isPresent()) {
            Map<String, String> assetBankNum = optional.get();
            //配置了资方签约次数并且签约次数小于资方需要签约次数抛需要重新签约的异常
            if (StringUtils.isNotBlank(assetBankNum.get("signNum")) && bindCard.getSignNum() < Integer.parseInt(assetBankNum.get("signNum"))) {
                throw new ServiceException(ChannelBusinessErrorEnum.LEND_NEED_VCODE.getCode(), ChannelBusinessErrorEnum.LEND_NEED_VCODE.getMsg());
            }
        }

        //最后更新签约状态
        bindCard.setSignStatus(CardSignStatusEnum.Y.name());
        bindCard.setUpdatedAt(new Date());
        bindCardLocalService.updateByPrimaryKeySelective(bindCard);
    }

    /**
     * 验证短信验证码v2
     * @param userInfo
     * @param request
     * @param userTradBusType
     * @param lendRouteOutBo
     */
    private void verifyVcodeV2(UserInfo userInfo , LendSubmitRequest request , UserTradBusineTypeOutBo userTradBusType , LendRouteOutBo lendRouteOutBo) {
        Vcode vcode = vcodeService.findLastVcodeByMobile(request.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name(),userInfo.getChannel());
        if (vcode == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.VCODE_SEND_NOT_FIND.getCode(), ChannelBusinessErrorEnum.VCODE_SEND_NOT_FIND.getMsg());
        }
        BindCard bindCard;
        if (StringUtils.isNotBlank(vcode.getBindCardId()))  {
            bindCard = bindCardLocalService.selectByPrimaryKey(Long.valueOf(vcode.getBindCardId()));
        } else {
            bindCard = bindCardWrapMapper.findOneByChanAndCidAndBankCnIsNotSignOrderByUpDesc(userInfo.getChannel(),userInfo.getCuid(),request.getBankCard());
        }
        String cardId = null;
        // 根据seqNo前缀判断签约验证接口
        String seqNo = vcode.getSeqNo();
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(seqNo), () -> new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(), "seqNo is blank"));
        if (seqNo.startsWith(VcodePreFix.PAYMENT.getPrefix())) {
            // 调用payment绑卡签约接口
            ConfirmBindCardReq confirmBindCardReq = new ConfirmBindCardReq();
            confirmBindCardReq.setTransSerial(bindCard.getTransSerial());
            confirmBindCardReq.setVerifySerial(bindCard.getVerifySerial());
            confirmBindCardReq.setVerifyToken(bindCard.getVerifyToken());
            confirmBindCardReq.setVerifyValue(request.getVerifyCode());
            logger.info("签约验证->用户id:{} 卡号:{} ", bindCard.getUid(), request.getBankCard());
            ConfirmBindCardResp confirmBindCardResp = paymentDelegator.confirmBindCard(confirmBindCardReq);
            PreconditionUtil.checkArgument(confirmBindCardResp != null, () -> new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode()));
            PreconditionUtil.checkArgument(TransStatus.SUCCESS.name().equals(confirmBindCardResp.getTransStatus()),
                    () -> new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), ChannelBusinessErrorEnum.SINGING_ERROR.getMsg()));
            cardId = confirmBindCardResp.getCardId();
        } else if (seqNo.startsWith(VcodePreFix.VCODE.getPrefix())) {
            // 已签约,调用vode验动码即可
            final boolean verifyCode = vcodeService.verifyCodeV2(request.getVerifyCode(), vcode.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
            PreconditionUtil.checkArgument(Boolean.TRUE.equals(verifyCode), () -> new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode()));
        } else {
            if (ApiBusinessTypeEnum.API_LIGHT.name().equals(userTradBusType.getBusineType())) {
                ConfirmBindCardReq confirmBindCardReq = new ConfirmBindCardReq();
                confirmBindCardReq.setTransSerial(bindCard.getTransSerial());
                confirmBindCardReq.setVerifySerial(bindCard.getVerifySerial());
                confirmBindCardReq.setVerifyToken(bindCard.getVerifyToken());
                confirmBindCardReq.setVerifyValue(request.getVerifyCode());
                ConfirmBindCardResp confirmBindCardResp = bindCardFeignClient.confirmBindCard(confirmBindCardReq);
                logger.info("轻资产签约验证->用户id:{} 卡号:{} ", bindCard.getUid(), request.getBankCard());
                if (confirmBindCardResp == null || !TransStatus.SUCCESS.name().equals(confirmBindCardResp.getTransStatus())) {
                    logger.warn("轻资产签约验证失败:{}", JSON.toJSON(confirmBindCardResp));
                    String errMsg = StringUtils.defaultString((confirmBindCardResp == null) ? "" : confirmBindCardResp.getMessage(),
                            ChannelBusinessErrorEnum.SINGING_ERROR.getMsg());
                    throw new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), errMsg);
                }
                cardId = confirmBindCardResp.getCardId();
            }else{
                ResumeBindDebitCardReq resumeBindDebitCardReq = new ResumeBindDebitCardReq();
                resumeBindDebitCardReq.setUid(userInfo.getUid());
                resumeBindDebitCardReq.setRequestSource(userInfo.getChannel());
                resumeBindDebitCardReq.setSeqNo(vcode.getSeqNo());
                resumeBindDebitCardReq.setVcode(request.getVerifyCode());
                ResumeBindDebitCardResp resumeBindDebitCardResp;
                try {
                    resumeBindDebitCardResp = signDebitCardFeignClient.resumeBindDebitCard(resumeBindDebitCardReq);
                    if (resumeBindDebitCardResp == null || SignCardResultCode.SUCCESS != resumeBindDebitCardResp.getStatus()) {
                        logger.info("cardSigning->用户ID:{} 卡签约失败..", userInfo.getUid());
                        String errMsg = StringUtils.defaultString(
                                (resumeBindDebitCardResp == null) ? "" : resumeBindDebitCardResp.getMessage(),
                                ChannelBusinessErrorEnum.SINGING_ERROR.getMsg());
                        throw new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(), errMsg);
                    }
                } catch (HttpClientException hce) {
                    logger.error("验卡异常", hce);
                    throw new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(), "服务繁忙,请稍后再试");
                }
                cardId=resumeBindDebitCardResp.getCardId();
            }
        }

        if (bindCard == null) {
        	BindCard binPer = bindCardWrapMapper
        			.findOneByChanAndCidAndBankCnOrderByIdAsc(userInfo.getCuid(), userInfo.getChannel(), request.getBankCard());
        	bindCard = new BindCard();
        	bindCard.setSerial(vcode.getSeqNo());
        	bindCard.setChannel(userInfo.getChannel());
        	bindCard.setCuid(userInfo.getCuid());
        	bindCard.setUid(userInfo.getUid());
        	bindCard.setIdNo(request.getCertificateNo());
        	bindCard.setMobile(request.getMobile());
        	bindCard.setName(request.getName());
        	bindCard.setBankCardNo(request.getBankCard());
        	if (binPer != null) {//// 借款提交不会传 BankCode 取历史第一条
        		bindCard.setBankCode(binPer.getBankCardNo());
        	}
        	bindCard.setCardId(cardId);
        	bindCard.setCardType(CardType.DEBIT.name());
        	bindCard.setSignStatus(CardSignStatusEnum.Y.name());
        	bindCard.setSignNum(1);
    		bindCard.setAssetBank(lendRouteOutBo.getAssetBank());
    		bindCard.setCreatedAt(new Date());bindCard.setUpdatedAt(bindCard.getCreatedAt());
    		logger.info("开始插入绑卡记录：{}", JSON.toJSON(bindCard));
    		bindCardLocalService.insertSelective(bindCard);
        } else {
        	bindCard.setCardId(cardId);
        	bindCard.setSignNum(bindCard.getSignNum()+1);
        	bindCard.setUpdatedAt(new Date());
        	bindCardLocalService.updateByPrimaryKeySelective(bindCard);
        }

        //签约成功以后获取资方签约次数判断是否需要走多次签约
        List<Map<String, String>> channelcoreBindcardSignNum = configs.getChannelcoreBindcardSignNum();
        BindCard finalBindCard = bindCard;
        Optional<Map<String, String>> optional = channelcoreBindcardSignNum.stream().filter(assetBank -> assetBank.get("assetBank").equals(finalBindCard.getAssetBank())).findFirst();
        if (optional.isPresent()) {
            Map<String, String> assetBankNum = optional.get();
            //配置了资方签约次数并且签约次数小于资方需要签约次数抛需要重新签约的异常
            if (StringUtils.isNotBlank(assetBankNum.get("signNum")) && bindCard.getSignNum() < Integer.parseInt(assetBankNum.get("signNum"))) {
                throw new ServiceException(ChannelBusinessErrorEnum.LEND_NEED_VCODE.getCode(), ChannelBusinessErrorEnum.LEND_NEED_VCODE.getMsg());
            }
        }

        //最后更新签约状态
        bindCard.setSignStatus(CardSignStatusEnum.Y.name());
        bindCard.setUpdatedAt(new Date());
        bindCardLocalService.updateByPrimaryKeySelective(bindCard);
    }



    private DefaultResponseBody lendSubmitHandle(LendSubmitRequest request){
        UserInfo userInfo = (UserInfo) HttpReqContextLocal.getArgs().get(CONTEXT_USERINFO);
        // 执行校验并埋点
        lendTrackingService.tracking(request, this::verify,
                LendBizActionCode.TRADE_APILEND_LEND_CHECK,userInfo.getUid(),userInfo.getChannel(),request.getLoanLifeToken());

        //执行试算
        String channel = HttpReqContextLocal.getChannel();
        if (SystemChannel.contain(channel)) {
            return lendHandlerService.lendSubmit(request);
        }
        final boolean concurrentGray = configsUtil.commonInGray(CommonGraySwitch.LEND_SUBMIT_CONCURRENCY, channel, request.getThirdOrderNo());
        if (concurrentGray) {
            return this.handleLendSubmitConcurrency(request);
        } else {
            return this.handleLendSubmit(request);
        }
    }

    /**
     * 借款提交-并发控制
     * @param request
     * @return
     */
    public DefaultResponseBody handleLendSubmitConcurrency(LendSubmitRequest request) {
        String channel = HttpReqContextLocal.getChannel();
        String key = "CC:BF:lendSubmit:" + request.getThirdOrderNo() + channel;
        try {
            boolean tryLock = distributedLock.tryLock(key, 3000, 120000);
            if (!tryLock) {
                logger.info("{} get lock failed : ", key);
                throw new ServiceException("获取分布式锁失败");
            }
            logger.info("######借款提交:" + key);
            this.verifyParameter(request);
            return this.handleLendSubmit(request);
        } catch (InterruptedException e) {
            logger.error("处理发生错误:lendSubmit:" + key, e);
            throw new ServiceException("lendSubmit并发中断异常");
        } catch (Exception e) {
            logger.error("处理发生错误:access:" + key, e);
            throw e;
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 借款提交-老流程
     * @param request
     * @return
     */
    public DefaultResponseBody handleLendSubmit(LendSubmitRequest request) {
        String channel = HttpReqContextLocal.getChannel();
        UserInfo userInfo = (UserInfo) HttpReqContextLocal.getArgs().get(CONTEXT_USERINFO);


        BizContext bizContext = BizContext.builder()
                .userInfo(userInfo)
                .lendSubmitRequest(request)
                .build();

        // 借款路由并埋点
        LendRouteOutBo lendRouteOutBo = lendTrackingService.tracking(bizContext,this::lendRoute,
                LendBizActionCode.TRADE_APILEND_LEND_ROUTE,userInfo.getUid(),channel,request.getLoanLifeToken());

        // 绑卡
        BindCard bindCard = bindCard(bizContext);

        try {
            LendSubmitInBo lendSubmitReq = LendSubmitInBo.builder()
                    .name(userInfo.getName())
                    .channel(channel)
                    .serial(request.getThirdOrderNo())
                    .cardNo(request.getBankCard())
                    .mobile(userInfo.getMobile())
                    .principal(request.getAmount())
                    .stage(request.getStage())
                    .uid(userInfo.getUid())
                    .cuid(userInfo.getCuid())
                    .lendPurpose(request.getLoanPurpose())
                    .extInfo(request.getExtInfo())
                    .originRequest(request.getOriginRequest())
                    .bankArea(request.getBankArea())
                    .loanLifeToken(request.getLoanLifeToken())
                    .build();
            //由于le提交轻资产订单借款用途是透传，所以临时指定洋钱罐为数字
            if(ApiBusinessTypeEnum.API_LIGHT.name().equals(lendRouteOutBo.getLendAccountType())){
                lendSubmitReq.setLendPurpose("1");
            }
            String orderNo = lendSubmitServiceImpl.lendSubmit(lendSubmitReq,lendRouteOutBo,bindCard);
            //将公共service响应放入threadLocal方便convert层取值
            HttpReqContextLocal.get().getArguments().put("serviceData", orderNo);
            return convertToDto(null);
        } catch (Exception e) {
            throw new ServiceException(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode()
                    , ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getMsg(),e);
        }
    }

    /**
     * 绑卡并埋点
     * @param bizContext
     * @return
     */
    private BindCard bindCard(BizContext bizContext){
        UserInfo userInfo = bizContext.getUserInfo();
        LendSubmitRequest request = bizContext.getLendSubmitRequest();
        LendRouteOutBo lendRouteOutBo = bizContext.getLendRouteOutBo();
        String channel =userInfo.getChannel();
        ////借款提交阻断
        if (request.isNeedVcode()) {
            BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(request.getUserId(), channel,
                    request.getBankCard(), lendRouteOutBo.getAssetBank());
            //////发送短信阻断
            do {
                ///当验证码不为空 跳出方法块
                if (StringUtils.isNotBlank(request.getVerifyCode())) {
                    continue;
                }
                if (bindCard != null && CardSignStatusEnum.Y.name().equals(bindCard.getSignStatus())) {
                    logger.info("此卡已签约, cardNo:{}",bindCard.getBankCardNo());
                    continue;
                }
                bizContext.setBindCard(bindCard);
                //绑卡发码并埋点
                lendTrackingService.tracking(bizContext, this::sendSignNote,
                        LendBizActionCode.TRADE_APILEND_LEND_CARDBIND,userInfo.getUid(),channel,request.getLoanLifeToken());
            } while (false);

            ///////短信验证
            do {
                if (StringUtils.isBlank(request.getVerifyCode())) {
                    break ;
                }
                //绑卡验码并埋点
                lendTrackingService.tracking(bizContext, this::verifyVcode,
                        LendBizActionCode.TRADE_APILEND_LEND_CARDSIGN,userInfo.getUid(),channel,request.getLoanLifeToken());
            } while (false);
        }

        //获取借款卡
        return queryBindCard(bizContext);

    }

    /**
     * 获取借款卡
     * @param bizContext
     * @return
     */
    private BindCard queryBindCard(BizContext bizContext){
        LendSubmitRequest request = bizContext.getLendSubmitRequest();
        LendRouteOutBo lendRouteOutBo = bizContext.getLendRouteOutBo();
        UserInfo userInfo = bizContext.getUserInfo();
        String channel =userInfo.getChannel();
        //最终确认借款卡先根据资方获取，如果资方没有获取，根据最新的获取，兼容最新的一张卡片未和其他资方绑定且未签约状态，此流程走不下去
        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(request.getUserId(), channel,
                request.getBankCard(), lendRouteOutBo.getAssetBank());
        if (bindCard == null) {
            bindCard = cardBasicService.queryByCuidAndChannelAndCardNo(request.getUserId(), channel, request.getBankCard());
        }

        if (bindCard == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode(), ChannelBusinessErrorEnum.CARD_NOT_BIND.getMsg());
        }
        if (!CardSignStatusEnum.Y.name().equals(bindCard.getSignStatus())) {
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_SIGN.getCode(), ChannelBusinessErrorEnum.CARD_NOT_SIGN.getMsg());
        }

        return bindCard;
    }

    /**
     * 借款路由
     * @param bizContext
     * @return
     */
    private LendRouteOutBo lendRoute(BizContext bizContext){
        LendSubmitRequest request = bizContext.getLendSubmitRequest();
        UserInfo userInfo = bizContext.getUserInfo();
        String channel = userInfo.getChannel();
        LendRouteOutBo lendRouteOutBo = null;
        UserTradBusineTypeOutBo userTradBusType = accountServiceImpl.routeTradBusType(UserTradBusineTypeInBo.builder()
                .uid(userInfo.getUid()).channel(channel).build());
        if (userTradBusType != null && ApiBusinessTypeEnum.API_LIGHT.name().equals(userTradBusType.getBusineType())) {
            lendRouteOutBo = lendBasicService.getLendRoute(userInfo.getUid(), channel, request.getAmount(), request.getStage()
                    , userTradBusType.getBusineType(),userTradBusType.getLightAssetChannel(), request.getCouponId(), null);
        } else
            lendRouteOutBo = lendBasicService.getLendRoute(userInfo.getUid(), channel, request.getAmount(),
                    request.getStage(), null , null, request.getCouponId(), request.getChooseEquityLend());
        //验证资方然后决定要不要调用借款提交
        if(lendRouteOutBo == null || StringUtils.isBlank(lendRouteOutBo.getAssetBank())){
            logger.info("用户未路由到资方 uid:{},channel:{}",userInfo.getUid(),userInfo.getChannel());
            throw new ServiceException(ChannelBusinessErrorEnum.USER_LEND_ROUTE_NOT_FIND.getCode()
                    , ChannelBusinessErrorEnum.USER_LEND_ROUTE_NOT_FIND.getMsg());
        }
        if ( !(request.getAmount() >= lendRouteOutBo.getMinLend() && request.getAmount() <= lendRouteOutBo.getAvailableLimit() &&
                request.getAmount() <= lendRouteOutBo.getMaxLend()) ) {
            String errStr = CharSequenceUtil.format("借款提交金额不合法,超出访问. 大于等于:{} 小于等于:{} 小于等于:{}", lendRouteOutBo.getMinLend(),
                    lendRouteOutBo.getAvailableLimit(),lendRouteOutBo.getMaxLend());
            logger.error(errStr);
            throw new ServiceException(ChannelBusinessErrorEnum.LIMIT_LESS.getCode(), "借款提交金额不合法");
        }
        bizContext.setLendRouteOutBo(lendRouteOutBo);
        bizContext.setUserTradBusineTypeOutBo(userTradBusType);
        return lendRouteOutBo;
    }

    @Override
    public void runException(LendSubmitRequest request, Exception exc) {
        logger.warn("借款提交异常，保存异常订单记录：",exc);
    	String channel = HttpReqContextLocal.getChannel();
    	Object contextUserinfo = HttpReqContextLocal.getArgs().get(CONTEXT_USERINFO);
    	if (contextUserinfo == null) {
    		String errStr = CharSequenceUtil.format("非法的请求,用户不存在! cid:{} , channel:{}", request.getUserId()
    				,channel);
    		logger.error(errStr);
    		return ;
    	}
    	LendOrder lendOrder = lendBasicService
    			.queryBySerialAndChannel(request.getThirdOrderNo(), channel);
    	if (lendOrder != null) {
    		if (LendOrderStatusEnum.SUBMIT_FAIL.name()
    				.equals(lendOrder.getLoanStatus())) {
    			lendOrder.setLoanStatus(LendOrderStatusEnum.SUBMIT_FAIL.name());
            	lendOrder.setMessage(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getMsg());
            	lendOrder.setUpdatedAt(new Date());
            	if (exc instanceof ServiceException) 
                	lendOrder.setMessage(((ServiceException)exc).getMessage());
            	if (exc instanceof BizException) 
                	lendOrder.setMessage(((BizException)exc).getMessage());
    		}
    	} else {
    		UserInfo userInfo = (UserInfo)contextUserinfo;
        	lendOrder = new LendOrder();
        	lendOrder.setUid(userInfo.getUid());
        	lendOrder.setChannel(channel);
        	lendOrder.setCuid(userInfo.getCuid());
        	lendOrder.setSerial(request.getThirdOrderNo());
        	lendOrder.setAmount(Long.valueOf(request.getAmount()));

        	lendOrder.setStage(request.getStage());
        	lendOrder.setPurpose(request.getLoanPurpose());
        	lendOrder.setLendDate(DateUtil.getNewDate());
        	lendOrder.setCreatedAt(new Date());lendOrder.setUpdatedAt(lendOrder.getCreatedAt());
        	lendOrder.setLoanStatus( LendOrderStatusEnum.SUBMIT_FAIL.name());
        	lendOrder.setMessage(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getMsg());
        	if (exc instanceof ServiceException) 
            	lendOrder.setMessage(((ServiceException)exc).getMessage());
        	if (exc instanceof BizException) 
            	lendOrder.setMessage(((BizException)exc).getMessage());
    	}
        lendOrder.setBankCardNo(request.getBankCard());
        lendOrder.setBankName(request.getBankName());
    	lendOrder.setMessage(subStr(lendOrder.getMessage()));///当心中台返回过长错误描述
    	lendBasicService.saveOrUpdateById(lendOrder);
    }
    
    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public DefaultResponseBody convertToDto(Object value) {
        return DefaultResponseBody.builder().result(RespChannelCoreCode.STATUS_S.getCode()).build();
    }

    private String subStr(String message) {
        if (StringUtils.isBlank(message) || message.length() <= 99) {
            return message;
        } else {
            return message.substring(0, 99);
        }
    }
}
