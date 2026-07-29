package cn.caijiajia.accountingoperation.common.req.ares;

import cn.caijiajia.accountingoperation.common.req.OfflineRepayReserveTrialReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 线下预约还款试算
 *
 * @author: wuqingwu
 * @create: 2025/09/19 14:53
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AresOfflineRepayTrialReq {
    @ApiModelProperty("uid")
    @NotBlank(message = "uid不能为空")
    private String uid;

    @ApiModelProperty("试算的分期信息")
    @NotEmpty(message = "分期信息不能为空")
    private List<AresOfflineRepayTrialReq.TrialPlanInfo> trialPlanInfoList;


    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TrialPlanInfo {

        @ApiModelProperty("订单号")
        @NotBlank(message = "订单号不能为空")
        private String orderNo;
        @ApiModelProperty("分期号")
        @NotBlank(message = "分期号不能为空")
        private String planNo;
        @ApiModelProperty("剩余应还金额")
        private int leftAmount;

        @ApiModelProperty("还款日期")
        @NotNull(message = "还款日期不能为空")
        private Date repayDate;
    }

}
