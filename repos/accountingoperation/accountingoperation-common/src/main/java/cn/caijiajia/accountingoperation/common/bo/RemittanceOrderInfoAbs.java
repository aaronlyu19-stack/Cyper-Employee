package cn.caijiajia.accountingoperation.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * date 2019/8/21
 * time 下午3:22
 *
 * @author lilongsheng
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public abstract class RemittanceOrderInfoAbs {

    @ApiModelProperty("TC信息")
    private List<TcInfo> tcInfos;

    @ApiModelProperty("assetId")
    private String assetId;

    @ApiModelProperty("身份证号")
    private String identificationNo;

    @ApiModelProperty("资方放款机构")
    private String bank;

    @ApiModelProperty("资方订单号")
    private String dockingOrderNo;

    @ApiModelProperty("合同号")
    private String contractNo;

    @ApiModelProperty("资方订单状态")
    private String dockingOrderStatus;

    @ApiModelProperty("代偿状态")
    private Boolean compensateStatus;

    @ApiModelProperty("用户id")
    private String uid;

    @ApiModelProperty("姓名")
    private String name;

    @ApiModelProperty("客户号")
    private String customerNo;

    @ApiModelProperty("核心订单号")
    private String stageOrderNo;

    @ApiModelProperty("订单状态")
    private String status;

    @ApiModelProperty("业务类型")
    private String businessType;

    @ApiModelProperty("订单原始应还金额")
    private Integer amount;

    @ApiModelProperty("订单原始应还本金")
    private Integer principal;

    @ApiModelProperty("订单原始应还利息")
    private Integer fee;

    @ApiModelProperty("订单原始应还资产管理咨询费")
    private Integer amcFee;

    @ApiModelProperty("订单原始应还担保费")
    private Integer warrantyFee;

    @ApiModelProperty("已还总额")
    private Integer payedAmount;


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TcInfo {
        @ApiModelProperty("入账日期")
        private Date enterAmountDate;

        @ApiModelProperty("TcCode")
        private String tcCode;

        @ApiModelProperty("交易类型")
        private String tradeType;

        @ApiModelProperty("交易金额")
        private Integer tradeAmount;

        @ApiModelProperty("交易摘要")
        private String tradeMsg;
    }

}
