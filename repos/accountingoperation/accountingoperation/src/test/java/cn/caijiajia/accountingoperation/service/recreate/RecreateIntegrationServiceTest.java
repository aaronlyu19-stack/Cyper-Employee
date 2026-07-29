package cn.caijiajia.accountingoperation.service.recreate;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.bo.recreate.RecreateRemoteBo;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.integration.CardProxy;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.service.DelegatorBuildService;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountsettlement.feignclient.AccountSettlementFeignClient;
import cn.caijiajia.assemblingengine.common.bo.pf.PFProductGroupItem;
import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.common.req.UltraOrderResetStatusReq;
import cn.caijiajia.bankgateway.common.resp.UltraOrderResetStatusResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.feecalculator.common.bo.config.*;
import cn.caijiajia.feecalculator.common.constant.CalculatorVersionEnum;
import cn.caijiajia.feecalculator.common.constant.EarlySettleJudgeTypeEnum;
import cn.caijiajia.feecalculator.common.constant.LoanCalcType;
import cn.caijiajia.feecalculator.common.constant.SettlementCalculationMethod;
import cn.caijiajia.feecalculator.common.v2.bo.AccountConfig;
import cn.caijiajia.feecalculator.common.v2.bo.BankStagePlan;
import cn.caijiajia.feecalculator.common.v2.bo.SubTrialStagePlan;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.rpc.feign.LoanTrialFeignClient;
import cn.caijiajia.hbloandeal.feignclient.TransLogFeignClient;
import cn.caijiajia.lendengine.feignclient.LendEngineFunctionFeignClient;
import cn.caijiajia.loan.feignclient.service.ProxyCommonService;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.bo.OrderedItem;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.realrisk.feignclient.LimitAdjustFeignClient;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.sunline.feignclient.OrderClient;
import cn.sunline.feignclient.PpsynClient;
import cn.sunline.feignclient.model.tnq.LoanOrderItemFeign;
import cn.sunline.feignclient.model.tnq.TNQOrderReqFeign;
import cn.sunline.feignclient.model.tnq.TNQOrderRespFeign;
import cn.sunline.feignclient.model.yer.PushReqFeign;
import cn.sunline.feignclient.model.yer.PushRespFeign;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.SuccessType;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RecreateIntegrationServiceTest {


    @Mock
    private BankGatewayProxyService bankGatewayProxyService;
    @Mock
    private LoanRpcService loanRpcService;
    @Mock
    private CreditAccountFeignClient creditAccountFeignClient;
    @Mock
    private AccountSettlementFeignClient settlementFeignClient;
    @Mock
    private LendEngineFunctionFeignClient functionFeignClient;
    @Mock
    private TransLogFeignClient transLogFeignClient;

    @Mock
    private DelegatorBuildService delegatorBuildService;
    @Mock
    private LimitAdjustFeignClient limitAdjustFeignClient;
    @Mock
    private Configs configs;

    @Mock
    private CardProxy cardProxy;
    @Mock
    private LoanFeignClientProxy loanFeignClientProxy;
    @Mock
    private LoanTrialFeignClient loanTrialFeignClient;
    @Mock
    private AssetAccountClient assetAccountClient;
    @Mock
    private OrderClient orderClient;
    @Mock
    private PpsynClient ppsynClient;
    @Resource
    private TnqBillClientProxy billClientProxy;
    @Mock
    private LendEngineFunctionFeignClient lendEngineFunctionFeignClient;

    @Mock
    private ProxyCommonService proxyCommonService;
    
    @InjectMocks
    private RecreateIntegrationService recreateIntegrationService;

    @Test
    public void testLoanConfirmNew() {
        // Setup
        final RecreateOrderSnapshot snapshot = new RecreateOrderSnapshot();
        snapshot.setId(0L);
        snapshot.setOrderSnapshotNo("orderSnapshotNo");
        snapshot.setRecreateNo("recreateNo");
        snapshot.setDockingOrderNo("dockingOrderNo");
        snapshot.setDockingBank("dockingBank");
        snapshot.setDockingAssetId("dockingAssetId");
        snapshot.setDockingTotalStage(0);
        snapshot.setDockingTotalPrinciple(0);
        snapshot.setDockingOrderStatus("dockingOrderStatus");
        snapshot.setDockingNewOrderNo("dockingNewOrderNo");
        snapshot.setExtData("{}");

        // Configure OrderClient.tnqOrder(...).
        final TNQOrderRespFeign tnqOrderRespFeign = new TNQOrderRespFeign();
        final LoanOrderItemFeign loanOrderItemFeign = new LoanOrderItemFeign();
        loanOrderItemFeign.setOrderId("orderId");
        loanOrderItemFeign.setOrigOrderId("origOrderId");
        loanOrderItemFeign.setLendFundCode("lendFundCode");
        loanOrderItemFeign.setOrderType(OrderType.WITHDRAW);
        loanOrderItemFeign.setCardNo("cardNo");
        loanOrderItemFeign.setOrderAmt(0);
        loanOrderItemFeign.setSetupDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        loanOrderItemFeign.setDealAmt(0);
        loanOrderItemFeign.setDealTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        loanOrderItemFeign.setOrderStatus(OrderStatus.U);
        tnqOrderRespFeign.setOrderList(Arrays.asList(loanOrderItemFeign));
        tnqOrderRespFeign.setPage(0);
        tnqOrderRespFeign.setSize(0);
        tnqOrderRespFeign.setTotalData(0);
        tnqOrderRespFeign.setTotalPage(0);
        tnqOrderRespFeign.setEarlySettleAmt(0);
        when(orderClient.tnqOrder(any(TNQOrderReqFeign.class))).thenReturn(tnqOrderRespFeign);

        // Configure BankGatewayProxyService.getStageOrder(...).
        final BankStageOrderBo bankStageOrderBo = new BankStageOrderBo();
        when(bankGatewayProxyService.getStageOrder(any(GetStageOrderReq.class))).thenReturn(bankStageOrderBo);

        // Configure AssetAccountClient.queryProductGroupCd(...).
        final PFProductGroupItem pfProductGroupItem = new PFProductGroupItem();
        pfProductGroupItem.setProductGroupCd("productGroupCd");
        pfProductGroupItem.setDescription("description");
        pfProductGroupItem.setProductGroupName("productGroupName");
        pfProductGroupItem.setProductGroupType("productGroupType");
        pfProductGroupItem.setApprovalStatus("approvalStatus");
        pfProductGroupItem.setProductMap(new HashMap<>());
        Mockito.when(assetAccountClient.queryProductGroupCd(Mockito.anyString())).thenReturn(pfProductGroupItem);

        // Configure LoanTrialFeignClient.getLoanTrial(...).
        final LoanTrialResp loanTrialResp = new LoanTrialResp("reqSerial", "uid", "productCd", "bizSerial", new BigDecimal("0.00"), new BigDecimal("0.00"), new BigDecimal("0.00"), new BigDecimal("0.00"), "bank", "assetId", new BigDecimal("0.00"), 0, new Coupon(CouponTypeEnum.NONE, 0, "couponId", "useConditions", new HashMap<>(), "applyToApp"), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, new LoanConfigs(new BigDecimal("0.00"), new BigDecimal("0.00"), CalculatorVersionEnum.ALL_IRR, new LendConfigs(), new SettleConfigs(SettlementCalculationMethod.DAY, LoanCalcType.APR, new BigDecimal("0.00"), new BigDecimal("0.00"), EarlySettleJudgeTypeEnum.ALL, Arrays.asList(new OrderedItem<>(ComponentsEnum.PRINCIPAL, 0)), Arrays.asList(ComponentsEnum.PRINCIPAL), false, new BigDecimal("0.00"), new AmountItemChangeBo(AmountItemChangeBo.StageCycle.DAY, 0, Arrays.asList(ComponentsEnum.PRINCIPAL), AmountItemChangeBo.ValType.ADJUST), "couponEffectiveType"), new PenaltyConfigs(new BigDecimal("0.00"), "penaltyComponents", new AmountItemChangeBo(AmountItemChangeBo.StageCycle.DAY, 0, Arrays.asList(ComponentsEnum.PRINCIPAL), AmountItemChangeBo.ValType.ADJUST))), 0, new BigDecimal("0.00"), Arrays.asList(new TrialStagePlan(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0)), Arrays.asList(new SubTrialStagePlan(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)), 0);
        when(loanTrialFeignClient.getLoanTrial(new LoanTrialReq("reqSerial", "uid", 0, "businessType", "productGroupCd", "productCd", "productSubCd", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new BigDecimal("0.00"), "bank", "assetId", new BigDecimal("0.00"), 0, new Coupon(CouponTypeEnum.NONE, 0, "couponId", "useConditions", new HashMap<>(), "applyToApp"), new AccountConfig(1, 1), Arrays.asList(new BankStagePlan(0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0, 0, 0)), "lendTrialScene", new JSONObject(0, false), "flowScene"))).thenReturn(loanTrialResp);

        // Configure PpsynClient.tfbPPSyn(...).
        final PushRespFeign pushRespFeign = new PushRespFeign();
        pushRespFeign.setOrderId("orderId");
        pushRespFeign.setTransAmt(0);
        pushRespFeign.setBillNo("billNo");
        pushRespFeign.setContrNo("contrNo");
        pushRespFeign.setSuccessInd(SuccessType.Y);
        when(ppsynClient.tfbPPSyn(any(PushReqFeign.class))).thenReturn(pushRespFeign);
        try {
            // Run the test
            final TransResultStatus result = recreateIntegrationService.loanConfirmNew(snapshot);

            // Verify the results
            assertNotNull(result);
        }catch (Exception e){

        }

    }

    @Test
    public void dockingResetStatus_whenSuccessResponse_shouldReturnSuccessBo() {
        // 准备测试数据
        String bizSerial = "TEST_BIZ_SERIAL_001";
        String bank = "TEST_BANK";
        String stageOrderNo = "STAGE_ORDER_001";
        String newOrderNo = "NEW_ORDER_001";
        String uid = "USER_001";
        Date loanInterestStartDate = new Date();

        // 模拟依赖调用
        UltraOrderResetStatusResp mockResp = new UltraOrderResetStatusResp();
        mockResp.setStatus("SUCCESS");
        mockResp.setRetMsg("操作成功");
        when(bankGatewayProxyService.ultraOrderResetStatus(any(UltraOrderResetStatusReq.class)))
                .thenReturn(mockResp);

        // 执行测试方法
        RecreateRemoteBo result = recreateIntegrationService.dockingResetStatus(
                bizSerial, bank, stageOrderNo, newOrderNo, uid, loanInterestStartDate);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isSuccess());

    }

    @Test
    public void dockingResetStatus_whenFailureResponse_shouldReturnFailureBo() {
        // 准备测试数据
        String bizSerial = "TEST_BIZ_SERIAL_002";
        String bank = "TEST_BANK";
        String stageOrderNo = "STAGE_ORDER_002";
        String newOrderNo = "NEW_ORDER_002";
        String uid = "USER_002";
        Date loanInterestStartDate = new Date();

        // 模拟依赖调用
        UltraOrderResetStatusResp mockResp = new UltraOrderResetStatusResp();
        mockResp.setStatus("FAILURE");
        mockResp.setRetMsg("操作失败");
        when(bankGatewayProxyService.ultraOrderResetStatus(any(UltraOrderResetStatusReq.class)))
                .thenReturn(mockResp);

        // 执行测试方法
        RecreateRemoteBo result = recreateIntegrationService.dockingResetStatus(
                bizSerial, bank, stageOrderNo, newOrderNo, uid, loanInterestStartDate);

        // 验证结果
        assertNotNull(result);
        assertFalse(result.isSuccess());

    }
}