package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.processor.scene;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.processor.CommonRepaySuccessProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @author MJC
 * @create 2021/7/13
 * @desc 通用处理二清还款成功构建者
 **/
@Slf4j
@Service
public class StandardBenefitRepaySuccessProcessor extends CommonRepaySuccessProcessor {


    @Override
    protected void updateRepayPlan(List<RepayPlanItemBo> changeRepayPlanItemList, Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap) {
        clearingRepayRepository.updateRepayPlanByDueAdjustAndNotSettle(changeRepayPlanItemList, currRepayPlanItemBoMap);
    }

    @Override
    public boolean support(StageOrder stageOrder) {
        return clearingCheckHelper.ifStandardBenefitBanks(stageOrder.getFund());
    }

}
