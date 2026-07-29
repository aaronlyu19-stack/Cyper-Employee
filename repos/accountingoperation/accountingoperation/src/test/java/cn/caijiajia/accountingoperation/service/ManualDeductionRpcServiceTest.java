package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.common.req.manualdeduction.RepayApplySubmitReq;
import com.alibaba.fastjson.JSON;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Spy;
//import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

/**
 * 人工扣款费用分摊
 * create date: 2020/8/27
 * @author yuzhimin
 */
@Ignore
//@RunWith(MockitoJUnitRunner.class)
public class ManualDeductionRpcServiceTest {

    @Spy
    private ManualDeductionRpcService manualDeductionRpcService;

    @Test
    public void allocateStagePlanListTest() {
        List<RepayApplySubmitReq.StagePlanItem> list = new ArrayList<>();
        list.add(RepayApplySubmitReq.StagePlanItem.builder()
                         .amount(100).build());
        list.add(RepayApplySubmitReq.StagePlanItem.builder()
                         .amount(99).build());
        list.add(RepayApplySubmitReq.StagePlanItem.builder()
                         .amount(98).build());

        List<RepayApplySubmitReq.StagePlanItem> allocatedStagePlanList =
                manualDeductionRpcService.allocateStagePlanList(list, 101);

        System.out.println(JSON.toJSONString(allocatedStagePlanList));
        Assert.assertEquals(allocatedStagePlanList.size(), 2);

        allocatedStagePlanList = manualDeductionRpcService.allocateStagePlanList(list, 100);
        System.out.println(JSON.toJSONString(allocatedStagePlanList));
        Assert.assertEquals(allocatedStagePlanList.size(), 1);

        allocatedStagePlanList = manualDeductionRpcService.allocateStagePlanList(list, 99);
        System.out.println(JSON.toJSONString(allocatedStagePlanList));
        Assert.assertEquals(allocatedStagePlanList.size(), 1);

        allocatedStagePlanList = manualDeductionRpcService.allocateStagePlanList(list, 200);
        System.out.println(JSON.toJSONString(allocatedStagePlanList));
        Assert.assertEquals(allocatedStagePlanList.size(), 3);
    }

}
