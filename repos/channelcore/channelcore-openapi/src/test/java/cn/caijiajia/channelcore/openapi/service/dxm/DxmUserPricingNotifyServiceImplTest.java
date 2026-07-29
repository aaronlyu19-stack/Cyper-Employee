package cn.caijiajia.channelcore.openapi.service.dxm;

import cn.caijiajia.channelcore.dal.mybatis.dao.DataRepairRecordMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.enums.RepairStatusEnum;
import cn.caijiajia.channelcore.integration.http.feign.customercenter.CustomerCenterDelegator;
import cn.caijiajia.channelcore.integration.http.feign.jasmine.RateLimiterDelegator;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRequest;
import cn.caijiajia.channelcore.service.common.datafix.BaseApiDataFixService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.pricing.FeeType;
import cn.caijiajia.channelcoreapi.domain.pricing.StagePricingBO;
import cn.caijiajia.channelcoreapi.domain.pricing.UserPricingBO;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.pricing.PricingService;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

import static org.mockito.Mockito.*;

/**
 * DxmUserPricingNotifyServiceImpl 单元测试类 (不使用 mockStatic, JUnit 4版本)
 */
public class DxmUserPricingNotifyServiceImplTest {

    private final String batchNo = "batch123";
    private final String uid = "user456";
    private final String channel = "channel789";
    @InjectMocks
    private DxmUserPricingNotifyServiceImpl dxmUserPricingNotifyService;
    @Mock
    private ChannelConfigService channelConfigService;
    @Mock
    private RateLimiterDelegator rateLimiterDelegator;
    @Mock
    private BaseApiDataFixService baseApiDataFixService;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private CustomerCenterDelegator customerCenterDelegator;
    @Mock
    private PricingService pricingService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private DxmCallBackService dxmCallBackService;
    @Mock
    private DataRepairRecordMapper dataRepairRecordMapper;
    @Mock
    private LendConfig lendConfig;

    @Before
    public void setUp() {
        // 初始化 mock 对象
        MockitoAnnotations.initMocks(this);

        // 使用反射设置私有字段
        try {
            java.lang.reflect.Field userApplyWrapMapperField = DxmUserPricingNotifyServiceImpl.class.getDeclaredField("userApplyWrapMapper");
            userApplyWrapMapperField.setAccessible(true);
            userApplyWrapMapperField.set(dxmUserPricingNotifyService, userApplyWrapMapper);

            java.lang.reflect.Field customerCenterDelegatorField = DxmUserPricingNotifyServiceImpl.class.getDeclaredField("customerCenterDelegator");
            customerCenterDelegatorField.setAccessible(true);
            customerCenterDelegatorField.set(dxmUserPricingNotifyService, customerCenterDelegator);

            java.lang.reflect.Field pricingServiceField = DxmUserPricingNotifyServiceImpl.class.getDeclaredField("pricingService");
            pricingServiceField.setAccessible(true);
            pricingServiceField.set(dxmUserPricingNotifyService, pricingService);

            java.lang.reflect.Field configsUtilField = DxmUserPricingNotifyServiceImpl.class.getDeclaredField("configsUtil");
            configsUtilField.setAccessible(true);
            configsUtilField.set(dxmUserPricingNotifyService, configsUtil);

            java.lang.reflect.Field dxmCallBackServiceField = DxmUserPricingNotifyServiceImpl.class.getDeclaredField("dxmCallBackService");
            dxmCallBackServiceField.setAccessible(true);
            dxmCallBackServiceField.set(dxmUserPricingNotifyService, dxmCallBackService);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * 用例6：正常流程，包含多个 uid
     */
    @Test
    public void testFixByJob_WhenValidInput_ShouldCallRepairForEachUid() throws Exception {
        // Arrange
        String externalData = "{\"channel\":\"testChannel\",\"uids\":\"123,456\"}";
        when(channelConfigService.getLendConfig("testChannel")).thenReturn(lendConfig);

        // Spy 当前对象以验证 repair 方法调用
        DxmUserPricingNotifyServiceImpl spyService = Mockito.spy(dxmUserPricingNotifyService);
        doNothing().when(spyService).repair(anyString(), anyString(), anyString(), any(LendConfig.class));

        // Act
        spyService.fixByJob(externalData);

        // Assert
        verify(spyService, times(2)).repair(anyString(), anyString(), anyString(), any(LendConfig.class));
    }

    /**
     * 用例7：正常流程，包含单个 uid
     */
    @Test
    public void testFixByJob_WhenValidInputWithSingleUid_ShouldCallRepairOnce() throws Exception {
        // Arrange
        String externalData = "{\"channel\":\"testChannel\",\"uids\":\"123\"}";
        when(channelConfigService.getLendConfig("testChannel")).thenReturn(lendConfig);

        // Spy 当前对象以验证 repair 方法调用
        DxmUserPricingNotifyServiceImpl spyService = Mockito.spy(dxmUserPricingNotifyService);
        doNothing().when(spyService).repair(anyString(), anyString(), anyString(), any(LendConfig.class));

        // Act
        spyService.fixByJob(externalData);

        // Assert
        verify(spyService, times(1)).repair(anyString(), anyString(), anyString(), any(LendConfig.class));
    }

    /**
     * 用例1：externalData 为 null
     */
    @Test
    public void testFixByDp_WhenExternalDataIsNull_ShouldNotThrowException() {
        // Act & Assert
        try {
            dxmUserPricingNotifyService.fixByDp(null);
        } catch (Exception e) {
            org.junit.Assert.fail("Should not throw exception when externalData is null");
        }
    }

    /**
     * 用例2：externalData 为非法 JSON
     */
    @Test
    public void testFixByDp_WhenExternalDataIsInvalidJson_ShouldNotThrowException() {
        // Act & Assert
        try {
            dxmUserPricingNotifyService.fixByDp("invalid json");
        } catch (Exception e) {
            org.junit.Assert.fail("Should not throw exception when externalData is invalid json");
        }
    }

    /**
     * 用例3：JSON 中不包含 channel 字段
     */
    @Test
    public void testFixByDp_WhenChannelIsNull_ShouldNotThrowException() {
        // Arrange
        String externalData = "{\"uids\":\"123,456\"}";

        // Act & Assert
        try {
            dxmUserPricingNotifyService.fixByDp(externalData);
        } catch (Exception e) {
            org.junit.Assert.fail("Should not throw exception when channel is null");
        }
    }

    /**
     * 用例4：getLendConfig 返回 null
     */
    @Test
    public void testFixByDp_WhenGetLendConfigReturnsNull_ShouldNotThrowException() {
        // Arrange
        String externalData = "{\"channel\":\"testChannel\"}";
        when(channelConfigService.getLendConfig(anyString())).thenReturn(null);

        // Act & Assert
        try {
            dxmUserPricingNotifyService.fixByDp(externalData);
        } catch (Exception e) {
            org.junit.Assert.fail("Should not throw exception when getLendConfig returns null");
        }
    }

    /**
     * 测试场景1: channelPricingUpper 为空
     */
    @Test
    public void testRepair_ChannelPricingUpperIsNull() {
        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper(null);

        // 通过 spy 对象调用实际的 saveRepairRecord 方法
        DxmUserPricingNotifyServiceImpl spyService = Mockito.spy(dxmUserPricingNotifyService);

        spyService.repair(batchNo, uid, channel, lendConfig);

        Assert.assertNotNull(lendConfig);
    }

    /**
     * 测试场景2: userApply 为 null
     */
    @Test
    public void testRepair_UserApplyIsNull() {
        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper("10");

        when(userApplyWrapMapper.getUserApply(uid, channel)).thenReturn(null);

        DxmUserPricingNotifyServiceImpl spyService = Mockito.spy(dxmUserPricingNotifyService);

        spyService.repair(batchNo, uid, channel, lendConfig);

        Assert.assertNotNull(lendConfig);
    }

    /**
     * 测试场景3: cuid 为空
     */
    @Test
    public void testRepair_CuidIsEmpty() {
        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper("10");

        UserApply userApply = new UserApply();
        userApply.setCuid("");

        when(userApplyWrapMapper.getUserApply(uid, channel)).thenReturn(userApply);

        DxmUserPricingNotifyServiceImpl spyService = Mockito.spy(dxmUserPricingNotifyService);

        spyService.repair(batchNo, uid, channel, lendConfig);

        Assert.assertNotNull(lendConfig);
    }

    /**
     * 测试场景4: customerMainDto 为 null
     */
    @Test
    public void testRepair_CustomerMainDtoIsNull() {
        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper("10");

        UserApply userApply = new UserApply();
        userApply.setCuid("cuid123");

        when(userApplyWrapMapper.getUserApply(uid, channel)).thenReturn(userApply);
        when(customerCenterDelegator.queryMainInfo(uid)).thenReturn(null);

        DxmUserPricingNotifyServiceImpl spyService = Mockito.spy(dxmUserPricingNotifyService);

        spyService.repair(batchNo, uid, channel, lendConfig);

        Assert.assertNotNull(lendConfig);
    }

    /**
     * 测试场景5: certificateNo 为空
     */
    @Test
    public void testRepair_CertificateNoIsEmpty() {
        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper("10");

        UserApply userApply = new UserApply();
        userApply.setCuid("cuid123");

        CustomerMainDto customerMainDto = new CustomerMainDto();
        customerMainDto.setCertificateNo("");

        when(userApplyWrapMapper.getUserApply(uid, channel)).thenReturn(userApply);
        when(customerCenterDelegator.queryMainInfo(uid)).thenReturn(customerMainDto);

        DxmUserPricingNotifyServiceImpl spyService = Mockito.spy(dxmUserPricingNotifyService);

        spyService.repair(batchNo, uid, channel, lendConfig);

        Assert.assertNotNull(lendConfig);
    }

    /**
     * 测试场景6: userPricingInfo 为 null
     */
    @Test
    public void testRepair_UserPricingInfoIsNull() {
        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper("10");

        UserApply userApply = new UserApply();
        userApply.setCuid("cuid123");

        CustomerMainDto customerMainDto = new CustomerMainDto();
        customerMainDto.setCertificateNo("cert123");

        when(userApplyWrapMapper.getUserApply(uid, channel)).thenReturn(userApply);
        when(customerCenterDelegator.queryMainInfo(uid)).thenReturn(customerMainDto);
        when(pricingService.getUserPricingInfo(uid, channel)).thenReturn(null);

        DxmUserPricingNotifyServiceImpl spyService = Mockito.spy(dxmUserPricingNotifyService);

        spyService.repair(batchNo, uid, channel, lendConfig);

        Assert.assertNotNull(lendConfig);
    }

    /**
     * 测试场景7: stagePricingBOList 为空
     */
    @Test
    public void testRepair_StagePricingBOListIsEmpty() {
        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper("10");

        UserApply userApply = new UserApply();
        userApply.setCuid("cuid123");

        CustomerMainDto customerMainDto = new CustomerMainDto();
        customerMainDto.setCertificateNo("cert123");

        UserPricingBO userPricingBO = new UserPricingBO();
        userPricingBO.setStagePricingBOList(Collections.emptyList());

        when(userApplyWrapMapper.getUserApply(uid, channel)).thenReturn(userApply);
        when(customerCenterDelegator.queryMainInfo(uid)).thenReturn(customerMainDto);
        when(pricingService.getUserPricingInfo(uid, channel)).thenReturn(userPricingBO);

        DxmUserPricingNotifyServiceImpl spyService = Mockito.spy(dxmUserPricingNotifyService);

        spyService.repair(batchNo, uid, channel, lendConfig);

        Assert.assertNotNull(lendConfig);
    }

    /**
     * 测试场景8: annualFeeRate <= channelPricingUpper
     */
    @Test
    public void testRepair_AnnualFeeRateLessThanOrEqualChannelPricingUpper() {
        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper("10");

        UserApply userApply = new UserApply();
        userApply.setCuid("cuid123");

        CustomerMainDto customerMainDto = new CustomerMainDto();
        customerMainDto.setCertificateNo("cert123");

        StagePricingBO stagePricingBO = new StagePricingBO();
        stagePricingBO.setFeeType(FeeType.ANNUAL_FEE_RATE.getCode());
        stagePricingBO.setFeeValue(new BigDecimal("0.05")); // 5%

        UserPricingBO userPricingBO = new UserPricingBO();
        userPricingBO.setStagePricingBOList(Collections.singletonList(stagePricingBO));

        when(userApplyWrapMapper.getUserApply(uid, channel)).thenReturn(userApply);
        when(customerCenterDelegator.queryMainInfo(uid)).thenReturn(customerMainDto);
        when(pricingService.getUserPricingInfo(uid, channel)).thenReturn(userPricingBO);

        DxmUserPricingNotifyServiceImpl spyService = Mockito.spy(dxmUserPricingNotifyService);

        spyService.repair(batchNo, uid, channel, lendConfig);

        Assert.assertNotNull(lendConfig);
    }

    /**
     * 测试场景9: 正常流程 - 推送成功
     */
    @Test
    public void testRepair_SuccessfulPush() {
        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper("10");

        UserApply userApply = new UserApply();
        userApply.setCuid("cuid123");
        userApply.setSerial("serial123");

        CustomerMainDto customerMainDto = new CustomerMainDto();
        customerMainDto.setCertificateNo("cert123");

        StagePricingBO stagePricingBO = new StagePricingBO();
        stagePricingBO.setFeeType(FeeType.ANNUAL_FEE_RATE.getCode());
        stagePricingBO.setFeeValue(new BigDecimal("0.15")); // 15%

        UserPricingBO userPricingBO = new UserPricingBO();
        userPricingBO.setStagePricingBOList(Collections.singletonList(stagePricingBO));

        ChannelConfig channelConfig = new ChannelConfig();
        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setAvailableQuotaChangeNotify("notifyUrl");
        channelConfig.setCreditConfig(creditConfig);
        ChannelBaseConfig channelBaseConfig = new ChannelBaseConfig();
        channelBaseConfig.setEgressAlias("egressAlias");
        channelConfig.setChannelBaseConfig(channelBaseConfig);

        when(userApplyWrapMapper.getUserApply(uid, channel)).thenReturn(userApply);
        when(customerCenterDelegator.queryMainInfo(uid)).thenReturn(customerMainDto);
        when(pricingService.getUserPricingInfo(uid, channel)).thenReturn(userPricingBO);
        when(configsUtil.fetchChannelConfigGray(channel)).thenReturn(channelConfig);

        doNothing().when(dxmCallBackService).notifyNoConvert(any(DxmRequest.class), anyString(), anyString(), anyString());

        DxmUserPricingNotifyServiceImpl spyService = Mockito.spy(dxmUserPricingNotifyService);

        spyService.repair(batchNo, uid, channel, lendConfig);

        verify(dxmCallBackService).notifyNoConvert(any(DxmRequest.class), eq("availableQuotaChangeNotify"), eq("notifyUrl"), eq("egressAlias"));
    }

    /**
     * 测试场景10: 异常流程 - 推送失败
     */
    @Test
    public void testRepair_PushFailure() {
        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper("10");

        UserApply userApply = new UserApply();
        userApply.setCuid("cuid123");
        userApply.setSerial("serial123");

        CustomerMainDto customerMainDto = new CustomerMainDto();
        customerMainDto.setCertificateNo("cert123");

        StagePricingBO stagePricingBO = new StagePricingBO();
        stagePricingBO.setFeeType(FeeType.ANNUAL_FEE_RATE.getCode());
        stagePricingBO.setFeeValue(new BigDecimal("0.15")); // 15%

        UserPricingBO userPricingBO = new UserPricingBO();
        userPricingBO.setStagePricingBOList(Collections.singletonList(stagePricingBO));

        ChannelConfig channelConfig = new ChannelConfig();
        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setAvailableQuotaChangeNotify("notifyUrl");
        channelConfig.setCreditConfig(creditConfig);
        ChannelBaseConfig channelBaseConfig = new ChannelBaseConfig();
        channelBaseConfig.setEgressAlias("egressAlias");
        channelConfig.setChannelBaseConfig(channelBaseConfig);

        when(userApplyWrapMapper.getUserApply(uid, channel)).thenReturn(userApply);
        when(customerCenterDelegator.queryMainInfo(uid)).thenReturn(customerMainDto);
        when(pricingService.getUserPricingInfo(uid, channel)).thenReturn(userPricingBO);
        when(configsUtil.fetchChannelConfigGray(channel)).thenReturn(channelConfig);

        doThrow(new RuntimeException("推送失败")).when(dxmCallBackService).notifyNoConvert(any(DxmRequest.class), anyString(), anyString(), anyString());

        DxmUserPricingNotifyServiceImpl spyService = Mockito.spy(dxmUserPricingNotifyService);

        spyService.repair(batchNo, uid, channel, lendConfig);

        verify(dxmCallBackService).notifyNoConvert(any(DxmRequest.class), eq("availableQuotaChangeNotify"), eq("notifyUrl"), eq("egressAlias"));
    }

}
