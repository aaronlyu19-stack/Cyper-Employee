package cn.caijiajia.fundcore.service.reconv2.prehandler;

import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconLineContext;
import cn.caijiajia.fundrecon.enums.ReconFlowStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2022/9/2
 * @desc 没有期数的，还款对账 拼接器
 **/
@Slf4j
@Service
public class MergeTransRepayReconPreHandler extends AbstractRepayReconPreHandler {


    @Override
    public void preHand(StageOrder stageOrder, RepayReconLineContext lineContext, FundCoreRepayReconContext repayReconContext) {
        RepayReconBo reconBo = lineContext.getReconBo();
        if (CollectionUtils.isEmpty(lineContext.getReconBoByTransNos()) || StringUtils.isBlank(reconBo.getBankRepayNo())) {
            join(reconBo, stageOrder, repayReconContext);
            return;
        }
        List<RepayReconBo> reconBoByTransNos = lineContext.getReconBoByTransNos().stream()
                .filter(v -> reconBo.getBankTransNo().equals(v.getBankTransNo()) && reconBo.getBankRepayNo().equals(v.getBankRepayNo()))
                .filter(v -> reconBo.getStageNo().equals(v.getStageNo()))
                .filter(v -> !v.getReconId().equals(reconBo.getReconId()))
                .filter(v -> !ReconFlowStatus.S.name().equals(v.getFlowStatus()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(reconBoByTransNos)) {
            join(reconBo, stageOrder, repayReconContext);
            return;
        }

        List<Long> updateReconIds = new ArrayList<>();
        for (RepayReconBo repayReconBo : reconBoByTransNos) {
            reconBo.setTransTotalAmount(IntegerMathUtil.add(reconBo.getTransTotalAmount(), repayReconBo.getTransTotalAmount()));
            reconBo.setReduAmount(IntegerMathUtil.add(reconBo.getReduAmount(), repayReconBo.getReduAmount()));
            reconBo.setActualRepaidPrincipal(IntegerMathUtil.add(reconBo.getActualRepaidPrincipal(), repayReconBo.getActualRepaidPrincipal()));
            reconBo.setActualRepaidInterest(IntegerMathUtil.add(reconBo.getActualRepaidInterest(), repayReconBo.getActualRepaidInterest()));
            reconBo.setActualRepaidPenalty(IntegerMathUtil.add(reconBo.getActualRepaidPenalty(), repayReconBo.getActualRepaidPenalty()));
            reconBo.setActualRepaidFee(IntegerMathUtil.add(reconBo.getActualRepaidFee(), repayReconBo.getActualRepaidFee()));
            reconBo.setActualRepaidBreachEarlySettle(IntegerMathUtil.add(reconBo.getActualRepaidBreachEarlySettle(), repayReconBo.getActualRepaidBreachEarlySettle()));
            reconBo.setActualRepaidBreachOverdue(IntegerMathUtil.add(reconBo.getActualRepaidBreachOverdue(), repayReconBo.getActualRepaidBreachOverdue()));
            reconBo.setActualRepaidCharge(IntegerMathUtil.add(reconBo.getActualRepaidCharge(), repayReconBo.getActualRepaidCharge()));
            repayReconBo.setAssetId(stageOrder.getAssetId());
            updateReconIds.add(repayReconBo.getReconId());
        }
        lineContext.setUpdateReconIds(updateReconIds);
        join(reconBo, stageOrder, repayReconContext);
    }

    @Override
    public int orderBy() {
        return Level.LOW_LEVEL.getLevel();
    }

    @Override
    public boolean support(StageOrder stageOrder, RepayReconLineContext lineContext, FundCoreRepayReconContext repayReconContext) {
        return !notStageNo(stageOrder, lineContext)
                && reconChecker.needMergeTrans(lineContext.getReconBo().getBank());
    }
}
