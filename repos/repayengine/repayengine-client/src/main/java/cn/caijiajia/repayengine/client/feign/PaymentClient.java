package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.payment.common.constant.ThirdAppPayBizTypeEnum;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.req.*;
import cn.caijiajia.payment.common.resp.MerchPayResultResp;
import cn.caijiajia.payment.common.resp.PaymentResultResp;
import cn.caijiajia.payment.common.resp.TransLogResp;
import cn.caijiajia.payment.common.resp.UserPayResultResp;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import cn.caijiajia.payment.feignclient.ThirdAppPayFeignClient;
import cn.caijiajia.repayengine.client.delegator.PaymentDelegator;
import cn.caijiajia.repayengine.client.resolver.PaymentEntityTypeResolver;
import cn.caijiajia.repayengine.client.wrapper.PaymenTransResultWrapper;
import cn.caijiajia.repayengine.client.wrapper.TransDetailWrapper;
import cn.caijiajia.repayengine.client.wrapper.WechatRefundWrapper;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.common.req.ThirdPayParamsReq;
import cn.caijiajia.repayengine.common.req.WeChatPayParamsReq;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.UserRealInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Sets;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.*;

/**
 * @author lizhenjie
 * @desc payment feign 调用
 * @date 2019-10-10 16:17
 */
@Service
public class PaymentClient {

    @Autowired
    private PaymentFeignClient paymentFeignClient;

    @Autowired
    private PaymentDelegator paymentDelegator;
    @Autowired
    private ThirdAppPayFeignClient thirdAppPayFeignClient;

    @Autowired
    private GrayApiConfigs grayApiConfigs;
    @Autowired
    private PaymentEntityTypeResolver paymentEntityTypeResolver;

    private ThreadLocal<DecimalFormat> decimalFormat = ThreadLocal.withInitial(() -> new DecimalFormat("0.00"));


    /**
     * 询问是否有渠道能扣满足该笔扣款「无加密」
     */
    public Map<String, Object> preUserPay(UserRealInfo user, Integer amount, String bizCode, String cardNo) {
        UserPayReq userPayReq = UserPayReq.builder()
                .uid(user.getUid())
                .amount(amount)
                .cardNo(cardNo)
                .certificateNo(user.getIdNo())
                .name(user.getName())
                .certificateType("ID_CARD")
                .cardType(CardType.DEBIT.toString())
                .bizCode(bizCode)
                .bizSerial(UUID.randomUUID().toString())
                .build();
        return paymentFeignClient.preUserPayNoEncryption(userPayReq);

    }

    /**
     * 查询支付、放款结果
     */
    public PaymentResultResp getPaymentResult(PaymentResultReq paymentResultReq) {
        Preconditions.checkNotNull(paymentResultReq.getBizSerial());
        return paymentFeignClient.getPaymentResult(paymentResultReq.getBizSerial());
    }

    /**
     * 查询代付结果
     */
    public TransLogResp searchLogV2(SearchLogForm searchLogReq){
        return paymentFeignClient.searchLogV2(searchLogReq);
    }
    /**
     * 用户支付－从用户卡中扣钱
     * 使用：cn.caijiajia.payment.common.req.UserPayReq
     */
    public PaymentResultResp userPay(PaymentCipherReq paymentCipherReq) {
        return paymentFeignClient.userPay(paymentCipherReq);
    }
    /**
     * 用户支付－从用户卡中扣钱
     * 使用：cn.caijiajia.payment.common.req.UserPayFormReq
     */
    public UserPayResultResp userPayV2(UserPayFormReq req) {
        return paymentFeignClient.userPayV2(req);
    }

    /**
     * 异步扣款
     * 使用：cn.caijiajia.payment.common.req.UserPayReq
     */
    public PaymentResultResp asyncUserPay(PaymentCipherReq paymentCipherReq) {
        return paymentFeignClient.asyncUserPay(paymentCipherReq);
    }
    /**
     * 异步扣款
     */
    public UserPayResultResp asyncUserPayV2(UserPayFormReq req) {
        return paymentFeignClient.asyncUserPayV2(req);
    }

    /**
     * 用户代付－给用户卡中打钱
     */
    public MerchPayResultResp merchPayV2(MerchPayFormReq merchPayFormReq){
        return paymentFeignClient.merchPayV2(merchPayFormReq);
    }

    /**
     * 生成流水号
     */
    public String queryChannelSerialNo(ThirdPartyChannel thirdPartyChannel, ThirdAppPayBizTypeEnum thirdAppPayBizType){
        return paymentFeignClient.queryChannelSerialNo(thirdPartyChannel, thirdAppPayBizType);
    }

    public PaymenTransResultWrapper weChatPayRefund(String originBizSerial, String bizSerial, Integer refundAmount, List<TransDetailWrapper> transDetail) {
        Map<String, Object> requestParams = new HashMap<>();
        requestParams.put("originBizSerial", originBizSerial);
        requestParams.put("bizSerial", bizSerial);
        requestParams.put("amount", String.valueOf(refundAmount));
        requestParams.put("transDetail", transDetail);
        WechatRefundWrapper wechatRefundWrapper = JSON.parseObject(JSON.toJSONString(requestParams) ,WechatRefundWrapper.class);
        return  paymentDelegator.weChatRefund(wechatRefundWrapper);
    }

    /**
     * 获取调起微信支付参数 vh300
     */
    public Map<String, String> getAppPayParamsV2(PayToolItem payTool, List<StagePlanItem> stagePlanItemList,String uid){
        WeChatPayParamsReq weChatPayParams = JSON.parseObject(payTool.fetchExtInfoMap().get(CommonConst.WECHAT_PARAMS) , WeChatPayParamsReq.class);
        //微信支付调用payment获取参数v2迁移v3 uid灰度,灰度全量后全部迁移至v3
        if(checkWeChatGrayByUid(uid)){
            return getAppPayParamsV3(weChatPayParams,payTool.getPayableAmount(), stagePlanItemList,uid);
        }
        ThirdPayParamsForm paramsForm = new ThirdPayParamsForm();
        paramsForm.setSubject(weChatPayParams.getSubject());//透传
        paramsForm.setBody(weChatPayParams.getBody());//透传
        paramsForm.setClientIp(weChatPayParams.getClientIp());//透传
        paramsForm.setTradeType(weChatPayParams.getTradeType());//透传 app or  小程序
        paramsForm.setOpenid(weChatPayParams.getOpenid());//透传
        /**
         * 还享花  1.上游传递、2 固定值 "ENJOY_FOCUS_LOAN", passbackParams内bizcode一致
         *
         * 打包还款  固定值  "THIRD_PAY_PACK", passbackParams内bizcode一致
         * 非打包  bankName  passbackParams内bizcode为固定值"WECHAT_PAY"
         * --------是否为打包还款是有上游传递到hbloandeal
         */
        paramsForm.setBizCode(weChatPayParams.getBizCode());//bizCode //透传
        paramsForm.setTotalAmount(getTotalAmount(payTool.getPayableAmount()));//总金额 元
        paramsForm.setPassbackParams(getPassbackParams(stagePlanItemList,uid));//uid planNoList，
        paramsForm.setTransDetail(getTransDetail(stagePlanItemList, weChatPayParams.isPacked()));//list   amount，packed，stagePlanNo，bizCode=bankName
        paramsForm.setThirdPayType("WeChat");//WeChat 固定值
        paramsForm.setBizType(ThirdAppPayBizTypeEnum.PAY.name());//固定值
        return thirdAppPayFeignClient.getAppPayParamsV2(paramsForm);
    }

    private String getTransDetail(List<StagePlanItem> stagePlanItemList, boolean packed) {
        List<JSONObject> detail = Lists.newArrayList();
        stagePlanItemList.forEach(item -> {
            JSONObject json = new JSONObject();
            json.put("amount",item.getAmount());
            json.put("bizCode",item.getAssetBank().name());
            json.put("packed",packed);
            json.put("stagePlanNo",item.getStagePlanNo());
            detail.add(json);
        });
        return JSON.toJSONString(detail);
    }


    private String getPassbackParams(List<StagePlanItem> stagePlanItemList, String uid) {
        Map<String,Object> map = Maps.newHashMap();
        map.put("uid",uid);
        if(CollectionUtils.isEmpty(stagePlanItemList)){
            return JSON.toJSONString(map);
        }
        Set<String> stagePlanSet = Sets.newHashSet();
        stagePlanItemList.forEach(item -> stagePlanSet.add(item.getStagePlanNo()));
        map.put("stagePlanList", Joiner.on(",").join(stagePlanSet));
        return JSON.toJSONString(map);
    }

    /**
     * 获取调起微信支付参数 ve320
     */
    public Map<String, String> getAppPayParamsV2EP(RepayApplyReq.PayTool payTool, RepayApplyBo repayApplyBo){
        WeChatPayParamsReq weChatPayParams = JSON.parseObject(payTool.fetchExtInfoMap().get(CommonConst.WECHAT_PARAMS) , WeChatPayParamsReq.class);
        //微信支付调用payment获取参数v2迁移v3 uid灰度,灰度全量后全部迁移至v3
        if(checkWeChatGrayByUid(repayApplyBo.getUid())){
            return getAppPayParamsV3(weChatPayParams,payTool.getPayAmount(), null,repayApplyBo.getUid());
        }

        ThirdPayParamsForm paramsForm = new ThirdPayParamsForm();
        paramsForm.setSubject(weChatPayParams.getSubject());//透传
        paramsForm.setBody(weChatPayParams.getBody());//透传
        paramsForm.setClientIp(weChatPayParams.getClientIp());//透传
        paramsForm.setTradeType(weChatPayParams.getTradeType());//透传 app or  小程序
        paramsForm.setOpenid(weChatPayParams.getOpenid());//透传
        /**
         * 还享花  1.上游传递、2 固定值 "ENJOY_FOCUS_LOAN", passbackParams内bizcode一致
         *
         * 打包还款  固定值  "THIRD_PAY_PACK", passbackParams内bizcode一致
         * 非打包  bankName  passbackParams内bizcode为固定值"WECHAT_PAY"
         * --------是否为打包还款是有上游传递到hbloandeal
         */
        paramsForm.setBizCode(weChatPayParams.getBizCode());//bizCode //透传

        paramsForm.setTotalAmount(getTotalAmount(payTool.getPayAmount()));//总金额 元
        paramsForm.setPassbackParams(getPassbackParams(repayApplyBo.getUid()));//uid，
        paramsForm.setThirdPayType("WeChat");//WeChat 固定值
        paramsForm.setBizType(ThirdAppPayBizTypeEnum.PAY.name());//固定值
        return thirdAppPayFeignClient.getAppPayParamsV2(paramsForm);
    }

    private String getPassbackParams(String uid) {
        Map<String,Object> map = Maps.newHashMap();
        map.put("uid",uid);
        return JSON.toJSONString(map);
    }

    private String getTotalAmount(Integer repayAmount) {
        return decimalFormat.get().format(repayAmount.doubleValue() / 100);
    }

    public Map<String, String> getAppPayParams(BaseDeductBill baseDeductBill, ThirdPayParamsReq thirdPayParamsReq,List<MulShareInfo> mulShareInfoList,List<StagePlanItem> stagePlanItemList){
        ThirdPayParamsForm paramsForm = new ThirdPayParamsForm();
        if(StringUtils.isBlank(baseDeductBill.getDeductBillNo())){
            baseDeductBill.setDeductBillNo(UUID.randomUUID().toString());
        }
        paramsForm.setBizSerial(baseDeductBill.getDeductBillNo());
        paramsForm.setThirdPayType(getThirdPayType(baseDeductBill.getPayType()));//
        paramsForm.setTransTypeEnum(TransType.USER_PAY);//固定值
        paramsForm.setBody(thirdPayParamsReq.getBody());//透传
        paramsForm.setClientIp(thirdPayParamsReq.getClientIp());//透传
        paramsForm.setSubject(thirdPayParamsReq.getSubject());//透传
        paramsForm.setBizCode(baseDeductBill.fetchExtInfo().getBizCode());//bizCode策略输出
        paramsForm.setTradeType(thirdPayParamsReq.getTradeType());//透传 app or  小程序
        paramsForm.setOpenid(thirdPayParamsReq.getOpenid());//透传
        paramsForm.setTransDetail(CollectionUtils.isEmpty(stagePlanItemList) ? null : getTransDetail(stagePlanItemList, thirdPayParamsReq.isPacked()));//list   amount，packed，stagePlanNo，bizCode=bankName
        paramsForm.setTotalAmount(getTotalAmount(baseDeductBill.getDeductAmount()));//总金额 元
        paramsForm.setPassbackParams(getPassbackParams(baseDeductBill.getUid()));//uid，
        paramsForm.setMulShareInfoList(mulShareInfoList);
        paramsForm.setCollaborativeEntity(baseDeductBill.fetchExtInfo().getLoanSubject());
        refreshEntityType(paramsForm,baseDeductBill);
        return thirdAppPayFeignClient.getAppPayParamsV3(paramsForm);
    }

    /**
     * 根据资金包和业务码设置 Payment 交易主体。
     *
     * @param paramsForm Payment 拉起支付参数
     * @param baseDeductBill 扣款单
     */
    private void refreshEntityType(ThirdPayParamsForm paramsForm, BaseDeductBill baseDeductBill) {
        // 统一解析 Payment 主体，确保拉起支付与扣款、查询使用同一套规则。
        paramsForm.setEntityTypeEnum(paymentEntityTypeResolver.resolveEntityType(baseDeductBill));
    }

    public Map<String, String> getAppPayParams(WeChatPayParamsReq weChatPayParams, DeductBill deductBill, List<StagePlanItem> stagePlanItemList, String uid){
        ThirdPayParamsForm paramsForm = new ThirdPayParamsForm();

        paramsForm.setBizSerial(deductBill.getDeductBillNo());
        paramsForm.setSubject(weChatPayParams.getSubject());//透传
        paramsForm.setBody(weChatPayParams.getBody());//透传
        paramsForm.setClientIp(weChatPayParams.getClientIp());//透传
        paramsForm.setTradeType(weChatPayParams.getTradeType());//透传 app or  小程序
        paramsForm.setOpenid(weChatPayParams.getOpenid());//透传
        /**
         * 还享花  1.上游传递、2 固定值 "ENJOY_FOCUS_LOAN", passbackParams内bizcode一致
         *
         * 打包还款  固定值  "THIRD_PAY_PACK", passbackParams内bizcode一致
         * 非打包  bankName  passbackParams内bizcode为固定值"WECHAT_PAY"
         * --------是否为打包还款是有上游传递到hbloandeal
         */
        paramsForm.setBizCode(weChatPayParams.getBizCode());//bizCode //透传
        paramsForm.setTotalAmount(getTotalAmount(deductBill.getDeductAmount()));//总金额 元
        paramsForm.setPassbackParams(getPassbackParams(stagePlanItemList,uid));//uid planNoList，
        paramsForm.setTransDetail(CollectionUtils.isEmpty(stagePlanItemList) ? null : getTransDetail(stagePlanItemList, weChatPayParams.isPacked()));//list   amount，packed，stagePlanNo，bizCode=bankName
        paramsForm.setThirdPayType("WeChat");//WeChat 固定值
        paramsForm.setBizType(ThirdAppPayBizTypeEnum.PAY.name());//固定值
        paramsForm.setTransTypeEnum(TransType.USER_PAY);//固定值
        paramsForm.setCollaborativeEntity(deductBill.fetchExtInfo().getLoanSubject());
        refreshEntityType(paramsForm,deductBill);
        Map<String, String> payParamsV3 = thirdAppPayFeignClient.getAppPayParamsV3(paramsForm);
        if(MapUtils.isEmpty(payParamsV3)){
            throw REExceptionUtils.newServerException(ErrorCode.WECHAT_PAY_PARAMS_ERROR);
        }
        JSONObject json = new JSONObject();
        json.put(CommonConst.BIZ_SERIAL,paramsForm.getBizSerial());
        payParamsV3.put(CommonConst.EXTEND,json.toJSONString());
        return payParamsV3;
    }


    public Map<String, String> getAppPayParamsV3(WeChatPayParamsReq weChatPayParams,Integer payAmount, List<StagePlanItem> stagePlanItemList,String uid){
        ThirdPayParamsForm paramsForm = new ThirdPayParamsForm();

        paramsForm.setBizSerial(UUID.randomUUID().toString());
        paramsForm.setSubject(weChatPayParams.getSubject());//透传
        paramsForm.setBody(weChatPayParams.getBody());//透传
        paramsForm.setClientIp(weChatPayParams.getClientIp());//透传
        paramsForm.setTradeType(weChatPayParams.getTradeType());//透传 app or  小程序
        paramsForm.setOpenid(weChatPayParams.getOpenid());//透传
        /**
         * 还享花  1.上游传递、2 固定值 "ENJOY_FOCUS_LOAN", passbackParams内bizcode一致
         *
         * 打包还款  固定值  "THIRD_PAY_PACK", passbackParams内bizcode一致
         * 非打包  bankName  passbackParams内bizcode为固定值"WECHAT_PAY"
         * --------是否为打包还款是有上游传递到hbloandeal
         */
        paramsForm.setBizCode(weChatPayParams.getBizCode());//bizCode //透传
        paramsForm.setTotalAmount(getTotalAmount(payAmount));//总金额 元
        paramsForm.setPassbackParams(getPassbackParams(stagePlanItemList,uid));//uid planNoList，
        paramsForm.setTransDetail(CollectionUtils.isEmpty(stagePlanItemList) ? null : getTransDetail(stagePlanItemList, weChatPayParams.isPacked()));//list   amount，packed，stagePlanNo，bizCode=bankName
        paramsForm.setThirdPayType("WeChat");//WeChat 固定值
        paramsForm.setBizType(ThirdAppPayBizTypeEnum.PAY.name());//固定值
        paramsForm.setTransTypeEnum(TransType.USER_PAY);//固定值
        Map<String, String> payParamsV3 = thirdAppPayFeignClient.getAppPayParamsV3(paramsForm);
        if(MapUtils.isEmpty(payParamsV3)){
            throw REExceptionUtils.newServerException(ErrorCode.WECHAT_PAY_PARAMS_ERROR);
        }
        JSONObject json = new JSONObject();
        json.put(CommonConst.BIZ_SERIAL,paramsForm.getBizSerial());
        payParamsV3.put(CommonConst.EXTEND,json.toJSONString());
        return payParamsV3;
    }

    private String getThirdPayType(PayType payType) {
        switch (payType){
            case ALIPAY_SDK:
                return "AliPay";
            case WECHAT_PAY:
                return "WeChat";
            default:
                return null;
        }
    }

    /**
     * 微信支付调用payment获取参数v2迁移v3 uid灰度
     * @param uid
     * @return
     */
    private boolean checkWeChatGrayByUid(String uid) {
        List<String> grayNewPackageIncomeConfig = grayApiConfigs.getGrayWeChatUidConfig();
        return grayNewPackageIncomeConfig.stream().anyMatch(uid::startsWith);
    }

}
