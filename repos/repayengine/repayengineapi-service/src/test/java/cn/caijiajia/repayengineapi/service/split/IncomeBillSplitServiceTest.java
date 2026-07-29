package cn.caijiajia.repayengineapi.service.split;

import cn.caijiajia.repayengineapi.bo.RepaymentBill;
import cn.caijiajia.repayengineapi.integration.bo.RepayTrialRespBo;
import cn.caijiajia.repayengineapi.service.repo.RepaymentIncomeBillService;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;

/**
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/10/17 17:57
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class IncomeBillSplitServiceTest {


    @InjectMocks
    private IncomeBillSplitService incomeBillSplitService;

    @Mock
    private RepaymentIncomeBillService repaymentIncomeBillService;


    @Test
    public void createIncomeBillAndSave(){

        Mockito.doNothing().when(repaymentIncomeBillService).batchSaveIncomeBill(Mockito.any());

        ArrayList<RepayTrialRespBo.StagePlanTrialResult> trialResults = Lists.newArrayList(RepayTrialRespBo.StagePlanTrialResult.builder().stageOrderNo("111").repayScene("DUE_REPAY").build());

        ArrayList<RepayTrialRespBo> repayOrderBos = Lists.newArrayList(RepayTrialRespBo.builder().stageOrderNo("111").stagePlanTrialResultList(trialResults).build());

        incomeBillSplitService.createIncomeBillAndSave(RepaymentBill.builder().build(), repayOrderBos);
    }

    @Test
    public void createIncomeBill(){
        ArrayList<RepayTrialRespBo.StagePlanTrialResult> trialResults = Lists.newArrayList(RepayTrialRespBo.StagePlanTrialResult.builder().stageOrderNo("111").repayScene("DUE_REPAY").build());

        ArrayList<RepayTrialRespBo> repayOrderBos = Lists.newArrayList(RepayTrialRespBo.builder().stageOrderNo("111").stagePlanTrialResultList(trialResults).build());

        incomeBillSplitService.createIncomeBill(RepaymentBill.builder().build(),repayOrderBos);

    }

}
