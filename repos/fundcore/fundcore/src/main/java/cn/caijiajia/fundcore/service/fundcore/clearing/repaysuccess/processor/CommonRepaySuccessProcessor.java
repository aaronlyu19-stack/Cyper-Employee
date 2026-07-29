package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.processor;

import cn.caijiajia.fundcore.bo.clearing.ClearingRepaySuccessContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.sparkling.RepaySparklingRepayPlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

/**
 * @author MJC
 * @create 2021/7/13
 * @desc 通用处理二清还款成功构建者
 **/
@Slf4j
@Service
public class CommonRepaySuccessProcessor implements ClearingRepaySuccessProcessor {

    @Autowired
    protected ClearingCheckHelper clearingCheckHelper;
    @Autowired
    protected ClearingRepayRepository clearingRepayRepository;
    @Autowired
    protected RepaySparklingRepayPlanService repaySparklingRepayPlanService;


    @Override
    public void processor(ClearingRepaySuccessContext context) {
        Map<Integer, RepayPlanItemBo> oriRepayPlanItemBoMap = context.getOriRepayPlanItemBoMap();
        List<RepayPlanItemBo> changeRepayPlanItemList = context.getChangeRepayPlanItemList();
        StageOrder stageOrder = context.getStageOrder();

        // 更新还款计划
        updateRepayPlan(changeRepayPlanItemList, oriRepayPlanItemBoMap);

        // 二清对账后置处理
        clearingRepaySuccessAfter(stageOrder, oriRepayPlanItemBoMap, changeRepayPlanItemList);
    }


    /**
     * 更新还款计划
     *
     * @param changeRepayPlanItemList
     * @param currRepayPlanItemBoMap
     */
    protected void updateRepayPlan(List<RepayPlanItemBo> changeRepayPlanItemList, Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap) {
        clearingRepayRepository.updateRepayPlanByDueAdjust(changeRepayPlanItemList, currRepayPlanItemBoMap);
    }


    protected void clearingRepaySuccessAfter(StageOrder stageOrder, Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap, List<RepayPlanItemBo> changeRepayPlanItemList) {
        try {
            if (CollectionUtils.isEmpty(changeRepayPlanItemList)) {
                return;
            }
            for (RepayPlanItemBo repayPlanItemBo : changeRepayPlanItemList) {
                RepayPlanItemBo currBo = currRepayPlanItemBoMap.get(repayPlanItemBo.getStageNo());
                repaySparklingRepayPlanService.sendSettlementNotify(stageOrder, currBo, repayPlanItemBo);
            }
        } catch (Exception e) {
            log.warn("还款成功，发送消息异常");
        }
    }

    @Override
    public boolean support(StageOrder stageOrder) {
        return false;
    }


}
