package cn.caijiajia.repayengineapi.service.split;

import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.integration.bo.RepayOrderBo;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;

/**
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/10/17 17:26
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepaymentBillSplitServiceTest {

    @InjectMocks
    private RepaymentBillSplitService repaymentBillSplitService;


    @Test
    public void createRepaymentBill(){

        ArrayList<RepayOrderBo.StagePlan> stagePlans = Lists.newArrayList(RepayOrderBo.StagePlan.builder().bank("bank").assetId("assetId").build());
        ArrayList<RepayOrderBo> repayOrderBos = Lists.newArrayList(RepayOrderBo.builder().bank("bank").assetId("assetId").stagePlanList(stagePlans).guaranteeCompany("sdf").build());


        repaymentBillSplitService.createRepaymentBill(RepayApply.builder().build(), repayOrderBos);
    }

}
