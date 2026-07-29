package cn.caijiajia.payment.domain.dto;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.common.BankCardInfoBo;
import cn.caijiajia.payment.domain.bo.common.ChannelInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.UserInfoBo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayApplyInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayPayeeInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayUserInfo;
import cn.caijiajia.payment.domain.bo.merchpay.OpenAccountInput;
import cn.caijiajia.payment.domain.bo.merchpay.callback.MerchPayCallBackRequest;
import cn.caijiajia.payment.domain.bo.userpay.PreUserPayBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayCallBackRequest;
import cn.caijiajia.payment.domain.bo.userpay.UserPayQueryResultBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPaySubmitBo;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawApplyInput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawChannelInfo;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawPayeeInfo;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawTransInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author GengZhuozhuo
 * @date 2020-08-03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentTransInfo {

    /**
     * 唯一标示自增
     */
    private String orderNo;

    /**
     * 上游传过来交易流水号
     */
    private String bizSerial;

    /**
     * 业务code
     */
    private String bizCode;

    /**
     * 交易结果,{@link TransResultStatus}
     */
    private String result;

    /**
     * 交易可用渠道
     * {@link cn.caijiajia.payment.common.constant.TransType.USER_PAY：所有可用还款渠道真实列表，ALLINPAY|LIANLIANPAY}
     * {@link cn.caijiajia.payment.common.constant.TransType.SIGN_CONTRACT：所有可用验卡真实渠道（单个渠道），ALLINCONTRACTPAY}
     */
    private String channelList;

    /**
     * 交易金额
     */
    private Long amount;

    private String uid;

    /**
     * 用户姓名
     */
    private String name;

    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 卡类型 {@link CardTypeEnum}
     */
    private String cardType;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 证件类型
     */
    private String certificateType;

    /**
     * 证件号码
     */
    private String certificateNo;

    /**
     * 交易渠道
     */
    private String thirdPartyChannel;

    /**
     * 支付渠道维度下的某个场景
     */
    private ThirdPartyChannel realChannel;

    /**
     * 外部交互流水号
     */
    private String thirdPartyMerchSerial;

    /**
     * 外部交互商户号
     */
    private String thirdPartyMerchId;

    /**
     * 外部交互响应信息
     */
    private String thirdPartyMessage;

    /**
     * 外部交互响应code
     */
    private String thirdPartyCode;

    /**
     * 交易日
     */
    private Date thirdPartyMerchDay;

    /**
     * 外部返回的交易序列号, 特殊点：协议签约交易中，此字段表示连连渠道对应的用户id(user_id)
     */
    private String thirdPartySerial;

    /**
     * 费率
     */
    private BigDecimal fee;

    /**
     * 请求参数
     */
    private String reqParam;

    private Date createdAt;
    private Date updatedAt;

    /**
     * 扩展参数
     */
    private Extend extend;

    /**
     * 上游传过来的交易渠道
     */
    private String transactionChannelSource;

    /**
     * 交易类型, 目前数据迁移会使用
     * {@link TransType}
     */
    private String transType;

    /**
     * 源数据表id
     */
    private long outId;

    /**
     * 异步同步标识
     */
    private AsyncFlag asyncFlag;

    /**
     * 根据渠道方映射后的payment 自身业务code码
     */
    private Integer hbCode;

    /**
     * 分账信息
     */
    private List<MulShareInfo> mulShareInfoList;

    /**
     * 交易完成时间
     */
    private Date finishAt;

    private Long id;

    /**
     * 代扣交易明细: List<TransDetailBo>
     *    兼容老的微信还款逻辑，交易明细，后续可废弃
     */
    private String transDetail;

    /**
     * 主体
     */
    private String entityType;

    /**
     * 扩展参数
     */
    @Data
    public static class Extend {

        /**
         * 信用卡卡号
         */
        private String creditCardNo;

        /**
         * 信用卡名称
         */
        private String creditCardName;

        /**
         * 储蓄卡卡号
         */
        private String debitCardNo;

        /**
         * 储蓄卡名称
         */
        private String debitCardName;

        /**
         * 交易响应结果
         */
        private String thirdPartyResult;

        /**
         * sdk支付时订单标题
         */
        private String subject;

        /**
         * appId，使用场景微信代扣
         */
        private String appId;

        /**
         * 交易来源
         */
        private String requestChannel;

        /**
         * 协议签约
         */
        private SignContractNoLog signContractNoLog;

        /**
         * 信用卡还款签约
         */
        private SignLog signLog;

        /**
         * 信用卡还款相关，信息
         */
        private CreditCardRepay creditCardRepay;

        /**
         * 代付
         */
        private MerchPay merchPay;

        /**
         * 代扣
         */
        private TransLog transLog;

        /**
         * 绑卡类型
         */
        private String bindType;

        /**
         * 支付渠道
         */
        private PayChannelEnum payChannel;

        /**
         * 发卡行code
         */
        private String bankCode;

        /**
         * 信用卡有效期，格式为年月YYMM
         */
        private String validDate;

        /**
         * 信用卡安全认证码，格式为三位数字
         */
        private String cvv2;

        /**
         * 借款生命周期,埋点使用,业务场景：神灯借款环节动态流程视图
         */
        private String loanLifeToken;

        private JSONObject extendJson;

        /**
         * 差异修复标识,true:差异修复处理
         */
        private boolean reconDiffRepairFlag;

        /**
         * 差异原因
         */
        private String reconDiffRepairReason;

    }

    public Extend fetchExtend() {
        if (extend == null) {
            extend = new Extend();
        }
        return extend;
    }

    @Data
    public static class SignContractNoLog {

        /**
         * 预绑卡序列号
         */
        private String preTransSerial;

        /**
         * 预签约状态 {@link cn.caijiajia.payment.global.ValidationResultEnum}
         */
        private String preStatus;

        /**
         * 渠道标示
         */
        private Byte channelFlag;

        /**
         * 扩展信息，在连连渠道中用于保存绑卡时用户在连连的客户号
         */
        private String rsv;

        private String statusOriginal;

        /**
         * 确定签约序列号
         */
        private String resumeTransSerial;

        /**
         * 验证码
         */
        private String verfCode;

        /**
         * 迁移签约后渠道方返回的协议号
         */
        private String contractNo;

        /**
         * 从哪个资方共享过来的协议号，资方code
         */
        private String shareFund;

        /**
         * 用户在渠道方那边用户id，目前使用在连连渠道
         */
        private String channelUserId;

        /**
         * 是否撞库签约
         */
        private Boolean silentSignFlag;

        /**
         * 关联的事件编号
         */
        private String eventNo;

        /**
         * 从那个主场景引导过来的协议签约
         * 场景：支付宝SDK独立签约（USER_PAY）和SDK支付并签约（SIGN_CONTRACT）
         */
        private TransType fromScene;

        /**
         * 个人签约产品码，商户和支付宝签约时确定
         * 使用场景：支付宝协议签约，重要参数，查询协议签约结果时会使用
         */
        private String personalProductCode;

        /**
         * 协议签约场景，商户可参考列表 代扣场景码介绍(https://opendocs.alipay.com/pre-open/00a910) 选择符合自身的行业场景
         * 使用场景：支付宝协议签约，重要参数，查询协议签约结果时会使用
         */
        private String signScene;

        /**
         * 支付宝分配给开发者的AppId
         */
        private String appId;

        /**
         * 扩展信息
         */
        private String extend;

        /**
         * 协议号刷新标记
         */
        private boolean refreshFlag = false;

        /**
         * 是否重新签约标记
         * false: 不需要重新签约
         * true：重新签约
         */
        private Boolean needReSignFlag = false;

        /**
         * 支付渠道返回的银联挂载协议信息
         */
        private List<SingContractProtocolInfo> singContractProtocolInfoList;

    }

    /**
     * 代扣签约
     */
    @Data
    public static class SignLog {

        /**
         * 内部流水号
         */
        private String transId;

        private String statusOriginal;

        /**
         * 平安付cardId
         */
        private String bankCardId;

        /**
         * 是否需要验动码
         */
        private Boolean verifyVcode;

        /**
         * 动码token
         */
        private String traceNo;

        /**
         * 动码
         */
        private String vcode;

    }

    /**
     * 信用卡还款相关
     */
    @Data
    public static class CreditCardRepay {

        /**
         * 营销补贴金额，包括优惠券金额等「单位分」
         */
        private Integer discountAmount;

        /**
         * 向用户收取的手续费金额「单位分」
         */
        private Integer feeAmount;

        /**
         * 扣款金额
         */
        private Integer deductAmount;
    }

    @Data
    public static class MerchPay {

        private Boolean optimize;

        private String bankInfo;

        /**
         * 代付支付方式
         */
        private String merchPayWay;
    }

    @Data
    public static class TransLog {

        private String transSerial;

        private String bankInfo;

        private String transLogExtend;

        private String mappingMessage;
    }

    /**
     * PreUserPayBo --> PaymentTransInfo
     */
    public void preUserPayBo2PaymentTransInfo(PreUserPayBo preUserPayBo, String orderNo, Date merchDate) {

        setOrderNo(orderNo);
        setThirdPartyMerchSerial(preUserPayBo.getThirdPartyMerchSerial());
        setThirdPartyChannel(preUserPayBo.getThirdPartyChannel().name());
        setRealChannel(preUserPayBo.getRealChannel());
        setThirdPartyMerchDay(merchDate);
        setThirdPartyMerchId(preUserPayBo.getThirdPartyMerchId());
        setUid(preUserPayBo.getUid());
        setBizCode(preUserPayBo.getBizCode());
        setBizSerial(preUserPayBo.getBizSerial());
        setTransType(TransType.USER_PAY.name());
        setAsyncFlag(AsyncFlag.SYNC);
        setAmount(preUserPayBo.getAmount());
        setChannelList(preUserPayBo.getThirdPartyChannel().name());
        setResult(TransResultStatus.UNKNOWN.name());
        // 传给支付宝的交易申请时间
        setCreatedAt(preUserPayBo.getPreUserPayApplyTime());
        setTransactionChannelSource(preUserPayBo.getTransactionChannelSource());

        // 分账信息
        setMulShareInfoList(preUserPayBo.getMulShareInfoList());
        PaymentTransInfo.Extend paymentExtend = fetchExtend();
        // app 支付订单主题
        paymentExtend.setSubject(preUserPayBo.getSubject());
        Optional.ofNullable(preUserPayBo.getThirdPartyAppId()).ifPresent(paymentExtend::setAppId);
        Optional.ofNullable(preUserPayBo.getRequestChannel()).ifPresent(paymentExtend::setRequestChannel);

        setTransDetail(preUserPayBo.getTransDetail());
        if (!StringUtils.isBlank(preUserPayBo.getName())) {
            setName(preUserPayBo.getName());
        }
        if (!StringUtils.isBlank(preUserPayBo.getCertificateNo())) {
            setCertificateNo(preUserPayBo.getCertificateNo());
        }
        if (!Objects.isNull(preUserPayBo.getCertificateTypeEnum())) {
            setCertificateType(preUserPayBo.getCertificateTypeEnum().name());
        }
    }

    /**
     * UserPayQueryResultBo --> updatePaymentTransInfo
     *
     * @param userPayQueryResultBo
     */
    public void userPayQueryResultBo2This(UserPayQueryResultBo userPayQueryResultBo, PaymentTransInfo.Extend dbExtendPt) {
        setResult(userPayQueryResultBo.getTransResultStatusEnum().name());
        setThirdPartyCode(userPayQueryResultBo.getThirdPartyCode());
        setThirdPartySerial(userPayQueryResultBo.getThirdPartySerial());
        setThirdPartyMessage(userPayQueryResultBo.getThirdPartyMessage());

        // 代扣扩展信息
        JSONObject extendJson = userPayQueryResultBo.getExtend();
        if (extendJson != null) {
            putAllTransLogExtend(dbExtendPt, extendJson);
        }
    }

    /**
     * UserPayCallBackReponse --> updatePaymentTransInfo
     *
     * @param userPayCallBackRequest
     * @param dbExtendPt
     */
    public void userPayCallBackRequest2This(UserPayCallBackRequest userPayCallBackRequest, PaymentTransInfo.Extend dbExtendPt) {
        setResult(userPayCallBackRequest.getThirdPartyResult().name());
        setThirdPartyCode(userPayCallBackRequest.getThirdPartyCode());
        setThirdPartySerial(userPayCallBackRequest.getThirdPartySerial());
        if (!StringUtils.isBlank(userPayCallBackRequest.getThirdPartyMessage())) {
            setThirdPartyMessage(userPayCallBackRequest.getThirdPartyMessage());
        }

        // 代扣扩展信息
        JSONObject extendJson = userPayCallBackRequest.getExtend();
        if (extendJson != null) {
            putAllTransLogExtend(dbExtendPt, extendJson);
        }
    }

    /**
     * MerchPayCallBackRequest --> updatePaymentTransInfo
     *
     * @param merchPayCallBackRequest
     * @param dbExtendPt
     */
    public void merchPayResultCallBackRequest2This(MerchPayCallBackRequest merchPayCallBackRequest, PaymentTransInfo.Extend dbExtendPt) {
        setResult(merchPayCallBackRequest.getThirdPartyResult().name());
        setThirdPartyCode(merchPayCallBackRequest.getThirdPartyCode());
        setThirdPartySerial(merchPayCallBackRequest.getThirdPartySerial());
        if (!StringUtils.isBlank(merchPayCallBackRequest.getThirdPartyMessage())) {
            setThirdPartyMessage(merchPayCallBackRequest.getThirdPartyMessage());
        }
        // 代扣扩展信息
        JSONObject extendJson = merchPayCallBackRequest.getExtend();
        if (extendJson != null) {
            putAllTransLogExtend(dbExtendPt, extendJson);
        }
    }

    /**
     * paymentTransInfo.TransLog extend
     * @param dbExtendPt
     * @param sourceTransLogExtend
     */
    private void putAllTransLogExtend(PaymentTransInfo.Extend dbExtendPt, JSONObject sourceTransLogExtend) {
        if (sourceTransLogExtend == null) {
            return;
        }

        if (dbExtendPt == null) {
            dbExtendPt = this.fetchExtend();
        }
        PaymentTransInfo.TransLog dbTransLogPt = dbExtendPt.getTransLog();
        if (dbTransLogPt == null) {
            dbTransLogPt = new PaymentTransInfo.TransLog();
            dbExtendPt.setTransLog(dbTransLogPt);
        }

        String dbTransLogExtend = dbTransLogPt.getTransLogExtend();
        if (StringUtils.isBlank(dbTransLogExtend)) {
            dbTransLogPt.setTransLogExtend(sourceTransLogExtend.toJSONString());
        } else {
            JSONObject dbTransLogExtendJson = JSONObject.parseObject(dbTransLogExtend);
            dbTransLogExtendJson.putAll(sourceTransLogExtend);
            dbTransLogPt.setTransLogExtend(dbTransLogExtendJson.toJSONString());
        }
        setExtend(dbExtendPt);
    }

    public static PaymentTransInfo userPaySubmitBo2This(UserPaySubmitBo userPaySubmitBo) {

        PaymentTransInfo paymentTransBo = new PaymentTransInfo();

        paymentTransBo.setTransType(TransType.USER_PAY.name());

        TransInfoBo transInfoBo = userPaySubmitBo.getTransInfo();
        paymentTransBo.setAsyncFlag(transInfoBo.getAsyncFlag());
        paymentTransBo.setOrderNo(transInfoBo.getPaymentTransOrderNoFullParam());
        paymentTransBo.setBizSerial(transInfoBo.getBizSerial());
        paymentTransBo.setBizCode(transInfoBo.getBizCode());
        paymentTransBo.setAmount(Long.valueOf(transInfoBo.getAmount()));
        // 交易渠道来源
        if (!StringUtils.isBlank(transInfoBo.getTransactionChannelSource())) {
            paymentTransBo.setTransactionChannelSource(transInfoBo.getTransactionChannelSource());
        }

        paymentTransBo.setResult(TransResultStatus.CREATE.name());
        paymentTransBo.setThirdPartyCode(String.valueOf(ErrorResponseConstants.PROCESSING_CODE));
        paymentTransBo.setThirdPartyMessage(ErrorResponseConstants.PROCESSING_MESSAGE);

        paymentTransBo.setThirdPartyMerchDay(new Date());
        paymentTransBo.setReqParam(JSONObject.toJSONString(userPaySubmitBo.getUserPayForm()));

        UserInfoBo userInfoBo = userPaySubmitBo.getUserInfo();
        paymentTransBo.setUid(userInfoBo.getUid());
        paymentTransBo.setName(userInfoBo.getName());
        paymentTransBo.setCertificateType(userInfoBo.getCertificateType().toString());
        paymentTransBo.setCertificateNo(userInfoBo.getCertificateNo());

        BankCardInfoBo bankCardInfoBo = userPaySubmitBo.getBankCardInfo();
        if (!Objects.isNull(bankCardInfoBo)) {
            if (!Objects.isNull(bankCardInfoBo.getCardType())) {
                paymentTransBo.setCardType(bankCardInfoBo.getCardType().toString());
            }
            paymentTransBo.setCardNo(bankCardInfoBo.getCardNo());
        }

        Extend extend = paymentTransBo.fetchExtend();
        Optional.ofNullable(transInfoBo.getLifeToken()).ifPresent(extend::setLoanLifeToken);

        return paymentTransBo;
    }

    public static PaymentTransInfo merchPayApplyInputBo2This(MerchPayApplyInput merchPayApplyInput) {

        PaymentTransInfo paymentTransBo = new PaymentTransInfo();

        paymentTransBo.setTransType(TransType.MERCH_PAY.name());
        paymentTransBo.setResult(TransResultStatus.APPLY.toString());
        paymentTransBo.setAsyncFlag(AsyncFlag.SYNC);

        // 用户信息
        MerchPayUserInfo merchPayUserInfo = merchPayApplyInput.getMerchPayUserInfo();
        paymentTransBo.setUid(merchPayUserInfo.getUid());
        paymentTransBo.setName(merchPayUserInfo.getName());
        paymentTransBo.setCertificateNo(merchPayUserInfo.getCertificateNo());
        if (!Objects.isNull(merchPayUserInfo.getCertificateType())) {
            paymentTransBo.setCertificateType(merchPayUserInfo.getCertificateType().name());
        }

        // 收款信息
        MerchPayPayeeInfo merchPayPayeeInfo = merchPayApplyInput.getMerchPayPayeeInfo();
        if (!Objects.isNull(merchPayPayeeInfo)) {
            paymentTransBo.setCardNo(merchPayPayeeInfo.getPayeeCardNo());
            if (!Objects.isNull(merchPayPayeeInfo.getPayeeCardType())) {
                paymentTransBo.setCardType(merchPayPayeeInfo.getPayeeCardType().name());
            }
        }

        // 交易信息
        MerchPayTransInfo merchPayTransInfo = merchPayApplyInput.getMerchPayTransInfo();
        if (!StringUtils.isBlank(merchPayTransInfo.getTransactionChannelSource())) {
            paymentTransBo.setTransactionChannelSource(merchPayTransInfo.getTransactionChannelSource());
        }
        paymentTransBo.setOrderNo(merchPayTransInfo.getPaymentTransOrderNoFullParam());
        paymentTransBo.setAmount(merchPayTransInfo.getAmount());
        paymentTransBo.setBizCode(merchPayTransInfo.getBizCode());
        paymentTransBo.setThirdPartyMerchDay(new Date());
        paymentTransBo.setBizSerial(merchPayTransInfo.getBizSerial());

        // 代付请求参数
        paymentTransBo.setReqParam(JSONObject.toJSONString(merchPayApplyInput));

        // 扩展参数
        Extend extend = paymentTransBo.fetchExtend();
        Optional.ofNullable(merchPayTransInfo.getLoanLifeToken()).ifPresent(extend::setLoanLifeToken);

        return paymentTransBo;
    }

    public static PaymentTransInfo withdrawApplyInputBo2This(WithdrawApplyInput withdrawApplyInput) {

        PaymentTransInfo paymentTransBo = new PaymentTransInfo();

        paymentTransBo.setTransType(TransType.WITHDRAW.name());
        paymentTransBo.setResult(TransResultStatus.APPLY.toString());
        paymentTransBo.setAsyncFlag(AsyncFlag.SYNC);

        WithdrawChannelInfo withdrawChannelInfo = withdrawApplyInput.getWithdrawChannelInfo();
        // 用户信息
        paymentTransBo.setUid(withdrawChannelInfo.getMerchId());
        paymentTransBo.setName(withdrawChannelInfo.getThirdPartyChannel().getChannelCode().name());

        // 收款信息
        WithdrawPayeeInfo withdrawPayeeInfo = withdrawApplyInput.getWithdrawPayeeInfo();
        paymentTransBo.setCardNo(withdrawPayeeInfo.getPayeeCardNo());

        // 交易信息
        WithdrawTransInfo withdrawTransInfo = withdrawApplyInput.getWithdrawTransInfo();
        if (!StringUtils.isBlank(withdrawTransInfo.getTransactionChannelSource())) {
            paymentTransBo.setTransactionChannelSource(withdrawTransInfo.getTransactionChannelSource());
        }
        paymentTransBo.setOrderNo(withdrawTransInfo.getPaymentTransOrderNoFullParam());
        paymentTransBo.setAmount(withdrawTransInfo.getAmount());
        paymentTransBo.setThirdPartyMerchDay(withdrawTransInfo.getTransDate());
        paymentTransBo.setBizSerial(withdrawTransInfo.getBizSerial());

        // 代付请求参数
        paymentTransBo.setReqParam(JSONObject.toJSONString(withdrawApplyInput));

        return paymentTransBo;
    }

    public static PaymentTransInfo merchOpenAccountInputBo2This(OpenAccountInput openAccountInput) {

        PaymentTransInfo paymentTransBo = new PaymentTransInfo();

        paymentTransBo.setTransType(TransType.MERCHPAY_OPEN_ACCOUNT.name());
        paymentTransBo.setResult(TransResultStatus.UNKNOWN.toString());
        paymentTransBo.setAsyncFlag(AsyncFlag.SYNC);

        // 用户信息
        MerchPayUserInfo merchPayUserInfo = openAccountInput.getMerchPayUserInfo();
        paymentTransBo.setUid(merchPayUserInfo.getUid());
        paymentTransBo.setName(merchPayUserInfo.getName());
        paymentTransBo.setCertificateNo(merchPayUserInfo.getCertificateNo());
        if (!Objects.isNull(merchPayUserInfo.getCertificateType())) {
            paymentTransBo.setCertificateType(merchPayUserInfo.getCertificateType().name());
        }

        // 收款信息
        MerchPayPayeeInfo merchPayPayeeInfo = openAccountInput.getMerchPayPayeeInfo();
        if (!Objects.isNull(merchPayPayeeInfo)) {
            paymentTransBo.setCardNo(merchPayPayeeInfo.getPayeeCardNo());
            if (!Objects.isNull(merchPayPayeeInfo.getPayeeCardType())) {
                paymentTransBo.setCardType(merchPayPayeeInfo.getPayeeCardType().name());
            }
        }

        // 交易信息
        MerchPayTransInfo merchPayTransInfo = openAccountInput.getMerchPayTransInfo();
        if (!StringUtils.isBlank(merchPayTransInfo.getTransactionChannelSource())) {
            paymentTransBo.setTransactionChannelSource(merchPayTransInfo.getTransactionChannelSource());
        }
        paymentTransBo.setAmount(merchPayTransInfo.getAmount());
        paymentTransBo.setBizCode(merchPayTransInfo.getBizCode());
        paymentTransBo.setThirdPartyMerchDay(new Date());
        paymentTransBo.setBizSerial(merchPayTransInfo.getBizSerial());

        ChannelInfoBo channelInfoBo = openAccountInput.getChannelInfoBo();
        paymentTransBo.setThirdPartyChannel(channelInfoBo.getThirdPartyChannelFullParam().name());
        String merchantId = channelInfoBo.getMerchIdFullParam();
        paymentTransBo.setThirdPartyMerchId(merchantId);

        return paymentTransBo;
    }
}
