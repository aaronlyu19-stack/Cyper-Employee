package cn.caijiajia.accountingoperation.common.resp;


import cn.caijiajia.accountingoperation.common.dto.AccountAdjustPlanInfoDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryPlanComponentInfoResp {

    private List<PlanComponentInfo> planComponentInfos;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlanComponentInfo{

        @NotBlank(message = "分期号不能为空！")
        @ApiModelProperty(value = "分期号",required = true)
        private String stagePlanNo;

        /**
         * 分期层次逾期状态
         */
        @NotBlank(message ="分期状态不能为空！" )
        @ApiModelProperty(value = "分期状态",required = true)
        private String exceedStatus;
        /**
         * 获取标
         */
        @ApiModelProperty("获取标")
        private String obtainedLabel;
        /**
         * 分期成分信息
         */
        @NotNull
        @ApiModelProperty(value = "调整成分",required = true)
        List<AccountAdjustPlanInfoDto.AdjustComponentInfo> adjustComponentInfos;











    }
}
