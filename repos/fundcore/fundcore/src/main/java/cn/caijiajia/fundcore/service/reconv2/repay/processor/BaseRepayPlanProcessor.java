package cn.caijiajia.fundcore.service.reconv2.repay.processor;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.configuration.RepayReconConfig;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.reconv2.ReconCounter;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Slf4j
@Service
public class BaseRepayPlanProcessor implements IRepayPlanProcessor {


    @Autowired
    protected ClearingRepayRepository clearingRepayRepository;
    @Autowired
    protected RepayReconConfig repayReconConfig;
    @Autowired
    protected StagePlanService stagePlanService;
    @Autowired
    protected StageOrderService stageOrderService;
    @Autowired
    protected ReconCounter reconCounter;

    @Override
    public int orderBy() {
        return Level.BASIC_LEVEL.getLevel();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void process(FundCoreRepayReconContext context) {
        for (RepayPlanItemBo repayPlanItemBo : context.getChangeRepayPlanList()) {
            Map<Integer, RepayPlanItemBo> origRepayPlanMap = context.getOrigRepayPlanMap();
            updateRepayPlan(repayPlanItemBo, origRepayPlanMap.get(repayPlanItemBo.getStageNo()));
            updateStagePlan(repayPlanItemBo,context);
            if (repayPlanItemBo.getStageNo() == repayPlanItemBo.getTotalStage()
                && ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == repayPlanItemBo.getFundStatus() ) {
                updateStageOrder(context.getStageOrder(),repayPlanItemBo);
            }
            counter(repayPlanItemBo, context.getReconBo());
        }
    }

    private void counter(RepayPlanItemBo repayPlanItemBo, RepayReconBo reconBo) {
        try {
            reconCounter.incr(repayPlanItemBo.getAssetId(), reconBo.getReconDate(), reconBo.getActualType());
            reconCounter.cacheCounterAssetId(repayPlanItemBo.getFund(), reconBo.getReconDate(), repayPlanItemBo.getAssetId());
        } catch (Exception e) {
            log.warn("标准化还款对账,counter异常,{}", JSONObject.toJSONString(reconBo), e);
        }

    }

    private void updateStageOrder(StageOrder stageOrder, RepayPlanItemBo repayPlanItemBo) {
        stageOrderService.updatePayOff(stageOrder, repayPlanItemBo.getFundRepaidTime());
    }

    private void updateRepayPlan(RepayPlanItemBo currentRepayPlan, RepayPlanItemBo origRepayPlan) {
        clearingRepayRepository.updateRepayPlanByRecon(currentRepayPlan, origRepayPlan);
    }

    private void updateStagePlan(RepayPlanItemBo repayPlanItemBo, FundCoreRepayReconContext context) {
        stagePlanService.updatePayOff(repayPlanItemBo,context);
    }

    @Override
    public boolean support(FundCoreRepayReconContext context) {
        return true;
    }
}
