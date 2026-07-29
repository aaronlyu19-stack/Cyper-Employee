package cn.caijiajia.loancore.component.service.repay.trial;

import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款行为
 */
@AllArgsConstructor
@Getter
public enum RepayTrialType {
  OVERDUE_REPAY(10, "逾期还款"),
  EARLY_SETTLE(20, "提前结清"),
  DUE_REPAY(30, "到期日还款"),
  EARLY_REPAY(40, "提前还款"),
  AFTER_EARLY_REPAY(50, "未来期还款"),
  FREE_REPAY(60, "灵活还款"),
  ALL_RECHARGE(70, "全回灌"),
  ;

  /**
   * 执行优先级
   */
  private int order;
  /**
   * 描述
   */
  private String desc;


  public static final List<RepayTrialType> repaySceneSortList = Arrays.stream(RepayTrialType.values()).sorted(Comparator.comparingInt(RepayTrialType::getOrder)).collect(Collectors.toList());

  /**
   * 需要重算的还款场景
   */
  public static final List<RepayTrialType> recalcRepaySceneList = Lists.newArrayList(EARLY_REPAY, EARLY_SETTLE);

  public static RepayTrialType instance(RepaySceneEnum repaySceneEnum) {
    return Arrays.stream(RepayTrialType.values()).filter(it -> it.name().equalsIgnoreCase(repaySceneEnum.name()))
        .findFirst().orElse(null);
  }

}
