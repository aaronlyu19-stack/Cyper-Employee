package cn.caijiajia.fundcore.service.reconv2.backrecon;

import cn.caijiajia.framework.exceptions.RepayReconBizException;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.reconv2.prehandler.RepayReconPreHandlerFactory;
import cn.caijiajia.fundcore.service.reconv2.repay.assembler.RepayPlanAssemblerFactory;
import cn.caijiajia.fundrecon.bo.reconv2.FileReconContext;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconLineContext;
import cn.caijiajia.fundrecon.service.reconv2.backrecon.biz.BaseRepayBackReconBizHandler;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @desc ：回退还款对账执行器
 * @auth ：majc
 * @date ：2023/4/4
 **/
@Slf4j
@Service
public class RepayBackReconBizHandler extends BaseRepayBackReconBizHandler<FundCoreRepayReconContext> {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private RepayPlanAssemblerFactory repayPlanAssemblerFactory;
    @Autowired
    private RepayReconPreHandlerFactory repayReconPreHandlerFactory;
    @Autowired
    private RepayBackReconProcessor repayBackReconProcessor;

    @Override
    public FundCoreRepayReconContext before(FileReconContext context, RepayReconLineContext lineContext) {
        RepayReconBo reconBo = lineContext.getReconBo();
        FundCoreRepayReconContext repayReconContext = new FundCoreRepayReconContext();
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(reconBo.getBankTransNo());
        if (stageOrder == null) {
            stageOrder = stageOrderService.getStageOrderByTransSerial(reconBo.getBankTransNo());
        }
        if (stageOrder == null) {
            stageOrder = stageOrderService.getStageOrderByStageOrderNo(reconBo.getBankTransNo());
        }
        if (stageOrder == null) {
            throw new RepayReconBizException("标准化还款对账，无对应订单数据");
        }
        repayReconContext.setReconType(context.getReconType());
        repayReconContext.setBank(context.getBank());
        repayReconContext.setAssetId(context.getAssetId());
        repayReconContext.setStageOrder(stageOrder);
        repayReconContext.setForceScene(context.getForceScene());
        String lockKey = ClearingCommonHelper.lockKey(stageOrder.getFund(), stageOrder.getStageOrderNo());
        repayReconContext.setLockKey(lockKey);
        distributedLock.lock(lockKey);

        // 对对账行数据进行预处理，使其符合标准对账行数据规则
        preHandReconBo(stageOrder, lineContext,repayReconContext);

        Map<Integer, RepayPlanItemBo> origRepayPlanMap = new HashMap<>();
        RepayPlanItemBo origRepayPlan = repayPlanService.getRepayPlan(stageOrder.getId().longValue(), reconBo.getStageNo());
        if (origRepayPlan == null) {
            throw new RepayReconBizException("标准化还款对账，无对应还款计划数据");
        }

        origRepayPlanMap.put(origRepayPlan.getStageNo(), origRepayPlan);
        repayReconContext.setOrigRepayPlanMap(origRepayPlanMap);
        return repayReconContext;
    }

    /**
     * 对对账行数据进行预处理，使其符合标准对账行数据规则
     *
     * @param stageOrder
     * @param lineContext
     */
    private void preHandReconBo(StageOrder stageOrder, RepayReconLineContext lineContext,FundCoreRepayReconContext repayReconContext) {
        repayReconPreHandlerFactory.preHand(stageOrder, lineContext, repayReconContext);
    }

    @Override
    public void handBack(Pair<FileReconContext, FundCoreRepayReconContext> pair, RepayReconLineContext lineContext) {
        RepayReconBo reconBo = lineContext.getReconBo();
        FundCoreRepayReconContext right = pair.getRight();
        repayBackReconProcessor.assembleBackBizData(right, reconBo);
    }

    @Override
    protected void changeBackBizData(FundCoreRepayReconContext right) {
        repayBackReconProcessor.changeBackBizData(right);
    }

    @Override
    public boolean support(FileReconContext context) {
        return true;
    }
}
