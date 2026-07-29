package cn.caijiajia.accountingoperation.common.req.manualdeduction;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/16 13:37
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ApiModel(description = "人工扣款批量扣款请求")
public class ManualDeductionBatchReqV2 {

    @NotBlank
    @ApiModelProperty("扣款流水号")
    private String bizSerial;

    @NotEmpty
    @ApiModelProperty("扣款人列表")
    private List<ManualDeductionBatchItem> deductItems;

    @NotBlank
    @ApiModelProperty("经办ID")
    private String operatorId;

    @ApiModelProperty("实际操作人")
    private String extraOperator;

    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    @ApiModel(description = "人工扣款批量扣款")
    public static class ManualDeductionBatchItem {
        @NotBlank
        @ApiModelProperty("用户uid")
        private String uid;

        @ApiModelProperty("扣款金额")
        @Min(0)
        private Integer deductAmount;
    }
}



