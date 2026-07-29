package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.clearing.IClearingService;
import cn.caijiajia.repayengine.service.clearing.repository.IClearingBillRepository;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.clearing.strategy.AbstractClearingTrialStrategy;
import cn.caijiajia.repayengine.service.clearing.strategy.ClearingTrialStrategyFactory;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.billextend.RepayTrialResultComponent;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * 清分试算业务流程单元测试
 *
 * @author wuqingwu
 * @date 2026-01-28
 */
@RunWith(MockitoJUnitRunner.class)
public class RepayApplyBizFlowPH170020V1ServiceImplTest {

    @InjectMocks
    private RepayApplyBizFlowPH170020V1ServiceImpl bizFlowService;

    @Mock
    private IDeductBillService deductBillService;

    @Mock
    private IRepayCommonTrialService repayTrialService;

    @Mock
    private IClearingService iClearingService;

    @Mock
    private RepayFlowTraceProxy repayFlowTraceProxy;

    @Mock
    private ClearingTrialStrategyFactory clearingTrialStrategyFactory;

    @Mock
    private IClearingBillRepository clearingBillRepository;

    @Mock
    private AbstractClearingTrialStrategy mockStrategy;

    private RepayApplyContext repayContext;
    private DeductBill deductBill;
    private RepayTrialBill repayTrialBill;

    @Before
    public void setUp() {
        // 准备还款申请上下文
        RepayApplyBo repayApplyBo = RepayApplyBo.builder()
                .currentDeductBillNo("DB001")
                .currentRepaymentBaseBillNo("RBB001")
                .currentRepaymentBillNo("RB001")
                .build();

        repayContext = RepayApplyContext.builder()
                .uid("U001")
                .bizSerial("BS001")
                .bo(repayApplyBo)
                .build();

        // 准备试算单
        RepayTrialV3Resp.StagePlanRepayComponent stagePlanComponent =
            RepayTrialV3Resp.StagePlanRepayComponent.builder()
                .stageOrderNo("SO001")
                .stagePlanNo("SP001")
                .build();

        RepayTrialV3Resp.StageOrderRepayComponent stageOrderComponent =
            RepayTrialV3Resp.StageOrderRepayComponent.builder()
                .stageOrderNo("SO001")
                .stagePlanRepayComponentList(Lists.newArrayList(stagePlanComponent))
                .build();

        RepayTrialResultComponent trialResultComponent =
            RepayTrialResultComponent.builder()
                .stageOrderRepayComponentList(Lists.newArrayList(stageOrderComponent))
                .build();

        repayTrialBill = RepayTrialBill.builder()
                .trialResultComponent(trialResultComponent)
                .build();

        // Mock试算服务
        Mockito.when(repayTrialService.safetyGetOneByTrialBillNo("RBB001"))
                .thenReturn(repayTrialBill);
        Mockito.when(repayTrialService.filterCurrRepatTrialBill(repayTrialBill, "RB001"))
                .thenReturn(repayTrialBill);

        // Mock流程追踪
        Mockito.doNothing().when(repayFlowTraceProxy).deductSplitTrial(Mockito.any());

        // Mock清分单查询
        Mockito.when(iClearingService.selectByRepaymentBill(Mockito.anyString()))
                .thenReturn(Collections.emptyList());
    }

    /**
     * 测试使用新策略模式 - AMC场景
     */
    @Test
    public void testProcess_WithNewStrategy_AMC() {
        // 准备扣款单 - 包含splitBizType
        DeductBillExtInfo extInfo = DeductBillExtInfo.builder()
                .multiShare(true)
                .splitProfitsType(SplitProfitsType.THIRD_PARTY.name())
                .build();

        deductBill = DeductBill.builder()
                .deductBillNo("DB001")
                .repaymentBillNo("RB001")
                .payChannel(PayChannel.PARTNER)
                .payType(PayType.DEBIT_CARD)
                .deductAmount(10000)
                .extInfo(extInfo)
                .build();

        Mockito.when(deductBillService.getByDeductBillNo("DB001")).thenReturn(deductBill);

        // Mock策略工厂和策略
        Map<String, Integer> clearingAmount = new HashMap<>();
        clearingAmount.put("BANK", 9000);

        ClearingBill clearingBill = ClearingBill.builder()
                .splitProfitsType(SplitProfitsType.THIRD_PARTY)
                .splitBizType(SplitBizType.AMC)
                .clearingAmountResult(clearingAmount)
                .build();

        Mockito.when(clearingTrialStrategyFactory.getStrategy(SplitBizType.AMC))
                .thenReturn(mockStrategy);
        Mockito.when(mockStrategy.calculateClearing(deductBill, repayTrialBill, "SO001"))
                .thenReturn(clearingBill);
        Mockito.doNothing().when(clearingBillRepository).insertBatch(Mockito.anyList());

        // 执行流程
        ProcessResult result = bizFlowService.process(repayContext);

        // 验证结果
        Assert.assertNotNull(result);

        // 验证策略工厂被调用
        Mockito.verify(clearingTrialStrategyFactory, Mockito.times(1))
                .getStrategy(SplitBizType.AMC);

        // 验证策略执行被调用
        Mockito.verify(mockStrategy, Mockito.times(1))
                .calculateClearing(deductBill, repayTrialBill, "SO001");

        // 验证清分单保存被调用
        Mockito.verify(clearingBillRepository, Mockito.times(1))
                .insertBatch(Mockito.anyList());

        // 验证旧逻辑未被调用
        Mockito.verify(iClearingService, Mockito.never())
                .calcPartnerShareAmount(Mockito.any(), Mockito.any());
    }

    /**
     * 测试向后兼容 - 合作方扣款旧逻辑
     */
    @Test
    public void testProcess_BackwardCompatible_PartnerDeduct() {
        // 准备扣款单 - 不包含splitBizType
        DeductBillExtInfo extInfo = DeductBillExtInfo.builder()
                .multiShare(true)
                .splitBizType(null) // 没有分账业务类型
                .build();

        deductBill = DeductBill.builder()
                .deductBillNo("DB001")
                .repaymentBillNo("RB001")
                .payChannel(PayChannel.PARTNER)
                .payType(PayType.DEBIT_CARD)
                .deductAmount(10000)
                .extInfo(extInfo)
                .build();

        Mockito.when(deductBillService.getByDeductBillNo("DB001")).thenReturn(deductBill);

        // Mock旧逻辑
        Mockito.doNothing().when(iClearingService)
                .calcPartnerShareAmount(deductBill, repayTrialBill);

        // 执行流程
        ProcessResult result = bizFlowService.process(repayContext);

        // 验证结果
        Assert.assertNotNull(result);

        // 验证旧逻辑被调用
        Mockito.verify(iClearingService, Mockito.times(1))
                .calcPartnerShareAmount(deductBill, repayTrialBill);

        // 验证新策略未被调用
        Mockito.verify(clearingTrialStrategyFactory, Mockito.never())
                .getStrategy(Mockito.any());
    }

    /**
     * 测试向后兼容 - 通用分账逻辑
     */
    @Test
    public void testProcess_BackwardCompatible_CommonShare() {
        // 准备扣款单 - 不包含splitBizType，且不是合作方渠道
        DeductBillExtInfo extInfo = DeductBillExtInfo.builder()
                .multiShare(true)
                .splitBizType(null)
                .build();

        deductBill = DeductBill.builder()
                .deductBillNo("DB001")
                .repaymentBillNo("RB001")
                .payChannel(PayChannel.PAYMENT) // 非合作方渠道
                .payType(PayType.DEBIT_CARD)
                .deductAmount(10000)
                .extInfo(extInfo)
                .build();

        Mockito.when(deductBillService.getByDeductBillNo("DB001")).thenReturn(deductBill);

        // Mock通用分账逻辑
        Mockito.when(iClearingService.calcShareAmount(repayTrialBill, deductBill))
                .thenReturn(true);

        // 执行流程
        ProcessResult result = bizFlowService.process(repayContext);

        // 验证结果
        Assert.assertNotNull(result);

        // 验证通用分账逻辑被调用
        Mockito.verify(iClearingService, Mockito.times(1))
                .calcShareAmount(repayTrialBill, deductBill);

        // 验证新策略未被调用
        Mockito.verify(clearingTrialStrategyFactory, Mockito.never())
                .getStrategy(Mockito.any());

        // 验证合作方逻辑未被调用
        Mockito.verify(iClearingService, Mockito.never())
                .calcPartnerShareAmount(Mockito.any(), Mockito.any());
    }

    /**
     * 测试不需要分账的场景
     */
    @Test
    public void testProcess_NoShareNeeded() {
        // 准备扣款单 - multiShare为false
        DeductBillExtInfo extInfo = DeductBillExtInfo.builder()
                .multiShare(false) // 不需要分账
                .build();

        deductBill = DeductBill.builder()
                .deductBillNo("DB001")
                .payChannel(PayChannel.PAYMENT)
                .payType(PayType.DEBIT_CARD)
                .extInfo(extInfo)
                .build();

        Mockito.when(deductBillService.getByDeductBillNo("DB001")).thenReturn(deductBill);

        // 执行流程
        ProcessResult result = bizFlowService.process(repayContext);

        // 验证结果
        Assert.assertNotNull(result);

        // 验证所有分账逻辑都未被调用
        Mockito.verify(clearingTrialStrategyFactory, Mockito.never())
                .getStrategy(Mockito.any());
        Mockito.verify(iClearingService, Mockito.never())
                .calcPartnerShareAmount(Mockito.any(), Mockito.any());
        Mockito.verify(iClearingService, Mockito.never())
                .calcShareAmount(Mockito.any(), Mockito.any());
    }

    /**
     * 测试策略优先级 - 即使是合作方渠道，有splitBizType也走新策略
     */
    @Test
    public void testProcess_StrategyPriority() {
        // 准备扣款单 - 合作方渠道 + 有splitBizType
        DeductBillExtInfo extInfo = DeductBillExtInfo.builder()
                .multiShare(true)
                .splitProfitsType(SplitProfitsType.THIRD_PARTY.name())
                .build();

        deductBill = DeductBill.builder()
                .deductBillNo("DB001")
                .repaymentBillNo("RB001")
                .payChannel(PayChannel.PARTNER) // 合作方渠道
                .payType(PayType.DEBIT_CARD)
                .deductAmount(10000)
                .extInfo(extInfo)
                .build();

        Mockito.when(deductBillService.getByDeductBillNo("DB001")).thenReturn(deductBill);

        // Mock策略
        ClearingBill clearingBill = ClearingBill.builder()
                .splitProfitsType(SplitProfitsType.THIRD_PARTY)
                .build();

        Mockito.when(clearingTrialStrategyFactory.getStrategy(SplitBizType.AMC))
                .thenReturn(mockStrategy);
        Mockito.when(mockStrategy.calculateClearing(deductBill, repayTrialBill, "SO001"))
                .thenReturn(clearingBill);
        Mockito.doNothing().when(clearingBillRepository).insertBatch(Mockito.anyList());

        // 执行流程
        ProcessResult result = bizFlowService.process(repayContext);

        // 验证结果
        Assert.assertNotNull(result);

        // 验证新策略被调用
        Mockito.verify(clearingTrialStrategyFactory, Mockito.times(1))
                .getStrategy(SplitBizType.AMC);

        // 验证合作方旧逻辑未被调用
        Mockito.verify(iClearingService, Mockito.never())
                .calcPartnerShareAmount(Mockito.any(), Mockito.any());
    }
}
