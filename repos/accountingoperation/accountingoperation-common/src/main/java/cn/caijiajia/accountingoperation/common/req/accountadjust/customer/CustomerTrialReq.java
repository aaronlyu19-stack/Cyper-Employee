package cn.caijiajia.accountingoperation.common.req.accountadjust.customer;

import cn.caijiajia.accountingoperation.common.constants.adjust.AdjustExceedEnum;
import cn.caijiajia.accountingoperation.common.constants.adjust.AjustOrderTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.adjust.RequestTypeEnum;
import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @description: 客户维度试算req
 * @author: xiajiyun
 * @createDate: 2022-11-10 9:51 上午
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerTrialReq {

    @ApiModelProperty(value = "请求类型")
    public RequestTypeEnum requestType;

    @ApiModelProperty(value = "调整范围")
    public AdjustExceedEnum adjustExceed;

    @ApiModelProperty("经办id")
    private Long handledId;

    @ApiModelProperty(value = "内部经办id")
    private String internalHandleId;

    @ApiModelProperty("剩余可用额度")
    private Integer availableAdjustAmount;

    @ApiModelProperty("调整范围金额")
    public Integer exceedStatusAmount;

    @ApiModelProperty(value = "调整产品")
    public AjustOrderTypeEnum orderType;

    @ApiModelProperty(value = "调账方向")
    public DirectionEnum adjustDirection;

    @ApiModelProperty(value = "调整分类")
    public String adjustType;

    @ApiModelProperty("本次调整总金额")
    private Integer adjustTotalAmount;

    @ApiModelProperty("调整的订单信息列表")
    private List<AdjustOrderTrialReq> orderInfoList;

    @Data
    public static class AdjustOrderTrialReq {

        @ApiModelProperty("订单号")
        private String orderNo;

        @ApiModelProperty("分期列表")
        private List<String> stagePlanInfoList;

    }

}
