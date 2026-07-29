package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.ThirdAppPayBizTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * Created by roderickWang on 2/22/17.
 */
public class ThirdPayParamsForm {

    /**
     * 交易渠道，老逻辑待下线：value参考{@link cn.caijiajia.payment.service.common.paychannel.constants.ThirdAppPayEnum}，后续收口到某个统一枚举中
     */
    private String thirdPayType;

    /**
     * 交易类型，value参考{@link TransType},默认: USER_PAY
     */
    private TransType transTypeEnum;

    private String nowPayChannelType;

    private String body;

    private String clientIp;

    private String subject;

    private String bizCode;

    /**
     * 交易类型，目前使用在微信小程序拉起微信支付sdk，此字段上送请慎重
     */
    private String tradeType;

    /**
     * 用户标识, trade_type=JSAPI，此参数必传，用户在商户appid下的唯一标识
     */
    private String openid;

    /**
     * 代扣交易明细: List<TransDetailBo>
     */
    private String transDetail;

    @JSONField(name = "out_trade_no")
    private String outTradeNo;

    @JSONField(name = "timeout_express")
    private String timeoutExpress;

    @NotNull
    @JSONField(name = "total_amount")
    private String totalAmount;

    @JSONField(name = "seller_id")
    private String sellerId;

    @JSONField(name = "product_code")
    private String productCode = "QUICK_MSECURITY_PAY";

    @JSONField(name = "goods_type")
    private String goodsType;

    @JSONField(name = "passback_params")
    private String passbackParams;

    @JSONField(name = "promo_params")
    private String promoParams;

    @JSONField(name = "extend_params")
    private String extendParams;

    @JSONField(name = "enable_pay_channels")
    private String enablePayChannels;

    @JSONField(name = "disable_pay_channels")
    private String disablePayChannels;

    @JSONField(name = "store_id")
    private String storeId;

    @JSONField(name = "biz_serial")
    private String bizSerial;

    private String transactionChannelSource;

    /**
     * 此字段目前只在 getAppPayParamsV2 接口中微信渠道交易在生成bizSerial时使用，
     * 生成bizSerial时使用，用于区分不同的业务场景，value参考：{@link ThirdAppPayBizTypeEnum} 默认值：ThirdAppPayBizTypeEnum.PAY
     */
    private String bizType;

    /**
     * 新增参数上游需要改动
     */
    private String uid;

    /**
     * 分账信息
     */
    private List<MulShareInfo> mulShareInfoList;

    /**
     * 请求场景，payment内部使用
     */
    private String requestChannel;

    /**
     * 助贷方主体，待下线
     */
    @Deprecated
    @Setter
    @Getter
    private String collaborativeEntity = PaymentConstants.SHKJ;

    /**
     * payment接口版本，payment内部使用
     */
    private String interfaceVersion;

    /**
     * 交易主体来源
     */
    private EntityTypeEnum entityTypeEnum =  EntityTypeEnum.SH;


    public ThirdPayParamsForm() {
        totalAmount = "0";
    }

    public String getThirdPayType() {
        return thirdPayType;
    }

    public void setThirdPayType(String thirdPayType) {
        this.thirdPayType = thirdPayType;
    }

    public String getNowPayChannelType() {
        return nowPayChannelType;
    }

    public void setNowPayChannelType(String nowPayChannelType) {
        this.nowPayChannelType = nowPayChannelType;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getBizCode() {
        return bizCode;
    }

    public void setBizCode(String bizCode) {
        this.bizCode = bizCode;
    }

    public String getOutTradeNo() {
        return outTradeNo;
    }

    public void setOutTradeNo(String outTradeNo) {
        this.outTradeNo = outTradeNo;
    }

    public String getTimeoutExpress() {
        return timeoutExpress;
    }

    public void setTimeoutExpress(String timeoutExpress) {
        this.timeoutExpress = timeoutExpress;
    }

    public String getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(String totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getSellerId() {
        return sellerId;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getGoodsType() {
        return goodsType;
    }

    public void setGoodsType(String goodsType) {
        this.goodsType = goodsType;
    }

    public String getPassbackParams() {
        return passbackParams;
    }

    public void setPassbackParams(String passbackParams) {
        this.passbackParams = passbackParams;
    }

    public String getPromoParams() {
        return promoParams;
    }

    public void setPromoParams(String promoParams) {
        this.promoParams = promoParams;
    }

    public String getExtendParams() {
        return extendParams;
    }

    public void setExtendParams(String extendParams) {
        this.extendParams = extendParams;
    }

    public String getEnablePayChannels() {
        return enablePayChannels;
    }

    public void setEnablePayChannels(String enablePayChannels) {
        this.enablePayChannels = enablePayChannels;
    }

    public String getDisablePayChannels() {
        return disablePayChannels;
    }

    public void setDisablePayChannels(String disablePayChannels) {
        this.disablePayChannels = disablePayChannels;
    }

    public String getStoreId() {
        return storeId;
    }

    public void setStoreId(String storeId) {
        this.storeId = storeId;
    }

    public String getClientIp() {
        return clientIp;
    }

    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }

    public String getBizSerial() {
        return bizSerial;
    }

    public void setBizSerial(String bizSerial) {
        this.bizSerial = bizSerial;
    }

    public String getTransDetail() {
        return transDetail;
    }

    public void setTransDetail(String transDetail) {
        this.transDetail = transDetail;
    }

    public String getTransactionChannelSource() {
        return transactionChannelSource;
    }

    public void setTransactionChannelSource(String transactionChannelSource) {
        this.transactionChannelSource = transactionChannelSource;
    }

    public String getTradeType() {
        return tradeType;
    }

    public void setTradeType(String tradeType) {
        this.tradeType = tradeType;
    }

    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public String getBizType() {
        return bizType;
    }

    public void setBizType(String bizType) {
        this.bizType = bizType;
    }

    public TransType getTransTypeEnum() {
        return transTypeEnum;
    }

    public void setTransTypeEnum(TransType transTypeEnum) {
        this.transTypeEnum = transTypeEnum;
    }

    public List<MulShareInfo> getMulShareInfoList() {
        return mulShareInfoList;
    }

    public void setMulShareInfoList(List<MulShareInfo> mulShareInfoList) {
        this.mulShareInfoList = mulShareInfoList;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getInterfaceVersion() {
        return interfaceVersion;
    }

    public void setInterfaceVersion(String interfaceVersion) {
        this.interfaceVersion = interfaceVersion;
    }

    public String getRequestChannel() {
        return requestChannel;
    }

    public void setRequestChannel(String requestChannel) {
        this.requestChannel = requestChannel;
    }

    public EntityTypeEnum getEntityTypeEnum() {
        return entityTypeEnum;
    }

    public void setEntityTypeEnum(EntityTypeEnum entityTypeEnum) {
        this.entityTypeEnum = entityTypeEnum;
    }
}
