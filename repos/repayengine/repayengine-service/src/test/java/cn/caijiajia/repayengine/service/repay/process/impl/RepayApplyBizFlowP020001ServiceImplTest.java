package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/5/27
 */
public class RepayApplyBizFlowP020001ServiceImplTest {

    @Test
    public void refreshStageNo() {
        java.util.List<RepayApplyReq.StageRepayApply> target1List = Lists.newArrayList(RepayApplyReq.StageRepayApply.builder()
                .stagePlanNo("testPlan1")
                .stageNo(1)
                .build());
        List<StageOrderWrapper.StagePlan> source1List = Lists.newArrayList(StageOrderWrapper.StagePlan.builder()
                .stagePlanNo("testPlan1")
                .stageNo(2)
                .build());
        RepayApplyBizFlowP020001ServiceImpl.refreshStageNo(target1List, source1List);
        Assert.assertEquals(2, target1List.get(0).getStageNo().longValue());

        java.util.List<RepayApplyReq.StageRepayApply> target2List = Lists.newArrayList(RepayApplyReq.StageRepayApply.builder()
                .stagePlanNo("testPlan1")
                .build());
        List<StageOrderWrapper.StagePlan> source2List = Lists.newArrayList(StageOrderWrapper.StagePlan.builder()
                .stagePlanNo("testPlan2")
                .stageNo(22)
                .build());
        RepayApplyBizFlowP020001ServiceImpl.refreshStageNo(target2List, source2List);
        Assert.assertNull(target2List.get(0).getStageNo());

        java.util.List<RepayApplyReq.StageRepayApply> target3List = Lists.newArrayList(RepayApplyReq.StageRepayApply.builder()
                .stagePlanNo("testPlan1")
                .build());
        List<StageOrderWrapper.StagePlan> source3List = Lists.newArrayList(StageOrderWrapper.StagePlan.builder()
                .stagePlanNo("testPlan1")
                .stageNo(2)
                .build());
        RepayApplyBizFlowP020001ServiceImpl.refreshStageNo(target3List, source3List);
        Assert.assertEquals(2, target3List.get(0).getStageNo().longValue());

        java.util.List<RepayApplyReq.StageRepayApply> target4List = Lists.newArrayList(RepayApplyReq.StageRepayApply.builder()
                .build());
        List<StageOrderWrapper.StagePlan> source4List = Lists.newArrayList(StageOrderWrapper.StagePlan.builder()
                .stagePlanNo("testPlan1")
                .stageNo(2)
                .build());
        RepayApplyBizFlowP020001ServiceImpl.refreshStageNo(target4List, source4List);
        Assert.assertNull(target4List.get(0).getStageNo());

    }
}
