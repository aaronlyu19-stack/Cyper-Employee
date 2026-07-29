package cn.caijiajia.payment.domain.bo.manage.mgr;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * Created by zengxiaojie on 2019/6/19.
 */
@Data
@ApiModel(description = "支付渠道配置信息")
public class PayChannelInfoBo {

    /**
     * 支付渠道
     */
    @ApiModelProperty("支付渠道")
    private String payChannel;

    /**
     * 支付渠道名称
     */
    @ApiModelProperty("渠道名称")
    private String payChannelName;

    private Map<String, PayChannelFieldBo> customizedArgs;
}
