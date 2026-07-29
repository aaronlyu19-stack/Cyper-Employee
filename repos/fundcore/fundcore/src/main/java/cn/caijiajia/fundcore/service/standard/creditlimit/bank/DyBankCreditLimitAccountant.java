package cn.caijiajia.fundcore.service.standard.creditlimit.bank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.creditlimit.CreditLimitAccountantContext;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.standard.creditlimit.CreditLimitAccountant;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * @desc ：东营银行 专属 会计师
 * @auth ：mickey
 * @date ：2022/11/28
 **/
@Slf4j
@Service
public class DyBankCreditLimitAccountant extends CreditLimitAccountant {


    @Override
    public boolean offer(CreditLimitAccountantContext context) {
        return Arrays.asList(BankEnum.DYCCB.name(), BankEnum.DYBANK.name()).contains(context.getMBank());
    }

    /**
     * 当前额度变更，只针对东营银行自己的表进行变更，其他不做处理
     *
     * @param context
     */
    @Override
    public void calculate(CreditLimitAccountantContext context) {
        if (BankEnum.DYCCB.name().equals(context.getMBank())) {
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.DYBANK.name());
                context.setMBank(BankEnum.DYBANK.name());
                super.calculate(context);
            } finally {
                DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.DYCCB.name());
            }
        } else {
            super.calculate(context);
        }

    }

    @Override
    protected Integer getCreditAvailableLimit(CreditLimitAccountantContext context) {
        Integer dyccbLendingAmount = getDyccbLendingAmount(context);
        Integer dybankLendingAmount = getDybankLendingAmount(context);
        int lendingAmount = dyccbLendingAmount + dybankLendingAmount;
        CreditInfo pCreditInfo = context.getPCreditInfo();
        int availableLimit = pCreditInfo.getCreditLimit() - lendingAmount;
        // 如果可用额度小于0，置0
        if (availableLimit < 0) {
            availableLimit = 0;
        }
        if (availableLimit > pCreditInfo.getCreditLimit()) {
            availableLimit = pCreditInfo.getCreditLimit();
        }
        return availableLimit;
    }

    private Integer getDybankLendingAmount(CreditLimitAccountantContext context) {

        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.DYBANK.name());
        List<StageOrder> stageOrders = this.stageService.querySuccessStageOrdersByUid(context.getMUid());

        if (CollectionUtils.isEmpty(stageOrders)) {
            return 0;
        }
        Integer sumPrincipal = stageOrders.stream().filter(stageOrder -> StagePlanStatusEnum.LENDING.name().equals(stageOrder.getFundStatus()))
                .map(stageOrder -> {
                    List<StagePlan> stagePlans = this.stageService.queryStagePlansByStageOrderNo(stageOrder.getStageOrderNo());
                    if (CollectionUtils.isEmpty(stagePlans)) {
                        return stageOrder.getAmount();
                    } else {
                        return stagePlans.stream().filter(stagePlan -> StagePlanStatusEnum.LENDING.name().equals(stagePlan.getFundStatus())).mapToInt(StagePlan::getPrincipal).sum();

                    }
                }).reduce(Integer::sum).orElse(0);
        return sumPrincipal;


    }

    private Integer getDyccbLendingAmount(CreditLimitAccountantContext context) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.DYCCB.name());

            List<StageOrder> stageOrders = this.stageService.querySuccessStageOrdersByUid(context.getMUid());
            if (CollectionUtils.isEmpty(stageOrders)) {
                return 0;
            }
            Integer sumPrincipal = stageOrders.stream().filter(stageOrder -> StagePlanStatusEnum.LENDING.name().equals(stageOrder.getFundStatus()))
                    .map(stageOrder -> {
                        List<StagePlan> stagePlans = this.stageService.queryStagePlansByStageOrderNo(stageOrder.getStageOrderNo());
                        if (CollectionUtils.isEmpty(stagePlans)) {
                            return stageOrder.getAmount();
                        } else {
                            return stagePlans.stream().filter(stagePlan -> StagePlanStatusEnum.LENDING.name().equals(stagePlan.getFundStatus())).mapToInt(StagePlan::getPrincipal).sum();

                        }
                    }).reduce(Integer::sum).orElse(0);
            return sumPrincipal;
        } finally {
            DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.DYBANK.name());
        }

    }

    @Override
    public int orderBy() {
        return Level.LOW_LEVEL.getLevel();
    }
}
