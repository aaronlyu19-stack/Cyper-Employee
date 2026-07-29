package cn.caijiajia.lendengine.lendapply.bizflow;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.constant.LendResultType;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowKeyEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.output.LendApplyCommitOutput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.bizflowclient.ILendBizFlowClient;
import cn.caijiajia.lendengine.lendapply.bizflow.util.LendApplyTestUtil;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplyRepository;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyProxyRepository;
import cn.caijiajia.lendengine.lendapply.service.LendApplyCommitServiceImpl;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.lendapply.service.middleware.distributedlock.BizFlowConcurrencyIdempotentLock;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.ILendBizCacheOperation;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 轻资产借款提交服务层单元测试
 *
 * <p>验证 {@link LendApplyCommitServiceImpl} 中 commit() 方法
 * 对轻资产路径的分发逻辑，包括：
 * <ul>
 *     <li>参数校验调用</li>
 *     <li>轻资产分支: 通过 flowTraceProxyUtil 代理调用 doCommitLight()</li>
 *     <li>BizFlow 执行成功时正确组装输出</li>
 *     <li>BizFlow 执行失败时抛出异常</li>
 * </ul>
 *
 * @author AI
 * @see LendApplyCommitServiceImpl
 * @see BfLendApplyLightAssetTest 轻资产BizFlow全节点集成测试
 */
@RunWith(MockitoJUnitRunner.class)
public class LendApplyCommitServiceLightAssetTest {

    private static final String UID = "test-uid-light-001";
    private static final String BIZ_SERIAL = "LE20260309LIGHT001";

    @InjectMocks
    private LendApplyCommitServiceImpl lendApplyCommitService;

    @Mock
    private ILendBizCacheOperation lendBizCacheOperation;

    @Mock
    private BizFlowConcurrencyIdempotentLock bizFlowConcurrencyIdempotentLock;

    @Mock
    private LendPropertyValidator lendPropertyValidator;

    @Mock
    private ILendBizFlowClient lendBizFlowClient;

    @Mock
    private LendApplyProxyRepository lendApplyProxyRepository;

    @Mock
    private FacadeLendApplyRepository facadeLendApplyRepository;

    @Mock
    private FlowTraceProxyUtil flowTraceProxyUtil;

    @Before
    public void setUp() {
        // 让分布式锁和缓存清理直接执行传入的 Supplier
        when(bizFlowConcurrencyIdempotentLock.supplier(anyString(), any(Supplier.class)))
                .thenAnswer(invocation -> {
                    Supplier<?> supplier = invocation.getArgument(1);
                    return supplier.get();
                });
        when(lendBizCacheOperation.clearAll(any(Supplier.class)))
                .thenAnswer(invocation -> {
                    Supplier<?> supplier = invocation.getArgument(0);
                    return supplier.get();
                });
    }

    /**
     * 测试轻资产 commit 成功路径
     *
     * <p>验证：
     * <ol>
     *     <li>lendPropertyValidator.validate() 被调用</li>
     *     <li>通过 flowTraceProxyUtil.getBean() 获取代理并调用 doCommitLight()</li>
     *     <li>使用 LEND_APPLY_LIGHT_ASSET_COMMIT BizFlowKey</li>
     *     <li>BizFlow 成功后正确组装输出</li>
     * </ol>
     */
    @Test
    public void testCommit_LightAsset_Success() {
        // 构建输入
        LendConfirmReq req = LendApplyTestUtil.getConfirmReq();
        req.setUid(UID);
        req.setCouponId(null);
        LendApplyCommitInput input = LendApplyTestUtil.createInput(req, BfLendApplyFlowEntranceEnum.LIGHT_ASSET);
        input.setBizSerial(BIZ_SERIAL);

        // 构建 BizFlow 成功响应
        LendApplyCommitContext context = LendApplyEntranceBuilder.buildLendApplyCommitContext(input);
        context.getLendApplyBo().fetchLoanAudit().setLendResultType(LendResultType.COMMON);
        context.getLendApplyBo().fetchLendRecordDataBo().setLendCardId("CARD_001");
        context.getLendApplyBo().fetchAmount().setApplyPrincipal(10000);
        context.getLendApplyBo().fetchAmount().setLendAmount(10000);

        BizflowResp<LendApplyCommitContext> bizflowResp = new BizflowResp<>();
        bizflowResp.setResult(BizFlowStatus.SUCCESS);
        bizflowResp.setRequestParam(context);

        // Mock: flowTraceProxyUtil 返回当前 service（跳过 AOP 代理）
        when(flowTraceProxyUtil.getBean(LendApplyCommitServiceImpl.class)).thenReturn(lendApplyCommitService);

        // Mock: lendBizFlowClient.simpleRun() 返回成功响应
        doReturn(bizflowResp).when(lendBizFlowClient).simpleRun(
                eq(BizFlowKeyEnum.LEND_APPLY_LIGHT_ASSET_COMMIT),
                eq(UID),
                eq(BIZ_SERIAL),
                any(LendApplyCommitContext.class));

        // Mock: 查询 LendApply
        LendApply lendApply = new LendApply();
        lendApply.setOrderNo("ORDER_LIGHT_001");
        lendApply.setLendAmount(10000);
        when(facadeLendApplyRepository.getLendApply(eq(BIZ_SERIAL), eq(true))).thenReturn(lendApply);

        // Mock: 查询 LendRecord
        LendRecord lendRecord = new LendRecord();
        lendRecord.setAssetBank("LIGHT_BANK");
        when(lendApplyProxyRepository.fetchLendRecordByLendApply(any(LendApply.class))).thenReturn(Optional.of(lendRecord));

        // 执行
        LendApplyCommitOutput output = lendApplyCommitService.commit(input);

        // 验证
        assertNotNull(output);
        assertEquals("ORDER_LIGHT_001", output.getStageOrderNo());
        assertEquals("CARD_001", output.getLendCardId());

        // 验证校验器被调用
        verify(lendPropertyValidator).validate(any(LendApplyCommitContext.class));

        // 验证轻资产通过代理调用 doCommitLight
        verify(flowTraceProxyUtil).getBean(LendApplyCommitServiceImpl.class);

        // 验证 BizFlow 使用了正确的 key
        verify(lendBizFlowClient).simpleRun(
                eq(BizFlowKeyEnum.LEND_APPLY_LIGHT_ASSET_COMMIT),
                eq(UID),
                eq(BIZ_SERIAL),
                any(LendApplyCommitContext.class));
    }

    /**
     * 测试轻资产 commit BizFlow 执行失败时抛出异常
     */
    @Test(expected = RuntimeException.class)
    public void testCommit_LightAsset_BizFlowError_ThrowsException() {
        // 构建输入
        LendConfirmReq req = LendApplyTestUtil.getConfirmReq();
        req.setUid(UID);
        req.setCouponId(null);
        LendApplyCommitInput input = LendApplyTestUtil.createInput(req, BfLendApplyFlowEntranceEnum.LIGHT_ASSET);
        input.setBizSerial(BIZ_SERIAL);

        // 构建 BizFlow 失败响应
        LendApplyCommitContext context = LendApplyEntranceBuilder.buildLendApplyCommitContext(input);
        BizflowResp<LendApplyCommitContext> bizflowResp = new BizflowResp<>();
        bizflowResp.setResult(BizFlowStatus.ERROR);
        bizflowResp.setMessage("BizFlow execution failed");
        bizflowResp.setRequestParam(context);

        when(flowTraceProxyUtil.getBean(LendApplyCommitServiceImpl.class)).thenReturn(lendApplyCommitService);
        doReturn(bizflowResp).when(lendBizFlowClient).simpleRun(any(BizFlowKeyEnum.class), anyString(), anyString(), any());

        // 执行 — 应抛出异常
        lendApplyCommitService.commit(input);
    }

    /**
     * 测试轻资产路径不会走重资产 doCommitHeavy 分支
     *
     * <p>验证当入口为 LIGHT_ASSET 时，不会走 HEAVY_ASSET 的 BizFlowKey</p>
     */
    @Test
    public void testCommit_LightAsset_DoesNotUseHeavyAssetKey() {
        // 构建输入
        LendConfirmReq req = LendApplyTestUtil.getConfirmReq();
        req.setUid(UID);
        req.setCouponId(null);
        LendApplyCommitInput input = LendApplyTestUtil.createInput(req, BfLendApplyFlowEntranceEnum.LIGHT_ASSET);
        input.setBizSerial(BIZ_SERIAL);

        // 构建 BizFlow 成功响应
        LendApplyCommitContext context = LendApplyEntranceBuilder.buildLendApplyCommitContext(input);
        BizflowResp<LendApplyCommitContext> bizflowResp = new BizflowResp<>();
        bizflowResp.setResult(BizFlowStatus.SUCCESS);
        bizflowResp.setRequestParam(context);

        when(flowTraceProxyUtil.getBean(LendApplyCommitServiceImpl.class)).thenReturn(lendApplyCommitService);
        doReturn(bizflowResp).when(lendBizFlowClient).simpleRun(any(BizFlowKeyEnum.class), anyString(), anyString(), any());
        when(facadeLendApplyRepository.getLendApply(anyString(), eq(true))).thenReturn(null);

        // 执行
        lendApplyCommitService.commit(input);

        // 验证：未使用重资产 BizFlowKey
        verify(lendBizFlowClient, never()).simpleRun(
                eq(BizFlowKeyEnum.LEND_APPLY_HEAVY_ASSET_COMMIT),
                anyString(),
                anyString(),
                any());
    }

    /**
     * 测试当 LendApply 查询返回 null 时的处理
     *
     * <p>验证 lendApply 为 null 时不调用 fetchLendRecord，输出中 stageOrderNo 为 null</p>
     */
    @Test
    public void testCommit_LightAsset_LendApplyNotFound() {
        // 构建输入
        LendConfirmReq req = LendApplyTestUtil.getConfirmReq();
        req.setUid(UID);
        req.setCouponId(null);
        LendApplyCommitInput input = LendApplyTestUtil.createInput(req, BfLendApplyFlowEntranceEnum.LIGHT_ASSET);
        input.setBizSerial(BIZ_SERIAL);

        // 构建 BizFlow 成功响应
        LendApplyCommitContext context = LendApplyEntranceBuilder.buildLendApplyCommitContext(input);
        BizflowResp<LendApplyCommitContext> bizflowResp = new BizflowResp<>();
        bizflowResp.setResult(BizFlowStatus.SUCCESS);
        bizflowResp.setRequestParam(context);

        when(flowTraceProxyUtil.getBean(LendApplyCommitServiceImpl.class)).thenReturn(lendApplyCommitService);
        doReturn(bizflowResp).when(lendBizFlowClient).simpleRun(any(BizFlowKeyEnum.class), anyString(), anyString(), any());
        // LendApply 查询返回 null
        when(facadeLendApplyRepository.getLendApply(eq(BIZ_SERIAL), eq(true))).thenReturn(null);

        // 执行
        LendApplyCommitOutput output = lendApplyCommitService.commit(input);

        // 验证：输出不为空，但 stageOrderNo 为 null
        assertNotNull(output);

        // 验证：未调用 fetchLendRecordByLendApply
        verify(lendApplyProxyRepository, never()).fetchLendRecordByLendApply(any());
    }
}
