package cn.caijiajia.fundcore.dockingmigration.storer;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * @desc ：迁移存储器
 * @auth ：majc
 * @date ：2023/3/15
 **/
@Slf4j
@Service
public class MigrationStorer {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    protected ClearingRepayRepository clearingRepayRepository;

    @Transactional(rollbackFor = Exception.class)
    public void updateStagePlan(StagePlan stagePlan, RepayPlanItemBo repayPlanItemBo) {

        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andFundEqualTo(stagePlan.getFund())
                .andStageOrderNoEqualTo(stagePlan.getStageOrderNo())
                .andStageNoEqualTo(stagePlan.getStageNo());

        stagePlanService.updateStagePlanSelective(stagePlan,stagePlanExample);
        clearingRepayRepository.updateRepayPlanByDataSync(Arrays.asList(repayPlanItemBo));

    }

    @Transactional(rollbackFor = Exception.class)
    public void saveStagePlan(List<StagePlan> stagePlanList, List<RepayPlanItemBo> repayPlanItemBoList) {

        stagePlanService.insertStagePlanSelective(stagePlanList);
        clearingRepayRepository.saveRepayPlanByDataSync(repayPlanItemBoList);

    }

}
