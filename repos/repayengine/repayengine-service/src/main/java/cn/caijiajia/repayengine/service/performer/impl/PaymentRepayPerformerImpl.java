package cn.caijiajia.repayengine.service.performer.impl;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.payment.common.constant.ShareCodeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.UserPayFormExtendParamKeys;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.common.req.PaymentCipherReq;
import cn.caijiajia.payment.common.req.PaymentResultReq;
import cn.caijiajia.payment.common.req.SearchLogForm;
import cn.caijiajia.payment.common.req.UserPayFormReq;
import cn.caijiajia.payment.common.req.UserPayReq;
import cn.caijiajia.payment.common.resp.MerchInfoResp;
import cn.caijiajia.payment.common.resp.PaymentResultResp;
import cn.caijiajia.payment.common.resp.TransLogResp;
import cn.caijiajia.payment.common.resp.UserPayResultResp;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.repayengine.client.feign.CardClient;
import cn.caijiajia.repayengine.client.feign.PaymentClient;
import cn.caijiajia.repayengine.client.feign.PersonasClient;
import cn.caijiajia.repayengine.client.resolver.PaymentEntityTypeResolver;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.constant.FunSwitchCode;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.UserRealInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.service.clearing.impl.ClearingServiceImpl;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.impl.function.RepayEngineFunctions;
import cn.caijiajia.repayengine.service.monitor.annotation.DeductResultMonitor;
import cn.caijiajia.repayengine.service.monitor.annotation.DeductSubmitMonitor;
import cn.caijiajia.repayengine.service.performer.IRepayPerformer;
import cn.caijiajia.repayengine.service.performer.util.PaymentPerformerUtils;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import cn.caijiajia.repayengine.util.*;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * payment处理扣款及扣款结果查询执行类
 *
 * @author liMingLiang
 * @date 2018/12/5
 */
@Slf4j
@Service("paymentRepayPerformer")
public class PaymentRepayPerformerImpl implements IRepayPerformer {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private CryptoUtils cryptoUtils;

    @Autowired
    private PersonasClient personasClient;

    @Autowired
    private PaymentClient paymentClient;

    @Autowired
    private CardClient cardClient;

    @Autowired
    private RepayEngineFunctions functions;

    @Autowired
    private ClearingServiceImpl clearingService;

    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private PaymentEntityTypeResolver paymentEntityTypeResolver;

    @Override
    @DeductSubmitMonitor
    public RepayQueryResult doRepay(BaseDeductBill deductBill) {
        // byUid灰度切换-v2接口
        boolean useV2 = configFunctions.grayPaymentDeductV2(deductBill.getUid());
        if (useV2) {
            return doRepayV2(deductBill);
        }

        // 原v1逻辑
        UserRealInfo userRealInfo = fetchUserInfo(deductBill.getUid());
        String bizCode = deductBill.getDeductBillExtInfo().getBizCode();
        if (StringUtils.isBlank(bizCode)) {
            bizCode = functions.getPaymentBizCode(deductBill.getDeductBillExtInfo(),
                    deductBill.getAssetBank());
        }
        List<Integer> shareAmountList = getShareAmounts(deductBill.getDeductBillExtInfo());

        Args.notBlack(bizCode, "bizCode");
        //翼支付添加authCode参数
        JSONObject extJson = new JSONObject();
        extJson.put(UserPayFormExtendParamKeys.USER_PAY_AUTH_CODE,deductBill.fetchExtInfo().getAuthCode());

        UserPayReq userPayReq = UserPayReq.builder()
                .uid(deductBill.getUid())
                .amount(deductBill.getDeductAmount())
                .bizCode(bizCode)
                .bizSerial(deductBill.getIncomeSerialNo())
                .cardNo(deductBill.getPayToolItem().getPayInstrumentNo())
                .cardType(CardType.DEBIT.name())
                .certificateNo(userRealInfo.getIdNo())
                .name(userRealInfo.getName())
                .transactionChannelSource(deductBill.fetchExtInfo().getRequestSource())
                .extend(extJson)
                .repayLifeToken(deductBill.fetchExtInfo().getBizSerial())
                .collaborativeEntity(deductBill.fetchExtInfo().getLoanSubject())
                .repayScene(deductBill.fetchExtInfo().getRepayWay() == null ? null : deductBill.fetchExtInfo().getRepayWay().name())
                .build();

        if (CollectionUtils.isNotEmpty(shareAmountList)) {
            userPayReq.setShareAmounts(shareAmountList);
        }
        if (BooleanUtils.isTrue(deductBill.fetchExtInfo().getMultiShare())) {
            List<ClearingBill> clearingBillList = clearingService.selectByRepaymentBill(deductBill.getRepaymentBillNo());
            if (CollectionUtils.isEmpty(clearingBillList)) {
                throw REExceptionUtils.newServerException(ErrorCode.MULTI_SHARE_ERROR, deductBill.getRepaymentBillNo());
            }
            userPayReq.setShareAmounts(null);
            userPayReq.setMulShareInfos(PaymentPerformerUtils.buildMulShareInfoList(clearingBillList));
        }
        //新增支付宝代扣参数，2022年05月17日14:23:57  by wqw
        if(PayType.ALIPAY_API == deductBill.getPayType()){
            userPayReq.setCardNo(null);
            userPayReq.setCardType(null);
            userPayReq.setDesignatedChannelEnum(ThirdPartyChannel.ALIPAY_API);
        }
        handlerForNotFullWithDeduct(deductBill, userPayReq);

        PaymentCipherReq paymentCipherReq = new PaymentCipherReq();
        REUtils.transMap2Bean(cryptoUtils.encryptBody(JSONObject.parseObject(JSONObject.toJSONString(userPayReq)), bizCode), paymentCipherReq);
        paymentCipherReq.setBizCode(bizCode);
        PaymentResultResp resp;
        if (deductBill.fetchExtInfo().getRepayWay() == RepayWay.AUTO_DEDUCT && configFunctions.isSwitchOn(FunSwitchCode.PAYMENT_ASYNC_REPAY)) {
            resp = paymentClient.asyncUserPay(paymentCipherReq);
        } else {
            resp = paymentClient.userPay(paymentCipherReq);
        }
        return PaymentPerformerUtils.buildRepayQueryResult(deductBill, resp);
    }

    /**
     * 使用v2接口进行扣款
     *
     * @param deductBill 扣款单
     * @return 扣款结果
     */
    public RepayQueryResult doRepayV2(BaseDeductBill deductBill) {
        UserRealInfo userRealInfo = fetchUserInfo(deductBill.getUid());
        String bizCode = deductBill.getDeductBillExtInfo().getBizCode();
        if (StringUtils.isBlank(bizCode)) {
            bizCode = functions.getPaymentBizCode(deductBill.getDeductBillExtInfo(),
                    deductBill.getAssetBank());
        }
        Args.notBlack(bizCode, "bizCode");
        //翼支付添加authCode参数
        JSONObject extJson = new JSONObject();
        extJson.put(UserPayFormExtendParamKeys.USER_PAY_AUTH_CODE,deductBill.fetchExtInfo().getAuthCode());

        // 构建UserPayFormReq,不需要加密
        UserPayFormReq userPayFormReq = new UserPayFormReq();
        userPayFormReq.setUid(deductBill.getUid());
        userPayFormReq.setAmount(deductBill.getDeductAmount());
        userPayFormReq.setBizCode(bizCode);
        userPayFormReq.setBizSerial(deductBill.getIncomeSerialNo());
        userPayFormReq.setCardNo(deductBill.getPayToolItem().getPayInstrumentNo());
        userPayFormReq.setCardType(cn.caijiajia.payment.common.constant.CardTypeEnum.DEBIT);
        userPayFormReq.setCertificateNo(userRealInfo.getIdNo());
        userPayFormReq.setName(userRealInfo.getName());
        userPayFormReq.setCertificateType(cn.caijiajia.payment.common.enums.CertificateType.ID_CARD);
        userPayFormReq.setCollaborativeEntity(deductBill.fetchExtInfo().getLoanSubject());
        userPayFormReq.setTransactionChannelSource(deductBill.fetchExtInfo().getRequestSource());
        userPayFormReq.setRepayLifeToken(deductBill.fetchExtInfo().getBizSerial());
        userPayFormReq.setExtend(extJson);
        userPayFormReq.setRepayScene(deductBill.fetchExtInfo().getRepayWay() == null ? null : deductBill.fetchExtInfo().getRepayWay().name());


        // 处理分账信息
        if (BooleanUtils.isTrue(deductBill.fetchExtInfo().getMultiShare())) {
            List<ClearingBill> clearingBillList = clearingService.selectByRepaymentBill(deductBill.getRepaymentBillNo());
            if (CollectionUtils.isEmpty(clearingBillList)) {
                throw REExceptionUtils.newServerException(ErrorCode.MULTI_SHARE_ERROR, deductBill.getRepaymentBillNo());
            }
            userPayFormReq.setMulShareInfos(PaymentPerformerUtils.buildMulShareInfoList(clearingBillList));
        }

        // 支付宝代扣参数处理
        if (PayType.ALIPAY_API == deductBill.getPayType()) {
            userPayFormReq.setCardNo(null);
            userPayFormReq.setCardType(null);
            userPayFormReq.setDesignatedChannelEnum(ThirdPartyChannel.ALIPAY_API);
        }
        // Payment 主体由统一解析器确定，避免支付与查询规则不一致。
        userPayFormReq.setEntityTypeEnum(paymentEntityTypeResolver.resolveEntityType(deductBill));

        // 根据还款方式选择同步或异步接口
        UserPayResultResp resp;
        if (deductBill.fetchExtInfo().getRepayWay() == RepayWay.AUTO_DEDUCT && configFunctions.isSwitchOn(FunSwitchCode.PAYMENT_ASYNC_REPAY)) {
            // 异步扣款,返回UserPayResultResp
            resp = paymentClient.asyncUserPayV2(userPayFormReq);
        } else {
            // 同步扣款,返回UserPayResultResp
            resp = paymentClient.userPayV2(userPayFormReq);
        }
        // 统一使用buildRepayQueryResultFromUserPayResult处理UserPayResultResp响应
        return buildRepayQueryResultFromUserPayResult(deductBill, resp);
    }

    /**
     * 从UserPayResultResp构建RepayQueryResult
     *
     * @param deductBill 扣款单
     * @param resp UserPayResultResp
     * @return RepayQueryResult
     */
    private RepayQueryResult buildRepayQueryResultFromUserPayResult(BaseDeductBill deductBill, UserPayResultResp resp) {
        RepayQueryResult repayResult = new RepayQueryResult();
        repayResult.setResult(getResult(resp.getTransResultStatus()));
        repayResult.setSuccessAmount(getSuccessAmount(deductBill, repayResult.getResult()));
        repayResult.fetchExtInfo().setMessage(resp.getMessage());
        repayResult.fetchExtInfo().setThirdPartySerial(resp.getMerchSerial());
        repayResult.fetchExtInfo().setMerchSerial(resp.getMerchSerial());
        repayResult.fetchExtInfo().setMerchId(resp.getMerchId());
        repayResult.fetchExtInfo().setTransChannelApplyTime(resp.getExtend() != null ? resp.getExtend().getDate("transChannelApplyTime") : null);
        repayResult.fetchExtInfo().setTransChannelFinalTime(resp.getExtend() != null ? resp.getExtend().getDate("transChannelFinalTime") : null);
        repayResult.fetchExtInfo().setSettlementSerial(resp.getExtend() != null ? resp.getExtend().getString("bankTransSerial") : null);

        repayResult.fetchExtInfo().setCode(resp.getHbCode() != null ? resp.getHbCode().toString() : null);
        if (resp.getMerchInfoResp() != null && CollectionUtils.isNotEmpty(resp.getMerchInfoResp().getShareMerchShareList())) {
            repayResult.fetchExtInfo().setShareMerchSubjectList(resp.getMerchInfoResp().getShareMerchShareList().stream()
                    .filter(item -> StringUtils.isNotBlank(item.getMerchantSubject()))
                    .map(MerchInfoResp.ShareMerchShare::getMerchantSubject).collect(Collectors.toList()));
        }
        if (CollectionUtils.isNotEmpty(resp.getChannels())) {
            repayResult.fetchExtInfo().setRepayChannel(resp.getChannels().get(0));
        }
        if (RepayQueryResult.RepayResult.SUCCESS == repayResult.getResult() && StringUtils.isBlank(repayResult.fetchExtInfo().getRepayChannel())) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_PAYMENT_CHANNEL_INTERCEPT, "payment");
        }
        return repayResult;
    }

    private int getSuccessAmount(BaseDeductBill deductBill, RepayQueryResult.RepayResult repayResult) {
        if (repayResult == RepayQueryResult.RepayResult.SUCCESS) {
            return  deductBill.getDeductAmount();
        }
        return 0;
    }


    private RepayQueryResult.RepayResult getResult(String result) {
        if (RepayQueryResult.RepayResult.SUCCESS.name().equals(result)) {
            return RepayQueryResult.RepayResult.SUCCESS;
        }
        if (RepayQueryResult.RepayResult.FAILED.name().equals(result)) {
            return RepayQueryResult.RepayResult.FAILED;
        }
        return RepayQueryResult.RepayResult.UNKNOWN;
    }


    /**
     * 非足额代扣时次数+1 扣款入参增加最小金额
     */
    private void handlerForNotFullWithDeduct(BaseDeductBill deductBill, UserPayReq userPayReq) {
        DeductBillExtInfo deductBillExtInfo = deductBill.getDeductBillExtInfo();
        if (BooleanUtils.isTrue(deductBillExtInfo.getNotFullWithHold())) {
            setMinDeductAmountForPayment(deductBillExtInfo, userPayReq);
        }
    }

    /**
     * 非足额代扣的时，增加最小金额
     */
    private void setMinDeductAmountForPayment(DeductBillExtInfo deductBillExtInfo, UserPayReq userPayReq) {
        userPayReq.setMinDeductAmount(deductBillExtInfo.getMinDeductionAmount());
    }

    /**
     * 获取三方分账资方应得金额
     */
    private List<Integer> getShareAmounts(DeductBillExtInfo extInfo) {
        if (extInfo != null && extInfo.getShareAmount() != null && extInfo.getShareAmount() > 0) {
            return Lists.newArrayList(extInfo.getShareAmount());
        }
        return Lists.newArrayList();
    }

    @Override
    @DeductResultMonitor
    public RepayQueryResult doQuery(BaseDeductBill deductBill) {
        // byUid灰度切换-v2接口
        boolean useV2 = configFunctions.grayPaymentDeductV2(deductBill.getUid());
        if (useV2) {
            return doQueryV2(deductBill);
        }

        // 原v1逻辑
        PaymentResultResp resp = paymentClient.getPaymentResult(PaymentResultReq.builder()
                .bizSerial(deductBill.getIncomeSerialNo())
                .build());
        return PaymentPerformerUtils.buildRepayQueryResult(deductBill, resp);
    }

    /**
     * 使用v2接口查询扣款结果
     *
     * @param deductBill 扣款单
     * @return 查询结果
     */
    public RepayQueryResult doQueryV2(BaseDeductBill deductBill) {
        SearchLogForm searchLogForm = new SearchLogForm();
        searchLogForm.setBizSerial(deductBill.getIncomeSerialNo());
        searchLogForm.setTransType(TransType.USER_PAY);
        // 查询与扣款共用主体解析器，确保查询同一张 Payment 交易表。
        searchLogForm.setEntityTypeEnum(paymentEntityTypeResolver.resolveEntityType(deductBill));
        TransLogResp resp = paymentClient.searchLogV2(searchLogForm);
        return buildRepayQueryResultFromTransLogResp(deductBill, resp);
    }

    /**
     * 从TransLogResp构建RepayQueryResult
     *
     * @param deductBill 扣款单
     * @param resp TransLogResp
     * @return RepayQueryResult
     */
    private RepayQueryResult buildRepayQueryResultFromTransLogResp(BaseDeductBill deductBill, TransLogResp resp) {
        RepayQueryResult repayResult = new RepayQueryResult();
        repayResult.setResult(getResult(resp.getResult()));
        repayResult.setSuccessAmount(getSuccessAmount(deductBill, repayResult.getResult()));
        repayResult.fetchExtInfo().setMessage(resp.getMessage());
        repayResult.fetchExtInfo().setThirdPartySerial(resp.getMerchSerial());
        repayResult.fetchExtInfo().setMerchSerial(resp.getMerchSerial());
        repayResult.fetchExtInfo().setMerchId(resp.getMerchId());
        repayResult.fetchExtInfo().setTransChannelApplyTime(resp.getExtend() != null ? resp.getExtend().getDate("transChannelApplyTime") : null);
        repayResult.fetchExtInfo().setTransChannelFinalTime(resp.getExtend() != null ? resp.getExtend().getDate("transChannelFinalTime") : null);
        repayResult.fetchExtInfo().setSettlementSerial(resp.getExtend() != null ? resp.getExtend().getString("bankTransSerial") : null);

        repayResult.fetchExtInfo().setCode(resp.getHbCode() != null ? resp.getHbCode().toString() : null);
        if (resp.getMerchInfoResp() != null && CollectionUtils.isNotEmpty(resp.getMerchInfoResp().getShareMerchShareList())) {
            repayResult.fetchExtInfo().setShareMerchSubjectList(resp.getMerchInfoResp().getShareMerchShareList().stream()
                    .filter(item -> StringUtils.isNotBlank(item.getMerchantSubject()))
                    .map(MerchInfoResp.ShareMerchShare::getMerchantSubject).collect(Collectors.toList()));
        }
        if (CollectionUtils.isNotEmpty(resp.getChannels())) {
            repayResult.fetchExtInfo().setRepayChannel(resp.getChannels().get(0));
        }
        if (RepayQueryResult.RepayResult.SUCCESS == repayResult.getResult() && StringUtils.isBlank(repayResult.fetchExtInfo().getRepayChannel())) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_PAYMENT_CHANNEL_INTERCEPT, "payment");
        }
        return repayResult;
    }




    /**
     * 根据系统已有的记录，获取用户身份证号，真实姓名，手机号
     */
    private UserRealInfo fetchUserInfo(String uid) {
        UserRealInfo info = new UserRealInfo();
        info.setUid(uid);
        cn.caijiajia.card.common.resp.UserRealInfo userRealInfo = cardClient.getUserRealInfo(uid);
        if (userRealInfo != null) {
            info.setIdNo(userRealInfo.getCertificateNo());
            info.setName(userRealInfo.getUname());
        } else {
            UserApplyInfoResp userApplyInfoByUid = personasClient.getUserApplyInfoByUid(uid);
            info.setIdNo(userApplyInfoByUid.getIdentificationNo());
            info.setName(userApplyInfoByUid.getName());
        }
        return info;
    }
}
