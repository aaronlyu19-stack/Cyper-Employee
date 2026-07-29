package cn.caijiajia.payment.domain.bo.manage.mgr;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * Created by zengxiaojie on 2019/6/19.
 */
@Data
@ApiModel(description = "渠道商户号配置")
public class MerchantIdInfoBo {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 支付渠道
     */
    @ApiModelProperty("支付渠道")
    private String payChannel;

    /**
     * 渠道名称
     */
    @ApiModelProperty("渠道名称")
    private String payChannelName;

    /**
     * 商户号
     */
    @ApiModelProperty("商户号")
    private String merchantId;

    /**
     * 商户名称
     */
    @ApiModelProperty("商户名称")
    private String merchantName;

    /**
     * 商户描述
     */
    @ApiModelProperty("商户描述")
    private String merchantDesc;

    /**
     * 商户账户信息
     */
    @ApiModelProperty("账户信息")
    private Map<String, PayChannelFieldBo> merchantConfigArgs;

    private String merchantConfig;

    /**
     * 支持分账
     */
    @ApiModelProperty("支持分账")
    private Boolean supportShare;

}
