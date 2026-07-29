package cn.caijiajia.fundcore.service.fundcore.repay.income;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.SparklingStrategyService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.impl.CheckCommonRepayAdvanceService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.personalized.IncomeNotifyPersonalizedServiceFactory;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class FundStandardIncomeNotifyServiceImplTest extends BaseMockTest {

    @InjectMocks
    FundStandardIncomeNotifyServiceImpl service;
    @Mock
    private DistributedLock distributedLock;
    @Mock
    protected ClearingRepayService clearingRepayService;
    @Mock
    private FundConfigService fundConfigService;
    @Mock
    private CheckCommonRepayAdvanceService checkCommonRepayAdvanceService;
    @Mock
    private FundStrandIncomeNotifyPushService fundStrandIncomeNotifyPushService;
    @Mock
    private List<InComeNotifyAdapterService> inComeNotifyAdapterServices;
    @Mock
    private SparklingStrategyService sparklingStrategyService;
    @Mock
    private IncomeNotifyPersonalizedServiceFactory personalizedServiceFactory;
    @Mock
    private RepayDetailLogService repayDetailLogService;
    @Mock
    private RepayConfigs repayConfigs;


    @Test
    public void incomeNotify() {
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

        Map<String, Map<String, String>> map = new HashMap<>();
        Mockito.when(configs.getMqNoPerform()).thenReturn(map);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setHbStatus(StageOrderStatus.LENDING.name());
        stageOrder.setTotalStage(3);
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        SparklingStrategyOutBo sparklingStrategyOutBo = new SparklingStrategyOutBo();
        when(sparklingStrategyService.obtainSparklingStrategy(any())).thenReturn(sparklingStrategyOutBo);

        doNothing().when(stagePlanService).updateStagePlanSelective(any());

        doNothing().when(clearingRepayService).repayStatusAdjust(any());
        doNothing().when(fundStrandIncomeNotifyPushService).recordIncomeLog(any(), isNull());

        when(stageOrderService.getStageOrderByStageOrderNoThrowError(anyString())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        when(stagePlanService.getStagePlans(anyString(), anyList())).thenReturn(Arrays.asList(stagePlan));
        TransLog transLog = new TransLog();
        when(transLogService.findTransLogByBizSerial(anyString())).thenReturn(transLog);

        when(stagePlanService.isRepayAdvance(any(), anyString())).thenReturn(true);
        when(checkCommonRepayAdvanceService.islastStage(any())).thenReturn(true);

        when(personalizedServiceFactory.isPersonalizedHold(any(), any(), isNull())).thenReturn(false);
        when(stagePlanService.isStagePlanFundPayOff(anyString(), anyList())).thenReturn(false);

        RepayRule repayRule = new RepayRule();
        when(fundConfigService.getRepayRuleConfig(anyString(), anyString())).thenReturn(repayRule);

        when(fundConfigService.getGracePeriod(any(), anyString(), anyString())).thenReturn(0);

        when(fundConfigService.isMargin(any(StagePlan.class), anyInt(), any())).thenReturn(false);
        when(fundConfigService.getClaimDay(any(), anyString(), anyString())).thenReturn(0);
        when(fundConfigService.isMargin(any(Date.class), anyInt(), any())).thenReturn(false);

        doNothing().when(fundStrandIncomeNotifyPushService).pushIncomeNotify(any(), anyBoolean());
        service.incomeNotify(incomeNotify);

    }

    @Test
    public void clearingIncomeNotify() {
    }

    @Test
    public void updateStatus() {
    }
}