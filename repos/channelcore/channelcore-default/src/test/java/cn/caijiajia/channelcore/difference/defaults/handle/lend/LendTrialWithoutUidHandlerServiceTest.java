package cn.caijiajia.channelcore.difference.defaults.handle.lend;

import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.LendConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp.PlanResp;
import cn.caijiajia.channelcore.service.common.lend.ILendTrialService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LendTrialWithoutUidHandlerServiceTest {

    private static final String CHANNEL = "testChannel";
    private static final String USER_ID = "testUserId";
    private static final String REQUEST_NO = "202505220003";
    private static final int AMOUNT = 100000; // 1000元
    private static final int STAGE = 3; // 3期
    private static final BigDecimal ANNUAL_FEE_RATE = new BigDecimal("0.12"); // 12%
    @Mock
    private ILendTrialService lendTrialService;
    @Mock
    private ConfigsUtil configsUtil;
    @Spy
    @InjectMocks
    private LendTrialWithoutUidHandlerService handler;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        // 模拟静态方法获取渠道
        HttpReqContextLocal.creation();
        Map<String, Object> args = new HashMap<>();
        args.put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, CHANNEL);
        HttpReqContextLocal.getArgs().putAll(args);
    }

    // ============================== verifyParameter 测试 ==============================
    @Test(expected = ServiceException.class)
    public void testVerifyParameter_AmountTooSmall() {
        // 测试金额小于最小值
        LendTrialRequest request = createBaseRequest();
        request.setAmount(49999); // 499.99元，小于500元
        handler.verifyParameter(request);
    }

    @Test(expected = ServiceException.class)
    public void testVerifyParameter_AmountTooLarge() {
        // 测试金额大于最大值
        LendTrialRequest request = createBaseRequest();
        request.setAmount(5000001); // 50000.01元，大于50000元
        handler.verifyParameter(request);
    }

    @Test(expected = ServiceException.class)
    public void testVerifyParameter_UnsupportedStage() {
        // 测试不支持的期数
        LendTrialRequest request = createBaseRequest();
        request.setStage(12); // 假设只支持3/6/12期，此处模拟不支持12期

        // 模拟渠道配置只支持3期和6期
        ChannelConfig channelConfig = new ChannelConfig();
        LendConfig lendConfig = new LendConfig();
        lendConfig.setStageList(Lists.newArrayList(3, 6));
        channelConfig.setLendConfig(lendConfig);
        when(configsUtil.fetchChannelConfigGray(CHANNEL)).thenReturn(channelConfig);

        handler.verifyParameter(request);
    }

    @Test(expected = ServiceException.class)
    public void testVerifyParameter_UnsupportedStageInList() {
        // 测试多期数列表中存在不支持的期数
        LendTrialRequest request = createBaseRequest();
        request.setStages(Lists.newArrayList(3, 12)); // 包含不支持的12期

        // 模拟渠道配置只支持3期和6期
        ChannelConfig channelConfig = new ChannelConfig();
        LendConfig lendConfig = new LendConfig();
        lendConfig.setStageList(Lists.newArrayList(3, 6));
        channelConfig.setLendConfig(lendConfig);
        when(configsUtil.fetchChannelConfigGray(CHANNEL)).thenReturn(channelConfig);

        handler.verifyParameter(request);
    }

    @Test
    public void testVerifyParameter_ValidParameters() {
        // 测试合法参数
        LendTrialRequest request = createBaseRequest();

        // 模拟渠道配置支持3期
        ChannelConfig channelConfig = new ChannelConfig();
        LendConfig lendConfig = new LendConfig();
        lendConfig.setStageList(Lists.newArrayList(3));
        channelConfig.setLendConfig(lendConfig);
        when(configsUtil.fetchChannelConfigGray(CHANNEL)).thenReturn(channelConfig);

        handler.verifyParameter(request); // 无异常抛出
    }

    // ============================== handle 测试 ==============================
    @Test
    public void testHandle_NormalFlow() {
        // 测试正常处理流程
        LendTrialRequest request = createBaseRequest();
        LendTrialResp mockResp = createMockLendTrialResp();
        when(lendTrialService.lendTrialWithoutUid(any())).thenReturn(mockResp);
        when(configsUtil.getBankAreas(CHANNEL, "TEST_BANK", CommonConsts.HTBANK)).thenReturn(Lists.newArrayList("北京市"));

        LendTrialResponse response = handler.handle(request);

        // 验证基本响应字段
        assertEquals(USER_ID, response.getUserId());
        assertEquals(REQUEST_NO, response.getRequestNo());
        assertEquals(RespChannelCoreCode.STATUS_S.getCode(), response.getResult());
        assertEquals(100000L, response.getPrincipal().longValue());
        assertEquals(12000L, response.getFee().longValue());
        assertEquals(112000L, response.getRepayAmount());

        // 验证还款计划
        assertNotNull(response.getRepayPlans());
        assertEquals(3, response.getRepayPlans().size());

        // 验证其他字段
        assertEquals("TEST_BANK", response.getBank());
        assertEquals("本金1000.0元，利息120.0元", response.getRemark());
        assertEquals("您的核批月利率为1.0%，每月等额本息还款。", response.getRateDesc());
    }

    // ============================== 辅助方法 ==============================
    private LendTrialRequest createBaseRequest() {
        LendTrialRequest request = new LendTrialRequest();
        request.setUserId(USER_ID);
        request.setRequestNo(REQUEST_NO);
        request.setAmount(AMOUNT);
        request.setStage(STAGE);
        request.setAnnualFeeRate(ANNUAL_FEE_RATE);
        return request;
    }

    private LendTrialResp createMockLendTrialResp() {
        LendTrialResp resp = new LendTrialResp();
        resp.setTotalPrincipal(100000); // 1000元
        resp.setTotalFee(12000); // 120元
        resp.setTotalRepayAmount(112000); // 1120元
        resp.setTotalLendAmount(100000);
        resp.setAssetBank("TEST_BANK");
        resp.setCustomerIRR(new BigDecimal("0.12"));
        resp.setFeeRate(0.01d); // 1%
        resp.setFee(12000);

        // 创建3期还款计划
        List<PlanResp> plans = Lists.newArrayList();
        for (int i = 1; i <= 3; i++) {
            PlanResp plan = new PlanResp();
            plan.setPeriod(i);
            plan.setRepaymentDate(System.currentTimeMillis());
            plan.setAmount(37333); // 每期还款约373.33元
            plan.setPrincipal(33333); // 每期本金约333.33元
            plan.setFee(4000); // 每期利息40元
            plan.setWarrantyFee(0);
            plans.add(plan);
        }
        resp.setPlanResps(plans);
        return resp;
    }
}