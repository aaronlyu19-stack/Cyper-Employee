package cn.caijiajia.feecalculator.common.req.adjust.order;

import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author yuyizhao
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdjustOrderV1Req {
  @NotNull(message = "调整订单不能为空")
  @Size(min = 1, message = "调整订单不能为空")
  @Valid
  @ApiModelProperty("调整订单")
  private List<OrderInfoV1> orderInfoV1Req;

  @NotNull(message = "调账方向不能为空")
  @ApiModelProperty("调账方向，DOWN:调减；UP：调增")
  private DirectionEnum direction;

  @NotNull(message = "调整金额不能为空")
  @ApiModelProperty("调整金额")
  @Min(value = 1, message = "减免金额至少1分钱")
  private Integer amount;

  /**
   * @see cn.caijiajia.feecalculator.common.constant.AdjustDimensionEnum
   */
  @ApiModelProperty("调账维度，横向(成分优先) or 纵向(分期优先)，默认纵向调整")
  private String adjustDimension;

  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  public static class OrderInfoV1 implements Comparable<OrderInfoV1> {
    @NotNull(message = "订单号不能为空")
    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("借款日期")
    private Date lendDate;

    @NotNull(message = "可调账的分期信息不能为空")
    @Size(min = 1,message = "可调账的分期信息不能为空")
    @Valid
    @ApiModelProperty("可调账的分期信息")
    private List<PlanInfoV1> planInfo;


    @Override
    public int compareTo(OrderInfoV1 o) {
      int i = this.minRepaymentDate().compareTo(o.minRepaymentDate());
      if (i == 0 && this.lendDate != null && o.getLendDate() != null) {
        return this.lendDate.compareTo(o.lendDate);
      }
      return i;
    }

    private Date minRepaymentDate() {
      List<Date> dates = planInfo.stream().map(PlanInfoV1::getRepaymentDate).sorted().collect(Collectors.toList());
      return dates.get(0);
    }
  }

  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  public static class PlanInfoV1 implements Comparable<PlanInfoV1> {

    @NotNull(message = "分期号不能为空")
    @ApiModelProperty("分期号")
    private String stagePlanNo;

    @NotNull(message = "期数号不能为空")
    @NotNull
    @ApiModelProperty("期数")
    private Integer stageNo;

    @NotNull(message = "还款日期不能为空")
    @ApiModelProperty("还款日期")
    private Date repaymentDate;

    @NotNull(message = "剩余手续费不能为空")
    @ApiModelProperty("剩余手续费")
    private Integer fee;

    @NotNull(message = "剩余罚息不能为空")
    @ApiModelProperty("剩余罚息")
    private Integer interest;

    @NotNull(message = "剩余滞纳金不能为空")
    @ApiModelProperty("剩余滞纳金")
    private Integer lateFee;

    @NotNull(message = "剩余保费不能为空")
    @ApiModelProperty("剩余保费")
    private Integer warrantyFee;

    @ApiModelProperty("剩余资产管理咨询费")
    private Integer amcFee;

    @ApiModelProperty("剩余提前结清手续费")
    private Integer earlySettleFee;

    @NotNull(message = "累计调减手续费不能为空")
    @ApiModelProperty("累计调减手续费")
    private Integer adjustDownTotalFee;

    @NotNull(message = "累计调减罚息不能为空")
    @ApiModelProperty("累计调减罚息")
    private Integer adjustDownTotalInterest;

    @NotNull(message = "累计调减滞纳金不能为空")
    @ApiModelProperty("累计调减滞纳金")
    private Integer adjustDownTotalLateFee;

    @NotNull(message = "累计调减保费不能为空")
    @ApiModelProperty("累计调减保费")
    private Integer adjustDownTotalWarrantyFee;

    @ApiModelProperty("累计调减资产管理咨询费")
    private Integer adjustDownTotalAmcFee;

    @ApiModelProperty("累计调减提前结清手续费")
    private Integer adjustDownTotalEarlySettleFee;

    @ApiModelProperty("子成分信息")
    private SubComponentsInfo subComponentsInfo;

    @ApiModelProperty("分期成分调整比例|调减：分期成分调整比例不能为空")
    private List<PlanAdjustComponentV1> planAdjustComponentV1s;

    @Override
    public int compareTo(PlanInfoV1 o) {
      return this.getStageNo() - o.getStageNo();
    }

    public Map<ComponentsEnum, PlanAdjustComponentV1> planAdjustComponentMap() {
      return planAdjustComponentV1s.stream().collect(Collectors.toMap(PlanAdjustComponentV1::getComponent, Function.identity()));
    }
  }

  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  public static class SubComponentsInfo{

    @ApiModelProperty("剩余切线内保费")
    private Integer subWarrantyFeeIn;

    @ApiModelProperty("剩余切线外保费")
    private Integer subWarrantyFeeOut;

    @ApiModelProperty("累计调减切线内保费")
    private Integer adjustDownSubWarrantyFeeIn;

    @ApiModelProperty("累计调减切线外保费")
    private Integer adjustDownSubWarrantyFeeOut;
  }

  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  public static class PlanAdjustComponentV1 {

    @NotNull(message = "成分不能为空")
    @ApiModelProperty("成分")
    private ComponentsEnum component;

    @NotNull(message = "百分比不能为空")
    @Min(value = 0, message = "最小值为0")
    @ApiModelProperty("百分比")
    private Integer percent;

  }

  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  public static class PlanAdjustComponentOrderV1 implements Comparable<PlanAdjustComponentOrderV1> {

    @NotNull
    @ApiModelProperty("成分")
    private ComponentsEnum component;

    @NotNull
    @ApiModelProperty("顺序")
    private Integer order;

    @Override
    public int compareTo(PlanAdjustComponentOrderV1 o) {
      return this.getOrder() - o.getOrder();
    }
  }


}
