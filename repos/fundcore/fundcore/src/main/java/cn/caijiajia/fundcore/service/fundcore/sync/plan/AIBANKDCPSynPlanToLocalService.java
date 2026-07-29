package cn.caijiajia.fundcore.service.fundcore.sync.plan;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


/**
 * @author huchen
 */
@Slf4j
@Service
@SupportBank(BankEnum.AIBANKDCP)
public class AIBANKDCPSynPlanToLocalService implements ISyncPlanToLocalService{

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sysStagePlan(List<RepayPlanStoreResult.RepayPlan> plans, RepayTransBo repayTransBo) {
        String orderNo = repayTransBo.getOrderNo();
        for (RepayPlanStoreResult.RepayPlan repayPlan : plans) {
            StagePlan updateStagePlan = new StagePlan();
            updateStagePlan.setTotalAmount(repayPlan.getTotalAmount());
            updateStagePlan.setPrincipal(repayPlan.getPrincipal());
            updateStagePlan.setInterest(repayPlan.getInterest());
            updateStagePlan.setDamageFee(repayPlan.getDamageFee());
            updateStagePlan.setOverFee(repayPlan.getOverFee());
            StagePlanExample example = new StagePlanExample();
            example.createCriteria().andStageOrderNoEqualTo(orderNo).andStageNoEqualTo(repayPlan.getStageNo())
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            stagePlanService.updateStagePlanSelective(updateStagePlan, example);
        }
    }
}
