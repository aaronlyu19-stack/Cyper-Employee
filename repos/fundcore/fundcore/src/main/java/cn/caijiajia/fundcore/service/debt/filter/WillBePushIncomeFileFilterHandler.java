package cn.caijiajia.fundcore.service.debt.filter;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.debt.DebtOrderFilterHandler;
import cn.caijiajia.fundcore.service.debt.DebtTransferContext;
import cn.caijiajia.fundcore.util.DateUtils;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 判断是否有当日待推送入账文件的订单
 */
@Service
public class WillBePushIncomeFileFilterHandler implements DebtOrderFilterHandler {


    @Override
    public boolean supports(List<String> debtAssetIdList, String assetId) {
        return debtAssetIdList.contains(assetId);
    }

    /**
     * 判断是否有当日待推送入账文件的订单
     * 判断逻辑：存在已结清的分期 但是实标为空，则排除
     * @param context 债转订单过滤上下文
     * @return 是否满足条件，true是满足债转，false不满足
     */
    @Override
    public boolean handle(DebtTransferContext context) {
        List<RepayPlanItemBo> repayPlanItemBoList = context.getOriginRepayPlanItemBoList();

        if (repayPlanItemBoList == null || repayPlanItemBoList.isEmpty()) {
            return false;
        }

        // 获取是否存在待推送入账文件 且 实标为空的订单， 如果存在，则返回false
        RepayPlanItemBo repayPlanItemBo = repayPlanItemBoList.stream()
                .filter(this::isValidRepayPlanForIncomeFile)
                .filter(repayPlanItem -> repayPlanItem.getActualLabel() == null)
                .max(Comparator.comparing(RepayPlanItemBo::getStageNo))
                .orElse(null);

        // 如果repayPlanItemBo 不为空，则说明存在待推送入账文件
        return Objects.isNull(repayPlanItemBo);
    }

    /**
     * 验证还款计划是否符合入账文件条件，还款状态已结清 且 还款时间是当前前
     * @param repayPlan 还款计划项
     * @return 是否符合条件
     */
    private boolean isValidRepayPlanForIncomeFile(RepayPlanItemBo repayPlan) {
        if (repayPlan == null) {
            return false;
        }

        return ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == repayPlan.getFundStatus()
                && repayPlan.getFundRepaidTime() != null
                && DateUtils.compareDate(repayPlan.getFundRepaidTime(), new Date()) <= 0;
    }

    @Override
    public int getOrder() {
        return 40;
    }

}
