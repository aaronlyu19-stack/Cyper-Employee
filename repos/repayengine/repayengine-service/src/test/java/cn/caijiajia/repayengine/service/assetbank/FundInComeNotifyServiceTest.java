package cn.caijiajia.repayengine.service.assetbank;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.dto.EntryNotifyDto;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentIncomeBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.service.util.RepayStructMapping;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.*;

/**
 * FundInComeNotifyService 单测
 *
 * @author: wuqingwu
 * @create: 2025/11/13
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class FundInComeNotifyServiceTest {

    @InjectMocks
    private FundInComeNotifyService fundInComeNotifyService;

    @Mock
    private ConfigFunctions configFunctions;

    @Mock
    private BankGateWayClient bankGateWayClient;

    @Mock
    private IDeductBillService deductBillService;

    @Mock
    private IRepaymentBillService repaymentBillService;

    @Mock
    private GrayApiConfigs grayApiConfigs;

    @Mock
    private XdUnsecuredDeductBillRequestService xdUnsecuredDeductBillRequestService;

    /**
     * 测试buildIncomeNotifyList - 命中灰度，使用IncomeBillNo作为bizSerial
     */
    @Test
    public void testBuildIncomeNotifyList_GrayHit_UseIncomeBillNo() {
        // 准备测试数据
        String uid = "test123456";
        String incomeBillNo = "INCOME_BILL_001";
        String repayApplyNo = "REPAY_APPLY_001";
        String stageOrderNo = "STAGE_ORDER_001";

        // Mock入账单据
        RepaymentIncomeBill incomeBill = new RepaymentIncomeBill();
        incomeBill.setUid(uid);
        incomeBill.setIncomeBillNo(incomeBillNo);
        incomeBill.setRepayApplyNo(repayApplyNo);

        // Mock还款试算计划列表
        RepayTrialPlanListComponent repayTrialPlanListComponent = new RepayTrialPlanListComponent();
        repayTrialPlanListComponent.setAssetBank(BankEnum.SELF);
        repayTrialPlanListComponent.setAssetId("ASSET_001");

        // Mock分期计划还款组件
        StagePlanRepayComponent stagePlanRepayComponent = new StagePlanRepayComponent();
        stagePlanRepayComponent.setStageOrderNo(stageOrderNo);
        repayTrialPlanListComponent.setStagePlanRepayComponentList(Lists.newArrayList(stagePlanRepayComponent));

        List<RepayTrialPlanListComponent> repayTrialPlanListComponentList = Lists.newArrayList(repayTrialPlanListComponent);

        // Mock订单包装器
        Map<String, StageOrderWrapper> stageOrderWrapperByOrderNoMap = Maps.newHashMap();
        StageOrderWrapper stageOrderWrapper = new StageOrderWrapper();
        stageOrderWrapper.setStageOrderNo(stageOrderNo);
        stageOrderWrapperByOrderNoMap.put(stageOrderNo, stageOrderWrapper);

        // Mock还款日期
        Date repaymentDate = new Date();

        // Mock通知计划列表
        Map<String, List<IncomeNotify.NotifyPlan>> notifyPlanListByOrderNoMap = Maps.newHashMap();
        notifyPlanListByOrderNoMap.put(stageOrderNo, Lists.newArrayList());

        // Mock配置函数返回值
        Mockito.when(configFunctions.incomeNotify(BankEnum.SELF, "ASSET_001")).thenReturn(true);
        Mockito.when(configFunctions.grayNotifyListBizSerial(uid)).thenReturn(true); // 命中灰度

        // 执行测试
        List<IncomeNotify> result = ReflectionTestUtils.invokeMethod(
                fundInComeNotifyService,
                "buildIncomeNotifyList",
                repayTrialPlanListComponentList,
                stageOrderWrapperByOrderNoMap,
                incomeBill,
                repaymentDate,
                notifyPlanListByOrderNoMap,
                false
        );

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        IncomeNotify incomeNotify = result.get(0);
        // 命中灰度，应该使用IncomeBillNo
        Assert.assertTrue(incomeNotify.getBizSerial().startsWith(incomeBillNo));
        Assert.assertEquals(incomeBillNo + "-" + stageOrderNo, incomeNotify.getBizSerial());

        // 验证mock调用
        Mockito.verify(configFunctions, Mockito.times(1)).grayNotifyListBizSerial(uid);
        Mockito.verify(configFunctions, Mockito.times(1)).incomeNotify(BankEnum.SELF, "ASSET_001");
    }

    /**
     * 测试buildIncomeNotifyList - 未命中灰度，使用RepayApplyNo作为bizSerial
     */
    @Test
    public void testBuildIncomeNotifyList_GrayMiss_UseRepayApplyNo() {
        // 准备测试数据
        String uid = "other123456";
        String incomeBillNo = "INCOME_BILL_002";
        String repayApplyNo = "REPAY_APPLY_002";
        String stageOrderNo = "STAGE_ORDER_002";

        // Mock入账单据
        RepaymentIncomeBill incomeBill = new RepaymentIncomeBill();
        incomeBill.setUid(uid);
        incomeBill.setIncomeBillNo(incomeBillNo);
        incomeBill.setRepayApplyNo(repayApplyNo);

        // Mock还款试算计划列表
        RepayTrialPlanListComponent repayTrialPlanListComponent = new RepayTrialPlanListComponent();
        repayTrialPlanListComponent.setAssetBank(BankEnum.SELF);
        repayTrialPlanListComponent.setAssetId("ASSET_002");

        // Mock分期计划还款组件
        StagePlanRepayComponent stagePlanRepayComponent = new StagePlanRepayComponent();
        stagePlanRepayComponent.setStageOrderNo(stageOrderNo);
        repayTrialPlanListComponent.setStagePlanRepayComponentList(Lists.newArrayList(stagePlanRepayComponent));

        List<RepayTrialPlanListComponent> repayTrialPlanListComponentList = Lists.newArrayList(repayTrialPlanListComponent);

        // Mock订单包装器
        Map<String, StageOrderWrapper> stageOrderWrapperByOrderNoMap = Maps.newHashMap();
        StageOrderWrapper stageOrderWrapper = new StageOrderWrapper();
        stageOrderWrapper.setStageOrderNo(stageOrderNo);
        stageOrderWrapperByOrderNoMap.put(stageOrderNo, stageOrderWrapper);

        // Mock还款日期
        Date repaymentDate = new Date();

        // Mock通知计划列表
        Map<String, List<IncomeNotify.NotifyPlan>> notifyPlanListByOrderNoMap = Maps.newHashMap();
        notifyPlanListByOrderNoMap.put(stageOrderNo, Lists.newArrayList());

        // Mock配置函数返回值
        Mockito.when(configFunctions.incomeNotify(BankEnum.SELF, "ASSET_002")).thenReturn(true);
        Mockito.when(configFunctions.grayNotifyListBizSerial(uid)).thenReturn(false); // 未命中灰度

        // 执行测试
        List<IncomeNotify> result = ReflectionTestUtils.invokeMethod(
                fundInComeNotifyService,
                "buildIncomeNotifyList",
                repayTrialPlanListComponentList,
                stageOrderWrapperByOrderNoMap,
                incomeBill,
                repaymentDate,
                notifyPlanListByOrderNoMap,
                false
        );

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        IncomeNotify incomeNotify = result.get(0);
        // 未命中灰度，应该使用RepayApplyNo
        Assert.assertTrue(incomeNotify.getBizSerial().startsWith(repayApplyNo));
        Assert.assertEquals(repayApplyNo + "-" + stageOrderNo, incomeNotify.getBizSerial());

        // 验证mock调用
        Mockito.verify(configFunctions, Mockito.times(1)).grayNotifyListBizSerial(uid);
        Mockito.verify(configFunctions, Mockito.times(1)).incomeNotify(BankEnum.SELF, "ASSET_002");
    }

    /**
     * 测试buildIncomeNotifyList - 多个stageOrder场景，命中灰度
     */
    @Test
    public void testBuildIncomeNotifyList_MultipleStageOrders_GrayHit() {
        // 准备测试数据
        String uid = "test999888";
        String incomeBillNo = "INCOME_BILL_003";
        String repayApplyNo = "REPAY_APPLY_003";
        String stageOrderNo1 = "STAGE_ORDER_003_1";
        String stageOrderNo2 = "STAGE_ORDER_003_2";

        // Mock入账单据
        RepaymentIncomeBill incomeBill = new RepaymentIncomeBill();
        incomeBill.setUid(uid);
        incomeBill.setIncomeBillNo(incomeBillNo);
        incomeBill.setRepayApplyNo(repayApplyNo);

        // Mock还款试算计划列表
        RepayTrialPlanListComponent repayTrialPlanListComponent = new RepayTrialPlanListComponent();
        repayTrialPlanListComponent.setAssetBank(BankEnum.SELF);
        repayTrialPlanListComponent.setAssetId("ASSET_003");

        // Mock分期计划还款组件
        StagePlanRepayComponent stagePlanRepayComponent1 = new StagePlanRepayComponent();
        stagePlanRepayComponent1.setStageOrderNo(stageOrderNo1);
        StagePlanRepayComponent stagePlanRepayComponent2 = new StagePlanRepayComponent();
        stagePlanRepayComponent2.setStageOrderNo(stageOrderNo2);
        repayTrialPlanListComponent.setStagePlanRepayComponentList(Lists.newArrayList(stagePlanRepayComponent1, stagePlanRepayComponent2));

        List<RepayTrialPlanListComponent> repayTrialPlanListComponentList = Lists.newArrayList(repayTrialPlanListComponent);

        // Mock订单包装器
        Map<String, StageOrderWrapper> stageOrderWrapperByOrderNoMap = Maps.newHashMap();
        StageOrderWrapper stageOrderWrapper1 = new StageOrderWrapper();
        stageOrderWrapper1.setStageOrderNo(stageOrderNo1);
        StageOrderWrapper stageOrderWrapper2 = new StageOrderWrapper();
        stageOrderWrapper2.setStageOrderNo(stageOrderNo2);
        stageOrderWrapperByOrderNoMap.put(stageOrderNo1, stageOrderWrapper1);
        stageOrderWrapperByOrderNoMap.put(stageOrderNo2, stageOrderWrapper2);

        // Mock还款日期
        Date repaymentDate = new Date();

        // Mock通知计划列表
        Map<String, List<IncomeNotify.NotifyPlan>> notifyPlanListByOrderNoMap = Maps.newHashMap();
        notifyPlanListByOrderNoMap.put(stageOrderNo1, Lists.newArrayList());
        notifyPlanListByOrderNoMap.put(stageOrderNo2, Lists.newArrayList());

        // Mock配置函数返回值
        Mockito.when(configFunctions.incomeNotify(BankEnum.SELF, "ASSET_003")).thenReturn(true);
        Mockito.when(configFunctions.grayNotifyListBizSerial(uid)).thenReturn(true); // 命中灰度

        // 执行测试
        List<IncomeNotify> result = ReflectionTestUtils.invokeMethod(
                fundInComeNotifyService,
                "buildIncomeNotifyList",
                repayTrialPlanListComponentList,
                stageOrderWrapperByOrderNoMap,
                incomeBill,
                repaymentDate,
                notifyPlanListByOrderNoMap,
                false
        );

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());

        // 验证每个IncomeNotify的bizSerial都使用IncomeBillNo
        for (IncomeNotify incomeNotify : result) {
            Assert.assertTrue(incomeNotify.getBizSerial().startsWith(incomeBillNo));
        }

        // 验证包含两个不同的stageOrderNo
        Set<String> bizSerials = new HashSet<>();
        bizSerials.add(result.get(0).getBizSerial());
        bizSerials.add(result.get(1).getBizSerial());
        Assert.assertTrue(bizSerials.contains(incomeBillNo + "-" + stageOrderNo1) ||
                         bizSerials.contains(incomeBillNo + "-" + stageOrderNo2));

        // 验证mock调用
        Mockito.verify(configFunctions, Mockito.times(1)).grayNotifyListBizSerial(uid);
        Mockito.verify(configFunctions, Mockito.times(1)).incomeNotify(BankEnum.SELF, "ASSET_003");
    }

    /**
     * 测试buildIncomeNotifyList - incomeNotify配置为false，不生成通知
     */
    @Test
    public void testBuildIncomeNotifyList_IncomeNotifyConfigFalse() {
        // 准备测试数据
        String uid = "test111222";
        String incomeBillNo = "INCOME_BILL_004";
        String repayApplyNo = "REPAY_APPLY_004";
        String stageOrderNo = "STAGE_ORDER_004";

        // Mock入账单据
        RepaymentIncomeBill incomeBill = new RepaymentIncomeBill();
        incomeBill.setUid(uid);
        incomeBill.setIncomeBillNo(incomeBillNo);
        incomeBill.setRepayApplyNo(repayApplyNo);

        // Mock还款试算计划列表
        RepayTrialPlanListComponent repayTrialPlanListComponent = new RepayTrialPlanListComponent();
        repayTrialPlanListComponent.setAssetBank(BankEnum.SELF);
        repayTrialPlanListComponent.setAssetId("ASSET_004");

        // Mock分期计划还款组件
        StagePlanRepayComponent stagePlanRepayComponent = new StagePlanRepayComponent();
        stagePlanRepayComponent.setStageOrderNo(stageOrderNo);
        repayTrialPlanListComponent.setStagePlanRepayComponentList(Lists.newArrayList(stagePlanRepayComponent));

        List<RepayTrialPlanListComponent> repayTrialPlanListComponentList = Lists.newArrayList(repayTrialPlanListComponent);

        // Mock订单包装器
        Map<String, StageOrderWrapper> stageOrderWrapperByOrderNoMap = Maps.newHashMap();
        StageOrderWrapper stageOrderWrapper = new StageOrderWrapper();
        stageOrderWrapper.setStageOrderNo(stageOrderNo);
        stageOrderWrapperByOrderNoMap.put(stageOrderNo, stageOrderWrapper);

        // Mock还款日期
        Date repaymentDate = new Date();

        // Mock通知计划列表
        Map<String, List<IncomeNotify.NotifyPlan>> notifyPlanListByOrderNoMap = Maps.newHashMap();
        notifyPlanListByOrderNoMap.put(stageOrderNo, Lists.newArrayList());

        // Mock配置函数返回值 - incomeNotify配置为false
        Mockito.when(configFunctions.incomeNotify(BankEnum.SELF, "ASSET_004")).thenReturn(false);

        // 执行测试
        List<IncomeNotify> result = ReflectionTestUtils.invokeMethod(
                fundInComeNotifyService,
                "buildIncomeNotifyList",
                repayTrialPlanListComponentList,
                stageOrderWrapperByOrderNoMap,
                incomeBill,
                repaymentDate,
                notifyPlanListByOrderNoMap,
                false
        );

        // 验证结果 - 由于incomeNotify配置为false，应该返回空列表
        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());

        // 验证mock调用 - 不应该调用grayNotifyListBizSerial
        Mockito.verify(configFunctions, Mockito.never()).grayNotifyListBizSerial(uid);
        Mockito.verify(configFunctions, Mockito.times(1)).incomeNotify(BankEnum.SELF, "ASSET_004");
    }

    /**
     * 【BS-6488】测试syncTransData方法 - 单扣款单场景
     */
    @Test
    public void testSyncTransData_SingleDeductBill() {
        // 准备测试数据
        String uid = "test_uid_001";
        String repaymentBillNo = "REPAY_BILL_001";
        String stageOrderNo = "STAGE_ORDER_001";
        String stagePlanNo = "STAGE_PLAN_001";
        Integer repayAmount = 100000;

        // Mock扣款单
        DeductBill deductBill = new DeductBill();
        deductBill.setUid(uid);
        deductBill.setRepaymentBillNo(repaymentBillNo);
        deductBill.setRealDeductAmount(100000);

        DeductBillExtInfo extInfo = new DeductBillExtInfo();
        extInfo.setMerchId("MERCHANT_001");
        extInfo.setRepayChannel("ALIPAY");
        extInfo.setRepayApplyDate(LocalDateTime.now());
        deductBill.setExtInfo(extInfo);
        deductBill.setUpdateAt(new Date());

        List<DeductBill> deductBillList = Lists.newArrayList(deductBill);
        Mockito.when(xdUnsecuredDeductBillRequestService.convert(deductBillList))
                .thenReturn(RepayStructMapping.INSTANCE.convertDeductBillReqs(deductBillList));

        // Mock分期还款明细
        RepaymentStagePlanItem stagePlanItem = RepaymentStagePlanItem.builder()
                .stagePlanNo(stagePlanNo)
                .stageOrderNo(stageOrderNo)
                .stageNo((short)1)
                .amount(repayAmount)
                .repaymentBillNo(repaymentBillNo)
                .build();
        List<RepaymentStagePlanItem> stagePlanItemList = Lists.newArrayList(stagePlanItem);

        // 执行测试
        ReflectionTestUtils.invokeMethod(
                fundInComeNotifyService,
                "syncTransData",
                deductBillList,
                repayAmount,
                stagePlanItemList,
                BankEnum.SELF
        );

        // 验证调用
        Mockito.verify(bankGateWayClient, Mockito.times(1)).entryNotify(Mockito.argThat(dto -> {
            // 验证DTO字段
            Assert.assertEquals(BankEnum.SELF.name(), dto.getBank());
            Assert.assertEquals(repaymentBillNo, dto.getBizSerial());
            Assert.assertEquals(uid, dto.getUid());
            Assert.assertEquals(repayAmount, dto.getRepayAmount());
            Assert.assertNotNull(dto.getStagePlanItemList());
            Assert.assertEquals(1, dto.getStagePlanItemList().size());
            Assert.assertNotNull(dto.getDeductBills());
            Assert.assertEquals(1, dto.getDeductBills().size());
            return true;
        }));
    }

    /**
     * 【BS-6488】测试syncTransData方法 - 多扣款单场景
     */
    @Test
    public void testSyncTransData_MultipleDeductBills() {
        // 准备测试数据
        String uid = "test_uid_002";
        String repaymentBillNo = "REPAY_BILL_002";
        Integer totalRepayAmount = 200000;

        // Mock多个扣款单
        DeductBill deductBill1 = new DeductBill();
        deductBill1.setUid(uid);
        deductBill1.setRepaymentBillNo(repaymentBillNo);
        deductBill1.setRealDeductAmount(100000);

        DeductBillExtInfo extInfo1 = new DeductBillExtInfo();
        extInfo1.setMerchId("MERCHANT_001");
        extInfo1.setRepayChannel("ALIPAY");
        extInfo1.setRepayApplyDate(LocalDateTime.now());
        deductBill1.setExtInfo(extInfo1);
        deductBill1.setUpdateAt(new Date());

        DeductBill deductBill2 = new DeductBill();
        deductBill2.setUid(uid);
        deductBill2.setRepaymentBillNo(repaymentBillNo);
        deductBill2.setRealDeductAmount(100000);

        DeductBillExtInfo extInfo2 = new DeductBillExtInfo();
        extInfo2.setMerchId("MERCHANT_002");
        extInfo2.setRepayChannel("WECHAT");
        extInfo2.setRepayApplyDate(LocalDateTime.now());
        deductBill2.setExtInfo(extInfo2);
        deductBill2.setUpdateAt(new Date());

        List<DeductBill> deductBillList = Lists.newArrayList(deductBill1, deductBill2);
        Mockito.when(xdUnsecuredDeductBillRequestService.convert(deductBillList))
                .thenReturn(RepayStructMapping.INSTANCE.convertDeductBillReqs(deductBillList));

        // Mock分期还款明细
        RepaymentStagePlanItem stagePlanItem1 = RepaymentStagePlanItem.builder()
                .stagePlanNo("STAGE_PLAN_001")
                .stageOrderNo("STAGE_ORDER_001")
                .stageNo((short)1)
                .amount(100000)
                .repaymentBillNo(repaymentBillNo)
                .build();

        RepaymentStagePlanItem stagePlanItem2 = RepaymentStagePlanItem.builder()
                .stagePlanNo("STAGE_PLAN_002")
                .stageOrderNo("STAGE_ORDER_002")
                .stageNo((short)2)
                .amount(100000)
                .repaymentBillNo(repaymentBillNo)
                .build();

        List<RepaymentStagePlanItem> stagePlanItemList = Lists.newArrayList(stagePlanItem1, stagePlanItem2);

        // 执行测试
        ReflectionTestUtils.invokeMethod(
                fundInComeNotifyService,
                "syncTransData",
                deductBillList,
                totalRepayAmount,
                stagePlanItemList,
                BankEnum.SELF
        );

        // 验证调用
        Mockito.verify(bankGateWayClient, Mockito.times(1)).entryNotify(Mockito.argThat(dto -> {
            // 验证DTO字段
            Assert.assertEquals(BankEnum.SELF.name(), dto.getBank());
            Assert.assertEquals(repaymentBillNo, dto.getBizSerial());
            Assert.assertEquals(uid, dto.getUid());
            Assert.assertEquals(totalRepayAmount, dto.getRepayAmount());
            Assert.assertNotNull(dto.getStagePlanItemList());
            Assert.assertEquals(2, dto.getStagePlanItemList().size());
            Assert.assertNotNull(dto.getDeductBills());
            Assert.assertEquals(2, dto.getDeductBills().size());
            return true;
        }));
    }

    /**
     * 【BS-6488】测试synFundRecordBeforeIncome方法 - 单订单小贷无担保资产场景
     */
    @Test
    public void testSynFundRecordBeforeIncome_SingleOrderXdUnsecured_Success() {
        // 准备测试数据
        String repaymentBillNo = "REPAY_BILL_001";
        String assetId = "ASSET_XD_UNSECURED_001";
        String uid = "test_uid_001";

        // Mock RepayApplyBo
        RepayApplyBo repayApplyBo = new RepayApplyBo();
        repayApplyBo.setCurrentRepaymentBillNo(repaymentBillNo);

        // Mock扣款成功的扣款单
        DeductBill deductBill = new DeductBill();
        deductBill.setUid(uid);
        deductBill.setRepaymentBillNo(repaymentBillNo);
        deductBill.setAssetBank(BankEnum.SELF);
        deductBill.setRealDeductAmount(100000);

        DeductBillExtInfo extInfo = new DeductBillExtInfo();
        extInfo.setAssetId(assetId);
        extInfo.setMerchId("MERCHANT_001");
        extInfo.setRepayChannel("ALIPAY");
        extInfo.setRepayApplyDate(LocalDateTime.now());
        deductBill.setExtInfo(extInfo);
        deductBill.setUpdateAt(new Date());

        List<DeductBill> deductBillList = Lists.newArrayList(deductBill);

        // Mock还款单
        RepaymentBill repaymentBill = new RepaymentBill();
        repaymentBill.setRepayAmount(100000);
        RepaymentStagePlanItem stagePlanItem = RepaymentStagePlanItem.builder()
                .stagePlanNo("STAGE_PLAN_001")
                .stageOrderNo("STAGE_ORDER_001")
                .stageNo((short)1)
                .amount(100000)
                .repaymentBillNo(repaymentBillNo)
                .build();
        repaymentBill.setStagePlanItemList(Lists.newArrayList(stagePlanItem));

        // Mock依赖
        Mockito.when(deductBillService.getByRepaymentBillNo(repaymentBillNo))
                .thenReturn(deductBillList);
        Mockito.when(repaymentBillService.getByRepaymentBillNo(repaymentBillNo, true))
                .thenReturn(repaymentBill);
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList())
                .thenReturn(Lists.newArrayList(assetId));

        // 执行测试
        fundInComeNotifyService.synFundRecordBeforeIncome(repayApplyBo);

        // 验证调用
        Mockito.verify(deductBillService, Mockito.times(1)).getByRepaymentBillNo(repaymentBillNo);
        Mockito.verify(repaymentBillService, Mockito.times(1)).getByRepaymentBillNo(repaymentBillNo, true);
        Mockito.verify(grayApiConfigs, Mockito.times(1)).getXdUnsecuredAssetList();
        Mockito.verify(bankGateWayClient, Mockito.times(1)).entryNotify(Mockito.any(EntryNotifyDto.class));
    }

    /**
     * 【BS-6488】测试synFundRecordBeforeIncome方法 - 扣款单为空
     */
    @Test
    public void testSynFundRecordBeforeIncome_EmptyDeductBillList() {
        // 准备测试数据
        String repaymentBillNo = "REPAY_BILL_002";

        // Mock RepayApplyBo
        RepayApplyBo repayApplyBo = new RepayApplyBo();
        repayApplyBo.setCurrentRepaymentBillNo(repaymentBillNo);

        // Mock扣款单列表为空
        Mockito.when(deductBillService.getByRepaymentBillNo(repaymentBillNo))
                .thenReturn(Lists.newArrayList());

        // 执行测试
        fundInComeNotifyService.synFundRecordBeforeIncome(repayApplyBo);

        // 验证调用 - 扣款单为空，应该直接返回，不调用后续方法
        Mockito.verify(deductBillService, Mockito.times(1)).getByRepaymentBillNo(repaymentBillNo);
        Mockito.verify(repaymentBillService, Mockito.never()).getByRepaymentBillNo(Mockito.anyString(), Mockito.anyBoolean());
        Mockito.verify(bankGateWayClient, Mockito.never()).entryNotify(Mockito.any());
    }

    /**
     * 【BS-6488】测试synFundRecordBeforeIncome方法 - 多订单场景（不处理）
     */
    @Test
    public void testSynFundRecordBeforeIncome_MultipleOrders_Skip() {
        // 准备测试数据
        String repaymentBillNo = "REPAY_BILL_003";
        String assetId = "ASSET_XD_UNSECURED_001";
        String uid = "test_uid_003";

        // Mock RepayApplyBo
        RepayApplyBo repayApplyBo = new RepayApplyBo();
        repayApplyBo.setCurrentRepaymentBillNo(repaymentBillNo);

        // Mock扣款单
        DeductBill deductBill = new DeductBill();
        deductBill.setUid(uid);
        DeductBillExtInfo extInfo = new DeductBillExtInfo();
        extInfo.setAssetId(assetId);
        deductBill.setExtInfo(extInfo);

        List<DeductBill> deductBillList = Lists.newArrayList(deductBill);

        // Mock多订单还款单
        RepaymentBill repaymentBill = new RepaymentBill();
        RepaymentStagePlanItem stagePlanItem1 = RepaymentStagePlanItem.builder()
                .stageOrderNo("STAGE_ORDER_001")
                .build();
        RepaymentStagePlanItem stagePlanItem2 = RepaymentStagePlanItem.builder()
                .stageOrderNo("STAGE_ORDER_002")
                .build();
        repaymentBill.setStagePlanItemList(Lists.newArrayList(stagePlanItem1, stagePlanItem2));

        // Mock依赖
        Mockito.when(deductBillService.getByRepaymentBillNo(repaymentBillNo))
                .thenReturn(deductBillList);
        Mockito.when(repaymentBillService.getByRepaymentBillNo(repaymentBillNo, true))
                .thenReturn(repaymentBill);

        // 执行测试
        fundInComeNotifyService.synFundRecordBeforeIncome(repayApplyBo);

        // 验证调用 - 多订单场景应该跳过，不调用entryNotify
        Mockito.verify(deductBillService, Mockito.times(1)).getByRepaymentBillNo(repaymentBillNo);
        Mockito.verify(repaymentBillService, Mockito.times(1)).getByRepaymentBillNo(repaymentBillNo, true);
        Mockito.verify(bankGateWayClient, Mockito.never()).entryNotify(Mockito.any());
    }

    /**
     * 【BS-6488】测试synFundRecordBeforeIncome方法 - 非小贷无担保资产（不处理）
     */
    @Test
    public void testSynFundRecordBeforeIncome_NonXdUnsecuredAsset_Skip() {
        // 准备测试数据
        String repaymentBillNo = "REPAY_BILL_004";
        String assetId = "ASSET_OTHER_001";
        String uid = "test_uid_004";

        // Mock RepayApplyBo
        RepayApplyBo repayApplyBo = new RepayApplyBo();
        repayApplyBo.setCurrentRepaymentBillNo(repaymentBillNo);

        // Mock扣款单
        DeductBill deductBill = new DeductBill();
        deductBill.setUid(uid);
        DeductBillExtInfo extInfo = new DeductBillExtInfo();
        extInfo.setAssetId(assetId);
        deductBill.setExtInfo(extInfo);

        List<DeductBill> deductBillList = Lists.newArrayList(deductBill);

        // Mock单订单还款单
        RepaymentBill repaymentBill = new RepaymentBill();
        RepaymentStagePlanItem stagePlanItem = RepaymentStagePlanItem.builder()
                .stageOrderNo("STAGE_ORDER_001")
                .build();
        repaymentBill.setStagePlanItemList(Lists.newArrayList(stagePlanItem));

        // Mock依赖 - 资产ID不在小贷无担保列表中
        Mockito.when(deductBillService.getByRepaymentBillNo(repaymentBillNo))
                .thenReturn(deductBillList);
        Mockito.when(repaymentBillService.getByRepaymentBillNo(repaymentBillNo, true))
                .thenReturn(repaymentBill);
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList())
                .thenReturn(Lists.newArrayList("ASSET_XD_UNSECURED_001")); // 不包含当前assetId

        // 执行测试
        fundInComeNotifyService.synFundRecordBeforeIncome(repayApplyBo);

        // 验证调用 - 非小贷无担保资产应该跳过
        Mockito.verify(deductBillService, Mockito.times(1)).getByRepaymentBillNo(repaymentBillNo);
        Mockito.verify(repaymentBillService, Mockito.times(1)).getByRepaymentBillNo(repaymentBillNo, true);
        Mockito.verify(grayApiConfigs, Mockito.times(1)).getXdUnsecuredAssetList();
        Mockito.verify(bankGateWayClient, Mockito.never()).entryNotify(Mockito.any());
    }

    /**
     * 【BS-6488】测试synFundRecordAfterIncome方法 - 多订单小贷无担保资产场景
     */
    @Test
    public void testSynFundRecordAfterIncome_MultipleOrdersXdUnsecured_Success() {
        // 准备测试数据
        String repaymentBillNo = "REPAY_BILL_005";
        String repayApplyNo = "REPAY_APPLY_005";
        String assetId = "ASSET_XD_UNSECURED_001";
        String uid = "test_uid_005";
        String deductBillNo1 = "DEDUCT_BILL_001";
        String deductBillNo2 = "DEDUCT_BILL_002";

        // Mock RepayApplyBo
        RepayApplyBo repayApplyBo = new RepayApplyBo();
        repayApplyBo.setCurrentRepaymentBillNo(repaymentBillNo);
        repayApplyBo.setRepayApplyNo(repayApplyNo);

        // Mock入账成功的扣款单
        DeductBill deductBill1 = new DeductBill();
        deductBill1.setDeductBillNo(deductBillNo1);
        deductBill1.setDeductStatus(DeductStatus.RECORD_SUCCESS);
        deductBill1.setUid(uid);
        deductBill1.setRepaymentBillNo(repaymentBillNo);
        deductBill1.setAssetBank(BankEnum.SELF);

        DeductBillExtInfo extInfo1 = new DeductBillExtInfo();
        extInfo1.setAssetId(assetId);
        extInfo1.setRepayApplyDate(LocalDateTime.now());
        extInfo1.setRepayChannel("ALIPAY");
        extInfo1.setMerchId("MERCHANT_001");
        deductBill1.setExtInfo(extInfo1);
        deductBill1.setUpdateAt(new Date());

        DeductBill deductBill2 = new DeductBill();
        deductBill2.setDeductBillNo(deductBillNo2);
        deductBill2.setDeductStatus(DeductStatus.RECORD_SUCCESS);
        deductBill2.setUid(uid);
        deductBill2.setRepaymentBillNo(repaymentBillNo);
        deductBill2.setAssetBank(BankEnum.SELF);

        DeductBillExtInfo extInfo2 = new DeductBillExtInfo();
        extInfo2.setAssetId(assetId);
        extInfo2.setRepayApplyDate(LocalDateTime.now());
        extInfo2.setRepayChannel("WECHAT");
        extInfo2.setMerchId("MERCHANT_002");
        deductBill2.setExtInfo(extInfo2);
        deductBill2.setUpdateAt(new Date());

        List<DeductBill> deductBillList = Lists.newArrayList(deductBill1, deductBill2);

        // Mock多订单还款单
        BaseRepaymentBill repaymentBill = new BaseRepaymentBill();
        StageOrderItem stageOrderItem1 = new StageOrderItem();
        StagePlanItem stagePlanItem1 = StagePlanItem.builder()
                .assetId(assetId)
                .assetBank(BankEnum.SELF)
                .stagePlanNo("STAGE_PLAN_001")
                .build();
        stageOrderItem1.setStagePlanItemList(Lists.newArrayList(stagePlanItem1));

        StageOrderItem stageOrderItem2 = new StageOrderItem();
        StagePlanItem stagePlanItem2 = StagePlanItem.builder()
                .assetId(assetId)
                .assetBank(BankEnum.SELF)
                .stagePlanNo("STAGE_PLAN_002")
                .build();
        stageOrderItem2.setStagePlanItemList(Lists.newArrayList(stagePlanItem2));

        repaymentBill.setStageOrderItemList(Lists.newArrayList(stageOrderItem1, stageOrderItem2));
        repaymentBill.setRepaymentBillNo(repaymentBillNo);
        repayApplyBo.setRepaymentBillList(Lists.newArrayList(repaymentBill));

        // Mock入账明细
        RepayComponentInfo componentInfo1 = RepayComponentInfo.builder()
                .componentsEnum(ComponentsEnum.PRINCIPAL)
                .repayAmount(50000)
                .build();

        StagePlanRepayComponent stagePlanComponent1 = StagePlanRepayComponent.builder()
                .stagePlanNo("STAGE_PLAN_001")
                .stageOrderNo("STAGE_ORDER_001")
                .stageNo(1)
                .deductBillNo(deductBillNo1)
                .repayComponentInfoList(Lists.newArrayList(componentInfo1))
                .build();

        RepayComponentInfo componentInfo2 = RepayComponentInfo.builder()
                .componentsEnum(ComponentsEnum.PRINCIPAL)
                .repayAmount(50000)
                .build();

        StagePlanRepayComponent stagePlanComponent2 = StagePlanRepayComponent.builder()
                .stagePlanNo("STAGE_PLAN_002")
                .stageOrderNo("STAGE_ORDER_002")
                .stageNo(2)
                .deductBillNo(deductBillNo2)
                .repayComponentInfoList(Lists.newArrayList(componentInfo2))
                .build();

        List<StagePlanRepayComponent> inComeComponentList = Lists.newArrayList(stagePlanComponent1, stagePlanComponent2);
        repayApplyBo.setInComeComponentList(inComeComponentList);

        // Mock依赖
        Mockito.when(deductBillService.getByRepaymentBillNo(repaymentBillNo))
                .thenReturn(deductBillList);
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList())
                .thenReturn(Lists.newArrayList(assetId));

        // 执行测试
        fundInComeNotifyService.synFundRecordAfterIncome(repayApplyBo);

        // 验证调用
        Mockito.verify(deductBillService, Mockito.times(1)).getByRepaymentBillNo(repaymentBillNo);
        Mockito.verify(grayApiConfigs, Mockito.times(1)).getXdUnsecuredAssetList();
        Mockito.verify(bankGateWayClient, Mockito.times(1)).entryNotify(Mockito.any(EntryNotifyDto.class));
    }

    /**
     * 【BS-6488】测试synFundRecordAfterIncome方法 - 单订单场景（不处理）
     */
    @Test
    public void testSynFundRecordAfterIncome_SingleOrder_Skip() {
        // 准备测试数据
        String repaymentBillNo = "REPAY_BILL_006";

        // Mock RepayApplyBo
        RepayApplyBo repayApplyBo = new RepayApplyBo();
        repayApplyBo.setCurrentRepaymentBillNo(repaymentBillNo);

        // Mock扣款单
        DeductBill deductBill = new DeductBill();
        deductBill.setDeductStatus(DeductStatus.RECORD_SUCCESS);
        List<DeductBill> deductBillList = Lists.newArrayList(deductBill);

        // Mock单订单还款单
        BaseRepaymentBill repaymentBill = new BaseRepaymentBill();
        StageOrderItem stageOrderItem = new StageOrderItem();
        repaymentBill.setRepaymentBillNo(repaymentBillNo);
        repaymentBill.setStageOrderItemList(Lists.newArrayList(stageOrderItem));
        repayApplyBo.setRepaymentBillList(Lists.newArrayList(repaymentBill));

        // Mock依赖
        Mockito.when(deductBillService.getByRepaymentBillNo(repaymentBillNo))
                .thenReturn(deductBillList);

        // 执行测试
        fundInComeNotifyService.synFundRecordAfterIncome(repayApplyBo);

        // 验证调用 - 单订单场景应该跳过
        Mockito.verify(deductBillService, Mockito.times(1)).getByRepaymentBillNo(repaymentBillNo);
        Mockito.verify(bankGateWayClient, Mockito.never()).entryNotify(Mockito.any());
    }
}
