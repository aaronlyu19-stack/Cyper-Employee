package cn.caijiajia.lendengine.service.lendplan;


import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import cn.caijiajia.bizoperationconf.common.Resp.v2.CommonResp;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.campaignloan.common.resp.LoanPlanResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.bo.CommonReqParams;
import cn.caijiajia.lendengine.bo.LendPlanCacheQueryReq;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Req;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4RpcResp;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.service.CustomerStrategyV4Service;
import cn.caijiajia.lendengine.service.logmonitor.LogMonitorService;
import cn.caijiajia.lendengine.util.LendPlanUtil;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

public class LendPlanOptimizationManageTest {

    @Mock
    private Configs configs;

    @Mock
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Mock
    private BizSystemTriggerService bizSystemTriggerService;

    @Mock
    private CustomerStrategyV4Service customerStrategyV4DownGrade;

    @Mock
    private LogMonitorService logMonitorService;

    @Mock
    private LendPlanCacheImpl lendPlanCache;

    @Mock
    private AssetAccountClient assetAccountClient;

    @Mock
    private ModelMapper modelMapper;
    @Mock
    private CommonReqParams commonReqParams;
    @Mock
    private ParameterThreadLocal parameterThreadLocal;

    @InjectMocks
    private LendPlanOptimizationManage lendPlanOptimizationManage;


    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        ParameterThreadLocal.setRequestChannel("HB");
        ParameterThreadLocal.setBorrowVersion(111);
        ParameterThreadLocal.setIv(111);
        Field field = null;

        try {
            field = LendPlanOptimizationManage.class.getDeclaredField("loanMapService");
            field.setAccessible(true);
            field.set(lendPlanOptimizationManage, new LoanMapService());
            field = LendPlanOptimizationManage.class.getDeclaredField("modelMapper");
            field.setAccessible(true);
            field.set(lendPlanOptimizationManage, new ModelMapper());
        } catch (Exception e) {
            e.printStackTrace();
        }
        Map<String, Object> map = new HashMap<>();
        map.put("processNameKey", "PF-customerLoanPlan2022-11-231669196957928");
        map.put("minLimitCheckMessage", "本次最低借款金额为%s元，您的可用额度不足，请还款后重试。");
        map.put("cacheTimeOut", "10");
        map.put("cacheSwitch", "true");
        map.put("JC-202212070006", "主营借款方案");
        when(configs.getHeavyLendPlanConfig()).thenReturn(map);
        when(configs.getHeavyLendPlanTimeOutConfig()).thenReturn(2000);
//        Mockito.mockStatic(LEGraySwitchUtil.class).when(() -> LEGraySwitchUtil.isSwitchOn(any(IFunSwitch.class), anyString(), any(FunSwitchSmartGrayConfig.class)))
//                        .thenReturn(true);

        when(bizSystemTriggerService.dealSystemPlanV2(any())).thenReturn(LendPlanUtil.getLendPlan());

        when(customerStrategyV4DownGrade.lendPlanDownGrade(any(CustomerStrategyV4Req.class), any(Exception.class), anyLong())).thenReturn(LendPlanUtil.getCustomerStrategyV4RpcResp());
        when(lendPlanCache.fetch(any(LendPlanCacheQueryReq.class))).thenReturn(LendPlanUtil.getCustomerStrategyV4CacheFetchResp());
        when(assetAccountClient.querySubProduct(any(), any(), any(), anyString())).thenReturn(null);
    }

    @Test
    public void testHeavyLendPlanRun() {
        // Arrange
        CustomerStrategyV4Req req = new CustomerStrategyV4Req();
        long start = 0;
        CustomerStrategyV4RpcResp currentResp = new CustomerStrategyV4RpcResp();
        // Mock dependencies' behaviors
//        when(lendPlanOptimizationManage.doLendPlan(req, start)).thenReturn(currentResp);
//        when(lendPlanOptimizationManage.syncCheckLendPlan(currentResp)).thenReturn(true);

        // Act
        CustomerStrategyV4RpcResp result = lendPlanOptimizationManage.heavyLendPlanRun(req, start);

        // Assert
        Assert.assertTrue(result != null);
    }


    @Test
    public void testCheckLimitChangeForCustomerStrategy_NoChange() throws Exception {
        // 创建 CommonResp 和 CustomerStrategyV4Req 对象
        CommonResp commonResp = new CommonResp();
        commonResp.setCode(200);
        commonResp.setData(Mockito.mock(LoanPlanResp.class));

        LoanPlanResp loanPlanResp = Mockito.mock(LoanPlanResp.class);
        Mockito.when(loanPlanResp.getAvailableLimit()).thenReturn(1000L);
        Mockito.when(commonResp.getData()).thenReturn(loanPlanResp);

        CustomerStrategyV4Req req = new CustomerStrategyV4Req();
        req.setAvailableLimitSupplier(1000);

        // 通过反射调用私有方法
        Method method = LendPlanOptimizationManage.class.getDeclaredMethod(
                "checkLimitChangeForCustomerStrategy", CommonResp.class, CustomerStrategyV4Req.class);
        method.setAccessible(true);

        // 断言方法返回 true，因为额度没有变化
        boolean result = (boolean) method.invoke(lendPlanOptimizationManage, commonResp, req);
        Assert.assertTrue(result);
    }

    @Test
    public void testCheckLimitChangeForCustomerStrategy_Change() throws Exception {
        // 创建 CommonResp 和 CustomerStrategyV4Req 对象
        CommonResp commonResp = new CommonResp();
        commonResp.setCode(200);
        commonResp.setData(Mockito.mock(LoanPlanResp.class));

        LoanPlanResp loanPlanResp = Mockito.mock(LoanPlanResp.class);
        Mockito.when(loanPlanResp.getAvailableLimit()).thenReturn(800L);
        Mockito.when(commonResp.getData()).thenReturn(loanPlanResp);

        CustomerStrategyV4Req req = new CustomerStrategyV4Req();
        req.setAvailableLimitSupplier(1000);

        // 通过反射调用私有方法
        Method method = LendPlanOptimizationManage.class.getDeclaredMethod(
                "checkLimitChangeForCustomerStrategy", CommonResp.class, CustomerStrategyV4Req.class);
        method.setAccessible(true);

        // 断言方法返回 false，因为额度发生了变化
        boolean result = (boolean) method.invoke(lendPlanOptimizationManage, commonResp, req);
        Assert.assertFalse(result);
    }

}