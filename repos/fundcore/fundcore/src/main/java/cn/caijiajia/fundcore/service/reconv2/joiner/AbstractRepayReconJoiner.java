package cn.caijiajia.fundcore.service.reconv2.joiner;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.reconv2.checker.ReconChecker;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * @author MJC
 * @create 2022/9/2
 * @desc 通用 还款对账 拼接器。 用于处理对账非标的场景，进行数据拼接
 **/
@Slf4j
public abstract class AbstractRepayReconJoiner implements IRepayReconJoiner {

    @Autowired
    protected TransLogService transLogService;
    @Autowired
    protected RepayPlanService repayPlanService;
    @Autowired
    protected ReconChecker reconChecker;

    public static final List<Function<RepayReconBo, Object>> ALL_AMOUNT_ITEM = Arrays.asList(RepayReconBo::getActualRepaidPrincipal,
            RepayReconBo::getActualRepaidInterest, RepayReconBo::getActualRepaidPenalty, RepayReconBo::getActualRepaidFee,
            RepayReconBo::getActualRepaidCharge, RepayReconBo::getActualRepaidBreachOverdue, RepayReconBo::getActualRepaidBreachEarlySettle);


    public boolean notAmountItem(RepayReconBo reconBo, StageOrder stageOrder) {
        boolean allAmountItemNull = true;
        for (Function function : ALL_AMOUNT_ITEM) {
            Object apply = function.apply(reconBo);
            if (apply != null) {
                allAmountItemNull = false;
            }
        }
        return allAmountItemNull && Optional.ofNullable(reconBo.getTransTotalAmount()).orElse(0) > 0;
    }


    public boolean notStageNo(RepayReconBo reconBo, StageOrder stageOrder) {
        if (null == reconBo.getStageNo() || reconBo.getStageNo() == 0) {
            return true;
        }
        return false;
    }

    public boolean notAmountItemAndNotStageNo(RepayReconBo reconBo, StageOrder stageOrder) {
        return notAmountItem(reconBo,stageOrder) && notStageNo(reconBo,stageOrder);
    }
}
