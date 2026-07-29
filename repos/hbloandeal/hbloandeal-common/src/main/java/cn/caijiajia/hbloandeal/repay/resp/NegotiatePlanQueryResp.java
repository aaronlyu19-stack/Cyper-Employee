package cn.caijiajia.hbloandeal.repay.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 协商还款计划查询resp
 *
 * @author 陈烨婷
 * @date 2023/12/01 3:27 下午
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NegotiatePlanQueryResp {

    @ApiModelProperty("页面标题")
    private String title;

    @ApiModelProperty("还款计划")
    private List<NegotiateStagePlan> negotiateStagePlanList;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NegotiateStagePlan {
        @ApiModelProperty("订单号")
        private String orderNo;
        @ApiModelProperty("第几期")
        private String stageDesc;
        @ApiModelProperty("期数")
        private Integer stageNo;
        @ApiModelProperty("应还款日 yyyy.mm.dd")
        private String repaymentDate;
        @ApiModelProperty("应还款金额")
        private String repayAmount;
        @ApiModelProperty("还款状态")
        private String repayStatus;
        @ApiModelProperty("未还金额")
        private BigDecimal unPaidAmount;
        @ApiModelProperty("是否置灰")
        private Boolean isDisable;
        @ApiModelProperty("协商还款分期明细")
        private List<NegotiateStagePlanDetail> negotiateStagePlanDetailList;
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NegotiateStagePlanDetail {
        @ApiModelProperty("当期应还,当期已还,当期待还")
        private String key;
        @ApiModelProperty("￥")
        private String value;
    }
}
