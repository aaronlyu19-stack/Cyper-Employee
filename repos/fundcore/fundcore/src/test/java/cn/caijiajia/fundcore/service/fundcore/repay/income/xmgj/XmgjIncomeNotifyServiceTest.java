package cn.caijiajia.fundcore.service.fundcore.repay.income.xmgj;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.xmgj.XmgjCompensatoryReconService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.*;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class XmgjIncomeNotifyServiceTest extends BaseMockTest {

    @InjectMocks
    private XmgjIncomeNotifyService service;
    @Mock
    RepayConfigs repayConfigs;
    @Mock
    private BankBizDecisionService bankBizDecisionService;
    @Mock
    XmgjCompensatoryReconService xmgjCompensatoryReconService;
    @Mock
    private BizFlowFactory bizFlowFactory;


    @Test
    public void testCreateIncomeNotifyAndRun() {
        IncomeNotify incomeNotify = IncomeNotify.builder().bizSerial("1111")
                .stageOrderNo("1111")
                .uid("uid")
                .bank("XMGJBANK")
                .notifyPlans(Lists.newArrayList(IncomeNotify.NotifyPlan.builder().stageNo(1)
                        .principle(100).totalAmount(100)
                        .status(StagePlanStatusEnum.PAY_OFF.name())
                        .interest(100).realRepayAmount(100).stageOrderNo("1111").build()))
                .ext("{\"merchSerial\":\"1111\",\"settle\":true}")
                .deductChannel("channel")
                .build();
        Map<String,String> map = new HashMap<>();
        map.put(BankEnum.XMGJBANK.toString(),"1111");
        when(repayConfigs.getRepayBizkey()).thenReturn(map);
        List<Integer> stageNos = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        StagePlan stagePlan = new StagePlan();
        stagePlan.setIsMargin(false);
        stagePlan.setRepayDate(new Date());
        Mockito.doReturn(stagePlan).when(stagePlanService).getStagePlan(incomeNotify.getStageOrderNo(),1);
        Mockito.doReturn(false).when(stagePlanService).isStagePlanFundPayOff(incomeNotify.getStageOrderNo(),stageNos);
        Mockito.doReturn(new HashMap<>()).when(bankBizDecisionService).getBankBizDecision("XMGJBANK");
//        Mockito.doNothing().when(bizFlowFactory).runBizFlow(BankEnum.XMGJBANK.toString(),"1111",null,null,null);

        when(xmgjCompensatoryReconService.getFreeFeeDays()).thenReturn(0);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setTotalStage(3);
        Mockito.doReturn(stageOrder).when(stageOrderService).getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());

        doNothing().when(bizFlowFactory).runBizFlow(anyString(), anyString(),anyString(),anyMap(),any());

        service.createIncomeNotifyAndRun(incomeNotify);
    }

    @Test
    public void testBuildRepayDetailLog() {
        IncomeNotify.NotifyPlan notifyPlan = IncomeNotify.NotifyPlan.builder()
                .stageOrderNo("1111")
                .stageNo(1)
                .realRepayAmount(100)
                .principle(100)
                .interest(100)
                .fee(5)
                .warrantyFee(10)
                .lateFee(2)
                .merchantFee(2)
                .prepaymentFee(3)
                .build();
        service.buildRepayDetailLog(new IncomeNotify(),notifyPlan, new StageOrder());
    }

    @Test
    public void testBuildTransLog() {
        IncomeNotify incomeNotify = IncomeNotify.builder().bizSerial("1111")
                .stageOrderNo("1111")
                .uid("uid")
                .bank("XMGJBANK")
                .notifyPlans(Lists.newArrayList(IncomeNotify.NotifyPlan.builder().stageNo(1).realRepayAmount(100).stageOrderNo("1111").build()))
                .ext("{\"merchSerial\":\"1111\",\"settle\":true}")
                .deductChannel("channel")
                .build();

//        Mockito.doReturn(1).when(transLogMapper).insertSelective(new TransLog());
        service.buildTransLog(incomeNotify, new StageOrder());
    }

    @Test
    public void testRecordIncomeNotify() {
        IncomeNotify incomeNotify = IncomeNotify.builder()
                .notifyPlans(Lists.newArrayList(IncomeNotify.NotifyPlan.builder().stageNo(3).leftAmount(0).status("PAY_OFF").build()))
                .stageOrderNo("2222")
                .build();
        List<StagePlan> stagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setId(1);
        stagePlans.add(stagePlan);
//        Mockito.doNothing().when(stagePlanService).updateStagePlanSelective(null);
        List<Integer> nos = incomeNotify.getNotifyPlans().stream().map(notifyPlan -> notifyPlan.getStageNo()).collect(Collectors.toList());
        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(incomeNotify.getStageOrderNo(),nos);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setTotalStage(3);
        stageOrder.setStageOrderNo("2222");
        Mockito.doReturn(stageOrder).when(stageOrderService).getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
        doNothing().when(stagePlanService).updateStagePlanSelective(any());

//        Mockito.doReturn(1).when(stageOrderMapper).updateByPrimaryKeySelective(null);
//        Mockito.doReturn(1).when(stagePlanMapper).updateByExampleSelective(null,null);

        service.recordIncomeNotify(incomeNotify);
    }

    @Test
    public void testRecordIncomeNotify2() {
        IncomeNotify incomeNotify = IncomeNotify.builder()
                .notifyPlans(Lists.newArrayList(IncomeNotify.NotifyPlan.builder().stageNo(2).leftAmount(0).status("PAY_OFF").build(),
                        IncomeNotify.NotifyPlan.builder().stageNo(3).leftAmount(0).status("PAY_OFF").build()))
                .stageOrderNo("2222")
                .build();
        List<StagePlan> stagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setId(1);
        stagePlans.add(stagePlan);
//        Mockito.doNothing().when(stagePlanService).updateStagePlanSelective(null);
        List<Integer> nos = incomeNotify.getNotifyPlans().stream().map(notifyPlan -> notifyPlan.getStageNo()).collect(Collectors.toList());
        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(incomeNotify.getStageOrderNo(),nos);
         when(stagePlanService.getStagePlan(anyString(),anyInt())).thenReturn(stagePlan);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setTotalStage(3);
        stageOrder.setStageOrderNo("2222");
        Mockito.doReturn(stageOrder).when(stageOrderService).getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());

//        Mockito.doReturn(1).when(stageOrderMapper).updateByPrimaryKeySelective(null);
//        Mockito.doReturn(1).when(stagePlanMapper).updateByExampleSelective(null,null);
        doNothing().when(stagePlanService).updateStagePlanSelective(any());
        service.recordIncomeNotify(incomeNotify);
    }


    @Test
    public void testCreateRepayTransLog() {
        RepayReq repayReq = RepayReq.builder().bizSerial("1111")
                .uid("uid")
                .bank("XMGJBANK")
                .stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().stage(1).stageOrderNo("1111").build()))
                .ext(JSONObject.parseObject("{\"merchSerial\":\"1111\",\"settle\":true}"))
                .build();

//        Mockito.doReturn(1).when(transLogMapper).insertSelective(new TransLog());
        Mockito.doNothing().when(transLogService).insertSelective(any());
        service.createRepayTransLog(repayReq);
    }
}