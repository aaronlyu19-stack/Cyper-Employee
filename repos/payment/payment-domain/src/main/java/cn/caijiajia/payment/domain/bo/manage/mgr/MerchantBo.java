package cn.caijiajia.payment.domain.bo.manage.mgr;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Data
@ApiModel(value = "商户号信息返回结构")
@AllArgsConstructor
@NoArgsConstructor
public class MerchantBo extends BasePageBo {

    @ApiModelProperty(value = "商户号配置记录id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "商户号id")
    @NotBlank(message = "merchantId不能为空")
    private String merchantId;

    @ApiModelProperty(value = "支付渠道编码")
    @NotNull(message = "payChannel不能为空")
    private PayChannelEnum payChannel;

    @ApiModelProperty(value = "支付渠道名称")
    private String payChannelName;

    @ApiModelProperty(value = "商户号主体")
    @NotBlank(message = "merchantSubject不能为空")
    private String merchantSubject;

    @ApiModelProperty(value = "商户号主体中文")
    private String merchantSubjectZh;

    @ApiModelProperty(value = "到期时间")
    @NotNull(message = "expireTime不能为空")
    private Date expireTime;

    @ApiModelProperty(value = "状态",notes = "true or false")
    @NotNull(message = "enabled不能为空")
    private Boolean enabled;
    /**
     * 商户名称
     */
    @ApiModelProperty(value = "商户名称",notes = "必填")
    @NotBlank(message = "merchantName不能为空")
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

    @Length(max = 500,message = "remark不能超过500个字符")
    private String remark;

    @ApiModelProperty(value = "自定升序(asc)降序(desc),默认值 asc")
    private String order = "asc";

    @ApiModelProperty(value = "根据某一字段排序,默认值 pay_channel,只支持 pay_channel 或者 merchants_subject")
    private String sort = "pay_channel";

    @ApiModelProperty(value = "创建人")
    private String createdBy;

    @ApiModelProperty(value = "自更新人")
    private String updatedBy;

    private String condition;


    public String getEnabledTranslate(){
        if (Objects.isNull(enabled)){
            return "";
        }
        if (enabled){
            return "是";
        }
        return "否";
    }

    public String getSupportShareTranslate(){
        if (Objects.isNull(supportShare)){
            return "";
        }
        if (supportShare){
            return "是";
        }
        return "否";
    }


}
