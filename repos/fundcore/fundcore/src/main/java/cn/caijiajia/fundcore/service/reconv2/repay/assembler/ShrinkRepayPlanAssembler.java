package cn.caijiajia.fundcore.service.reconv2.repay.assembler;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.enums.ReconFileType;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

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
public class ShrinkRepayPlanAssembler extends BaseRepayPlanAssembler {


    @Override
    public void assemble(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        log.info("标准化还款对账，缩期的还款对账,{}", reconBo.getBankRepayNo());
        // 缩期的首期
        int stageNo = reconBo.getStageNo();
        StageOrder stageOrder = context.getStageOrder();
        List<RepayPlanItemBo> repayPlanItemBoList = repayPlanService.listRepayPlan(stageOrder.getId().longValue());
        Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = repayPlanItemBoList.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
        context.setOrigRepayPlanMap(repayPlanItemBoMap);
        Integer unpaidPrincipalSum = repayPlanItemBoList.stream().filter(v -> v.getStageNo() >= stageNo).map(RepayPlanItemBo::getUnpaidPrincipal).reduce(Integer::sum).orElse(0);
        if (reconChecker.overToleranceDif(unpaidPrincipalSum, reconBo.getActualRepaidPrincipal())) {
            log.warn("标准化还款对账，缩期的还款对账,不符和提前结清场景,总未还本金和{},本次缩期实还本金{}", unpaidPrincipalSum, reconBo.getActualRepaidPrincipal());
            throw new RuntimeException("标准化还款对账，缩期的还款对账,不符和提前结清场景");
        }
        RepayPlanItemBo minRepayPlan = repayPlanItemBoMap.get(reconBo.getStageNo());

        int remainPrincipal = reconBo.getActualRepaidPrincipal() - (unpaidPrincipalSum - minRepayPlan.getDuePrincipal());
        // 首期优先处理处理
        // 本金为缩期本金和 - 缩期首期之后的剩余本金和 作为首期本金
        reconBo.setSettleStatus("S");
        reconBo.setTransTotalAmount(IntegerMathUtil.minus(reconBo.getTransTotalAmount(), (IntegerMathUtil.minus(reconBo.getActualRepaidPrincipal(), remainPrincipal))));
        reconBo.setActualRepaidPrincipal(remainPrincipal);
        super.assemble(context, reconBo);


        for (RepayPlanItemBo repayPlanItemBo : repayPlanItemBoList) {
            // 小于首期的期数 不处理
            if (repayPlanItemBo.getStageNo() <= stageNo) {
                continue;
            }
            // 首期之后的订单，近存在本金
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
        log.info("标准化还款对账，缩期的还款对账处理结果,{}", JSON.toJSONString(context));
    }

    @Override
    public boolean support(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        if (ReconFileType.COMPENSATORY.equals(context.getReconType())) {
            return false;
        }
        Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = context.getOrigRepayPlanMap();
        RepayPlanItemBo repayPlanItemBo = repayPlanItemBoMap.get(reconBo.getStageNo());
        return reconBo.getActualRepaidPrincipal().intValue() > repayPlanItemBo.getDuePrincipal();
    }

    @Override
    public int orderBy() {
        return Level.LOW_LEVEL.getLevel();
    }
}
