package cn.caijiajia.repayengine.service.repaytrial.repository.dto.billextend;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/5/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayTrialRequest {

    private List<StageOrderInfo> stageOrderInfoList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StageOrderInfo {

        @ApiModelProperty(value = "订单号")
        @NotNull(message = "stageOrderNo 不能为空")
        private String stageOrderNo;

        @ApiModelProperty(value = "分期号")
        @NotNull(message = "stagePlanNo 不能为空")
        private String stagePlanNo;

        @ApiModelProperty(value = "当期号")
        @NotEmpty(message = "stageNo 不能为空")
        private Integer stageNo;
    }
}
