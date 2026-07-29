package cn.caijiajia.lendengine.service.lend.v4.bizflow.process;

import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.LendRouteV4Config;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Method;

/**
 * LendRouteCachePreviousService 锁相关方法单元测试
 *
 * <p>本测试类主要测试 LendRouteCachePreviousService 中与分布式锁相关的功能：</p>
 * <ol>
 *   <li>fetchCacheLock - 获取缓存前的加锁逻辑</li>
 *   <li>shouldFetchRouteCache - 判断是否需要获取路由缓存（灰度开关）</li>
 * </ol>
 *
 * <h3>测试覆盖场景：</h3>
 * <ul>
 *   <li>首次路由成功获取锁的场景</li>
 *   <li>非首次路由不加锁的场景</li>
 *   <li>获取锁失败（超时）的场景</li>
 *   <li>灰度开关开启/关闭的场景</li>
 * </ul>
 *
 * <h3>代码变更说明（TRFR-3399）：</h3>
 * <ul>
 *   <li><b>fetchCacheLock 逻辑变更：</b>
 *     <ul>
 *       <li>新增 firstTimeRoute 检查（第337-340行），非首次路由直接返回false不加锁</li>
 *       <li>tryLockV1 第二个参数 leaseTime 使用配置的 cacheLockLeaseTimeMills（第353行）</li>
 *       <li>waitTime 参数使用配置的 cacheGetWaitLockMills（第353行）</li>
 *     </ul>
 *   </li>
 *   <li><b>前置检查逻辑变更：</b>
 *     <ul>
 *       <li>LendRouteCacheChecker.launchCheck 新增异步路由判断（第29行）</li>
 *       <li>非首次路由且非异步路由时禁用缓存</li>
 *     </ul>
 *   </li>
 * </ul>
 *
 * <h3>单测对齐的核心原则（SOLID & DRY）：</h3>
 * <ul>
 *   <li><b>单一职责（SRP）：</b>每个测试方法只测试一个场景</li>
 *   <li><b>开放封闭（OCP）：</b>通过 MockedStatic 扩展测试，无需修改被测类</li>
 *   <li><b>消除重复（DRY）：</b>通过 setUp、buildLendRouteBoV3、反射辅助方法避免代码重复</li>
 * </ul>
 *
 * @author LendEngine Team
 * @see LendRouteCachePreviousService#fetchCacheLock
 * @see LendRouteCachePreviousService#shouldFetchRouteCache
 * @see DistributedLock#tryLockV1
 */
public class LendRouteCachePreviousServiceLockTest extends BaseMockTest {

    @InjectMocks
    private LendRouteCachePreviousService lendRouteCachePreviousService;

    @Mock
    private DistributedLock distributedLock;

    @Mock
    private Configs configs;

    @Mock
    private FunSwitchSmartGrayConfig funGraySwitchNew;

    @Mock
    private LendRouteV4Config lendRouteV4Config;

    @Mock
    private LendRouteV4Config.LendRoute lendRoute;

    private static final String TEST_UID = "test_uid_123";
    private static final String TEST_BIZ_SERIAL = "test_biz_serial_456";
    private static final String TEST_HASH_KEY = "test_hash_key_789";
    private static final String EXPECTED_LOCK_KEY = "LENDENGINE:V4:ROUTE:LOCK:" + TEST_BIZ_SERIAL + ":" + TEST_HASH_KEY;
    private static final Integer WAIT_LOCK_TIME = 3000;
    private static final Integer HOLD_LOCK_TIME = 5000;

    @Before
    public void setUp() {
        Mockito.when(configs.getFunGraySwitchNew()).thenReturn(funGraySwitchNew);
        Mockito.when(configs.getLendRouteV4Config()).thenReturn(lendRouteV4Config);
        Mockito.when(lendRouteV4Config.getLendRoute()).thenReturn(lendRoute);
        Mockito.when(lendRoute.getCacheGetWaitLockMills()).thenReturn(WAIT_LOCK_TIME);
        Mockito.when(lendRoute.getCacheLockLeaseTimeMills()).thenReturn(HOLD_LOCK_TIME);
    }

    // ==================== fetchCacheLock 测试用例 ====================

    /**
     * 测试 fetchCacheLock - 首次路由且成功获取锁
     *
     * <p><b>测试场景：</b></p>
     * <ul>
     *   <li>firstTimeRoute = true（首次路由）</li>
     *   <li>tryLockV1 返回 true（成功获取锁）</li>
     * </ul>
     *
     * <p><b>预期结果：</b></p>
     * <ul>
     *   <li>调用 distributedLock.tryLockV1 并传入正确的参数（waitTime, leaseTime）</li>
     *   <li>返回 true</li>
     * </ul>
     *
     * <p><b>代码对齐：</b></p>
     * <ul>
     *   <li>对齐 LendRouteCachePreviousService.fetchCacheLock 第353行</li>
     *   <li>waitTime = WAIT_LOCK_TIME (cacheGetWaitLockMills)</li>
     *   <li>leaseTime = HOLD_LOCK_TIME (cacheLockLeaseTimeMills)</li>
     * </ul>
     */
    @Test
    public void testFetchCacheLock_FirstTimeRoute_ShouldLock() throws Exception {
        // Given
        LendRouteV3Bo lendRouteBoV3 = buildLendRouteBoV3(true, true, TEST_UID, TEST_BIZ_SERIAL, TEST_HASH_KEY);

        try (MockedStatic<LendRouteV3Utils> utilsMock = Mockito.mockStatic(LendRouteV3Utils.class)) {
            utilsMock.when(() -> LendRouteV3Utils.buildOrGetLockKey(lendRouteBoV3)).thenReturn(EXPECTED_LOCK_KEY);
            // Mock tryLockV1 返回 true，表示成功获取锁
            Mockito.when(distributedLock.tryLockV1(EXPECTED_LOCK_KEY, WAIT_LOCK_TIME, HOLD_LOCK_TIME)).thenReturn(true);

            // When
            boolean result = invokeFetchCacheLock(lendRouteBoV3);

            // Then
            Mockito.verify(distributedLock, Mockito.times(1)).tryLockV1(
                    EXPECTED_LOCK_KEY,
                    WAIT_LOCK_TIME,      // waitTime: 等待获取锁的超时时间（ms）
                    HOLD_LOCK_TIME       // leaseTime: 锁的持有时间（ms）
            );
            Assert.assertTrue("首次路由应该成功获取锁", result);
        }
    }

    /**
     * 测试 fetchCacheLock - 非首次路由不加锁
     *
     * <p><b>测试场景：</b></p>
     * <ul>
     *   <li>firstTimeRoute = false（非首次路由）</li>
     * </ul>
     *
     * <p><b>预期结果：</b></p>
     * <ul>
     *   <li>不调用 distributedLock.tryLockV1</li>
     *   <li>返回 false</li>
     * </ul>
     *
     * <p><b>代码对齐：</b></p>
     * <ul>
     *   <li>对齐 LendRouteCachePreviousService.fetchCacheLock 第337-340行</li>
     *   <li>逻辑：if (BooleanUtils.isNotTrue(lendRouteBoV3.getFirstTimeRoute())) return false;</li>
     * </ul>
     */
    @Test
    public void testFetchCacheLock_NotFirstTimeRoute_ShouldNotLock() throws Exception {
        // Given
        LendRouteV3Bo lendRouteBoV3 = buildLendRouteBoV3(false, true, TEST_UID, TEST_BIZ_SERIAL, TEST_HASH_KEY);

        // When
        boolean result = invokeFetchCacheLock(lendRouteBoV3);

        // Then
        Mockito.verify(distributedLock, Mockito.never()).tryLockV1(Mockito.anyString(), Mockito.anyLong(), Mockito.anyLong());
        Assert.assertFalse("非首次路由不应该获取锁", result);
    }

    /**
     * 测试 fetchCacheLock - firstTimeRoute 为 null 不加锁
     *
     * <p><b>测试场景：</b></p>
     * <ul>
     *   <li>firstTimeRoute = null</li>
     * </ul>
     *
     * <p><b>预期结果：</b></p>
     * <ul>
     *   <li>不调用 distributedLock.tryLockV1</li>
     *   <li>返回 false</li>
     * </ul>
     *
     * <p><b>代码对齐：</b></p>
     * <ul>
     *   <li>对齐 LendRouteCachePreviousService.fetchCacheLock 第337行</li>
     *   <li>逻辑：BooleanUtils.isNotTrue(null) 返回 true</li>
     * </ul>
     */
    @Test
    public void testFetchCacheLock_FirstTimeRouteNull_ShouldNotLock() throws Exception {
        // Given
        LendRouteV3Bo lendRouteBoV3 = buildLendRouteBoV3(null, true, TEST_UID, TEST_BIZ_SERIAL, TEST_HASH_KEY);

        // When
        boolean result = invokeFetchCacheLock(lendRouteBoV3);

        // Then
        Mockito.verify(distributedLock, Mockito.never()).tryLockV1(Mockito.anyString(), Mockito.anyLong(), Mockito.anyLong());
        Assert.assertFalse("firstTimeRoute为null时不应该获取锁", result);
    }

    /**
     * 测试 fetchCacheLock - 获取锁失败（超时）
     *
     * <p><b>测试场景：</b></p>
     * <ul>
     *   <li>firstTimeRoute = true（首次路由）</li>
     *   <li>tryLockV1 返回 false（获取锁超时失败）</li>
     * </ul>
     *
     * <p><b>预期结果：</b></p>
     * <ul>
     *   <li>调用 distributedLock.tryLockV1</li>
     *   <li>返回 false</li>
     * </ul>
     *
     * <p><b>代码对齐：</b></p>
     * <ul>
     *   <li>对齐 LendRouteCachePreviousService.fetchCacheLock 第356-364行</li>
     *   <li>加锁失败时记录警告日志但不抛出异常，返回 false（降级策略）</li>
     * </ul>
     */
    @Test
    public void testFetchCacheLock_LockFailed_ShouldReturnFalse() throws Exception {
        // Given
        LendRouteV3Bo lendRouteBoV3 = buildLendRouteBoV3(true, true, TEST_UID, TEST_BIZ_SERIAL, TEST_HASH_KEY);

        try (MockedStatic<LendRouteV3Utils> utilsMock = Mockito.mockStatic(LendRouteV3Utils.class)) {
            utilsMock.when(() -> LendRouteV3Utils.buildOrGetLockKey(lendRouteBoV3)).thenReturn(EXPECTED_LOCK_KEY);
            // Mock tryLockV1 返回 false，表示获取锁失败（超时）
            Mockito.when(distributedLock.tryLockV1(EXPECTED_LOCK_KEY, WAIT_LOCK_TIME, HOLD_LOCK_TIME)).thenReturn(false);

            // When
            boolean result = invokeFetchCacheLock(lendRouteBoV3);

            // Then
            Mockito.verify(distributedLock, Mockito.times(1)).tryLockV1(
                    EXPECTED_LOCK_KEY,
                    WAIT_LOCK_TIME,
                    HOLD_LOCK_TIME
            );
            Assert.assertFalse("获取锁失败应该返回 false", result);
        }
    }

    // ==================== shouldFetchRouteCache 测试用例 ====================

    /**
     * 测试 shouldFetchRouteCache - 灰度开关开启时应该返回 true
     *
     * <p><b>测试场景：</b></p>
     * <ul>
     *   <li>LEFunSwitchCode.LEND_ROUTE_ASYNC_SWITCH 开关已开启</li>
     *   <li>当前用户 uid 命中灰度</li>
     * </ul>
     *
     * <p><b>预期结果：</b></p>
     * <ul>
     *   <li>返回 true</li>
     * </ul>
     *
     * <p><b>代码对齐：</b></p>
     * <ul>
     *   <li>对齐 LendRouteCachePreviousService.shouldFetchRouteCache 第394-401行</li>
     *   <li>通过 LEGraySwitchUtil.isSwitchOn 判断灰度开关</li>
     * </ul>
     */
    @Test
    public void testShouldFetchRouteCache_SwitchOn_ShouldReturnTrue() throws Exception {
        // Given
        LendRouteV3Bo lendRouteBoV3 = buildLendRouteBoV3(true, true, TEST_UID, TEST_BIZ_SERIAL, TEST_HASH_KEY);

        try (MockedStatic<LEGraySwitchUtil> mockedStatic = Mockito.mockStatic(LEGraySwitchUtil.class)) {
            mockedStatic.when(() -> LEGraySwitchUtil.isSwitchOn(
                    LEFunSwitchCode.LEND_ROUTE_ASYNC_SWITCH, TEST_UID, funGraySwitchNew
            )).thenReturn(true);

            // When
            boolean result = invokeShouldFetchCache(lendRouteBoV3);

            // Then
            Assert.assertTrue("灰度开关开启时应该返回 true", result);
        }
    }

    /**
     * 测试 shouldFetchRouteCache - 灰度开关关闭时应该返回 false
     *
     * <p><b>测试场景：</b></p>
     * <ul>
     *   <li>LEFunSwitchCode.LEND_ROUTE_ASYNC_SWITCH 开关已关闭</li>
     *   <li>或当前用户 uid 未命中灰度</li>
     * </ul>
     *
     * <p><b>预期结果：</b></p>
     * <ul>
     *   <li>返回 false</li>
     * </ul>
     *
     * <p><b>代码对齐：</b></p>
     * <ul>
     *   <li>对齐 LendRouteCachePreviousService.shouldFetchRouteCache 第394-401行</li>
     *   <li>快速降级机制：开关关闭时不获取缓存，确保系统稳定性</li>
     * </ul>
     */
    @Test
    public void testShouldFetchRouteCache_SwitchOff_ShouldReturnFalse() throws Exception {
        // Given
        LendRouteV3Bo lendRouteBoV3 = buildLendRouteBoV3(true, true, TEST_UID, TEST_BIZ_SERIAL, TEST_HASH_KEY);

        try (MockedStatic<LEGraySwitchUtil> mockedStatic = Mockito.mockStatic(LEGraySwitchUtil.class)) {
            mockedStatic.when(() -> LEGraySwitchUtil.isSwitchOn(
                    LEFunSwitchCode.LEND_ROUTE_ASYNC_SWITCH, TEST_UID, funGraySwitchNew
            )).thenReturn(false);

            // When
            boolean result = invokeShouldFetchCache(lendRouteBoV3);

            // Then
            Assert.assertFalse("灰度开关关闭时应该返回 false", result);
        }
    }

    // ==================== 辅助方法（DRY 原则）====================

    /**
     * 构建测试用的 LendRouteV3Bo 对象（消除代码重复）
     *
     * @param firstTimeRoute 是否首次路由
     * @param asyncRoute     是否异步路由
     * @param uid            用户ID
     * @param bizSerial      业务流水号
     * @param hashKey        路由参数哈希值
     * @return LendRouteV3Bo 测试对象
     */
    private LendRouteV3Bo buildLendRouteBoV3(Boolean firstTimeRoute, Boolean asyncRoute, String uid, String bizSerial, String hashKey) {
        LendRouteV3Bo bo = new LendRouteV3Bo();
        bo.setFirstTimeRoute(firstTimeRoute);
        bo.setAsyncRoute(asyncRoute);
        bo.setUid(uid);
        bo.setBizSerial(bizSerial);
        bo.setLendElementsHashKey(hashKey);
        return bo;
    }

    /**
     * 通过反射调用私有方法 fetchCacheLock
     *
     * @param lendRouteBoV3 借款路由请求对象
     * @return boolean - true 表示成功获取锁，false 表示获取锁失败
     * @throws Exception 反射调用异常
     */
    private boolean invokeFetchCacheLock(LendRouteV3Bo lendRouteBoV3) throws Exception {
        Method method = LendRouteCachePreviousService.class.getDeclaredMethod("fetchCacheLock", LendRouteV3Bo.class);
        method.setAccessible(true);
        return (boolean) method.invoke(lendRouteCachePreviousService, lendRouteBoV3);
    }

    /**
     * 通过反射调用私有方法 shouldFetchRouteCache
     *
     * @param lendRouteBoV3 借款路由请求对象
     * @return boolean - true 表示应该获取缓存，false 表示不应该获取缓存
     * @throws Exception 反射调用异常
     */
    private boolean invokeShouldFetchCache(LendRouteV3Bo lendRouteBoV3) throws Exception {
        Method method = LendRouteCachePreviousService.class.getDeclaredMethod("shouldFetchRouteCache", LendRouteV3Bo.class);
        method.setAccessible(true);
        return (boolean) method.invoke(lendRouteCachePreviousService, lendRouteBoV3);
    }
}
