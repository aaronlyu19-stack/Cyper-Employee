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
 * @description: 客户订单信息-查询 req
 * @author: xiajiyun
 * @createDate: 2022-11-07 4:39 下午
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryCustomerOrderInfoReq {

    @ApiModelProperty(value = "请求类型")
    public RequestTypeEnum requestType;

    @ApiModelProperty(value = "剩余可用额度")
    private Integer availableAdjustAmount;

    @ApiModelProperty("经办id")
    private Long handledId;

    @ApiModelProperty(value = "手机号")
    public String phone;

    @ApiModelProperty(value = "uid")
    public String uid;

    @ApiModelProperty(value = "客户号")
    public String customerNo;

    @ApiModelProperty(value = "订单号")
    public String orderNo;

    @ApiModelProperty(value = "调整范围")
    public AdjustExceedEnum adjustExceed;

    @ApiModelProperty(value = "调整产品")
    public AjustOrderTypeEnum orderType;

    @ApiModelProperty(value = "调账方向")
    public DirectionEnum adjustDirection;

    @ApiModelProperty(value = "调整分类")
    public String adjustType;

    @ApiModelProperty("调整订单号列表-预约线下还款")
    private List<String> orderNoList;

    @ApiModelProperty(value = "内部经办id")
    private String internalHandleId;

}
