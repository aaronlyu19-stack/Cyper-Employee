package cn.caijiajia.fundcore.service.reconv2.repay.processor.abnormal;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.configuration.RepayReconConfig;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.reconv2.repay.processor.IRepayPlanProcessor;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * @author MJC
 * @create 2022/7/28
 * @desc 异常行：回退的还款计划处理
 **/
@Slf4j
@Service
public class BackRepayPlanProcessor implements IRepayPlanProcessor {

    @Autowired
    protected RepayReconConfig repayReconConfig;
    @Autowired
    protected ClearingRepayRepository clearingRepayRepository;

    @Override
    public int orderBy() {
        return Level.LOW_LEVEL.getLevel();
    }

    @Override
    public void process(FundCoreRepayReconContext context) {
        log.info("标准化还款对账，异常对账，回退处理还款计划,{}", JSON.toJSONString(context));
        Map<Integer, RepayPlanItemBo> origRepayPlanMap = context.getOrigRepayPlanMap();
        Pair<List<RepayPlanItemBo>, RepayPlanItemBo> back2Accum = context.getBack2Accum();
        RepayPlanItemBo originPlanItem = origRepayPlanMap.get(back2Accum.getRight().getStageNo());
        clearingRepayRepository.updateRepayPlanByBackRecon(back2Accum.getLeft(), back2Accum.getRight(), originPlanItem);
    }

    @Override
    public boolean support(FundCoreRepayReconContext context) {
        return context.getBack2Accum() != null;
    }
}
