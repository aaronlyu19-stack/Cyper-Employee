package cn.caijiajia.fundcore.service.fundcore.repay.income.dyccb;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.*;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class DyccbIncomeNotifyServiceTest extends BaseMockTest {

    @InjectMocks
    DyccbIncomeNotifyService service;
    @Mock
    private BizFlowFactory bizFlowFactory;
    @Mock
    private BankBizDecisionService bankBizDecisionService;
    @Mock
    private RepayConfigs repayConfigs;

    @Test
    public void createIncomeNotifyAndRun() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("merchSerial", "1111");
        jsonObject.put("online", "false");
        jsonObject.put("multiShare", "false");
        jsonObject.put("settle", "true");
        jsonObject.put("payFinishTime", DateUtils.addDay(new Date(), 0));
        IncomeNotify incomeNotify = IncomeNotify.builder().bizSerial("1111")
                .stageOrderNo("1111")
                .uid("uid")
                .bank("SRCBANK")
                .notifyPlans(Lists.newArrayList(IncomeNotify.NotifyPlan.builder().stageNo(3)
                        .principle(100).totalAmount(100)
                        .leftAmount(0)
                        .status(StagePlanStatusEnum.PAY_OFF.name())
                        .interest(100)
                        .realRepayAmount(100)
                        .stageOrderNo("1111")
                        .repayDate(DateUtils.addDay(new Date(), -2))
                        .build()))
                .ext(jsonObject.toJSONString())
                .deductChannel("channel")
                .build();

        when(stagePlanService.isStagePlanFundPayOff(anyString(), anyList())).thenReturn(false);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setId(1);
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), -2));
        stagePlan.setTotalStage(3);
        stagePlan.setStageNo(3);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        when(stagePlanService.getStagePlan(anyString(), anyInt())).thenReturn(stagePlan);

        Map<String, Integer> fundcoreRepayGracePeriod = Maps.newHashMap();
        fundcoreRepayGracePeriod.put(BankEnum.SRCBANK.name(), 10);
        when(configs.getFundcoreRepayGracePeriod()).thenReturn(fundcoreRepayGracePeriod);

        when(stagePlanService.getStagePlans(anyString(), anyList())).thenReturn(Arrays.asList(stagePlan));

        Map<String, String> map = new HashMap<>();
        map.put("SRCBANK", "bs_key");
        when(repayConfigs.getRepayBizkey()).thenReturn(map);

        when(bankBizDecisionService.getBankBizDecision(anyString())).thenReturn(new HashMap<>());

        when(stagePlanService.getLastStagePlan(any())).thenReturn(stagePlan);

        doNothing().when(bizFlowFactory).runBizFlow(anyString(), anyString(), anyString(), anyMap(), any());

        service.createIncomeNotifyAndRun(incomeNotify);
    }


    @Test
    public void createIncomeNotifyAndRun1() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("merchSerial", "1111");
        jsonObject.put("online", "false");
        jsonObject.put("multiShare", "false");
        jsonObject.put("settle", "true");
        jsonObject.put("payFinishTime", DateUtils.addDay(new Date(), 0));
        IncomeNotify incomeNotify = IncomeNotify.builder().bizSerial("1111")
                .stageOrderNo("1111")
                .uid("uid")
                .bank("SRCBANK")
                .notifyPlans(Lists.newArrayList(IncomeNotify.NotifyPlan.builder().stageNo(3)
                        .principle(100).totalAmount(100)
                        .leftAmount(0)
                        .status(StagePlanStatusEnum.PAY_OFF.name())
                        .interest(100)
                        .realRepayAmount(100)
                        .stageOrderNo("1111")
                        .repayDate(DateUtils.addDay(new Date(), -2))
                        .build()))
                .ext(jsonObject.toJSONString())
                .deductChannel("channel")
                .build();

        when(stagePlanService.isStagePlanFundPayOff(anyString(), anyList())).thenReturn(false);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setId(1);
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), 1));
        stagePlan.setTotalStage(3);
        stagePlan.setStageNo(3);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        when(stagePlanService.getStagePlan(anyString(), anyInt())).thenReturn(stagePlan);

        Map<String, Integer> fundcoreRepayGracePeriod = Maps.newHashMap();
        fundcoreRepayGracePeriod.put(BankEnum.SRCBANK.name(), 10);
        when(configs.getFundcoreRepayGracePeriod()).thenReturn(fundcoreRepayGracePeriod);

        when(stagePlanService.getStagePlans(anyString(), anyList())).thenReturn(Arrays.asList(stagePlan));

        Map<String, String> map = new HashMap<>();
        map.put("SRCBANK", "bs_key");
        when(repayConfigs.getRepayBizkey()).thenReturn(map);

        when(bankBizDecisionService.getBankBizDecision(anyString())).thenReturn(new HashMap<>());

        when(stagePlanService.getLastStagePlan(any())).thenReturn(stagePlan);

        doNothing().when(bizFlowFactory).runBizFlow(anyString(), anyString(), anyString(), anyMap(), any());

        service.createIncomeNotifyAndRun(incomeNotify);
    }

    @Test
    public void buildRepayDetailLog() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("merchSerial", "1111");
        jsonObject.put("online", "false");
        jsonObject.put("multiShare", "false");
        jsonObject.put("settle", "true");
        jsonObject.put("payFinishTime", DateUtils.addDay(new Date(), 0));
        IncomeNotify incomeNotify = IncomeNotify.builder().bizSerial("1111")
                .stageOrderNo("1111")
                .uid("uid")
                .bank("SRCBANK")
                .notifyPlans(Lists.newArrayList(IncomeNotify.NotifyPlan.builder().stageNo(3)
                        .principle(100).totalAmount(100)
                        .leftAmount(0)
                        .status(StagePlanStatusEnum.PAY_OFF.name())
                        .interest(100)
                        .realRepayAmount(100)
                        .stageOrderNo("1111")
                        .repayDate(DateUtils.addDay(new Date(), -2))
                        .build()))
                .ext(jsonObject.toJSONString())
                .deductChannel("channel")
                .build();
        service.buildRepayDetailLog(incomeNotify, new IncomeNotify.NotifyPlan(), new StageOrder());
    }

    @Test
    public void buildTransLog() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("merchSerial", "1111");
        jsonObject.put("online", "false");
        jsonObject.put("multiShare", "false");
        jsonObject.put("settle", "true");
        jsonObject.put("payFinishTime", DateUtils.addDay(new Date(), 0));
        IncomeNotify incomeNotify = IncomeNotify.builder().bizSerial("1111")
                .stageOrderNo("1111")
                .uid("uid")
                .bank("SRCBANK")
                .notifyPlans(Lists.newArrayList(IncomeNotify.NotifyPlan.builder().stageNo(3)
                        .principle(100).totalAmount(100)
                        .leftAmount(0)
                        .status(StagePlanStatusEnum.PAY_OFF.name())
                        .interest(100)
                        .realRepayAmount(100)
                        .stageOrderNo("1111")
                        .repayDate(DateUtils.addDay(new Date(), -2))
                        .build()))
                .ext(jsonObject.toJSONString())
                .deductChannel("channel")
                .build();
        service.buildTransLog(incomeNotify, new StageOrder());
    }

    @Test
    public void recordIncomeNotify() {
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
        doNothing().when(stageOrderService).updateByPrimaryKeySelective(any());

        service.recordIncomeNotify(incomeNotify);
    }

    @Test
    public void recordIncomeNotify1() {
        IncomeNotify incomeNotify = IncomeNotify.builder()
                .notifyPlans(Lists.newArrayList(IncomeNotify.NotifyPlan.builder().stageNo(2).leftAmount(0).status("PAY_OFF").build()))
                .stageOrderNo("2222")
                .build();
//        Mockito.doReturn(1).when(stageOrderMapper).updateByPrimaryKeySelective(null);
//        Mockito.doReturn(1).when(stagePlanMapper).updateByExampleSelective(null,null);
        List<StagePlan> stagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setId(1);
        stagePlans.add(stagePlan);
        List<Integer> nos = incomeNotify.getNotifyPlans().stream().map(notifyPlan -> notifyPlan.getStageNo()).collect(Collectors.toList());
        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(incomeNotify.getStageOrderNo(),nos);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setTotalStage(3);
        stageOrder.setStageOrderNo("2222");
        Mockito.doReturn(stageOrder).when(stageOrderService).getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());

//        Mockito.doReturn(1).when(stageOrderMapper).updateByPrimaryKeySelective(null);
//        Mockito.doReturn(1).when(stagePlanMapper).updateByExampleSelective(null,null);
        doNothing().when(stagePlanService).updateStagePlanSelective(any());
        doNothing().when(stageOrderService).updateByPrimaryKeySelective(any());

        service.recordIncomeNotify(incomeNotify);
    }

    @Test
    public void createRepayTransLog() {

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