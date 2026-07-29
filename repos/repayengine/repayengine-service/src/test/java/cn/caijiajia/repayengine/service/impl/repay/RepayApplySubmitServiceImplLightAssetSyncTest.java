package cn.caijiajia.repayengine.service.impl.repay;

import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.bill.IRefundBillService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.impl.event.compensate.handler.StageOrderUnlockCompensateHandler;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.service.rebate.IRebateService;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayApplySubmitInput;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayApplySubmitOutput;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.context.ActiveProfiles;

import java.util.function.Supplier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 轻资产同步还款提交测试
 *
 * @author RepayEngine
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayApplySubmitServiceImplLightAssetSyncTest {

    @InjectMocks
    private RepayApplySubmitServiceImpl repayApplySubmitService;

    @Mock
    private IRepayApplyService repayApplyService;

    @Mock
    private IRepayDataService repayDataService;

    @Mock
    private IRefundBillService refundBillService;

    @Mock
    private IRebateService rebateService;

    @Mock
    private LoanCoreQueryService loanCoreQueryService;

    @Mock
    private BizSystemTriggerService bizSystemTriggerService;

    @Mock
    private Configs configs;

    @Mock
    private LoanClient loanClient;

    @Mock
    private StageOrderUnlockCompensateHandler stageOrderUnlockCompensateHandler;

    @Mock
    private IDeductBillService deductBillService;

    @Mock
    private ConfigFunctions configFunctions;

    @Mock
    private DistributedLock distributedLock;

    @Mock
    private ThreadPoolTaskExecutor lightAssetSyncProcessExecutor;

    private static final String BIZ_SERIAL = "BIZ20260312001";
    private static final String UID = "U123456";
    private static final String REPAY_APPLY_NO = "RA20260312001";
    private static final String STAGE_ORDER_NO = "SO20260312001";
    private static final String BIZ_KEY = "vl320_bizkey";

    private RepayApplySubmitInput input;
    private RepayApplySubmitReq req;

    @Before
    public void setUp() {
        // 默认 tryLockV1 成功
        when(distributedLock.tryLockV1(anyString(), anyLong(), anyLong())).thenReturn(true);

        cn.caijiajia.repayengine.domain.bo.common.StagePlanItem inputStagePlanItem =
                cn.caijiajia.repayengine.domain.bo.common.StagePlanItem.builder()
                .stageOrderNo(STAGE_ORDER_NO)
                .stagePlanNo("SP001")
                .amount(10000)
                .build();

        cn.caijiajia.repayengine.service.repay.bo.repayapply.PayItem inputPayItem =
                cn.caijiajia.repayengine.service.repay.bo.repayapply.PayItem.builder()
                .payType(PayType.DEBIT_CARD)
                .payInstrumentNo("CARD001")
                .payAmount(10000)
                .build();

        input = RepayApplySubmitInput.builder()
                .uid(UID)
                .bizSerial(BIZ_SERIAL)
                .repayAmount(10000)
                .repayType(RepayType.BY_STAGE_PLAN)
                .repayWay(RepayWay.MANUAL_REPAY)
                .stagePlanItemList(Lists.newArrayList(inputStagePlanItem))
                .payItemList(Lists.newArrayList(inputPayItem))
                .build();

        RepayApplySubmitReq.StagePlanItem stagePlanItem = RepayApplySubmitReq.StagePlanItem.builder()
                .stageOrderNo(STAGE_ORDER_NO)
                .stagePlanNo("SP001")
                .orderNo(STAGE_ORDER_NO)
                .payType(PayType.DEBIT_CARD)
                .amount(10000)
                .build();

        RepayApplySubmitReq.PayItem payItem = RepayApplySubmitReq.PayItem.builder()
                .payType(PayType.DEBIT_CARD)
                .payInstrumentNo("CARD001")
                .payAmount(10000)
                .build();

        req = RepayApplySubmitReq.builder()
                .uid(UID)
                .bizSerial(BIZ_SERIAL)
                .requestSource("APP")
                .repayAmount(10000)
                .repayType(RepayType.BY_STAGE_PLAN)
                .repayWay(RepayWay.MANUAL_REPAY)
                .stagePlanItemList(Lists.newArrayList(stagePlanItem))
                .payItemList(Lists.newArrayList(payItem))
                .grayVersion("Vl3.2.0")
                .build();
    }

    // ======================== 重复提交测试 ========================

    @Test
    public void lightAssetSyncRepayBizFlow_duplicateSubmit_returnExisting() {
        RepayApply existingApply = RepayApply.builder()
                .repayApplyNo(REPAY_APPLY_NO)
                .repayStatus(RepayStatus.PROCESSING)
                .build();
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(existingApply);

        RepayApplySubmitOutput output = repayApplySubmitService.lightAssetSyncRepayBizFlow(input, req);

        Assert.assertNotNull(output);
        Assert.assertEquals(REPAY_APPLY_NO, output.getRepayApplyNo());
        Assert.assertEquals(RepayStatus.PROCESSING, output.getStatus());
    }

    // ======================== 业务流 SUCCESS 测试 ========================

    @Test
    public void lightAssetSyncRepayBizFlow_bizFlowSuccess_returnProcessing() {
        // 第一次查询：重复校验返回 null
        // 第二次查询：SUCCESS 后查询返回最新记录
        when(repayApplyService.getByBizSerial(eq(BIZ_SERIAL), eq(false)))
                .thenReturn(null)
                .thenReturn(RepayApply.builder()
                        .repayApplyNo(REPAY_APPLY_NO)
                        .repayStatus(RepayStatus.PROCESSING)
                        .extField("{}")  // SUCCESS 场景无需验码信息
                        .build());

        when(configs.getRefreshLightAssetStage()).thenReturn(false);
        when(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_LIGHT_V3_2_0)).thenReturn(BIZ_KEY);

        // mock 业务流返回 SUCCESS
        BizflowResp bizflowResp = new BizflowResp();
        bizflowResp.setResult(BizFlowStatus.SUCCESS);
        BizSystemBo bizSystemBo = new BizSystemBo();
        bizSystemBo.setBizflowResp(bizflowResp);

        when(bizSystemTriggerService.dealSystemPlanV2(any(SystemPlanExecBo.class), any(Supplier.class)))
                .thenAnswer(invocation -> {
                    Supplier supplier = invocation.getArgument(1);
                    supplier.get();
                    return bizSystemBo;
                });

        RepayApplySubmitOutput output = repayApplySubmitService.lightAssetSyncRepayBizFlow(input, req);

        Assert.assertNotNull(output);
        Assert.assertEquals(RepayStatus.PROCESSING, output.getStatus());
        Assert.assertEquals(REPAY_APPLY_NO, output.getRepayApplyNo());
        Assert.assertEquals(BIZ_SERIAL, output.getBizSerial());
        Assert.assertFalse(output.getVerifyRequired());  // SUCCESS 时验码字段为 false
        Assert.assertNull(output.getVerifyMobile());     // SUCCESS 时验码手机号为 null

        // 验证查询了两次数据库（第一次幂等检查，第二次 SUCCESS 后查询）
        verify(repayApplyService, org.mockito.Mockito.times(2)).getByBizSerial(BIZ_SERIAL, false);
    }

    @Test(expected = cn.caijiajia.mvc.exceptions.CjjServerException.class)
    public void lightAssetSyncRepayBizFlow_bizFlowSuccess_butNoRecord_throwException() {
        // 模拟异步延迟场景：业务流返回 SUCCESS，但数据库还查不到记录
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(null);
        when(configs.getRefreshLightAssetStage()).thenReturn(false);
        when(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_LIGHT_V3_2_0)).thenReturn(BIZ_KEY);

        BizflowResp bizflowResp = new BizflowResp();
        bizflowResp.setResult(BizFlowStatus.SUCCESS);
        BizSystemBo bizSystemBo = new BizSystemBo();
        bizSystemBo.setBizflowResp(bizflowResp);

        when(bizSystemTriggerService.dealSystemPlanV2(any(SystemPlanExecBo.class), any(Supplier.class)))
                .thenAnswer(invocation -> {
                    Supplier supplier = invocation.getArgument(1);
                    supplier.get();
                    return bizSystemBo;
                });

        // 应该抛出异常让上游重试
        repayApplySubmitService.lightAssetSyncRepayBizFlow(input, req);
    }

    // ======================== 业务流 PAUSED 测试（等待验码） ========================

    @Test
    public void lightAssetSyncRepayBizFlow_bizFlowPaused_returnWithVerifyInfo() {
        when(repayApplyService.getByBizSerial(eq(BIZ_SERIAL), eq(false)))
                .thenReturn(null)  // 第一次：重复校验
                .thenReturn(RepayApply.builder()  // 第二次：暂停后查询
                        .repayApplyNo(REPAY_APPLY_NO)
                        .repayStatus(RepayStatus.PROCESSING)
                        .extField("{\"verifyRequired\":\"true\",\"verifyMobile\":\"138****1234\"}")
                        .build());

        when(configs.getRefreshLightAssetStage()).thenReturn(false);
        when(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_LIGHT_V3_2_0)).thenReturn(BIZ_KEY);

        RepayApplyBo repayApplyBo = new RepayApplyBo();
        repayApplyBo.setRepayApplyNo(REPAY_APPLY_NO);

        BizflowResp bizflowResp = new BizflowResp();
        bizflowResp.setResult(BizFlowStatus.PAUSED);
        BizSystemBo bizSystemBo = new BizSystemBo();
        bizSystemBo.setBizflowResp(bizflowResp);

        when(bizSystemTriggerService.dealSystemPlanV2(any(SystemPlanExecBo.class), any(Supplier.class)))
                .thenAnswer(invocation -> {
                    Supplier supplier = invocation.getArgument(1);
                    RepayApplyContext ctx = (RepayApplyContext) supplier.get();
                    ctx.setBo(repayApplyBo);
                    return bizSystemBo;
                });

        when(repayApplyService.addExtInfoKV(anyString(), anyString(), anyString())).thenReturn(true);
        // mock 异步线程池直接执行
        when(lightAssetSyncProcessExecutor.submit(any(Runnable.class))).thenAnswer(invocation -> {
            // 不实际执行，只验证提交了任务
            return null;
        });

        RepayApplySubmitOutput output = repayApplySubmitService.lightAssetSyncRepayBizFlow(input, req);

        Assert.assertNotNull(output);
        Assert.assertEquals(RepayStatus.PROCESSING, output.getStatus());
        Assert.assertEquals(REPAY_APPLY_NO, output.getRepayApplyNo());
        Assert.assertEquals(BIZ_SERIAL, output.getBizSerial());
        Assert.assertTrue(output.getVerifyRequired());
        Assert.assertEquals("138****1234", output.getVerifyMobile());
        Assert.assertEquals("还款处理中", output.getDesc());

        // 验证设置了 repay_sync 标记
        verify(repayApplyService).addExtInfoKV(REPAY_APPLY_NO, Constant.EXT_REPAY_SYNC, Boolean.TRUE.toString());
    }

    @Test
    public void lightAssetSyncRepayBizFlow_bizFlowPaused_verifyNotRequired() {
        when(repayApplyService.getByBizSerial(eq(BIZ_SERIAL), eq(false)))
                .thenReturn(null)
                .thenReturn(RepayApply.builder()
                        .repayApplyNo(REPAY_APPLY_NO)
                        .repayStatus(RepayStatus.PROCESSING)
                        .extField("{\"verifyRequired\":\"false\"}")
                        .build());

        when(configs.getRefreshLightAssetStage()).thenReturn(false);
        when(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_LIGHT_V3_2_0)).thenReturn(BIZ_KEY);

        RepayApplyBo repayApplyBo = new RepayApplyBo();
        repayApplyBo.setRepayApplyNo(REPAY_APPLY_NO);

        BizflowResp bizflowResp = new BizflowResp();
        bizflowResp.setResult(BizFlowStatus.PAUSED);
        BizSystemBo bizSystemBo = new BizSystemBo();
        bizSystemBo.setBizflowResp(bizflowResp);

        when(bizSystemTriggerService.dealSystemPlanV2(any(SystemPlanExecBo.class), any(Supplier.class)))
                .thenAnswer(invocation -> {
                    Supplier supplier = invocation.getArgument(1);
                    RepayApplyContext ctx = (RepayApplyContext) supplier.get();
                    ctx.setBo(repayApplyBo);
                    return bizSystemBo;
                });

        RepayApplySubmitOutput output = repayApplySubmitService.lightAssetSyncRepayBizFlow(input, req);

        Assert.assertNotNull(output);
        Assert.assertFalse(output.getVerifyRequired());
        Assert.assertNull(output.getVerifyMobile());
    }

    @Test(expected = cn.caijiajia.mvc.exceptions.CjjServerException.class)
    public void lightAssetSyncRepayBizFlow_bizFlowPaused_noRecord_throwException() {
        // PAUSED 但查不到记录，应该抛出异常让上游重试
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(null);
        when(configs.getRefreshLightAssetStage()).thenReturn(false);
        when(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_LIGHT_V3_2_0)).thenReturn(BIZ_KEY);

        BizflowResp bizflowResp = new BizflowResp();
        bizflowResp.setResult(BizFlowStatus.PAUSED);
        BizSystemBo bizSystemBo = new BizSystemBo();
        bizSystemBo.setBizflowResp(bizflowResp);

        when(bizSystemTriggerService.dealSystemPlanV2(any(SystemPlanExecBo.class), any(Supplier.class)))
                .thenAnswer(invocation -> {
                    Supplier supplier = invocation.getArgument(1);
                    supplier.get();
                    return bizSystemBo;
                });

        // 应该抛出异常让上游重试
        repayApplySubmitService.lightAssetSyncRepayBizFlow(input, req);
    }

    // ======================== 业务流异常终止测试 ========================

    @Test
    public void lightAssetSyncRepayBizFlow_bizFlowFailed_hasRecord_returnInitAbort() {
        // 第一次查询：重复校验返回 null
        // 第二次查询：失败后查询返回已创建的记录
        when(repayApplyService.getByBizSerial(eq(BIZ_SERIAL), eq(false)))
                .thenReturn(null)
                .thenReturn(RepayApply.builder()
                        .repayApplyNo(REPAY_APPLY_NO)
                        .repayStatus(RepayStatus.INIT)
                        .build());

        when(configs.getRefreshLightAssetStage()).thenReturn(false);
        when(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_LIGHT_V3_2_0)).thenReturn(BIZ_KEY);

        BizflowResp bizflowResp = new BizflowResp();
        bizflowResp.setResult(BizFlowStatus.ERROR);
        bizflowResp.setMessage("业务流执行失败");
        bizflowResp.setBizSerial(BIZ_SERIAL);
        BizSystemBo bizSystemBo = new BizSystemBo();
        bizSystemBo.setBizflowResp(bizflowResp);

        when(bizSystemTriggerService.dealSystemPlanV2(any(SystemPlanExecBo.class), any(Supplier.class)))
                .thenAnswer(invocation -> {
                    Supplier supplier = invocation.getArgument(1);
                    supplier.get();
                    return bizSystemBo;
                });
        when(repayApplyService.mappingRepayResultDesc("业务流执行失败")).thenReturn("还款失败");
        when(repayApplyService.initAbortByBizSerial(BIZ_SERIAL, "还款失败")).thenReturn(true);

        RepayApplySubmitOutput output = repayApplySubmitService.lightAssetSyncRepayBizFlow(input, req);

        Assert.assertNotNull(output);
        Assert.assertEquals(RepayStatus.INIT_ABORT, output.getStatus());
        Assert.assertEquals(BIZ_SERIAL, output.getBizSerial());
        Assert.assertEquals(REPAY_APPLY_NO, output.getRepayApplyNo());
        Assert.assertEquals("还款失败", output.getDesc());

        // 验证调用了 initAbortByBizSerial
        verify(repayApplyService).initAbortByBizSerial(BIZ_SERIAL, "还款失败");
    }

    @Test(expected = cn.caijiajia.mvc.exceptions.CjjServerException.class)
    public void lightAssetSyncRepayBizFlow_bizFlowFailed_noRecord_throwException() {
        // 业务流失败且未创建记录，应该抛出异常让上游重试
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(null);
        when(configs.getRefreshLightAssetStage()).thenReturn(false);
        when(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_LIGHT_V3_2_0)).thenReturn(BIZ_KEY);

        BizflowResp bizflowResp = new BizflowResp();
        bizflowResp.setResult(BizFlowStatus.ERROR);
        bizflowResp.setMessage("业务流执行失败");
        bizflowResp.setBizSerial(BIZ_SERIAL);
        BizSystemBo bizSystemBo = new BizSystemBo();
        bizSystemBo.setBizflowResp(bizflowResp);

        when(bizSystemTriggerService.dealSystemPlanV2(any(SystemPlanExecBo.class), any(Supplier.class)))
                .thenAnswer(invocation -> {
                    Supplier supplier = invocation.getArgument(1);
                    supplier.get();
                    return bizSystemBo;
                });
        when(repayApplyService.mappingRepayResultDesc("业务流执行失败")).thenReturn("还款失败");

        // 应该抛出异常让上游重试
        repayApplySubmitService.lightAssetSyncRepayBizFlow(input, req);
    }

    // ======================== 业务异常测试 ========================

    @Test
    public void lightAssetSyncRepayBizFlow_clientException_hasRecord_returnInitAbort() {
        // 第一次查询：重复校验返回 null
        // 第二次查询：异常处理时查询返回已创建的记录
        when(repayApplyService.getByBizSerial(eq(BIZ_SERIAL), eq(false)))
                .thenReturn(null)
                .thenReturn(RepayApply.builder()
                        .repayApplyNo(REPAY_APPLY_NO)
                        .repayStatus(RepayStatus.INIT)
                        .build());

        when(configs.getRefreshLightAssetStage()).thenReturn(false);
        when(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_LIGHT_V3_2_0)).thenReturn(BIZ_KEY);

        when(bizSystemTriggerService.dealSystemPlanV2(any(SystemPlanExecBo.class), any(Supplier.class)))
                .thenThrow(new CjjClientException(5000, "还款申请参数错误"));

        when(repayApplyService.initAbortByBizSerial(BIZ_SERIAL, "还款申请参数错误")).thenReturn(true);

        RepayApplySubmitOutput output = repayApplySubmitService.lightAssetSyncRepayBizFlow(input, req);

        Assert.assertNotNull(output);
        Assert.assertEquals(RepayStatus.INIT_ABORT, output.getStatus());
        Assert.assertEquals(BIZ_SERIAL, output.getBizSerial());
        Assert.assertEquals(REPAY_APPLY_NO, output.getRepayApplyNo());
        Assert.assertEquals("还款申请参数错误", output.getDesc());

        // 验证调用了 initAbortByBizSerial
        verify(repayApplyService).initAbortByBizSerial(BIZ_SERIAL, "还款申请参数错误");
    }

    @Test(expected = CjjClientException.class)
    public void lightAssetSyncRepayBizFlow_clientException_noRecord_throwException() {
        // 异常且无记录，应该抛出原异常让上游重试
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(null);
        when(configs.getRefreshLightAssetStage()).thenReturn(false);
        when(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_LIGHT_V3_2_0)).thenReturn(BIZ_KEY);

        when(bizSystemTriggerService.dealSystemPlanV2(any(SystemPlanExecBo.class), any(Supplier.class)))
                .thenThrow(new CjjClientException(5000, "还款申请参数错误"));

        // 应该抛出原异常
        repayApplySubmitService.lightAssetSyncRepayBizFlow(input, req);
    }

    @Test
    public void lightAssetSyncRepayBizFlow_serverException_hasRecord_returnInitAbort() {
        // 服务端异常且有记录，返回 INIT_ABORT
        when(repayApplyService.getByBizSerial(eq(BIZ_SERIAL), eq(false)))
                .thenReturn(null)
                .thenReturn(RepayApply.builder()
                        .repayApplyNo(REPAY_APPLY_NO)
                        .repayStatus(RepayStatus.PROCESSING)
                        .build());

        when(configs.getRefreshLightAssetStage()).thenReturn(false);
        when(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_LIGHT_V3_2_0)).thenReturn(BIZ_KEY);

        when(bizSystemTriggerService.dealSystemPlanV2(any(SystemPlanExecBo.class), any(Supplier.class)))
                .thenThrow(new cn.caijiajia.mvc.exceptions.CjjServerException(6000, "系统内部错误"));

        when(repayApplyService.initAbortByBizSerial(BIZ_SERIAL, "系统内部错误")).thenReturn(true);

        RepayApplySubmitOutput output = repayApplySubmitService.lightAssetSyncRepayBizFlow(input, req);

        Assert.assertNotNull(output);
        Assert.assertEquals(RepayStatus.INIT_ABORT, output.getStatus());
        Assert.assertEquals(REPAY_APPLY_NO, output.getRepayApplyNo());

        verify(repayApplyService).initAbortByBizSerial(BIZ_SERIAL, "系统内部错误");
    }

    @Test(expected = cn.caijiajia.mvc.exceptions.CjjServerException.class)
    public void lightAssetSyncRepayBizFlow_serverException_noRecord_throwException() {
        // 服务端异常且无记录，应该抛出原异常
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(null);
        when(configs.getRefreshLightAssetStage()).thenReturn(false);
        when(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_LIGHT_V3_2_0)).thenReturn(BIZ_KEY);

        when(bizSystemTriggerService.dealSystemPlanV2(any(SystemPlanExecBo.class), any(Supplier.class)))
                .thenThrow(new cn.caijiajia.mvc.exceptions.CjjServerException(6000, "系统内部错误"));

        repayApplySubmitService.lightAssetSyncRepayBizFlow(input, req);
    }

    // ======================== 分布式锁测试 ========================

    @Test
    public void lightAssetSyncRepayBizFlow_lockAndUnlock() {
        String expectedLockKey = String.format("repay:la_sync:lock:%s:%s", UID, STAGE_ORDER_NO);

        RepayApply existingApply = RepayApply.builder()
                .repayApplyNo(REPAY_APPLY_NO)
                .repayStatus(RepayStatus.PROCESSING)
                .build();
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(existingApply);

        repayApplySubmitService.lightAssetSyncRepayBizFlow(input, req);

        // 验证锁的获取和释放
        verify(distributedLock).tryLockV1(expectedLockKey, 5, 30);
        verify(distributedLock).unlock(expectedLockKey);
    }

    @Test
    public void lightAssetSyncRepayBizFlow_unlockEvenOnException() {
        String expectedLockKey = String.format("repay:la_sync:lock:%s:%s", UID, STAGE_ORDER_NO);

        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(null);
        when(configs.getRefreshLightAssetStage()).thenReturn(false);
        when(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_LIGHT_V3_2_0)).thenReturn(BIZ_KEY);
        when(bizSystemTriggerService.dealSystemPlanV2(any(SystemPlanExecBo.class), any(Supplier.class)))
                .thenThrow(new CjjClientException(5000, "测试异常"));

        repayApplySubmitService.lightAssetSyncRepayBizFlow(input, req);

        // 即使异常，finally 中也应该释放锁
        verify(distributedLock).tryLockV1(expectedLockKey, 5, 30);
        verify(distributedLock).unlock(expectedLockKey);
    }

    @Test(expected = CjjClientException.class)
    public void lightAssetSyncRepayBizFlow_tryLockFailed_throwsException() {
        String expectedLockKey = String.format("repay:la_sync:lock:%s:%s", UID, STAGE_ORDER_NO);
        when(distributedLock.tryLockV1(expectedLockKey, 5, 30)).thenReturn(false);

        repayApplySubmitService.lightAssetSyncRepayBizFlow(input, req);
    }

    // ======================== refreshStagePlanNo 开关测试 ========================

    @Test
    public void lightAssetSyncRepayBizFlow_refreshStagePlanEnabled() {
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(null);
        when(configs.getRefreshLightAssetStage()).thenReturn(true);
        when(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_LIGHT_V3_2_0)).thenReturn(BIZ_KEY);

        when(bizSystemTriggerService.dealSystemPlanV2(any(SystemPlanExecBo.class), any(Supplier.class)))
                .thenThrow(new CjjClientException(5000, "中断"));

        repayApplySubmitService.lightAssetSyncRepayBizFlow(input, req);

        // 验证 refreshLightAssetStage 开关被读取
        verify(configs).getRefreshLightAssetStage();
    }

    // ======================== stagePlanItemList 空校验测试 ========================

    @Test(expected = CjjClientException.class)
    public void lightAssetSyncRepayBizFlow_stagePlanItemListEmpty_throwsException() {
        req.setStagePlanItemList(Lists.newArrayList());
        repayApplySubmitService.lightAssetSyncRepayBizFlow(input, req);
    }

    @Test(expected = CjjClientException.class)
    public void lightAssetSyncRepayBizFlow_stagePlanItemListNull_throwsException() {
        req.setStagePlanItemList(null);
        repayApplySubmitService.lightAssetSyncRepayBizFlow(input, req);
    }
}