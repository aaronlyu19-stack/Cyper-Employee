package cn.caijiajia.channelcore.difference.jingdong.conver.lend;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.conver.JingdongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRepaymentPlan;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.credit.JingdongQueryCreditInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.lend.JingdongLendSubmitRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.lend.JingdongLendSubmitResponse;
import cn.caijiajia.channelcore.difference.jingdong.enums.JingdongLoanPurposeEnum;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.difference.jingdong.service.JingDongQueryCreditInfoServiceImpl;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CertificateType;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@HttpHandlerConvertor(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "lendSubmit")
public class JingdongLendSubmitConvert extends JingdongGroovyHttpConvertor {
    @Autowired
    private Validator validator;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ICreditQueryService creditQueryService;
    @Autowired
    private IBindCardService bindCardServiceImpl;
    @Autowired
    private ApiLendPurposeDictService apiLendPurposeDictService;
    @Resource
    private ILendQueryService lendQueryService;
    @Autowired
    private JingDongQueryCreditInfoServiceImpl jingDongQueryCreditInfoService;
    @Autowired
    private LendTrackingService lendTrackingService;
    @Override
    public Request convertorToRequest(Object obj) {
        JingdongLendSubmitRequest jingdongLendSubmitRequest = JSON
                .parseObject(obj.toString(), JingdongLendSubmitRequest.class);
        ValidateUtil.validate(jingdongLendSubmitRequest);
        // 补充联系人信息
        enhanceContactInfo(jingdongLendSubmitRequest);
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(jingdongLendSubmitRequest.getApplyNo(), channel);
        if (ua == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
                Optional.ofNullable(ua).map(UserApply::getUid).orElse(""));
        /////渠道方要求幂等
        LendOrder lendOrder = lendBasicService
                .queryBySerialAndChannel(jingdongLendSubmitRequest.getPaymentNo(), channel);
        if (lendOrder != null) {
            String loanStatus = lendOrder.getLoanStatus();
            JingdongLendSubmitResponse response;
            String result = null;
            do {
                if (loanStatus.equals("CREATED")||loanStatus.equals("PROCESSING")) {
                    result = RespChannelCoreCode.STATUS_P.getCode();
                } else if (loanStatus.equals("LEND_SUCCESS") || loanStatus.equals("PAY_OFF")) {
                    result = RespChannelCoreCode.STATUS_S.getCode();
                } else {
                    result = RespChannelCoreCode.STATUS_F.getCode();
                }
                response = queryLendSubmit(result, lendOrder);

            } while (false);
            throw new TerminationException(response);
        }

        //贷中绑卡并且保存批扣协议号
        BindCardInBo bindCard = BindCardInBo.builder().cardType(CardType.DEBIT.name())
                .uid(ua.getUid()).name(jingdongLendSubmitRequest.getBankCardInfo().getUsername()).cardNo(jingdongLendSubmitRequest.getBankCardInfo().getCardNo())
                .cuid(ua.getCuid()).serial(jingdongLendSubmitRequest.getPaymentNo())
                .certificateNo(jingdongLendSubmitRequest.getBankCardInfo().getCertificateNo()).mobile(jingdongLendSubmitRequest.getBankCardInfo().getUserTel())
                .certificateType(CertificateType.ID_CARD.name()).channel(channel)
                .agreementNo(jingdongLendSubmitRequest.getBankCardInfo().getAgreementNo()).thirdPartyChannel(ThirdPartyChannel.WYZXPAY)
                .build();

        //绑卡同步协议号并埋点
        lendTrackingService.tracking(bindCard,bindCardServiceImpl::idempCompelBindCard, LendBizActionCode.TRADE_APILEND_LEND_CARDBIND,ua.getUid(),ua.getChannel(),null);

        JSONObject extInfoObj = new JSONObject();
        extInfoObj.put("bankCardInfo", jingdongLendSubmitRequest.getBankCardInfo());
        HttpReqContextLocal.get().getArguments().put("jingdongLendSubmitRequest", jingdongLendSubmitRequest);
        LendSubmitRequest lendSubmitRequest = new LendSubmitRequest();
        lendSubmitRequest.setUserId(ua.getCuid());
        lendSubmitRequest.setThirdOrderNo(jingdongLendSubmitRequest.getPaymentNo());
        lendSubmitRequest.setProductId(channelParam.getString("productId"));
        lendSubmitRequest.setAmount(jingdongLendSubmitRequest.getPaymentAmount());
        lendSubmitRequest.setStage(Integer.valueOf(jingdongLendSubmitRequest.getLoanPeriod()));
        lendSubmitRequest.setTermUnit(2);
        lendSubmitRequest.setLoanPurpose(
                apiLendPurposeDictService.apiLendPurpose(JingdongSystemConstant.RouteName_Code,
                        jingdongLendSubmitRequest.getCashUseWay(),
                        JingdongLoanPurposeEnum.valueOf(jingdongLendSubmitRequest.getCashUseWay()).getDesc()));
        lendSubmitRequest.setBankCard(jingdongLendSubmitRequest.getBankCardInfo().getCardNo());
        lendSubmitRequest.setExtInfo(extInfoObj.toJSONString());
        lendSubmitRequest.setOriginRequest(JSON.toJSONString(jingdongLendSubmitRequest));
        return lendSubmitRequest;
    }

    /**
     * 回调查询联系人信息
     * @param jingdongLendSubmitRequest 借款请求
     */
    private void enhanceContactInfo(JingdongLendSubmitRequest jingdongLendSubmitRequest) {
        String userId = jingdongLendSubmitRequest.getUserId();
        String applyNo = jingdongLendSubmitRequest.getApplyNo();
        logger.info("京东借钱回查联系人信息，userId[{}], applyNo[{}], jingdongLendSubmitRequest[{}]", userId, applyNo, jingdongLendSubmitRequest);
        // 是否需要贷中进件
        boolean needEnhanceContactInfoFlag = needEnhanceContactInfo(jingdongLendSubmitRequest);
        if (!needEnhanceContactInfoFlag) {
            logger.info("JDJQ dont need enhance info，userId[{}], applyNo[{}], jingdongLendSubmitRequest[{}]", userId, applyNo, jingdongLendSubmitRequest);
            return;
        }
        // 回调查询联系人信息
        JingdongQueryCreditInfo jingdongQueryCreditInfo = jingDongQueryCreditInfoService.queryCreditInfo(userId, applyNo);
        jingdongLendSubmitRequest.getUserInfo().setEmergList(jingdongQueryCreditInfo.getEmergList());

    }

    /**
     * 是否需要贷中进件
     * @param jingdongLendSubmitRequest jingdongLendSubmitRequest
     * @return boolean
     */
    public static boolean needEnhanceContactInfo(JingdongLendSubmitRequest jingdongLendSubmitRequest) {
        JingdongLendSubmitRequest.UserInfo userInfo = jingdongLendSubmitRequest.getUserInfo();
        if (userInfo == null) {
            return false;
        }
        String profession = userInfo.getProfession();
        String marriage = userInfo.getMarriage();
        String education = userInfo.getEducation();
        String unitName = userInfo.getUnitName();
        String homeAddressArea = userInfo.getHomeAddressArea();
        String homeAddressCity = userInfo.getHomeAddressCity();
        String homeAddressProvince = userInfo.getHomeAddressProvince();
        String homeAddressCountry = userInfo.getHomeAddressCountry();
        String homeAddressDetail = userInfo.getHomeAddressDetail();
        boolean allBlank = StringUtils.isAllBlank(profession, marriage, education, unitName, homeAddressArea, homeAddressCity, homeAddressProvince, homeAddressCountry, homeAddressDetail) && CollectionUtils.isEmpty(userInfo.getEmergList());
        return !allBlank;
    }

    @Override
    public Response convertToDto(Object obj) {
        JingdongLendSubmitRequest jingdongLendSubmitRequest = (JingdongLendSubmitRequest) HttpReqContextLocal.getArgs().get("jingdongLendSubmitRequest");
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(jingdongLendSubmitRequest.getApplyNo(), HttpReqContextLocal.getChannel());
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(ua.getUid(), ua.getChannel());
        JingdongLendSubmitResponse.JingdongLendSubmitResponseBuilder builder = JingdongLendSubmitResponse.builder();
        builder.paymentNo(jingdongLendSubmitRequest.getPaymentNo());
        builder.applyNo(queryCreditResponse.getApplyNo());
        builder.paymentAmount(jingdongLendSubmitRequest.getPaymentAmount());
        builder.loanTotalAmount(queryCreditResponse.getLimit());
        builder.loanSurplusAmount(queryCreditResponse.getMaxAmount());
        builder.paymentStatus("PROCESSING");
        JingdongLendSubmitResponse jingdongLendSubmitResponse= builder.build();
        jingdongLendSubmitResponse.setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        jingdongLendSubmitResponse.setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());
        return jingdongLendSubmitResponse;
    }

    private JingdongLendSubmitResponse queryLendSubmit(String result, LendOrder lendOrder) {
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(lendOrder.getUid(), lendOrder.getChannel());
        JingdongLendSubmitResponse.JingdongLendSubmitResponseBuilder builder = JingdongLendSubmitResponse.builder();
        builder.paymentNo(lendOrder.getSerial());
        builder.applyNo(queryCreditResponse.getApplyNo());
        builder.paymentAmount(lendOrder.getAmount().intValue());
        builder.loanTotalAmount(queryCreditResponse.getLimit());
        builder.loanSurplusAmount(queryCreditResponse.getMaxAmount());
        if (result.equals(RespChannelCoreCode.STATUS_P.getCode())) {
            builder.paymentStatus("PROCESSING");
        } else if (result.equals(RespChannelCoreCode.STATUS_F.getCode())) {
            builder.paymentStatus("FAILURE");
        } else {
            builder.paymentStatus("SUCCESS");
            builder.mhtPaymentNo(lendOrder.getOrderNo());
            builder.paymentTime(Optional.ofNullable(lendOrder.getLentTime()).map(DateUtil::convertSimpleTimeString).orElse(null));
            //解析还款计划
            LendQueryReq lendQueryReq = new LendQueryReq();
            lendQueryReq.setUid(lendOrder.getUid());
            lendQueryReq.setOrderNo(lendOrder.getOrderNo());
            OrdersInfo ordersInfo = lendQueryService.lendQuery(lendQueryReq);
            List<JingdongRepaymentPlan> planslist = new ArrayList<>();
            builder.repaymentPlanList(planslist);
            for (OrdersInfo.PlanInfo planResp : ordersInfo.getPlanInfoList()) {
                planslist.add(JingdongRepaymentPlan.builder()
                        .paymentPeriod(String.valueOf(planResp.getStageNo()))
                        //第一期起息日为借款时间，第二期开始起息日为前一期的应还日期+1天
                        .interestStartTime(planResp.getStageNo() == 1 ? DateUtil.convertSimpleTimeString(new Date()) : DateUtil.convertSimpleTimeString(new Date(ordersInfo.getPlanInfoList().get(planResp.getStageNo() - 2).getRepaymentDate().getTime() + 86400000)))
                        .interestEndTime(DateUtil.convertSimpleTimeString(planResp.getRepaymentDate()))
                        .repaymentDate(DateUtil.convertSimpleTimeString(planResp.getRepaymentDate()))
                        .totalAmount(planResp.getAmount())
                        .principalAmount(planResp.getPrincipal())
                        .interestAmount(planResp.getFee())
                        .guaranteeAmt(planResp.getWarrantyFee())
                        .build());
            }
            final BigDecimal annualFeeRate = ordersInfo.getAnnualFeeRate();
            final BigDecimal capitalIRR = ordersInfo.getCapitalIRR();
            if (annualFeeRate != null && capitalIRR != null) {
                // 融担费率
                builder.guaranteeAnnualRate(String.format("%.6f", BigDecimal.valueOf(ordersInfo.getAnnualFeeRate().doubleValue() / 100).subtract(capitalIRR).doubleValue()));
                // 年化利率（单利）
                builder.annualRateSingle(String.format("%.6f", capitalIRR.doubleValue()));
            }
        }
        JingdongLendSubmitResponse jingdongLendSubmitResponse= builder.build();
        jingdongLendSubmitResponse.setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        jingdongLendSubmitResponse.setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());
        return jingdongLendSubmitResponse;
    }
}
