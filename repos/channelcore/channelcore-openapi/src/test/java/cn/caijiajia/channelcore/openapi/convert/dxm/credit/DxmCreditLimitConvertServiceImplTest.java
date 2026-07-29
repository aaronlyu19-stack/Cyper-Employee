package cn.caijiajia.channelcore.openapi.convert.dxm.credit;

import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.config.LendConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.service.common.user.UserInfoHelper;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserVo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.doReturn;

/**
 * @author wuxiaoxing
 * @date 2024/9/19 16:47
 */
public class DxmCreditLimitConvertServiceImplTest {

    @InjectMocks
    private DxmCreditLimitConvertServiceImpl creditLimitConvertService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private UserFeignClient userFeignClient;

    @Mock
    private BlockCodeFeignClient blockCodeFeignClient;

    @Mock
    private UserInfoHelper userInfoHelper;

    private CreditLimitResponse creditLimitResponse;
    private JSONObject resp;
    private CreditLimitRequest request;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        // 默认mock userInfoHelper行为
        when(userInfoHelper.isUserCancelled(any(UserVo.class))).thenReturn(false);

        when(configsUtil.fetchChannelConfigGray(any()))
                .thenAnswer(e -> {
                    RepayConfig repayConfig = new RepayConfig();
                    repayConfig.setCanPrepay(1);
                    repayConfig.setExpireRepay(true);
                    repayConfig.setEarlyRepay(true);
                    repayConfig.setExceedRepay(true);

                    CreditConfig creditConfig = new CreditConfig();
                    creditConfig.setSupplier("腾讯");

                    LendConfig lendConfig = new LendConfig();
                    lendConfig.setStageList(Lists.newArrayList(12));

                    ChannelConfig channelConfig = new ChannelConfig();
                    channelConfig.setRepayConfig(repayConfig);
                    channelConfig.setCreditConfig(creditConfig);
                    channelConfig.setLendConfig(lendConfig);

                    return channelConfig;
                });
        // 初始化测试数据
        creditLimitResponse = new CreditLimitResponse();
        creditLimitResponse.setUid("testUid");
        creditLimitResponse.setCreditAmount(new BigDecimal("10000"));
        creditLimitResponse.setUsedAmount(new BigDecimal("2000"));
        creditLimitResponse.setAvailableAmount(new BigDecimal("8000"));

        resp = new JSONObject();
        JSONObject bizMsg = new JSONObject();
        bizMsg.put("status", 1);
        bizMsg.put("availableLimit", 8000);

        // 构造 priceInfo 数据
        List<JSONObject> priceInfoList = new ArrayList<>();
        JSONObject price1 = new JSONObject();
        price1.put("supportPeriods", "3");
        priceInfoList.add(price1);

        JSONObject price2 = new JSONObject();
        price2.put("supportPeriods", "6");
        priceInfoList.add(price2);

        JSONObject price3 = new JSONObject();
        price3.put("supportPeriods", "12");
        priceInfoList.add(price3);

        bizMsg.put("priceInfo", priceInfoList);
        resp.put("data", new JSONObject());
        ((JSONObject) resp.get("data")).put("bizMsg", bizMsg);

        request = new CreditLimitRequest();
    }

    @Test
    public void convertToDto() {
        CreditLimitResponse creditLimitResponse = new CreditLimitResponse();
        List<CreditLimitResponse.FeeRateResp> feeRateInfoList = Lists.newArrayList();
        feeRateInfoList.add(CreditLimitResponse.FeeRateResp.builder().annualFeeRate((float) 0.3599).build());
        feeRateInfoList.add(CreditLimitResponse.FeeRateResp.builder().annualFeeRate((float) 0.2399).build());
        creditLimitResponse.setFeeRateInfoList(feeRateInfoList);
        CreditLimitRequest creditLimitRequest = new CreditLimitRequest();

        JSONObject resp = new JSONObject();
        JSONObject supportPeriods = new JSONObject();
        supportPeriods.put("supportPeriods", 12);
        JSONPath.set(resp, "$.data.bizMsg.priceInfo", Lists.newArrayList(supportPeriods));
        creditLimitConvertService.convertToDto(creditLimitResponse, resp, creditLimitRequest);

        when(userFeignClient.getUserInfo(any()))
                .thenAnswer(invocationOnMock -> {
                    UserVo userVo = new UserVo();
                    userVo.setStatus(Meta.Status.NO_PASSWORD);
                    return userVo;
                });
        creditLimitConvertService.convertToDto(creditLimitResponse, resp, creditLimitRequest);

        when(userFeignClient.getUserInfo(any()))
                .thenAnswer(invocationOnMock -> {
                    UserVo userVo = new UserVo();
                    userVo.setStatus(Meta.Status.CLOSED);
                    return userVo;
                });
        creditLimitConvertService.convertToDto(creditLimitResponse, resp, creditLimitRequest);

    }

    @Test
    public void exceptionConvert() {
        String request = "{\"applyNo\":\"7193709238374651664\",\"userId\":\"2575716552648153764\"}";
        creditLimitConvertService.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.ACCOUNT_CLOSED.getCode(),
                ChannelBusinessErrorEnum.ACCOUNT_CLOSED.getMsg()), JSON.parseObject(request, CreditLimitRequest.class));
    }

    /**
     * TC01: 正常授信数据，包含支持的期数，用户状态正常
     */
    @Test
    public void testConvertToDto_WithValidPeriodAndNormalUserStatus() {
        // Arrange
        CreditLimitResponse response = new CreditLimitResponse();
        response.setUid("testUid");
        response.setCreditAmount(new BigDecimal("10000"));
        response.setUsedAmount(new BigDecimal("3000"));
        response.setAvailableAmount(new BigDecimal("5000"));

        LendConfig lendConfig = new LendConfig();
        lendConfig.setStageList(Lists.newArrayList(12));
        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setLendConfig(lendConfig);

        when(configsUtil.fetchChannelConfigGray(anyString())).thenReturn(channelConfig);

        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.NO_PASSWORD);
        when(userFeignClient.getUserInfo(anyString())).thenReturn(userVo);

        JSONObject resp = new JSONObject();
        JSONObject priceInfo = new JSONObject();
        priceInfo.put("supportPeriods", 12);
        JSONPath.set(resp, "$.data.bizMsg.priceInfo", Lists.newArrayList(priceInfo));

        // Act
        Object result = creditLimitConvertService.convertToDto(response, resp, null);

        // Assert
        JSONObject output = (JSONObject) result;
        List<?> priceInfos = (List<?>) JSONPath.read(output.toJSONString(), "$.data.bizMsg.priceInfo");
        assertThat(priceInfos).hasSize(1);

        Integer lockedLimit = (Integer) JSONPath.read(output.toJSONString(), "$.data.bizMsg.lockedLimit");
        assertThat(lockedLimit).isEqualTo(200000); // 10000 - 3000 - 5000 = 2000 => 200000 fen
    }

    /**
     * TC02: 包含不支持的期数
     */
    @Test
    public void testConvertToDto_WithInvalidPeriod_FilteredOut() {
        // Arrange
        CreditLimitResponse response = new CreditLimitResponse();

        LendConfig lendConfig = new LendConfig();
        lendConfig.setStageList(Lists.newArrayList(6));
        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setLendConfig(lendConfig);

        when(configsUtil.fetchChannelConfigGray(anyString())).thenReturn(channelConfig);

        JSONObject resp = new JSONObject();
        JSONObject priceInfo = new JSONObject();
        priceInfo.put("supportPeriods", 12);
        JSONPath.set(resp, "$.data.bizMsg.priceInfo", Lists.newArrayList(priceInfo));

        // Act
        Object result = creditLimitConvertService.convertToDto(response, resp, null);

        // Assert
        JSONObject output = (JSONObject) result;
        List<?> priceInfos = (List<?>) JSONPath.read(output.toJSONString(), "$.data.bizMsg.priceInfo");
        assertThat(priceInfos).isEmpty();
    }

    /**
     * TC03: 用户状态为 CLOSED
     */
    @Test
    public void testConvertToDto_UserClosed_SetStatusTo2() {
        // Arrange
        CreditLimitResponse response = new CreditLimitResponse();
        response.setUid("testUid");

        LendConfig lendConfig = new LendConfig();
        lendConfig.setStageList(Lists.newArrayList(12));
        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setLendConfig(lendConfig);

        // Mock to use old flow (not V2)
        when(configsUtil.commonInGray(eq(CommonGraySwitch.CREDIT_LIMIT_QUERY_SWITCH_V2), anyString(), anyString())).thenReturn(false);
        when(configsUtil.fetchChannelConfigGray(anyString())).thenReturn(channelConfig);

        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.CLOSED);
        when(userFeignClient.getUserInfo(anyString())).thenReturn(userVo);

        // Mock userInfoHelper to return true for cancelled user
        when(userInfoHelper.isUserCancelled(any(UserVo.class))).thenReturn(true);

        // Mock blockCodeFeignClient to return empty list (no block codes)
        when(blockCodeFeignClient.listBlockCodes(anyString(), any(), any())).thenReturn(Collections.emptyList());

        JSONObject resp = new JSONObject();
        JSONPath.set(resp, "$.data.bizMsg.priceInfo", Lists.newArrayList());
        JSONPath.set(resp, "$.data.bizMsg.status", 1); // Initialize with status 1

        // Act
        Object result = creditLimitConvertService.convertToDto(response, resp, null);

        // Assert
        JSONObject output = (JSONObject) result;
        Integer status = (Integer) JSONPath.read(output.toJSONString(), "$.data.bizMsg.status");
        assertThat(status).isEqualTo(2);
    }

    /**
     * TC04: 用户不存在（返回 null）
     */
    @Test
    public void testConvertToDto_UserNotExist_DoNotSetStatus() {
        // Arrange
        CreditLimitResponse response = new CreditLimitResponse();
        response.setUid("testUid");

        LendConfig lendConfig = new LendConfig();
        lendConfig.setStageList(Lists.newArrayList(12));
        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setLendConfig(lendConfig);

        when(configsUtil.fetchChannelConfigGray(anyString())).thenReturn(channelConfig);
        when(userFeignClient.getUserInfo(anyString())).thenReturn(null);

        JSONObject resp = new JSONObject();
        JSONPath.set(resp, "$.data.bizMsg.priceInfo", Lists.newArrayList());

        // Act
        Object result = creditLimitConvertService.convertToDto(response, resp, null);

        // Assert
        JSONObject output = (JSONObject) result;
        Object status = JSONPath.read(output.toJSONString(), "$.data.bizMsg.status");
        assertThat(status).isNull();
    }

    /**
     * TC05: 授信金额 < 已用 + 可用
     */
    @Test
    public void testConvertToDto_LockedAmountNegative_LogWarningAndSetZero() {
        // Arrange
        CreditLimitResponse response = new CreditLimitResponse();
        response.setUid("testUid");
        response.setCreditAmount(new BigDecimal("5000"));
        response.setUsedAmount(new BigDecimal("3000"));
        response.setAvailableAmount(new BigDecimal("3000"));

        LendConfig lendConfig = new LendConfig();
        lendConfig.setStageList(Lists.newArrayList(12));
        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setLendConfig(lendConfig);

        when(configsUtil.fetchChannelConfigGray(anyString())).thenReturn(channelConfig);
        when(userFeignClient.getUserInfo(anyString())).thenReturn(null);

        JSONObject resp = new JSONObject();
        JSONPath.set(resp, "$.data.bizMsg.priceInfo", Lists.newArrayList());

        // Act
        Object result = creditLimitConvertService.convertToDto(response, resp, null);

        // Assert
        JSONObject output = (JSONObject) result;
        Integer lockedLimit = (Integer) JSONPath.read(output.toJSONString(), "$.data.bizMsg.lockedLimit");
        assertThat(lockedLimit).isEqualTo(0);
    }

    /**
     * TC1: 灰度开关开启，验证是否调用 convertToDtoNew
     */
    @Test
    public void testConvertToDto_GraySwitchOn() {
        // Arrange
        when(configsUtil.commonInGray(CommonGraySwitch.CREDIT_LIMIT_QUERY_SWITCH_V2, "DXM", "testUid"))
                .thenReturn(true);

        // 使用 spy 来验证 convertToDtoNew 是否被调用
        DxmCreditLimitConvertServiceImpl spyService = Mockito.spy(creditLimitConvertService);
        doReturn(resp).when(spyService).convertToDtoNew(any(CreditLimitResponse.class), any(Object.class));

        // Act
        Object result = spyService.convertToDto(creditLimitResponse, resp, request);

        // Assert
        verify(spyService, times(1)).convertToDtoNew(creditLimitResponse, resp);
        assertEquals(resp, result);
    }

    /**
     * TC2: 灰度开关关闭，用户状态为 CLOSED，验证 $.data.bizMsg.status 是否为2
     */
    @Test
    public void testConvertToDto_UserClosed() {
        // Arrange
        when(configsUtil.commonInGray(CommonGraySwitch.CREDIT_LIMIT_QUERY_SWITCH_V2, "DXM", "testUid"))
                .thenReturn(false);

        // 设置渠道配置
        ChannelConfig channelConfig = createMockChannelConfig();
        when(configsUtil.fetchChannelConfigGray("DXM")).thenReturn(channelConfig);

        // 设置用户状态为 CLOSED
        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.CLOSED);
        when(userFeignClient.getUserInfo("testUid")).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(true);

        // 用户未被管制
        when(blockCodeFeignClient.listBlockCodes("testUid", null, null))
                .thenReturn(Collections.emptyList());

        // Act
        Object result = creditLimitConvertService.convertToDto(creditLimitResponse, resp, request);

        // Assert
        Integer status = (Integer) JSONPath.read(JSON.toJSONString(result), "$.data.bizMsg.status");
        assertEquals(Integer.valueOf(2), status);
    }

    /**
     * TC3: 灰度开关关闭，用户状态不为 CLOSED，验证 $.data.bizMsg.status 是否不变
     */
    @Test
    public void testConvertToDto_UserNotClosed() {
        // Arrange
        when(configsUtil.commonInGray(CommonGraySwitch.CREDIT_LIMIT_QUERY_SWITCH_V2, "DXM", "testUid"))
                .thenReturn(false);

        // 设置渠道配置
        ChannelConfig channelConfig = createMockChannelConfig();
        when(configsUtil.fetchChannelConfigGray("DXM")).thenReturn(channelConfig);

        // 设置用户状态为 NORMAL
        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.NORMAL);
        when(userFeignClient.getUserInfo("testUid")).thenReturn(userVo);

        // 用户未被管制
        when(blockCodeFeignClient.listBlockCodes("testUid", null, null))
                .thenReturn(Collections.emptyList());

        // Act
        Object result = creditLimitConvertService.convertToDto(creditLimitResponse, resp, request);

        // Assert
        Integer status = (Integer) JSONPath.read(JSON.toJSONString(result), "$.data.bizMsg.status");
        assertEquals(Integer.valueOf(1), status); // 保持原值
    }

    /**
     * TC4: 用户被管制，验证 $.data.bizMsg.availableLimit 是否为0
     */
    @Test
    public void testConvertToDto_UserBlocked() {
        // Arrange
        when(configsUtil.commonInGray(CommonGraySwitch.CREDIT_LIMIT_QUERY_SWITCH_V2, "DXM", "testUid"))
                .thenReturn(false);

        // 设置渠道配置
        ChannelConfig channelConfig = createMockChannelConfig();
        when(configsUtil.fetchChannelConfigGray("DXM")).thenReturn(channelConfig);

        // 设置用户状态为 NORMAL
        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.NORMAL);
        when(userFeignClient.getUserInfo("testUid")).thenReturn(userVo);

        // 用户被管制
        BlockCodeQueryResp blockCode = new BlockCodeQueryResp();
        when(blockCodeFeignClient.listBlockCodes("testUid", null, null))
                .thenReturn(Collections.singletonList(blockCode));

        // Act
        Object result = creditLimitConvertService.convertToDto(creditLimitResponse, resp, request);

        // Assert
        Integer availableLimit = (Integer) JSONPath.read(JSON.toJSONString(result), "$.data.bizMsg.availableLimit");
        assertEquals(Integer.valueOf(0), availableLimit);
    }

    /**
     * TC5: 用户未被管制，验证 $.data.bizMsg.availableLimit 是否不变
     */
    @Test
    public void testConvertToDto_UserNotBlocked() {
        // Arrange
        when(configsUtil.commonInGray(CommonGraySwitch.CREDIT_LIMIT_QUERY_SWITCH_V2, "DXM", "testUid"))
                .thenReturn(false);

        // 设置渠道配置
        ChannelConfig channelConfig = createMockChannelConfig();
        when(configsUtil.fetchChannelConfigGray("DXM")).thenReturn(channelConfig);

        // 设置用户状态为 NORMAL
        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.NORMAL);
        when(userFeignClient.getUserInfo("testUid")).thenReturn(userVo);

        // 用户未被管制
        when(blockCodeFeignClient.listBlockCodes("testUid", null, null))
                .thenReturn(Collections.emptyList());

        // Act
        Object result = creditLimitConvertService.convertToDto(creditLimitResponse, resp, request);

        // Assert
        Integer availableLimit = (Integer) JSONPath.read(JSON.toJSONString(result), "$.data.bizMsg.availableLimit");
        assertEquals(Integer.valueOf(8000), availableLimit); // 保持原值
    }

    /**
     * TC8: 期数过滤，验证只保留符合的期数
     */
    @Test
    public void testConvertToDto_PeriodFiltering() {
        // Arrange
        when(configsUtil.commonInGray(CommonGraySwitch.CREDIT_LIMIT_QUERY_SWITCH_V2, "DXM", "testUid"))
                .thenReturn(false);

        // 设置渠道配置，只支持期数 3 和 6
        ChannelConfig channelConfig = createMockChannelConfig();
        channelConfig.getLendConfig().setStageList(Lists.newArrayList(3, 6));
        when(configsUtil.fetchChannelConfigGray("DXM")).thenReturn(channelConfig);

        // 设置用户状态为 NORMAL
        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.NORMAL);
        when(userFeignClient.getUserInfo("testUid")).thenReturn(userVo);

        // 用户未被管制
        when(blockCodeFeignClient.listBlockCodes("testUid", null, null))
                .thenReturn(Collections.emptyList());

        // Act
        Object result = creditLimitConvertService.convertToDto(creditLimitResponse, resp, request);

        // Assert
        List<JSONObject> priceInfo = (List<JSONObject>) JSONPath.read(JSON.toJSONString(result), "$.data.bizMsg.priceInfo");
        assertEquals(2, priceInfo.size()); // 只保留期数 3 和 6
        assertEquals("3", priceInfo.get(0).getString("supportPeriods"));
        assertEquals("6", priceInfo.get(1).getString("supportPeriods"));
    }

    /**
     * 创建模拟的渠道配置
     */
    private ChannelConfig createMockChannelConfig() {
        ChannelConfig channelConfig = new ChannelConfig();

        RepayConfig repayConfig = new RepayConfig();
        repayConfig.setCanPrepay(1);
        channelConfig.setRepayConfig(repayConfig);

        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setSupplier("腾讯");
        channelConfig.setCreditConfig(creditConfig);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setStageList(Lists.newArrayList(3, 6, 12));
        channelConfig.setLendConfig(lendConfig);

        return channelConfig;
    }

    /**
     * TC01: 正常流程 - 账户未注销、未被管制
     */
    @Test
    public void testConvertToDtoNew_NormalFlow() {
        creditLimitResponse.setClosed("N");
        creditLimitResponse.setBlocked("N");


        Object result = creditLimitConvertService.convertToDtoNew(creditLimitResponse, resp);

        JSONObject data = (JSONObject) JSONPath.eval(result, "$.data.bizMsg");
        assertEquals(1, data.getInteger("status").intValue());
        assertEquals(8000, data.getBigDecimal("availableLimit").intValue());
    }

    /**
     * TC02: 账户已注销
     */
    @Test
    public void testConvertToDtoNew_AccountClosed() {
        creditLimitResponse.setClosed("Y");
        creditLimitResponse.setBlocked("N");


        Object result = creditLimitConvertService.convertToDtoNew(creditLimitResponse, resp);

        JSONObject data = (JSONObject) JSONPath.eval(result, "$.data.bizMsg");
        assertEquals(2, data.getInteger("status").intValue());
    }

    /**
     * TC03: 账户被管制
     */
    @Test
    public void testConvertToDtoNew_AccountBlocked() {
        creditLimitResponse.setClosed("N");
        creditLimitResponse.setBlocked("Y");


        Object result = creditLimitConvertService.convertToDtoNew(creditLimitResponse, resp);

        JSONObject data = (JSONObject) JSONPath.eval(result, "$.data.bizMsg");
        assertEquals(0, data.getBigDecimal("availableLimit").intValue());
    }

    /**
     * TC04: 账户注销且被管制
     */
    @Test
    public void testConvertToDtoNew_AccountClosedAndBlocked() {
        creditLimitResponse.setClosed("Y");
        creditLimitResponse.setBlocked("Y");


        Object result = creditLimitConvertService.convertToDtoNew(creditLimitResponse, resp);

        JSONObject data = (JSONObject) JSONPath.eval(result, "$.data.bizMsg");
        assertEquals(2, data.getInteger("status").intValue());
        assertEquals(0, data.getBigDecimal("availableLimit").intValue());
    }

    /**
     * TC05: 字段为 null，使用默认值
     */
    @Test
    public void testConvertToDtoNew_NullFields() {
        creditLimitResponse.setCreditAmount(null);
        creditLimitResponse.setUsedAmount(null);
        creditLimitResponse.setAvailableAmount(null);
        creditLimitResponse.setClosed("N");
        creditLimitResponse.setBlocked("N");


        Object result = creditLimitConvertService.convertToDtoNew(creditLimitResponse, resp);

        JSONObject data = (JSONObject) JSONPath.eval(result, "$.data.bizMsg");
        assertEquals(1, data.getInteger("status").intValue());
    }

}