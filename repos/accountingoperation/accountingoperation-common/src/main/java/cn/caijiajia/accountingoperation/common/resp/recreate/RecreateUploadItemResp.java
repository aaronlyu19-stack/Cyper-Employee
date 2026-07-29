package cn.caijiajia.accountingoperation.common.resp.recreate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * @author yuyizhao
 */
@Setter
@Getter
public class RecreateUploadItemResp {
    /*** 资方订单好 ***/
    @ApiModelProperty("资方订单好")
    private String dockingOrderNo;
    /*** 资方 ***/
    @ApiModelProperty("资方")
    private String dockingBank;
    /*** 资金包 ***/
    @ApiModelProperty("资金包")
    private String dockingAssetId;
    /***客户姓名 ***/
    @ApiModelProperty("客户姓名")
    private String name;
    /*** 客户UID***/
    @ApiModelProperty("客户UID")
    private String uid;
    /***本金 ***/
    @ApiModelProperty("本金")
    private Integer dockingTotalPrinciple;
    /*** 资金订单状态 ***/
    @ApiModelProperty("资金订单状态")
    private String dockingOrderStatus;
    /*** 核心订单状态***/
    @ApiModelProperty("核心订单状态")
    private String orderStatus;
    /*** 路由放款结果***/
    @ApiModelProperty("路由放款结果")
    private String lendStatus;
    /*** 路由放款资方***/
    @ApiModelProperty("路由放款资方")
    private String bank;
    /*** 状态***/
    @ApiModelProperty("状态")
    private String status;
    /*** 错误信息***/
    @ApiModelProperty("错误信息")
    private String message;
}
