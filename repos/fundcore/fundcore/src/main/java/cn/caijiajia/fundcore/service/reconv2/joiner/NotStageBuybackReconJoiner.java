package cn.caijiajia.fundcore.service.reconv2.joiner;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.enums.RepayActualType;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author yuboyang
 * @create 2022/10/31
 * @desc 没有期数的回购，还款对账 拼接器
 **/
@Slf4j
@Service
public class NotStageBuybackReconJoiner extends AbstractRepayReconJoiner {

    @Override
    public void process(RepayReconBo reconBo, StageOrder stageOrder, FundCoreRepayReconContext repayReconContext) {
        TransLog transLog = repayReconContext.getTransLog();
        if (transLog != null) {
            reconBo.setStageNo(transLog.getBeginStage());
            return;
        }
        List<RepayPlanItemBo> repayPlanItemBoList = repayPlanService.listRepayPlan(stageOrder.getId().longValue());

        Integer stage = repayPlanItemBoList.stream()
                .filter(repayPlanItemBo -> repayPlanItemBo.getFundStatus().intValue() != 3)
                .map(RepayPlanItemBo::getStageNo)
                .reduce(Integer::min)
                .orElse(0);

        reconBo.setStageNo(stage);
    }

    @Override
    public boolean support(RepayReconBo reconBo, StageOrder stageOrder) {
//       return notStageNo(reconBo, stageOrder) && RepayActualType.BUYBACK.name().equals(reconBo.getActualType());
        //苏宁银行线下还款会落代偿标，所以代偿逻辑不走这里，用还款号关联trans_log查询
        return  notStageNo(reconBo, stageOrder)
                && (RepayActualType.BUYBACK.name().equals(reconBo.getActualType()) || RepayActualType.COMPENSATORY.name().equals(reconBo.getActualType()))
                && !BankEnum.SNBANK.name().equals(stageOrder.getFund());
    }

    @Override
    public int orderBy() {
        return Level.MIDDLE_LEVEL.getLevel();
    }

}
