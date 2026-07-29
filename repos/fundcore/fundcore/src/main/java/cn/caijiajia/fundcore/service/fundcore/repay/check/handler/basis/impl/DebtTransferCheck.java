package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.basis.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.CompensatoryRepurchaseRuleModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.DebtTransferLabelEnum;
import cn.caijiajia.fundcore.service.debt.DebtOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.basis.IBasisCheck;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 债转校验，如果打了预债转 或 债转标则返回扣款失败，走兜底扣
 */
@Service
public class DebtTransferCheck implements IBasisCheck {

    @Autowired
    private DebtOrderService debtOrderService;

    @Autowired
    private RedisSerivce redisSerivce;

    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, CompensatoryRepurchaseRuleModule compensatoryRepurchaseRuleModule) {
        StageOrder stageOrder = context.getStageOrder();

        // 判断是否开始债转
        String debtStartKey = debtOrderService.buildDebtFileStartTimeRedisKey(repayTransBo.getAssetId());
        if (redisSerivce.hasKey(debtStartKey)) {
            throw CommonExceptionFactory.debtTransferException;
        }

        // 判断是否打了预债转 或 债转标
        String debtTransferLabel = stageOrder.getDebtTransferLabel();
        if (debtTransferLabel != null && (debtTransferLabel.equals(DebtTransferLabelEnum.TRANSFER_PRE.name()) || debtTransferLabel.equals(DebtTransferLabelEnum.TRANSFER_OUT.name()))) {
            throw CommonExceptionFactory.debtTransferException;
        }

    }

    @Override
    public BasisCheckType scene() {
        return BasisCheckType.DEBT_TRANSFER_CHECK;
    }
}
