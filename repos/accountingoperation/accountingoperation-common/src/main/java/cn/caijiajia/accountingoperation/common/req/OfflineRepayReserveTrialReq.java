package cn.caijiajia.accountingoperation.common.req;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OfflineRepayReserveTrialReq {

    @ApiModelProperty("uid")
    @NotBlank(message = "uid不能为空")
    private String uid;

    @ApiModelProperty("试算的分期信息")
    @NotEmpty
    private List<TrialPlanInfo> trialPlanInfoList;


    @Data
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
//        @NotNull(message = "还款日期不能为空")
        private Date repayDate;
    }
}
