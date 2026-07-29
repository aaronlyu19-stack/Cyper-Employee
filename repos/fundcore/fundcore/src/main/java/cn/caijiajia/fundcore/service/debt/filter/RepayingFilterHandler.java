package cn.caijiajia.fundcore.service.debt.filter;

import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.debt.DebtOrderFilterHandler;
import cn.caijiajia.fundcore.service.debt.DebtTransferContext;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 判断是否有还款中 或 hold账中
 */
@Service
public class RepayingFilterHandler implements DebtOrderFilterHandler {

    @Autowired
    private TransLogService transLogService;

    @Override
    public boolean supports(List<String> debtAssetIdList, String assetId) {
        return debtAssetIdList.contains(assetId);
    }

    /**
     * 判断是否存在还款unknown 或 hold账订单
     * @param context 债转订单过滤上下文
     * @return true:存在还款中或hold中，false:不存在
     */
    @Override
    public boolean handle(DebtTransferContext context) {
        // 查询trans_log
        List<TransLog> transLogs = transLogService.selectTransLogListByOrderNoAndTransType(context.getStageOrder().getStageOrderNo(), TransType.REPAY.name());
        boolean repayUnknownFlag = false;
        if (CollectionUtils.isNotEmpty(transLogs)) {
            repayUnknownFlag = transLogs.parallelStream().anyMatch(transLog -> TransResultStatus.UNKNOWN.name().equals(transLog.getResult()));
        }

        // 查询hold账标
        boolean holdFlag = CollectionUtils.isNotEmpty(context.getOriginRepayPlanItemBoList()) && context.getOriginRepayPlanItemBoList().parallelStream()
                .filter(repayPlanItemBo -> ClearingRepayPlanStatusEnum.NOT_REPAY.getCode() == repayPlanItemBo.getFundStatus())
                .anyMatch(repayPlanItemBo -> repayPlanItemBo.getDuePushDate() != null);

        return !repayUnknownFlag && !holdFlag;
    }



    @Override
    public int getOrder() {
        return 30;
    }
}
