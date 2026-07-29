package cn.caijiajia.accountingoperation.common.constants;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

/**
 * 线下还款异常场景
 */
@Getter
@AllArgsConstructor
public enum ReserveErrorCodeEnum {

  APPOINTMENT_PROCESSING(1,"预约处理中"),
  EXPIRED(2,"超时失效"),
  ADJUST_FAIL(3,"调账提交失败"),
  OFFLINE_SUBMIT_FAIL(4, "线下还款提交失败"),
  OFFLINE_FAIL(5, "线下还款失败"),
  ADJUST_REJECTED(6, "工单踢退"),
  AMT_NOT_ENOUGH(7, "金额不足"),
  DATA_CHANGED(8, "账务变化"),
  MANUALLY_INVALIDATE(9, "人工置为失效"),
  MANUALLY_INVALIDATE_OTHER_OPERATOR(10, "他人置为失效"),
  EXCEPTION(50001, "系统异常，请联系开发人员"),
  RECORD_FAILED(50002, "入账失败"),
  REPAY_AMOUNT_LIMIT(50003, "还款金额超限"),
  OTHER_SETTLE_LIMIT(50004, "约定结清时间内不允许他人代还"),
  SELF_NOT_ENOUGH(50005, "他人代还"),
  ORDER_NOT_EXIST(50006, "订单信息不存在")
  ;
  private int code;
  private String desc;

  public static ReserveErrorCodeEnum matchEnum(int code){
    Optional<ReserveErrorCodeEnum> optional = Arrays.asList(ReserveErrorCodeEnum.values()).stream().filter(it -> it.getCode() == code).findFirst();
    return optional.orElse(ReserveErrorCodeEnum.EXCEPTION);
  }
}
