package cn.caijiajia.accountingoperation.common.req.accountadjust;

import cn.caijiajia.accountingoperation.common.dto.AccountAdjustPlanInfoDto;
import cn.caijiajia.feecalculator.common.resp.adjust.order.PlanInfo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.stream.Collectors;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("发起工单请求参数")
public class AccountAdjustWorkOrderReq {

  @ApiModelProperty(value = "订单号", required = true)
  @NotBlank(message = "订单号不能为空！")
  private String stageOrderNo;

  @NotBlank(message = "调整方向不能为空！")
  @ApiModelProperty(value = "调整方向 UP,DOWN", required = true)
  private String adjustDirection;

  /**
   * 调账维度：
   *      TRANSVERSE:横向|LONGITUDINAL:纵向
   */
  @ApiModelProperty(value = "调账维度：TRANSVERSE:横向|LONGITUDINAL:纵向",required = false)
  private String adjustDimension;

  @NotBlank(message = "调整分类不能为空！")
  @ApiModelProperty(value = "调整分类", required = true)
  private String adjustType;

  @NotBlank(message = "调整原因不能为空！")
  @ApiModelProperty(value = "调整原因", required = true)
  private String adjustReason;

  @ApiModelProperty(value = "剩余应还总金额", required = true)
  @Min(0)
  private int totalLeftAmount;

  @ApiModelProperty(value = "剩余应还本金", required = true)
  @Min(0)
  private int totalLeftPrinciple;

  @ApiModelProperty(value = "剩余应还利息", required = true)
  @Min(0)
  private int totalLeftFee;

  @ApiModelProperty(value = "剩余应还罚息", required = true)
  @Min(0)
  private int totalLeftInterest;

  @ApiModelProperty(value = "剩余应还滞纳金", required = true)
  @Min(0)
  private int totalLeftLateFee;

  @ApiModelProperty(value = "剩余应还担保金", required = true)
  @Min(0)
  private int totalLeftWarrantyFee;

  @ApiModelProperty(value = "剩余应还资产管理咨询费", required = true)
  @Min(0)
  private int totalLeftAmcFee;

  @ApiModelProperty(value = "剩余应还提前结清手续费", required = true)
  @Min(0)
  private int totalLeftEarlySettle;

  @ApiModelProperty(value = "调整总金额", required = true)
  @Min(0)
  private int totalAdjustAmount;

  @ApiModelProperty(value = "调整总手续费", required = true)
  @Min(0)
  private int totalAdjustFee;

  @ApiModelProperty(value = "调整总罚金", required = true)
  @Min(0)
  private int totalAdjustInterest;

  @ApiModelProperty(value = "调整总滞纳金", required = true)
  @Min(0)
  private int totalAdjustLateFee;

  @ApiModelProperty(value = "调整总提前结清手续费", required = true)
  @Min(0)
  private int totalAdjustEarlySettle;

  @ApiModelProperty(value = "调整总担保金", required = true)
  @Min(0)
  private int totalAdjustWarrantyFee;

  @ApiModelProperty(value = "调整总资产管理咨询费", required = true)
  @Min(0)
  private int totalAdjustAmcFee;

  @ApiModelProperty("调整说明")
  private String description;

  @ApiModelProperty("附件上传文件路径")
  private List<String> annexPaths;

  @ApiModelProperty(value = "调整的分期信息", required = true)
  @NotEmpty(message = "调整的分期不能为空！！")
  private List<AccountAdjustPlanInfoDto> planInfos;

  @ApiModelProperty(value = "约定期内（天）未还款自动调增")
  private Integer expireDayAutoAdjust;

  public void computeTotalAdjust() {
    totalAdjustAmount = totalAdjustFee + totalAdjustInterest + totalAdjustLateFee + totalAdjustEarlySettle + totalAdjustWarrantyFee + totalAdjustAmcFee;
  }

  public void computeTotalLeft() {
    totalLeftAmount = totalLeftPrinciple + totalLeftFee + totalLeftInterest + totalLeftLateFee + totalLeftEarlySettle + totalLeftWarrantyFee + totalLeftAmcFee;
  }

  public int computeTotalRepay() {
    return totalLeftAmount - totalAdjustAmount;
  }

  public int sumPlanAdjust(ComponentsEnum componentsEnum){
   int sum = 0;
   for(AccountAdjustPlanInfoDto infoDto : planInfos){
     sum +=infoDto.getAdjustComponentInfos().stream().filter(it->it.getComponents() == componentsEnum)
         .mapToInt(it->it.getAdjustAmount()).sum();

   }
   return sum;
  }
  public int sumPlanLeft(ComponentsEnum componentsEnum){
    int sum = 0;
    for(AccountAdjustPlanInfoDto infoDto : planInfos){
      sum +=infoDto.getAdjustComponentInfos().stream().filter(it->it.getComponents() == componentsEnum)
          .mapToInt(it->it.getLeftAmount()).sum();

    }
    return sum;
  }

  public List<AccountAdjustPlanInfoDto> findAdjustPlan(){
    return getPlanInfos().stream().filter(p ->
        p.getAdjustComponentInfos().stream().mapToInt(AccountAdjustPlanInfoDto.AdjustComponentInfo::getAdjustAmount).sum() > 0
    ).collect(Collectors.toList());
  }
}
