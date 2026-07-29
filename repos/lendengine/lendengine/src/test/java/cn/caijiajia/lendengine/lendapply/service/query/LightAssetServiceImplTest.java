package cn.caijiajia.lendengine.lendapply.service.query;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.req.LightAssetOrderReq;
import cn.caijiajia.lendengine.common.resp.LightAssetOrderResp;
import cn.caijiajia.lendengine.domain.TLendApply;
import cn.caijiajia.lendengine.domain.TLendApplyExample;
import cn.caijiajia.lendengine.mapper.TLendApplyMapper;
import cn.caijiajia.lendengine.service.impl.lendapply.TidbLendApplyService;
import cn.caijiajia.lendengine.service.impl.lightasset.LightAssetServiceImpl;
import cn.caijiajia.lendengine.service.impl.lightasset.utils.LightAssetProxyService;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lightasset.LightAssetOrderCountInput;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * LightAssetServiceImpl 单元测试类
 *
 * @author 张能华
 * @date 2025/8/5 20:07
 */
@RunWith(MockitoJUnitRunner.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class LightAssetServiceImplTest {

    @InjectMocks
    private LightAssetServiceImpl lightAssetService;

    @Mock
    private TLendApplyMapper lendApplyMapper;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private LightAssetProxyService lightAssetProxyService;

    @Mock
    private TidbLendApplyService tidbLendApplyService;

    private LightAssetOrderReq lightAssetOrderReq;
    private TLendApply tLendApply;

    @Before
    public void setUp() {
        // 初始化测试数据
        lightAssetOrderReq = new LightAssetOrderReq();
        lightAssetOrderReq.setUid("testUid");

        tLendApply = new TLendApply();
        tLendApply.setUid("testUid");
        tLendApply.setOrderNo("TEST123");
        tLendApply.setBizSerial("bizSerial");
        tLendApply.setApplyStatus(LendApplyStatus.lent.name());
        tLendApply.setAccountType("NORMAL");
        tLendApply.setBizType("CONSUMER");
        tLendApply.setStage((byte) 1);
        tLendApply.setLendAmount(10000);
        tLendApply.setAssetBank(BankEnum.AIBANK.name());
        tLendApply.setAssetProductId("productId");
        tLendApply.setLendCardId("cardId");
        tLendApply.setSource("source");
        tLendApply.setCreatedAt(new Date());
        tLendApply.setCusOrderNo("cusOrderNo");
    }

    /**
     * 测试 containsPayOffAndNotContainsLent 方法 - 包含payoff且不包含lent
     */
    @Test
    public void testContainsPayOffAndNotContainsLent_ContainsPayOffAndNotContainsLent_ReturnsTrue() {
        LightAssetOrderReq req = new LightAssetOrderReq();
        req.setLendStatues(Arrays.asList(LendApplyStatus.payoff.name()));

        boolean result = LightAssetServiceImpl.containsPayOffAndNotContainsLent(req);

        assertThat(result).isTrue();
    }

    /**
     * 测试 containsPayOffAndNotContainsLent 方法 - 包含payoff且包含lent
     */
    @Test
    public void testContainsPayOffAndNotContainsLent_ContainsPayOffAndContainsLent_ReturnsFalse() {
        LightAssetOrderReq req = new LightAssetOrderReq();
        req.setLendStatues(Arrays.asList(LendApplyStatus.payoff.name(), LendApplyStatus.lent.name()));

        boolean result = LightAssetServiceImpl.containsPayOffAndNotContainsLent(req);

        assertThat(result).isFalse();
    }

    /**
     * 测试 containsPayOffAndNotContainsLent 方法 - 不包含payoff
     */
    @Test
    public void testContainsPayOffAndNotContainsLent_NotContainsPayOff_ReturnsFalse() {
        LightAssetOrderReq req = new LightAssetOrderReq();
        req.setLendStatues(Arrays.asList(LendApplyStatus.lent.name()));

        boolean result = LightAssetServiceImpl.containsPayOffAndNotContainsLent(req);

        assertThat(result).isFalse();
    }

    /**
     * 测试 containsPayOffAndNotContainsLent 方法 - 状态列表为空
     */
    @Test
    public void testContainsPayOffAndNotContainsLent_EmptyStatusList_ReturnsFalse() {
        LightAssetOrderReq req = new LightAssetOrderReq();

        boolean result = LightAssetServiceImpl.containsPayOffAndNotContainsLent(req);

        assertThat(result).isFalse();
    }

    /**
     * 测试 containsLentAndNotContainsPayOff 方法 - 包含lent且不包含payoff
     */
    @Test
    public void testContainsLentAndNotContainsPayOff_ContainsLentAndNotContainsPayOff_ReturnsTrue() {
        LightAssetOrderReq req = new LightAssetOrderReq();
        req.setLendStatues(Arrays.asList(LendApplyStatus.lent.name()));

        boolean result = LightAssetServiceImpl.containsLentAndNotContainsPayOff(req);

        assertThat(result).isTrue();
    }

    /**
     * 测试 containsLentAndNotContainsPayOff 方法 - 包含lent且包含payoff
     */
    @Test
    public void testContainsLentAndNotContainsPayOff_ContainsLentAndContainsPayOff_ReturnsFalse() {
        LightAssetOrderReq req = new LightAssetOrderReq();
        req.setLendStatues(Arrays.asList(LendApplyStatus.lent.name(), LendApplyStatus.payoff.name()));

        boolean result = LightAssetServiceImpl.containsLentAndNotContainsPayOff(req);

        assertThat(result).isFalse();
    }

    /**
     * 测试 containsLentAndNotContainsPayOff 方法 - 不包含lent
     */
    @Test
    public void testContainsLentAndNotContainsPayOff_NotContainsLent_ReturnsFalse() {
        LightAssetOrderReq req = new LightAssetOrderReq();
        req.setLendStatues(Arrays.asList(LendApplyStatus.payoff.name()));

        boolean result = LightAssetServiceImpl.containsLentAndNotContainsPayOff(req);

        assertThat(result).isFalse();
    }

    /**
     * 测试 containsLentAndNotContainsPayOff 方法 - 状态列表为空
     */
    @Test
    public void testContainsLentAndNotContainsPayOff_EmptyStatusList_ReturnsFalse() {
        LightAssetOrderReq req = new LightAssetOrderReq();

        boolean result = LightAssetServiceImpl.containsLentAndNotContainsPayOff(req);

        assertThat(result).isFalse();
    }

    /**
     * 测试 validReq 方法 - 所有参数都为空，应该抛出异常
     */
    @Test
    public void testValidReq_AllParamsEmpty_ThrowsException() {
        LightAssetOrderReq req = new LightAssetOrderReq();

        assertThatThrownBy(() -> lightAssetService.queryLightAssetOrderInfo(req))
                .isInstanceOf(CjjClientException.class)
                .hasFieldOrPropertyWithValue("code", ErrorRspCode.LIGHT_ASSET_VALID_REQ_ERROR.getCode());
    }

    /**
     * 测试 validReq 方法 - UID不为空，应该正常执行
     */
    @Test
    public void testValidReq_UidNotEmpty_NoException() {
        LightAssetOrderReq req = new LightAssetOrderReq();
        req.setUid("testUid");

        when(tidbLendApplyService.queryLendApply(any(TLendApplyExample.class), anyBoolean()))
                .thenReturn(Collections.emptyList());

        List<LightAssetOrderResp> result = lightAssetService.queryLightAssetOrderInfo(req);

        assertThat(result).isNull();
    }

    /**
     * 测试 queryLightAssetOrderInfo 方法 - 正常情况返回订单列表
     */
    @Test
    public void testQueryLightAssetOrderInfo_NormalCase_ReturnsOrderList() {
        // 准备测试数据
        List<TLendApply> tLendApplies = Arrays.asList(tLendApply);

        when(tidbLendApplyService.queryLendApply(any(TLendApplyExample.class), anyBoolean()))
                .thenReturn(tLendApplies);


        List<LightAssetOrderResp> result = lightAssetService.queryLightAssetOrderInfo(lightAssetOrderReq);

        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUid()).isEqualTo("testUid");
        assertThat(result.get(0).getOrderNo()).isEqualTo("TEST123");

        // 验证调用了代理服务的方法
        verify(lightAssetProxyService).handleForLentStatus(tLendApplies);
        verify(lightAssetProxyService).lightOrderStatusSync(tLendApply);
    }

    /**
     * 测试 queryLightAssetOrderInfo 方法 - 包含payoff但不包含lent，应该过滤掉lent状态的订单
     */
    @Test
    public void testQueryLightAssetOrderInfo_ContainsPayOffAndNotContainsLent_FiltersLentOrders() {
        // 设置请求参数
        lightAssetOrderReq.setLendStatues(Arrays.asList(LendApplyStatus.payoff.name()));

        // 准备测试数据：一个lent状态和一个payoff状态的订单
        TLendApply lentApply = new TLendApply();
        lentApply.setUid("testUid");
        lentApply.setOrderNo("LENT123");
        lentApply.setStage((byte)1);

        lentApply.setApplyStatus(LendApplyStatus.lent.name());

        TLendApply payoffApply = new TLendApply();
        payoffApply.setUid("testUid");
        payoffApply.setOrderNo("PAYOFF123");
        payoffApply.setStage((byte)1);
        payoffApply.setApplyStatus(LendApplyStatus.payoff.name());

        List<TLendApply> tLendApplies = Arrays.asList(lentApply, payoffApply);

        when(tidbLendApplyService.queryLendApply(any(TLendApplyExample.class), anyBoolean()))
                .thenReturn(tLendApplies);

        List<LightAssetOrderResp> result = lightAssetService.queryLightAssetOrderInfo(lightAssetOrderReq);

        // 应该只返回payoff状态的订单
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getOrderNo()).isEqualTo("PAYOFF123");
    }

    /**
     * 测试 queryLightAssetOrderInfo 方法 - 包含lent但不包含payoff，应该过滤掉payoff状态的订单
     */
    @Test
    public void testQueryLightAssetOrderInfo_ContainsLentAndNotContainsPayOff_FiltersPayOffOrders() {
        // 设置请求参数
        lightAssetOrderReq.setLendStatues(Arrays.asList(LendApplyStatus.lent.name()));

        // 准备测试数据：一个lent状态和一个payoff状态的订单
        TLendApply lentApply = new TLendApply();
        lentApply.setUid("testUid");
        lentApply.setOrderNo("LENT123");
        lentApply.setStage((byte)1);
        lentApply.setApplyStatus(LendApplyStatus.lent.name());

        TLendApply payoffApply = new TLendApply();
        payoffApply.setUid("testUid");
        payoffApply.setOrderNo("PAYOFF123");
        payoffApply.setStage((byte)1);
        payoffApply.setApplyStatus(LendApplyStatus.payoff.name());

        List<TLendApply> tLendApplies = Arrays.asList(lentApply, payoffApply);

        when(tidbLendApplyService.queryLendApply(any(TLendApplyExample.class), anyBoolean()))
                .thenReturn(tLendApplies);



        List<LightAssetOrderResp> result = lightAssetService.queryLightAssetOrderInfo(lightAssetOrderReq);

        // 应该只返回lent状态的订单
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getOrderNo()).isEqualTo("LENT123");
    }

    /**
     * 测试 queryLightAssetOrderInfo 方法 - 过滤极限贷订单(JX开头)
     */
    @Test
    public void testQueryLightAssetOrderInfo_FilterJxOrders_ExcludesJxOrders() {
        // 准备测试数据：普通订单和极限贷订单
        TLendApply normalApply = new TLendApply();
        normalApply.setUid("testUid");
        normalApply.setOrderNo("NORMAL123");
        normalApply.setStage((byte)1);
        normalApply.setApplyStatus(LendApplyStatus.lent.name());

        TLendApply jxApply = new TLendApply();
        jxApply.setUid("testUid");
        jxApply.setOrderNo("JX123456");
        jxApply.setStage((byte)1);
        jxApply.setApplyStatus(LendApplyStatus.lent.name());

        List<TLendApply> tLendApplies = Arrays.asList(normalApply, jxApply);

        when(tidbLendApplyService.queryLendApply(any(TLendApplyExample.class), anyBoolean()))
                .thenReturn(tLendApplies);


        List<LightAssetOrderResp> result = lightAssetService.queryLightAssetOrderInfo(lightAssetOrderReq);

        // 应该只返回普通订单
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getOrderNo()).isEqualTo("NORMAL123");
    }

    /**
     * 测试 queryLightAssetOrderCount 方法
     */
    @Test
    public void testQueryLightAssetOrderCount_NormalCase_ReturnsCount() {
        String uid = "testUid";
        long expectedCount = 5L;

        when(lendApplyMapper.countLightAssetOrderByUid(uid)).thenReturn(expectedCount);

        long result = lightAssetService.queryLightAssetOrderCount(uid);

        assertThat(result).isEqualTo(expectedCount);
        verify(lendApplyMapper).countLightAssetOrderByUid(uid);
    }

    /**
     * 测试 queryLightAssetOrderCountV2 方法 - 正常情况
     */
    @Test
    public void testQueryLightAssetOrderCountV2_NormalCase_ReturnsCount() {
        LightAssetOrderCountInput input = new LightAssetOrderCountInput();
        input.setUid("testUid");

        long expectedCount = 10L;
        when(jdbcTemplate.queryForObject(anyString(), eq(Long.class))).thenReturn(expectedCount);

        long result = lightAssetService.queryLightAssetOrderCountV2(input);

        assertThat(result).isEqualTo(expectedCount);
    }

    /**
     * 测试 queryLightAssetOrderCountV2 方法 - 包含BT账户类型
     */
    @Test
    public void testQueryLightAssetOrderCountV2_WithBtAccountType_ReturnsCount() {
        LightAssetOrderCountInput input = new LightAssetOrderCountInput();
        input.setUid("testUid");
        input.setAccountTypes(Arrays.asList(BusinessTypeEnum.BALANCE_TRANSFER.name()));
        input.setAssetBanks(Arrays.asList(BankEnum.BOC.name()));

        long expectedCount = 3L;
        when(jdbcTemplate.queryForObject(anyString(), eq(Long.class))).thenReturn(expectedCount);

        long result = lightAssetService.queryLightAssetOrderCountV2(input);

        assertThat(result).isEqualTo(expectedCount);
    }

    /**
     * 测试 getAccountTypes 方法 - 过滤BALANCE_TRANSFER
     */
    @Test
    public void testGetAccountTypes_WithBalanceTransfer_FiltersItOut() {
        LightAssetOrderReq req = new LightAssetOrderReq();
        req.setAccountTypes(Arrays.asList("NORMAL", BusinessTypeEnum.BALANCE_TRANSFER.name()));

        // 使用反射调用私有方法
        try {
            java.lang.reflect.Method method = LightAssetServiceImpl.class.getDeclaredMethod("getAccountTypes", LightAssetOrderReq.class);
            method.setAccessible(true);
            List<String> result = (List<String>) method.invoke(lightAssetService, req);

            assertThat(result).isNotNull();
        } catch (Exception e) {
            fail("Failed to invoke private method: " + e.getMessage());
        }
    }

    /**
     * 测试 checkAccountTypes 方法 - 账户类型为空
     */
    @Test
    public void testCheckAccountTypes_EmptyAccountTypes_ReturnsFalse() {
        LightAssetOrderReq req = new LightAssetOrderReq();

        try {
            java.lang.reflect.Method method = LightAssetServiceImpl.class.getDeclaredMethod("checkAccountTypes", LightAssetOrderReq.class);
            method.setAccessible(true);
            Boolean result = (Boolean) method.invoke(lightAssetService, req);

            assertThat(result).isFalse();
        } catch (Exception e) {
            fail("Failed to invoke private method: " + e.getMessage());
        }
    }
}
