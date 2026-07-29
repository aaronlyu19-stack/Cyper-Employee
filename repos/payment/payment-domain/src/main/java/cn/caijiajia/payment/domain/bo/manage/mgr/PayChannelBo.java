package cn.caijiajia.payment.domain.bo.manage.mgr;


import cn.caijiajia.payment.common.constant.PayChannelEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel(value = "支付渠道返回结构体")
@AllArgsConstructor
@NoArgsConstructor
public class PayChannelBo {

    @ApiModelProperty(value = "支付渠道编码")
    @NotNull(message = "payChannel不能为空")
    private PayChannelEnum payChannel;

    @ApiModelProperty(value = "支付渠道名称")
    @NotBlank(message = "payChannelName不能为空")
    private String payChannelName;

    @ApiModelProperty(value = "支付渠道下关联的已经激活的商户号")
    private List<MerchantBo> merchantList;

    /**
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

    private String commonArgument;

    /**
     * 创建者
     */
    @NotBlank(message = "createdBy 不能为空")
    private String createdBy;
    /**
     * 更新者
     */
    @NotBlank(message = "updatedBy 不能为空")
    private String updatedBy;
}
