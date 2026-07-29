package cn.caijiajia.accountingoperation.bo.adjust;

import cn.caijiajia.accountingoperation.common.constants.adjust.AdjustExceedEnum;
import cn.caijiajia.accountingoperation.common.constants.adjust.AjustOrderTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.adjust.RequestTypeEnum;
import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2022-11-10 11:02 上午
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class QueryCustomerOrderInfoBo {

    @NotNull(message = "请求类型不能为空")
    @ApiModelProperty(value = "请求类型")
    public RequestTypeEnum requestType;

    @NotNull(message = "调账方向不能为空")
    @ApiModelProperty(value = "调账方向")
    public DirectionEnum adjustDirection;

    @NotNull(message = "调整范围不能为空")
    @ApiModelProperty(value = "调整范围")
    public AdjustExceedEnum adjustExceed;

    @NotBlank(message = "调整分类不能为空")
    @ApiModelProperty(value = "调整分类")
    public String adjustType;

    @NotNull(message = "调整产品不能为空")
    @ApiModelProperty(value = "调整产品")
    private AjustOrderTypeEnum orderType;

    /**
     * 查询接口值为null,试算接口会传值
     */
    @ApiModelProperty("本次调整总金额")
    private Integer adjustTotalAmount;

    @NotNull(message = "推荐金额比例不能为空")
    @ApiModelProperty(value = "推荐金额比例")
    public BigDecimal riskAmountRate;

    @ApiModelProperty(value = "剩余可用额度")
    private Integer availableAdjustAmount;

    @ApiModelProperty("调整范围金额(贷后输出)，如果是O系统请求，会直接取订单最高可调减金额汇总")
    private Integer exceedStatusAmount;

    @ApiModelProperty(value = "查询接口发起的请求赋值：true，如果从试算接口发起不需要赋值")
    private Boolean query;

    @ApiModelProperty(value = "内部经办id")
    private String internalHandleId;

    @ApiModelProperty(value = "协商还款检查")
    @Builder.Default
    private Boolean checkNegotiate = true;

}
