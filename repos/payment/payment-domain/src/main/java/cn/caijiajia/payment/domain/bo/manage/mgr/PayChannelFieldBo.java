package cn.caijiajia.payment.domain.bo.manage.mgr;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by zengxiaojie on 2019/6/19.
 */
@Data
@ApiModel(description = "商户号配置")
public class PayChannelFieldBo {

    /**
     * 属性名称
     */
    @ApiModelProperty("属性名称")
    private String key;

    /**
     * 属性显示的名称
     */
    @ApiModelProperty("属性显示的名称")
    private String name;

    /**
     * 属性描述、提示
     */
    @ApiModelProperty("属性描述")
    private String hint;

    /**
     * 支付渠道属性类型
     */
    @ApiModelProperty("支付渠道属性类型")
    private String type;

    /**
     * 属性值
     */
    @ApiModelProperty("属性值")
    private String value;

    /**
     * 版本号
     */
    private int edition;

}
