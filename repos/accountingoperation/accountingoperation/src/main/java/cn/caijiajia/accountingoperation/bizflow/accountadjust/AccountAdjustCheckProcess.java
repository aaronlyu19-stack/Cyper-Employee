package cn.caijiajia.accountingoperation.bizflow.accountadjust;


import cn.caijiajia.accountingoperation.bizflow.BaseMyBizFlowProcess;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.constants.ReserveAdjustTypeEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


/**
 * <pre>
 * 检查是否调账
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/30
 */
@Service("accountAdjustCheckProcess")
@Slf4j
public class AccountAdjustCheckProcess extends BaseMyBizFlowProcess<OfflineRepayReserveContext> {
  protected static final String KEY ="accountAdjustCheckProcess";

  @Override
  protected ProcessResult process(ProcessContext<OfflineRepayReserveContext> processContext,
                                  OfflineRepayReserveContext context) {
    log.info("accountAdjustCheckProcess start {} ",context.getReserveNo());
    OfflineRepayReserveInfoItem infoItem = context.getRepayDetail().getOfflineRepayReserveInfoItem();
    if(ReserveAdjustTypeEnum.ADJUST.name().equalsIgnoreCase(infoItem.getIsAccountAdjust())){
      return successWithTrueFlag(processContext,KEY);
    }
    return successWithFalseFlag(processContext,KEY);
  }

  @Override
  public String getName() {
    return "检查是否调账";
  }
}
