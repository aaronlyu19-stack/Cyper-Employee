package cn.caijiajia.feecalculator.service;

import com.google.common.collect.Lists;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class LogFlag {
  private Boolean repaySparkingIn = true;
  private Boolean repaySparkingOut = true;
  private Boolean lendSparkingIn = true;
  private Boolean lendSparkingOut = true;
  private Boolean queryContractLog = true;
  private Boolean queryStmtLog = true;
  private Boolean repayValidationLog = true;

  private Boolean repayChannelSparkingIn = true;
  private Boolean repayChannelSparkingOut = true;

  /**
   * 特定模式输出日志，其他日志默认关闭
   */
  private List<String> repayLogRepayTxnModel = Lists.newArrayList();

  /**
   * 指定订单输出
   */
  private List<String> repayLogOrders = Lists.newArrayList();
}
