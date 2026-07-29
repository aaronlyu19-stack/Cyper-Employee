//package cn.caijiajia.repayengine.service.test.cases;
//
//import cn.caijiajia.accountbalance.feignclient.AccountBalanceFeignClient;
//import cn.caijiajia.accountbalance.feignclient.DebitAccountFeignClient;
//import cn.caijiajia.bankgateway.rpc.BankgatewayRpc;
//import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
//import cn.caijiajia.bizflow.client.api.BizFlowClient;
//import cn.caijiajia.card.feignclient.CardFeignClient;
//import cn.caijiajia.card.feignclient.CardUserFeignClient;
//import cn.caijiajia.confplus.starter.feignclient.AppConfigClient;
//import cn.caijiajia.confplus.starter.service.AppConfigService;
//import cn.caijiajia.coupon.feignclient.CouponFeignClient;
//import cn.caijiajia.coupon.feignclient.CouponLockFeignClient;
//import cn.caijiajia.feecalculator.rpc.feign.AdjustOrderFeignClient;
//import cn.caijiajia.feecalculator.rpc.feign.RepayTrialFeignClient;
//import cn.caijiajia.feecalculator.rpc.feign.RepayTrialFeignClientV2;
//import cn.caijiajia.feecalculator.rpc.feign.RepayTrialFeignClientV3;
//import cn.caijiajia.feeclearing.rpc.feign.SplitProfitsTrialFeignClient;
//import cn.caijiajia.feignclient.LoanFeignClient;
//import cn.caijiajia.feignclient.LoanOrderFeignClient;
//import cn.caijiajia.feignclient.LoanRepayFeignClient;
//import cn.caijiajia.loan.common.bo.OrdersInfo;
//import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
//import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
//import cn.caijiajia.loan.proxy.LoanRepayFeignClientProxy;
//import cn.caijiajia.payment.feignclient.PaymentFeignClient;
//import cn.caijiajia.paymentcore.feignclient.PayFeignClient;
//import cn.caijiajia.personas.feignclient.PersonasFeignClient;
//import cn.caijiajia.redis.client.RedisClient;
//import cn.caijiajia.repayengine.client.feign.CouponfrontClient;
//import cn.caijiajia.repayengine.client.feign.FocusLoanCoreClient;
//import cn.caijiajia.repayengine.common.constant.CommonConst;
//import cn.caijiajia.repayengine.common.enums.PayType;
//import cn.caijiajia.repayengine.common.enums.RepayType;
//import cn.caijiajia.repayengine.common.enums.RepayWay;
//import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
//import cn.caijiajia.repayengine.service.configuration.Configs;
//import cn.caijiajia.repayengine.service.impl.datamanage.DataManageServiceImpl;
//import cn.caijiajia.repayengine.service.impl.event.EventServiceImpl;
//import cn.caijiajia.repayengine.service.impl.event.handler.RepayRefundHandler;
//import cn.caijiajia.repayengine.service.impl.repay.RepayApplySubmitServiceImpl;
//import cn.caijiajia.repayengine.service.impl.repay.function.RepaymentHelper;
//import cn.caijiajia.repayengine.service.impl.repaytrial.RepayTrialServiceImpl;
//import cn.caijiajia.repayengine.service.job.EventHandleJobDeductResultNoticeSender;
//import cn.caijiajia.repayengine.service.job.EventHandleJobRepayResultMsgSender;
//import cn.caijiajia.repayengine.service.middleware.validator.RepayPropertyValidator;
//import cn.caijiajia.repayengine.service.repay.impl.RepayApplyBizFlowServiceImpl;
//import cn.caijiajia.repayengine.service.route.grayroute.GrayRepayBizFlowRouteService;
//import cn.caijiajia.repayengine.service.route.grayroute.GrayRouteServiceImpl;
//import cn.caijiajia.repayengine.service.test.base.ApplicationLoader;
//import cn.caijiajia.repayengine.service.test.base.ConfigModifiedAware;
//import cn.caijiajia.repayengine.service.test.base.ConfplusAspect;
//import cn.caijiajia.repayengine.service.test.entity.TestUserInfo;
//import cn.caijiajia.repayengine.service.test.mock.accountbalance.AccountBalanceMock;
//import cn.caijiajia.repayengine.service.test.mock.bgw.Bgw4HeavyAssetBankMock;
//import cn.caijiajia.repayengine.service.test.mock.bgw.Bgw4LightAssetBankMock;
//import cn.caijiajia.repayengine.service.test.mock.card.CardMock;
//import cn.caijiajia.repayengine.service.test.mock.confplus.ConfplusMock;
//import cn.caijiajia.repayengine.service.test.mock.couon.CouponMock;
//import cn.caijiajia.repayengine.service.test.mock.couponfront.CouponFrontMock;
//import cn.caijiajia.repayengine.service.test.mock.feecalculator.FeeCalculatorAdjustTrialMock;
//import cn.caijiajia.repayengine.service.test.mock.feecalculator.FeeCalculatorRepayTrialMock;
//import cn.caijiajia.repayengine.service.test.mock.feecalculator.FeeCalculatorRepayTrialV2Mock;
//import cn.caijiajia.repayengine.service.test.mock.feecalculator.FeeCalculatorRepayTrialV3Mock;
//import cn.caijiajia.repayengine.service.test.mock.feeclearing.FeeClearingMock;
//import cn.caijiajia.repayengine.service.test.mock.focusloancore.FocusLoanCoreClientMock;
//import cn.caijiajia.repayengine.service.test.mock.loan.LoanClientMock;
//import cn.caijiajia.repayengine.service.test.mock.loancore.LoanCoreClientMock;
//import cn.caijiajia.repayengine.service.test.mock.payment.PaymentClientMock;
//import cn.caijiajia.repayengine.service.test.mock.paymentcore.PaymentCoreClientMock;
//import cn.caijiajia.repayengine.service.test.mock.personas.PersonasMock;
//import cn.caijiajia.repayengine.service.test.mock.redis.RedisMock;
//import cn.caijiajia.repayengine.service.test.mock.repayengine.CryptoMock;
//import cn.caijiajia.repayengine.service.test.mock.repayengine.GrayRouteMock;
//import cn.caijiajia.repayengine.service.test.mock.standingbook.StandingBookMock;
//import cn.caijiajia.repayengine.util.CryptoUtils;
//import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
//import cn.caijiajia.risktool.cache.RedisClientWrapper;
//import cn.caijiajia.simbusiness.starter.service.SimbusinessService;
//import cn.caijiajia.standingbook.feignclient.StandingBookFeignClient;
//import cn.sunline.feignclient.*;
//import com.google.common.collect.Lists;
//import com.google.common.collect.Maps;
//import org.junit.Before;
//import org.junit.runner.RunWith;
//import org.mockito.Mockito;
//import org.modelmapper.ModelMapper;
//import org.mybatis.spring.annotation.MapperScan;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.cloud.openfeign.EnableFeignClients;
//import org.springframework.context.ApplicationContext;
//import org.springframework.context.annotation.ComponentScan;
//import org.springframework.test.context.ActiveProfiles;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit4.SpringRunner;
//
//import java.util.List;
//import java.util.UUID;
//
///**
// * @author liMingLiang
// * @date 2020/7/3
// */
//@RunWith(SpringRunner.class)
//@SpringBootTest(classes = cn.caijiajia.repayengine.service.test.cases.controller.RepayTestControllerTest.class)
//@ActiveProfiles("local")
//@ComponentScan(value = {"cn.caijiajia", "cn.sunline"})
//@MapperScan("cn.caijiajia.repayengine.repository")
//@EnableFeignClients(basePackages = {"cn.caijiajia", "cn.sunline"})
//@ContextConfiguration(loader = ApplicationLoader.class)
//public abstract class AbstractRepayApplySubmitTest {
//
//    @Autowired
//    protected BizFlowClient bizFlowClient;
//
//    @Autowired
//    protected EventServiceImpl iEventService;
//
//    @Autowired
//    protected RepayRefundHandler repayRefundHandler;
//
//    @Autowired
//    protected RepayTrialServiceImpl repayTrialService;
//
//    @Autowired
//    protected DataManageServiceImpl dataManageService;
//
//    @Autowired
//    protected ApplicationContext applicationContext;
//
//    @Autowired
//    protected RepayApplyBizFlowServiceImpl repayApplyBizFlowService;
//
//    @Autowired
//    protected RepayApplySubmitServiceImpl repayApplySubmitService;
//
//
//    @Autowired
//    protected RepayPropertyValidator validator;
//
//    @Autowired
//    protected ModelMapper modelMapper;
//
//    @Autowired
//    protected ConfplusAspect testConfplusAspect;
//
//    @Autowired
//    protected Configs configs;
//
//    @Autowired
//    protected ConfigModifiedAware configModifiedSelector;
//
//    @Autowired
//    protected EventHandleJobDeductResultNoticeSender eventHandleJobDeductResultNoticeSender;
//
//    @Autowired
//    protected EventHandleJobRepayResultMsgSender eventHandleJobRepayResultMsgSender;
//
//
//    @Autowired
//    protected AppConfigService appConfigService;
//
//
//    @MockBean
//    private CouponFeignClient couponFeignClient;
//
//    @MockBean
//    private CouponLockFeignClient couponLockFeignClient;
//
//    @MockBean
//    private AccountBalanceFeignClient accountbalancefeignclient;
//
//    @MockBean
//    private DebitAccountFeignClient debitAccountFeignClient;
//
//    @MockBean
//    private OrderClient orderClient;
//
//    @MockBean
//    private ContractClient contractClient;
//
//    @MockBean
//    private TfmRepayPlansClient tfmRepayPlansClient;
//
//    @MockBean
//    private RepayClient repayClient;
//
//    @MockBean
//    private RefundClient refundClient;
//
//    @MockBean
//    private StmtQueryClient stmtQueryClient;
//
//    @MockBean
//    private TfmCancleRepayPlansClient tfmCancleRepayPlansClient;
//
//    @MockBean
//    protected GrayRouteServiceImpl grayRouteService;
//
//    @MockBean
//    protected LoanFeignClient loanFeignClient;
//
//    @MockBean
//    protected CardFeignClient cardFeignClient;
//
//    @MockBean
//    protected PersonasFeignClient personasFeignClient;
//
//    @MockBean
//    protected PaymentFeignClient paymentFeignClient;
//
//    @MockBean
//    protected PayFeignClient payFeignClient;
//
//    @MockBean
//    protected RepaymentHelper repaymentHelper;
//
//    @MockBean
//    protected FocusLoanCoreClient focusLoanCoreClient;
//
//    @MockBean
//    protected BankGatewayProxyService bankGatewayProxyService;
//
//    @MockBean
//    protected LoanOrderFeignClient loanOrderFeignClient;
//
//    @MockBean
//    protected LoanRepayFeignClient loanRepayFeignClient;
//
//    @MockBean
//    protected CardUserFeignClient cardUserFeignClient;
//
//    @MockBean
//    protected StandingBookFeignClient standingBookFeignClient;
//
//    @MockBean
//    protected GrayRepayBizFlowRouteService grayRepayBizFlowRouteService;
//
//    @MockBean
//    protected AppConfigClient appConfigClient;
//
////    @MockBean
////    protected CryptoUtils cryptoUtils;
//
//    @MockBean
//    protected RedisClientWrapper redisClientWrapper;
//
//    @MockBean
//    protected BankgatewayRpc bankgatewayRpc;
//
//    @MockBean
//    protected CouponfrontClient couponFrontClient;
//
//    @MockBean
//    protected RepayTrialFeignClient repayTrialFeignClient;
//
//    @MockBean
//    protected SplitProfitsTrialFeignClient splitProfitsTrialFeignClient;
//
//    @MockBean
//    protected CreditAccountFeignClient creditAccountFeignClient;
//
//    @MockBean
//    protected RepayTrialFeignClientV2 repayTrialFeignClientV2;
//
//    @MockBean
//    protected RepayTrialFeignClientV3 repayTrialFeignClientV3;
//
//    @MockBean
//    protected AdjustOrderFeignClient adjustOrderFeignClient;
//
//    @MockBean
//    protected LoanFeignClientProxy loanFeignClientProxy;
//
//    @MockBean
//    protected LoanOrderFeignClientProxy loanOrderFeignClientProxy;
//
//    @MockBean
//    protected LoanRepayFeignClientProxy loanRepayFeignClientProxy;
//
////    @MockBean
////    protected RedisClient redisClient;
//    @MockBean
//    protected SimbusinessService simbusinessService;
//
//    @Before
//    public void setUp() {
//        testConfplusAspect.clear();
//
////        RedisMock.stab(redisClient);
//        RedisMock.stab(redisClientWrapper);
//
////        CryptoMock.stab(cryptoUtils);
//
//        CardMock.stab(cardFeignClient);
//        CardMock.stab(cardUserFeignClient);
//
//        PersonasMock.stab(personasFeignClient);
//
//        PaymentClientMock.stab(repaymentHelper);
//        PaymentClientMock.stab(paymentFeignClient);
//
//        PaymentCoreClientMock.stab(payFeignClient);
//
//        CouponMock.stab(couponFeignClient);
//        CouponMock.stab(couponLockFeignClient);
//
//        CouponFrontMock.stab(couponFrontClient);
//
//        AccountBalanceMock.stab(accountbalancefeignclient);
//        AccountBalanceMock.stab(debitAccountFeignClient);
//
//        LoanClientMock.stab(loanFeignClientProxy);
//        LoanClientMock.stab(loanRepayFeignClientProxy);
//        LoanClientMock.stab(loanOrderFeignClientProxy, modelMapper);
//
//        LoanCoreClientMock.stab(orderClient);
//        LoanCoreClientMock.stab(stmtQueryClient);
//        LoanCoreClientMock.stab(repayClient);
//        LoanCoreClientMock.stab(refundClient);
//        LoanCoreClientMock.stab(contractClient);
//        LoanCoreClientMock.stab(tfmRepayPlansClient);
//        LoanCoreClientMock.stab(tfmCancleRepayPlansClient);
//
//        FocusLoanCoreClientMock.stab(focusLoanCoreClient);
//
//        FeeCalculatorRepayTrialMock.stab(repayTrialFeignClient);
//        FeeCalculatorRepayTrialV2Mock.stab(repayTrialFeignClientV2);
//        FeeCalculatorRepayTrialV3Mock.stab4Stage(repayTrialFeignClientV3);
//        FeeCalculatorRepayTrialV3Mock.stab4Bill(repayTrialFeignClientV3);
//        FeeCalculatorAdjustTrialMock.stab(adjustOrderFeignClient);
//
//        FeeClearingMock.stab(splitProfitsTrialFeignClient);
//
//        StandingBookMock.stab(standingBookFeignClient, validator);
//        //StandingBookMock.stab4ThrowException(standingBookFeignClient, validator);
//
//        Bgw4HeavyAssetBankMock.stab(bankgatewayRpc);
//        Bgw4HeavyAssetBankMock.stab(bankGatewayProxyService);
//        Bgw4LightAssetBankMock.stab(bankGatewayProxyService);
//
//        GrayRouteMock.stab4Enabled(grayRepayBizFlowRouteService);
//        GrayRouteMock.stab4Disable(grayRepayBizFlowRouteService);
//        GrayRouteMock.stab4Enabled(grayRouteService);
//        GrayRouteMock.stab4Disable(grayRouteService);
//        GrayRouteMock.stab4TrialV3Enabled(grayRouteService);
//        GrayRouteMock.stab4TrialV3DisEnabled(grayRouteService);
//        Mockito.when(simbusinessService.getValue(Mockito.anyString())).thenReturn("");
//        ConfplusMock.stab(appConfigClient, applicationContext);
//
//        appConfigService.refreshConfig(CommonConst.REPAY_ENGINE, null);
//    }
//
//    protected RepayApplySubmitReq buildRepayApplySubmitReq(TestUserInfo userInfo, List<OrdersInfo> ordersInfoList) {
//        RepayApplySubmitReq repayApplySubmitReq = RepayApplySubmitReq.builder()
//                .uid(userInfo.getUid())
//                .requestSource("testRequestSource")
//                .bizSerial(UUID.randomUUID().toString())
//                .repayAmount(20000)
//                .repayType(RepayType.BY_AMOUNT)
//                .repayWay(RepayWay.MANUAL_REPAY)
//                .grayVersion("Ve3.2.0")
//                .billCycle("202104")
//                .stagePlanItemList(buildStagePlanItemList(ordersInfoList))
//                .payItemList(Lists.newArrayList(RepayApplySubmitReq.PayItem.builder()
//                        .payType(PayType.DEBIT_CARD)
//                        .payInstrumentNo(userInfo.getCardId())
//                        .payAmount(10000)
//                        .build(), RepayApplySubmitReq.PayItem.builder()
//                        .payType(PayType.OVER_PAY)
//                        .payInstrumentNo(userInfo.getCardId())
//                        .payAmount(8000)
//                        .build(), RepayApplySubmitReq.PayItem.builder()
//                        .payType(PayType.COUPON_PAY)
//                        .payInstrumentNo("INTEREST@xxxxx_xxxx_000000")
//                        .payAmount(2000)
//                        .build()))
//                .extInfoMap(Maps.newHashMap())
//                .build();
//        repayApplySubmitReq.getExtInfoMap().put("testExt", "onceTest");
//        repayApplySubmitReq.getExtInfoMap().put("extRepayType", "testExtRepayType");
//        return repayApplySubmitReq;
//
//    }
//
//    protected RepayApplySubmitReq buildRepayApplySubmitReq(TestUserInfo userInfo, OrdersInfo ordersInfo) {
//        RepayApplySubmitReq repayApplySubmitReq = RepayApplySubmitReq.builder()
//                .uid(userInfo.getUid())
//                .requestSource("testRequestSource")
//                .bizSerial(UUID.randomUUID().toString())
//                .repayAmount(10000)
//                .repayType(RepayType.BY_STAGE_PLAN)
//                .repayWay(RepayWay.MANUAL_REPAY)
//                .grayVersion("Ve3.2.0")
//                .stagePlanItemList(buildStagePlanItemList(ordersInfo))
//                .payItemList(Lists.newArrayList(RepayApplySubmitReq.PayItem.builder()
//                        .payType(PayType.DEBIT_CARD)
//                        .payInstrumentNo(userInfo.getCardId())
//                        .payAmount(10000)
//                        .build()))
//                .extInfoMap(Maps.newHashMap())
//                .build();
//        repayApplySubmitReq.getExtInfoMap().put("testExt", "onceTest");
//        repayApplySubmitReq.getExtInfoMap().put("extRepayType", "testExtRepayType");
//        return repayApplySubmitReq;
//    }
//
//    private List<RepayApplySubmitReq.StagePlanItem> buildStagePlanItemList(OrdersInfo ordersInfo) {
//        return Lists.newArrayList(RepayApplySubmitReq.StagePlanItem.builder()
//                .stageNo(ordersInfo.getPlanInfoList().get(0).getStageNo())
//                .orderNo(ordersInfo.getOrderNo())
//                .stagePlanNo(ordersInfo.getPlanInfoList().get(0).getStagePlanNo())
//                .amount(10000)
//                .build());
//    }
//
//    private List<RepayApplySubmitReq.StagePlanItem> buildStagePlanItemList(List<OrdersInfo> ordersInfoList) {
//        List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList = Lists.newArrayList();
//        ordersInfoList.forEach(ordersInfo -> stagePlanItemList.addAll(buildStagePlanItemList(ordersInfo)));
//        return stagePlanItemList;
//    }
//
//
//    protected void refreshReqForWeChat(RepayApplySubmitReq req) {
//        req.getPayItemList().get(0).setPayType(PayType.WECHAT_PAY);
//        req.getPayItemList().get(0).setPayInstrumentNo(UUID.randomUUID().toString());
//    }
//}
