package cn.caijiajia.fundcore.service.reconv2.repay.assembler;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.enums.RepayActualType;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/12/13
 * @desc 常用的 还款对账解析器
 **/
@Slf4j
@Service
public class ShrinkLastRepayPlanAssembler extends BaseRepayPlanAssembler {


    @Override
    public void assemble(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        log.info("标准化还款对账，最后一期缩期的还款对账,{}", reconBo.getBankRepayNo());
        StageOrder stageOrder = context.getStageOrder();
        List<RepayPlanItemBo> repayPlanItemBoList = repayPlanService.listRepayPlan(stageOrder.getId().longValue());
        Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = repayPlanItemBoList.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
        context.setOrigRepayPlanMap(repayPlanItemBoMap);
        List<RepayPlanItemBo> collect = repayPlanItemBoList.stream().sorted(Comparator.comparing(RepayPlanItemBo::getStageNo, Comparator.reverseOrder())).collect(Collectors.toList());
        Integer totalPrincipal = reconBo.getActualRepaidPrincipal();
        for (RepayPlanItemBo repayPlanItemBo : collect) {
            totalPrincipal -= repayPlanItemBo.getDuePrincipal();

            if (totalPrincipal <= 0) {
                reconBo.setStageNo(repayPlanItemBo.getStageNo());
                reconBo.setSettleStatus("S");
                int actualTotalAmount = IntegerMathUtil.add(repayPlanItemBo.getDuePrincipal(), reconBo.getActualRepaidPenalty(), reconBo.getActualRepaidInterest(), reconBo.getActualRepaidBreachOverdue(),
                        reconBo.getActualRepaidBreachEarlySettle(), reconBo.getActualRepaidFee(), reconBo.getActualRepaidCharge());
                reconBo.setTransTotalAmount(actualTotalAmount);
                reconBo.setActualRepaidPrincipal(repayPlanItemBo.getDuePrincipal());
                super.assemble(context, reconBo);
                break;
            }
            RepayReconBo fillReconInfo = RepayReconBo.builder()
                    .bankRepayNo(reconBo.getBankRepayNo())
                    .bankTransNo(reconBo.getBankTransNo())
                    .stageNo(repayPlanItemBo.getStageNo())
                    .transStatus(reconBo.getTransStatus())
                    .settleStatus(reconBo.getSettleStatus())
                    .transDate(reconBo.getTransDate())
                    .repayType(reconBo.getRepayType())
                    .repayMode(reconBo.getRepayMode())
                    .actualType(reconBo.getActualType())
                    .transTotalAmount(repayPlanItemBo.getDuePrincipal())
                    .actualRepaidPrincipal(repayPlanItemBo.getDuePrincipal())
                    .build();

            super.assemble(context, fillReconInfo);
        }
        log.info("标准化还款对账，最后一期缩期的还款对账处理结果,{}", JSON.toJSONString(context));
    }


    @Override
    public boolean support(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        if (RepayActualType.COMPENSATORY.name().equals(reconBo.getActualType())) {
            return false;
        }
        Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = context.getOrigRepayPlanMap();
        RepayPlanItemBo repayPlanItemBo = repayPlanItemBoMap.get(reconBo.getStageNo());
        boolean ifLastStage = context.getStageOrder().getTotalStage() == reconBo.getStageNo();
        return ifLastStage && reconBo.getActualRepaidPrincipal().intValue() > repayPlanItemBo.getDuePrincipal()
                && checkActualPrincipalEqUnpaid(reconBo.getActualRepaidPrincipal(), context.getStageOrder());
    }

    private boolean checkActualPrincipalEqUnpaid(Integer actualRepaidPrincipal, StageOrder stageOrder) {
        List<RepayPlanItemBo> repayPlanItemBoList = repayPlanService.listRepayPlan(stageOrder.getId().longValue());
        Integer sumUnpaidPrincipal = 0;
        List<RepayPlanItemBo> sortPlanList = repayPlanItemBoList.stream().sorted(Comparator.comparing(RepayPlanItemBo::getStageNo, Comparator.reverseOrder())).collect(Collectors.toList());
        for (RepayPlanItemBo repayPlanItemBo : sortPlanList) {
            sumUnpaidPrincipal += repayPlanItemBo.getUnpaidPrincipal();
            if (sumUnpaidPrincipal == actualRepaidPrincipal.intValue()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int orderBy() {
        return Level.MIDDLE_LEVEL.getLevel();
    }
}
