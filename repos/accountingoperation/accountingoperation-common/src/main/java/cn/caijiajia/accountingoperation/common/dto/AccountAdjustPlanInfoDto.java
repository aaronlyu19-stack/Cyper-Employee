package cn.caijiajia.accountingoperation.common.dto;


import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.collections.CollectionUtils;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("调账分期信息")
public class AccountAdjustPlanInfoDto {

  /**
   * 分期号
   */
  @NotBlank(message = "分期号不能为空！")
  @ApiModelProperty(value = "分期号", required = true)
  private String stagePlanNo;

  /**
   * 分期层次逾期状态
   */
  @NotBlank(message = "分期状态不能为空！")
  @ApiModelProperty(value = "分期状态", required = true)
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
  @ApiModelProperty(value = "调整成分", required = true)
  List<AdjustComponentInfo> adjustComponentInfos;

  public int computeAdjustAmt() {
    return CollectionUtils.isEmpty(adjustComponentInfos) ? 0 : adjustComponentInfos.stream().mapToInt(it -> it.getAdjustAmount()).sum();
  }

  @Builder
  @Data
  @AllArgsConstructor
  @NoArgsConstructor
  public static class AdjustComponentInfo {

    @NotNull
    @ApiModelProperty(value = "调整成分", required = true)
    private ComponentsEnum components;

    @ApiModelProperty(value = "调整前剩余应还金额", required = true)
    @Min(0)
    private Integer leftAmount;

    @ApiModelProperty(value = "调整金额", required = true)
    @Min(0)
    private Integer adjustAmount = 0;

    @ApiModelProperty("调整后应还金额")
    private Integer afterLeftAmount;

    @ApiModelProperty("该成分显示的颜色，比如：RED")
    private String showColor;

    @ApiModelProperty("该成份已调减金额")
    private Integer downAmount;

    public void computeAdjustAmt() {
      adjustAmount = getLeftAmount() - getAfterLeftAmount();
    }

  }
}

