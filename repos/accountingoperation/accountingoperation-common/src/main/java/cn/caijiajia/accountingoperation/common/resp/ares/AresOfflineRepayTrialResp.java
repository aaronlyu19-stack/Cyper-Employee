package cn.caijiajia.accountingoperation.common.resp.ares;

import cn.caijiajia.accountingoperation.common.resp.OfflineRepayReserveTrialResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Date;
import java.util.List;

/**
 * 贷后线下预约试算响应
 *
 * @author: wuqingwu
 * @create: 2025/09/19 14:55
 */
@Setter
@Getter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class AresOfflineRepayTrialResp extends BaseResp{
    @ApiModelProperty("试算结果")
    private List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> resultPlanInfoList;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TrialResultPlanInfo{

        @ApiModelProperty("订单号")
        private String orderNo;
        @ApiModelProperty("资方名")
        private String bankName;
        @ApiModelProperty("分期号")
        private String planNo;
        @ApiModelProperty("期数")
        private Integer stageNo;
        @ApiModelProperty("剩余应还金额")
        private Integer leftAmount;

        @ApiModelProperty("实际剩余应还金额")
        private Integer totalLeftAmount;

        @ApiModelProperty("实际应还金额")
        private Integer repayAmount;

        @ApiModelProperty("应还本金")
        private Integer principal;
        @ApiModelProperty("本次入账后本金剩余应还金额")
        private Integer leftPrincipalAfterRepay;
        @ApiModelProperty("应还手续费")
        private Integer fee;
        @ApiModelProperty("应还保费")
        private Integer warrantyFee;
        @ApiModelProperty("应还滞纳金")
        private Integer lateFee;
        @ApiModelProperty("应还罚息")
        private Integer interest;
        @ApiModelProperty("应还提前结清手续费")
        private Integer earlySettleFee;
        @ApiModelProperty("应还资产管理咨询费")
        private Integer amcFee;
        @ApiModelProperty("还款日期")
        private Date repayDate;
        @ApiModelProperty("排序值，升序，数值越小排前面")
        private Integer sort;
        @ApiModelProperty("内部担保费")
        private Integer inLeftWarrantyFee;
        @ApiModelProperty("外部担保费")
        private Integer outLeftWarrantyFee;
    }
}
