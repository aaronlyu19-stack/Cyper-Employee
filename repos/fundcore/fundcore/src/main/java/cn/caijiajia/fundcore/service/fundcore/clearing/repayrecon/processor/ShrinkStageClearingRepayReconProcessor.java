package cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.processor;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconOperationContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingReconProcessorLevel;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import com.google.common.base.Functions;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/12/13
 * @desc 常用的 还款对账解析器
 **/
@Service
public class ShrinkStageClearingRepayReconProcessor extends AbstractClearingRepayReconProcessor {

    @Override
    public boolean ifParseCondition(RepayReconInfo repayReconInfo, ClearingRepayReconOperationContext context) {
        if (ClearingRepayLabelEnum.COMPENSATORY.getCode().equals(repayReconInfo.getActualLabel())) {
            return false;
        }
        Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = context.getRepayPlanItemBoList().stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));

        int currStagePrincipal = getPrincipalByStage(repayPlanItemBoMap, Integer.parseInt(repayReconInfo.getStage()));
        int nextStagePrincipal = getPrincipalByStage(repayPlanItemBoMap, Integer.parseInt(repayReconInfo.getStage()) + 1);
        if (nextStagePrincipal <= 0) {
            return false;
        }
        if (repayReconInfo.getActualRepaidPrincipal().intValue() >= (currStagePrincipal + nextStagePrincipal)) {
            return true;
        }
        return false;
    }

    private Integer getPrincipalByStage(Map<Integer, RepayPlanItemBo> repayPlanItemBoMap,Integer stageNo) {
        RepayPlanItemBo repayPlanItemBo = repayPlanItemBoMap.get(stageNo);
        if(repayPlanItemBo == null) {
            return 0;
        }
        return repayPlanItemBo.getDuePrincipal();
    }

    @Override
    public void process(RepayReconInfo repayReconInfo, ClearingRepayReconOperationContext context) {

        // 虚拟缩期的对账集合，如果存在对应的数据，在对其之后的还款计划进行数据模拟处理
        List<RepayReconInfo> shrinkRepayReconList = listShrinkRepayRecon(repayReconInfo, context.getStageOrder());
        for (RepayReconInfo info : shrinkRepayReconList) {
            reconHandle(info, context);
        }
    }

    /**
     * 资方代偿回购，导致trans_log 没有相关记录，导致的缩期数据填充
     *
     * @param repayReconInfo
     * @return
     */
    private List<RepayReconInfo> listShrinkRepayRecon(RepayReconInfo repayReconInfo, StageOrder stageOrder) {
        List<Integer> shrinkStageNoList = new ArrayList<>();
        int start = Integer.parseInt(repayReconInfo.getStage());
        for (int i = start; i < stageOrder.getTotalStage() + 1; i++) {
            shrinkStageNoList.add(i);
        }

        return fillRepayReconInfo(repayReconInfo, shrinkStageNoList, stageOrder.getStageOrderNo());
    }

    /**
     * 对缩期的还款计划，对对其数据进行模拟处理
     * 如 3期还款计划，只给了一期的数据，则对其剩余两期的数据进行模拟处理
     *
     * @param repayReconInfo
     * @param shrinkStageNoList
     * @param stageOrderNo
     * @return
     */
    private List<RepayReconInfo> fillRepayReconInfo(RepayReconInfo repayReconInfo, List<Integer> shrinkStageNoList, String stageOrderNo) {
        List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        if (CollectionUtils.isEmpty(stagePlanList) || CollectionUtils.isEmpty(shrinkStageNoList)) {
            return null;
        }
        Map<Integer, StagePlan> stagePlanMap = stagePlanList.stream().collect(Collectors.toMap(StagePlan::getStageNo, Functions.identity()));

        List<RepayReconInfo> repayReconInfoList = new ArrayList<>();
        for (int i = 0; i < shrinkStageNoList.size(); i++) {
            if (i == 0) {
                repayReconInfo.setActualRepaidPrincipal(stagePlanMap.get(Integer.parseInt(repayReconInfo.getStage())).getPrincipal());
                repayReconInfoList.add(repayReconInfo);
                continue;
            }
            Integer stage = shrinkStageNoList.get(i);
            StagePlan stagePlan = stagePlanMap.get(stage);
            RepayReconInfo fillReconInfo = RepayReconInfo.builder()
                    .transStatus(repayReconInfo.getTransStatus())
                    .transId(repayReconInfo.getTransId())
                    .reconType(ReconType.REPAY.toString())
                    .actualRepaidPrincipal(stagePlan.getPrincipal())
                    .transDate(repayReconInfo.getTransDate())
                    .stage(stage.toString())
                    .stageOrder(repayReconInfo.getStageOrder())
                    .actualLabel(repayReconInfo.getActualLabel())
                    .build();
            repayReconInfoList.add(fillReconInfo);
        }
        return repayReconInfoList;
    }

    @Override
    public ClearingReconProcessorLevel processorLevel() {
        return ClearingReconProcessorLevel.LOW_LEVEL;
    }
}
