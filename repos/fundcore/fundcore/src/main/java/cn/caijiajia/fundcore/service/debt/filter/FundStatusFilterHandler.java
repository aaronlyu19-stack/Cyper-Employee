package cn.caijiajia.fundcore.service.debt.filter;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.debt.DebtOrderFilterHandler;
import cn.caijiajia.fundcore.service.debt.DebtTransferContext;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 判断订单是否已经结清 或 当期已经结清
 * 返回false 过滤该笔订单, true表示该订单满足债转
 */
@Service
public class FundStatusFilterHandler implements DebtOrderFilterHandler {

    @Override
    public boolean supports(List<String> debtAssetIdList, String assetId) {
        return debtAssetIdList.contains(assetId);
    }

    @Override
    public boolean handle(DebtTransferContext context) {
        // 判断订单是否已经结清
        if (isOrderPayOff(context)) {
            return false;
        }

        // 判断是否有分期未还清，
        return hasUnpaidInstallments(context);
    }

    private boolean isOrderPayOff(DebtTransferContext context) {
        return StageOrderStatus.PAY_OFF.name().equals(context.getStageOrder().getFundStatus());
    }

    private boolean hasUnpaidInstallments(DebtTransferContext context) {
        // 如果存在未还款的分期计划，则返回 true
        return context.getOriginRepayPlanItemBoList().stream()
                .anyMatch(repayPlanItemBo -> ClearingRepayPlanStatusEnum.NOT_REPAY.getCode() == repayPlanItemBo.getFundStatus());
    }

    @Override
    public int getOrder() {
        return 20;
    }

}
