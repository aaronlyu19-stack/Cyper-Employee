package cn.caijiajia.accountingoperation.service.workorder;

import cn.caijiajia.accountingoperation.common.constants.RebuildAuditStatusEnum;
import cn.caijiajia.accountingoperation.common.msg.AccountingAdjustMsg;
import cn.caijiajia.accountingoperation.common.msg.RebuildFailOrderMsg;
import cn.caijiajia.accountingoperation.common.msg.RepayReverseMsg;
import cn.caijiajia.accountingoperation.service.RebuildFailOrderService;
import cn.caijiajia.accountingoperation.service.RepayReverseService;
import com.google.common.base.Preconditions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Name: AccountingAdjustService<br>
 * Date: 2018/6/6<br>
 * Time: 下午4:26<br>
 *
 * @author yaocheng
 */
@Service
public class AccountingAdjustService {

    @Autowired
    private RepayReverseService repayReverseService;
    @Autowired
    private RebuildFailOrderService rebuildFailOrderService;

    public void receiveRebuildAdjust(AccountingAdjustMsg<?> msg) {
        final Object adjustMsg = msg.adjustMsg();
        switch (msg.getAdjustEvent()) {
            case REBUILD_FAIL_ORDER_EVENT:
                // the cast is safe because of conversion in cn.caijiajia.accountingoperation.common.msg.AccountingAdjustMsg.convertToBo
                RebuildFailOrderMsg rebuildFailOrderMsg = (RebuildFailOrderMsg) adjustMsg;
                rebuildFailOrderService.updateAdjustStatus(rebuildFailOrderMsg.getStageOrderNo(), RebuildAuditStatusEnum.ADJUST_SUCCESS);
                break;
            case REPAY_REVERSE_EVENT:
                // same reason
                RepayReverseMsg repayReverseMsg = (RepayReverseMsg) adjustMsg;
                repayReverseService.updateAdjustStatus(repayReverseMsg.getWorkOrderNo());
                break;
            default:
                Preconditions.checkState(false, "impossible");
        }
    }
}
