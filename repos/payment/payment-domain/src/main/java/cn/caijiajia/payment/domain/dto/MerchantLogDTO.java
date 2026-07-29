package cn.caijiajia.payment.domain.dto;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MerchantLogDTO {

    /**
     * 商户号
     */
    @ApiModelProperty(value = "商户号",notes = "必填")
    @NotBlank(message = "商户号不能为空")
    private String merchantId;


    /**
     * 渠道编码
     */
    @ApiModelProperty(value = "渠道编码",notes = "必填")
    @NotBlank(message = "渠道编码不能为空")
    private PayChannelEnum payChannel;

    @ApiModelProperty(value = "商户号主体",notes = "必填")
    @NotBlank(message = "merchantSubject不能为空")
    private String merchantSubject;

    /**
     * 商户名称
     */
    @ApiModelProperty(value = "商户名称",notes = "必填")
    @NotBlank(message = "商户名称不能为空")
    private String merchantName;

    private String merchantDesc;
    /**
     * 支持分账
     */
    @ApiModelProperty("支持分账")
    private Boolean supportShare;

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

    @ApiModelProperty(value = "是否生效")
    @NotNull(message = "是否生效必填")
    private Boolean enabled;

    /**
     * 账户信息
     * 数据库中该值不能为空
     */
    @ApiModelProperty(value = "账户信息",example = "{\"priKeyStoreName\":{\"module\":{\"edition\":23},\"type\":\"FILE\",\"value\":\"20060400000688204.p12\"}," +
            "\"userPass\":{\"type\":\"TEXT\",\"value\":\"111111\"}," +
            "\"keyStorePassWord\":{\"type\":\"TEXT\",\"value\":\"111111\"}," +
            "\"userName\":{\"type\":\"TEXT\",\"value\":\"20060400000688204\"}}")
    private Map<String, MerchantConfigDTO> merchantConfig;

    @ApiModelProperty(value = "备注信息少于500个字符")
    @Length(max = 500,message = "备注信息不能超过500个字符")
    @NotBlank(message = "备注信息不能为空")
    private String remark;



    @NotNull(message = "expireTime 不能为空")
    @ApiModelProperty(value = "有效期",required = true)
    private Date expireTime;
}
