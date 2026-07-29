package cn.caijiajia.fundcore.service.reconv2.joiner;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.enums.ReconRepayType;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author tengjunjie
 * @create 2022/9/25
 * @desc 没有成分，并且没有期数的，还款对账 拼接器
 **/
@Slf4j
@Service
public class NotAmountItemAndNotStageRepayReconJoiner extends AbstractRepayReconJoiner {

    @Override
    public void process(RepayReconBo reconBo, StageOrder stageOrder,FundCoreRepayReconContext repayReconContext) {
        TransLog transLog = getTransLog(reconBo, stageOrder,repayReconContext);
        reconBo.setStageNo(transLog.getBeginStage());
        RepayPlanItemBo repayPlan = repayPlanService.getRepayPlan(stageOrder.getId().longValue(), reconBo.getStageNo());
        Integer transTotalAmount = reconBo.getTransTotalAmount();
        Integer unpaidTotalPrincipalAmount = repayPlan.getDuePrincipal();
        if (transLog.getBeginStage() != transLog.getEndStage()) {
            List<RepayPlanItemBo> repayPlanItemBoList = repayPlanService.listRepayPlan(stageOrder.getId().longValue());
            unpaidTotalPrincipalAmount = repayPlanItemBoList.stream()
                    .filter(bo -> bo.getStageNo() >= transLog.getBeginStage() && bo.getStageNo() <= transLog.getEndStage())
                    .map(RepayPlanItemBo::getDuePrincipal).reduce(Integer::sum).orElse(0);
        }
        if (unpaidTotalPrincipalAmount > transTotalAmount) {
            log.warn("NotAmountItemAndNotStageRepayReconJoiner,orderNO:{},amt1:{},amt2:{}", stageOrder.getLoanReceiptNo(), unpaidTotalPrincipalAmount, transTotalAmount);
            throw new RuntimeException("金额成分拆分异常，交易金额不符合规范");
        }
        reconBo.setActualRepaidPrincipal(unpaidTotalPrincipalAmount);
        Integer balance = IntegerMathUtil.minus(transTotalAmount, unpaidTotalPrincipalAmount);
        Integer interest2Balance = IntegerMathUtil.minus(balance, repayPlan.getDueInterest());
        reconBo.setActualRepaidInterest(interest2Balance > 0 ? repayPlan.getDueInterest() : balance);
        if (interest2Balance <= 0) {
            return;
        }
        if (DateUtils.compareDate(repayPlan.getAgreedRepayDate(), reconBo.getTransDate()) > 0) {
            reconBo.setActualRepaidBreachEarlySettle(interest2Balance);
        } else {
            reconBo.setActualRepaidPenalty(interest2Balance);
        }

    }

    private TransLog getTransLog(RepayReconBo reconBo, StageOrder stageOrder, FundCoreRepayReconContext repayReconContext) {
        TransLog transLog = repayReconContext.getTransLog();
        if (transLog == null && ReconRepayType.S.name().equals(reconBo.getRepayType())) {
            String stageOrderNo = stageOrder.getStageOrderNo();
            TransLogExample example = new TransLogExample();
            example.createCriteria().andStageOrderNoEqualTo(stageOrderNo)
                    .andBankEqualTo(stageOrder.getFund()).andTransTypeEqualTo(TransType.INCOME.toString())
                    .andEndStageEqualTo(stageOrder.getTotalStage());
            List<TransLog> transLogs = transLogService.selectTransLogs(example);
            return transLogs.get(0);
        }
        if (transLog == null) {
            log.warn("该对账行无法获取对应期数,{}", JSON.toJSONString(reconBo));
            throw new RuntimeException("该对账行无法获取对应期数，请检查该对账行数据");
        }
        repayReconContext.setTransLog(transLog);
        return transLog;
    }

    @Override
    public boolean support(RepayReconBo reconBo, StageOrder stageOrder) {
        return notAmountItemAndNotStageNo(reconBo, stageOrder);
    }

    @Override
    public int orderBy() {
        return Level.LOW_LEVEL.getLevel();
    }

}
