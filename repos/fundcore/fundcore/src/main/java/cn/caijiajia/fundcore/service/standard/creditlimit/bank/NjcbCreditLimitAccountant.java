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
 * @desc ：南京银行 专属 会计师
 * @auth ：mickey
 * @date ：2022/11/28
 **/
@Slf4j
@Service
public class NjcbCreditLimitAccountant extends CreditLimitAccountant {


    @Override
    public boolean offer(CreditLimitAccountantContext context) {
        return Arrays.asList(BankEnum.NJCB.name(), BankEnum.NJBANK.name()).contains(context.getMBank());
    }

    /**
     * 当前额度变更，只针对东营银行自己的表进行变更，其他不做处理
     *
     * @param context
     */
    @Override
    public void calculate(CreditLimitAccountantContext context) {
        if (BankEnum.NJCB.name().equals(context.getMBank())) {
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.NJBANK.name());
                context.setMBank(BankEnum.NJBANK.name());
                super.calculate(context);
            } finally {
                DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.NJCB.name());
            }
        } else {
            super.calculate(context);
        }

    }

    @Override
    protected Integer getCreditAvailableLimit(CreditLimitAccountantContext context) {
        Integer lendingAmount1 = getNjcbLendingAmount(context);
        Integer lendingAmount2 = getNjbankLendingAmount(context);
        int lendingAmount = lendingAmount1 + lendingAmount2;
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

    private Integer getNjbankLendingAmount(CreditLimitAccountantContext context) {

        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.NJBANK.name());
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

    private Integer getNjcbLendingAmount(CreditLimitAccountantContext context) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.NJCB.name());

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
            DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.NJBANK.name());
        }

    }

    @Override
    public int orderBy() {
        return Level.LOW_LEVEL.getLevel();
    }
}
