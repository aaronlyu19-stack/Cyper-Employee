package cn.caijiajia.payment.common.resp;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@ApiModel(value = "商户号信息返回结构")
@AllArgsConstructor
@NoArgsConstructor
public class MerchantResp {

    @ApiModelProperty(value = "商户号配置记录id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "商户号id")
    private String merchantId;

    @ApiModelProperty(value = "支付渠道编码")
    private PayChannelEnum payChannel;

    @ApiModelProperty(value = "支付渠道名称")
    private String payChannelName;

    @ApiModelProperty(value = "商户号主体")
    private String merchantSubject;

    @ApiModelProperty(value = "商户号主体中文")
    private String merchantSubjectZh;

    @ApiModelProperty(value = "到期时间")
    private Date expireTime;

    @ApiModelProperty(value = "状态",notes = "true or false")
    private Boolean enabled;
    /**
     * 商户名称
     */
    @ApiModelProperty(value = "商户名称",notes = "必填")
    private String merchantName;
    /**
     * 支持分账
     */
    @ApiModelProperty("支持分账")
    private Boolean supportShare = false;

    @ApiModelProperty("结算银行名称")
    private String settleBankName;
    @ApiModelProperty("结算银行账号")
    private String settleBankAccount;
    @ApiModelProperty("合作方类型")
    private String partnerType;
    @ApiModelProperty("合作方名称")
    private String partnerName;
    @ApiModelProperty("付款银行名称")
    private String paymentBankName;
    @ApiModelProperty("付款银行编码")
    private String paymentBankCode;
    @ApiModelProperty("付款银行账号")
    private String paymentBankAccount;
    @ApiModelProperty("支付渠道_商户号，唯一编码，使用场景：支付费用对接结算平台，ads_app_settlement.ads_app_settlement_settle_item_contrast_amount_df.dimension_code 保持一致")
    private String payChannelMerchantIdCode;
    @ApiModelProperty("结算时效")
    private String settlementTimeEffectuate;
    @ApiModelProperty("支付能力")
    private List<String> payCapacityList;

    /**
     * 账户信息
     */
    @ApiModelProperty(value = "账户信息",example = "{\"priKeyStoreName\":{\"module\":{\"edition\":23},\"type\":\"FILE\",\"value\":\"20060400000688204.p12\"}," +
            "\"userPass\":{\"type\":\"TEXT\",\"value\":\"111111\"}," +
            "\"keyStorePassWord\":{\"type\":\"TEXT\",\"value\":\"111111\"}," +
            "\"userName\":{\"type\":\"TEXT\",\"value\":\"20060400000688204\"}}")
    private String merchantConfig;

    /**
     * 账户信息模版
     * 该属性为一个自定义json字符串
     */
    @ApiModelProperty(value = "不同渠道的配置模版json字符串",example = "{\"priKeyStoreName\":{\"hint\":\"示例：20060400000044502.p12\"," +
            "\"module\":{\"download\":true,\"localPath\":\"/usr/local/tomcat/webapps/payment/allinpay\",\"remoteBucket\":" +
            "\"secretkeys\",\"remotePath\":\"allin\",\"remoteType\":\"S3\"}," +
            "\"name\":\"私钥证书\",\"type\":\"FILE\"},\"userPass\":{\"hint\":\"用户密码\"," +
            "\"module\":{},\"name\":\"用户密码\",\"type\":\"TEXT\"},\"keyStorePassWord\":{\"hint\":\"私钥证书密码\"," +
            "\"module\":{},\"name\":\"私钥证书密码\",\"type\":\"TEXT\"},\"userName\":{\"hint\":\"示例：20029000001862804\"," +
            "\"module\":{},\"name\":\"用户名\",\"type\":\"TEXT\"}}")
    private String customizedArgument;

    private String remark;

}
