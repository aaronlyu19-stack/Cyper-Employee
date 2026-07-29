package cn.caijiajia.fundcore.service.fundcore.sync.plan;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@SupportBank(BankEnum.ZAFR)
public class ZafrSyncPlanToLocalService implements ISyncPlanToLocalService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sysStagePlan(List<RepayPlanStoreResult.RepayPlan> plans, RepayTransBo repayTransBo) {
        String orderNo = repayTransBo.getOrderNo();
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());
        for (RepayPlanStoreResult.RepayPlan repayPlan : plans) {
            StagePlan updateStagePlan = new StagePlan();
            updateStagePlan.setTotalAmount(repayPlan.getTotalAmount());
            updateStagePlan.setPrincipal(repayPlan.getPrincipal());
            updateStagePlan.setInterest(repayPlan.getInterest());
            updateStagePlan.setDamageFee(repayPlan.getDamageFee());
            updateStagePlan.setOverFee(repayPlan.getOverFee());
            //更新扩展字段
            if (CollectionUtils.isNotEmpty(repayPlan.getComponents()) || CollectionUtils.isNotEmpty(repayPlan.getRealComponents())) {
                updateStagePlan.setExtraParam(JSON.toJSONString(RepayPlanStoreResult.RepayPlan.builder()
                        .components(repayPlan.getComponents())
                        .realComponents(repayPlan.getRealComponents())
                        .build()));
            }

            if (repayPlan.getCurrentStatus() != null && BankPlanStatusEnum.PAY_OFF.equals(repayPlan.getCurrentStatus())) {
                updateStagePlan.setHbStatus(BankPlanStatusEnum.PAY_OFF.toString());
                updateStagePlan.setFundStatus(BankPlanStatusEnum.PAY_OFF.toString());
                updateStagePlan.setActualAmount(getActualAmt(repayPlan));
                Date fundRepayTime = Optional.ofNullable(repayTransBo.getRepayResult().getRepayTime()).orElse(new Date());
                updateStagePlan.setFundRepaidTime(fundRepayTime);
                if (repayPlan.getStageNo().equals(stageOrder.getTotalStage())) {
                    StageOrder updateOrder = new StageOrder();
                    updateOrder.setId(stageOrder.getId());
                    updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
                    updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                    stageOrderService.updateByPrimaryKeySelective(updateOrder);
                }
            }
            StagePlanExample example = new StagePlanExample();
            example.createCriteria().andStageOrderNoEqualTo(orderNo).andStageNoEqualTo(repayPlan.getStageNo())
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            stagePlanService.updateStagePlanSelective(updateStagePlan, example);
        }
    }

    private Integer getActualAmt(RepayPlanStoreResult.RepayPlan repayPlan) {
        if (CollectionUtils.isNotEmpty(repayPlan.getRealComponents())) {
            for (BankStagePlanBo.BalanceItem item : repayPlan.getRealComponents()) {
                if (item.getType().equals(ComponentsEnum.AMOUNT.toString())) {
                    return item.getAmount();
                }
            }
        }
        return 0;
    }
}
