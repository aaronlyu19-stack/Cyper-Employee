package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.sunline.cls.param.enums.ReserveStatus;

public class ReserveStatusConverter {

  /**
   * 转换核心状态
   */
  public static ReserveStatus convertLoanCoreStatus(ReserveStatusEnum result){
    switch(result){
      case SYNC:
        return ReserveStatus.SYNC;
      case MATCH:
        return ReserveStatus.MATCH;
      case SUCCESS:
        return ReserveStatus.SUCCESS;
      case FAIL:
        return ReserveStatus.FAIL;
      case INVALID:
        return ReserveStatus.INVALID;
      default:
        return null;
    }
  }

}
