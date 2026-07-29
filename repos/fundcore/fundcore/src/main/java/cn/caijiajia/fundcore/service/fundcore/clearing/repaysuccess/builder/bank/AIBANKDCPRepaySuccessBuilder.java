package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.bank;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.CommonRepaySuccessBuilder;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author huchen
 */
@Component
@Slf4j
public class AIBANKDCPRepaySuccessBuilder  extends CommonRepaySuccessBuilder {

    @Override
    public boolean supportBuild(StageOrder stageOrder) {
        return BankEnum.AIBANKDCP.name().equals(stageOrder.getFund());
    }

    @Override
    protected List<RepayPlanStoreResult.RepayPlan> filterAssetPlans(List<RepayPlanStoreResult.RepayPlan> assetPlans, List<Integer> stageList) {
        log.info("AIBANKDCP还款filterAssetPlans, assetPlants={}, stageList={}", JSON.toJSONString(assetPlans), JSON.toJSONString(stageList));
        if (CollectionUtils.isEmpty(stageList)) {
            return assetPlans;
        }
        // 提前还当期 还款计划会变更 大于等于当前期次的都返回进行处理，更新stage_plan应还金额
        return assetPlans.stream().filter(repayPlan -> repayPlan.getStageNo() >= stageList.get(0)).collect(Collectors.toList());
    }

    @Override
    protected RepayPlanItemBo buildItem(RepayPlanStoreResult.RepayPlan assetPlan, BuildItemBo buildItemBo) {
        Map<Integer, RepayPlanItemBo> currRepayMap = buildItemBo.getOriRepayPlanItemMap();
        RepayPlanItemBo itemBo = new RepayPlanItemBo();
        BeanUtils.copyProperties(currRepayMap.get(assetPlan.getStageNo()), itemBo);

        // 构建还款成功引起的数据变更
        buildRepayUpdate(itemBo, assetPlan, buildItemBo);

        // 构建金额项（应还、未还、实还等）
        buildAmountItem(itemBo, buildItemBo, assetPlan);

        checkAndResetItemBo(itemBo,currRepayMap.get(assetPlan.getStageNo()),buildItemBo);
        return itemBo;
    }
}
