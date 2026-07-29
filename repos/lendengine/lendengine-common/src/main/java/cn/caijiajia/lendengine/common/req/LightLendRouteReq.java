package cn.caijiajia.lendengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

@Data
@ApiModel("借款路由「轻资产」请求")
public class LightLendRouteReq extends LendRouteV3Req {

    @ApiModelProperty(value = "账户类型，" +
            "lendengine定义字段，使用时需要和lendengine约定")
    private String accountType;

    /**
     * 是否允许轻资产路由策略露出预借款
     * 1-允许
     * 0-不允许
     * 从lendMatchV2调用时允许，否则不允许
     */
    @ApiModelProperty("是否允许轻资产路由策略露出预借款,内部参数使用")
    private Integer allowPreLoan=0;

    @ApiModelProperty(value = "扩展输入项")
    private Map<String,Object> extInputField;

    @ApiModelProperty(value = "是否支持轻资产预借款")
    private Boolean rejectLightPreLoan;

    /**
     * 轻资产预借款二期
     * 轻资产是否开户
     */
    @ApiModelProperty(value = "轻资产是否开户")
    private boolean hasLightAccount;

    @ApiModelProperty(value = "轻交易策略输入")
    private LightTradeStrategyInfo tradeStrategyInfo;

}
