package cn.sunline.service.negotiate;

import cn.sunline.cls.base.facility.manager.NegotiateManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.message.MessageCommonUtil;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.NegotiateInquirer;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.negotiate.ClsNegotiateRepayContext;
import cn.sunline.cls.base.service.tfb.txnadj.TxnAdjustBizService;
import cn.sunline.cls.infrastructure.server.repos.RClsNegotiateFlow;
import cn.sunline.cls.infrastructure.server.repos.RClsOrder;
import cn.sunline.cls.infrastructure.server.repos.RClsTermNegotiate;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsNegotiateFlow;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentConfirmReq;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentResp;
import cn.sunline.cls.own.service.tfm.negotiate.confirm.NegotiateRepayConfirmCheckFilter;
import cn.sunline.cls.own.service.tfm.negotiate.confirm.NegotiateRepayConfirmProcessFilter;
import cn.sunline.cls.param.enums.ClearStatus;
import cn.sunline.cls.param.enums.NegotiateStatus;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.IProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.context.annotation.Profile;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * @author wuxiaoxing
 * @date 2023/11/30 14:43
 */
@Profile("local")
public class NegotiateRepayConfirmTest {

    @InjectMocks
    private NegotiateRepayConfirmCheckFilter negotiateRepayConfirmCheckFilter;
    @InjectMocks
    private NegotiateRepayConfirmProcessFilter negotiateRepayConfirmProcessFilter;
    @Mock
    private NegotiateInquirer negotiateInquirer;
    @Mock
    private LoadService loadService;
    @Spy
    private NegotiateManager negotiateManager;
    @Mock
    private TxnAdjustBizService txnAdjustBizService;
    @Mock
    private LoanInquirer loanInquirer;
    @Mock
    private RClsTermNegotiate rClsTermNegotiate;
    @Mock
    private TermManager termManager;
    @Mock
    private RClsNegotiateFlow rClsNegotiateFlow;
    @Mock
    private RClsOrder rClsOrder;
    @Mock
    private MessageCommonUtil messageCommonUtil;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        ReflectionTestUtils.setField(negotiateManager, "loanInquirer", loanInquirer);
        ReflectionTestUtils.setField(negotiateManager, "rClsTermNegotiate", rClsTermNegotiate);
        ReflectionTestUtils.setField(negotiateManager, "termManager", termManager);
        ReflectionTestUtils.setField(negotiateManager, "rClsNegotiateFlow", rClsNegotiateFlow);
        ReflectionTestUtils.setField(negotiateManager, "rClsOrder", rClsOrder);
        ReflectionTestUtils.setField(negotiateManager, "messageCommonUtil", messageCommonUtil);

        Mockito.doNothing().when(txnAdjustBizService).process(Mockito.any());
        Mockito.doNothing().when(termManager).updateTermDealType(Mockito.anyList(),Mockito.any());

        Mockito.when(negotiateInquirer.queryClsNegotiateFlow(Mockito.anyString())).thenAnswer(invocationOnMock -> {
            ClsNegotiateFlow clsNegotiateFlow = new ClsNegotiateFlow();
            clsNegotiateFlow.setNegotiateDate(new Date());
            clsNegotiateFlow.setNegotiateStage(3);
            clsNegotiateFlow.setNegotiateStatus(NegotiateStatus.I);
            clsNegotiateFlow.setNegotiateAmount(60000);
            clsNegotiateFlow.setBillNo("CT202007141000125");
            clsNegotiateFlow.setBizSerial(UUID.randomUUID().toString());
            clsNegotiateFlow.setSchdTotalAmt(60000);
            clsNegotiateFlow.setPaidAmt(0);
            clsNegotiateFlow.setUnpaidAmt(60000);
            return clsNegotiateFlow;
        });

        Mockito.when(loadService.loadOrderByOrigOrderIdList(Mockito.anyString())).thenAnswer(invocationOnMock -> {
            List<ClsOrder> clsOrderList = Lists.newArrayList();
            ClsOrder order = new ClsOrder();
            order.setOrg(KC.threadLocal.getCurrentOrg());
            order.setOrderId(SimpleUUIDUtils.generator());
            order.setCustId(UUID.randomUUID().toString());
            order.setProductCd("BALANCE_TRANSFER");
            order.setOrderType(OrderType.EXTEND);
            order.setOrderAmt(new BigDecimal(60000));
            order.setDealAmt(BigDecimal.ZERO);
            order.setOrderStatus(OrderStatus.J);
            order.setClearStatus(ClearStatus.U);
            order.setPostingFlag(PostingFlag.FFF);
            order.setSetupDate(new Date());
            order.setSendTime(new Date());
            order.setRespTime(new Date());
            order.setPostDate(null);
            order.setIsOnline(Indicator.Y);
            order.setOrigOrderId(UUID.randomUUID().toString());
            order.setUid(UUID.randomUUID().toString());
            order.setBillNo("CT202007141000125");
            clsOrderList.add(order);
            return clsOrderList;
        });

        Mockito.when(loanInquirer.findLoanByBillNo(Mockito.anyString())).thenAnswer(invocationOnMock -> {
            String json = "{\"advRepayPrin\":0,\"ageCd\":\"1\",\"ageCdHst\":\"3210\",\"ageCdLast\":\"3\",\"ageCdMax\":\"3\",\"agingType\":\"P\",\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"billNo\":\"CT202007141000125\",\"blockCode\":\"1\",\"businessType\":\"CREDIT_TRANSACTION\",\"channel\":\"ZAIMI_STORE\",\"collectBegDate\":\"2020-08-14\",\"collectCnt\":1,\"collectReason\":\"A\",\"compRate\":0E-8,\"createdAt\":1594720621000,\"createdBy\":\"SYS_AUTO\",\"ctdPaidAmt\":0,\"cusOrderNo\":\"316159306907E64472\",\"custId\":\"3e0674ce-02a2-40eb-b9cc-78e44915c05d\",\"cutDayTag\":\"N\",\"cutOverDueStage\":\"M1\",\"cycleChangeCnt\":0,\"cycleDay\":12,\"cycleInterval\":1,\"depositBal\":0,\"exBizOrderId\":\"fa767891-495b-453a-93c0-fabfdbe5da65\",\"expireDate\":\"2021-01-12\",\"fiveTier\":\"A\",\"fiveTierAuto\":\"A\",\"fiveTierManual\":\"A\",\"fundCostIntRate\":0.06700000,\"graceDate\":\"2021-09-18\",\"guaranteeFee\":0,\"id\":37,\"initExpireDate\":\"2021-01-12\",\"initTerm\":6,\"intRate\":0.10000000,\"intRatePeriod\":\"Y\",\"isJointLoan\":\"N\",\"jpaVersion\":74,\"lastActionDate\":\"2020-06-10\",\"lastAgingDate\":\"2020-10-22\",\"lastCycleDate\":\"2020-11-12\",\"lastDdAmt\":0,\"lastLoanAction\":\"A\",\"lendingAmt\":77500,\"lendingDate\":\"2020-10-22\",\"loanAcctNo\":\"CT_GROUP20200714175432205ft00000\",\"loanActionHst\":\"A\",\"loanOrigPrin\":77500,\"loanPrin\":77500,\"loanRegId\":\"2c93134d7332890d01734cbf4f070234\",\"loanServFee\":0,\"loanStatus\":\"N\",\"loanStatusHst\":\"ON\",\"loanTerm\":6,\"nextAgingDate\":\"2021-01-12\",\"nextCycleDate\":\"2020-12-02\",\"org\":\"SHUHE\",\"origSchdAmt\":89872,\"overDueAmt\":63280,\"overDueComp\":0,\"overDueDate\":\"2020-12-02\",\"overDueFee\":0,\"overDueGuaranteeFee\":0,\"overDueInt\":1947,\"overDueLateFee\":0,\"overDueLoanServFee\":0,\"overDueMulctFee\":0,\"overDuePen\":10096,\"overDuePrin\":51237,\"overDueStage\":\"M0\",\"overDueTerm\":4,\"overDueTermServFee\":0,\"overDueTxnFee\":0,\"overdueDays\":10,\"paidAmt\":0,\"paidComp\":0,\"paidGuaranteeFee\":0,\"paidInt\":0,\"paidLateFee\":0,\"paidLoanServFee\":0,\"paidMulctFee\":0,\"paidOutTermNo\":0,\"paidPen\":0,\"paidPreFee\":0,\"paidPrin\":0,\"paidTermFee\":0,\"paidTermServFee\":0,\"paidTxnFee\":0,\"penPurposeRate\":0.00100000,\"penRadix\":\"CTD_PRIN\",\"penRate\":0.00065500,\"penRatePeriod\":\"D\",\"penUpRate\":0E-8,\"pmtDueDate\":\"2021-09-15\",\"productCd\":\"CT_NET_EASE\",\"productGroupCd\":\"CT_GROUP\",\"productSubCd\":\"CT_NET_EASE|CT_NET_EASE_6\",\"repayHst\":\"\",\"repayMethod\":\"AI\",\"returnAmt\":0,\"returnCnt\":0,\"riskIntRate\":0.10000000,\"schdTotalAmt\":89872,\"setupDate\":\"2020-10-22\",\"termFee\":0,\"termNo\":5,\"termServFee\":0,\"terminateDate\":\"2020-11-09\",\"terminateReason\":\"O\",\"totComp\":0,\"totInt\":1947,\"totLateFee\":0,\"totMulctFee\":0,\"totPen\":0,\"totTxnFee\":0,\"uid\":\"3e0674ce-02a2-40eb-b9cc-78e44915c05d\",\"unmemoStatus\":\"N\",\"unpaidAmt\":89872,\"updatedAt\":1636902463000,\"updatedBy\":\"SYS_AUTO\",\"withdrawAmt\":77500,\"withdrawDate\":\"2020-10-22\",\"xfrOutPrin\":26263}";
            ClsLoan clsLoan = JSON.parseObject(json, ClsLoan.class);
            clsLoan.setSchdTotalAmt(new BigDecimal(56294));
            clsLoan.setUnpaidAmt(new BigDecimal(66999));
            return clsLoan;
        });

        Mockito.when(loadService.findTermBillNo(Mockito.anyString())).thenAnswer(invocationOnMock -> {
            List<ClsTerm> clsTermList = Lists.newArrayList();
            ClsTerm clsTerm = new ClsTerm();
            clsTerm.setSchdTotalAmt(new BigDecimal(10000));
            clsTerm.setPaidAmt(new BigDecimal(0));
            clsTerm.setUnpaidAmt(new BigDecimal(10000));
            clsTerm.setTermId("CT2020071410001250300");
            clsTerm.setTermNo(1);
            clsTermList.add(clsTerm);

            ClsTerm clsTerm1 = new ClsTerm();
            clsTerm1.setSchdTotalAmt(new BigDecimal(10000));
            clsTerm1.setPaidAmt(new BigDecimal(0));
            clsTerm1.setUnpaidAmt(new BigDecimal(10000));
            clsTerm1.setTermId("CT2020071410001250301");
            clsTerm1.setTermNo(2);
            clsTermList.add(clsTerm1);

            ClsTerm clsTerm2 = new ClsTerm();
            clsTerm2.setSchdTotalAmt(new BigDecimal(10000));
            clsTerm2.setPaidAmt(new BigDecimal(0));
            clsTerm2.setUnpaidAmt(new BigDecimal(10000));
            clsTerm2.setTermId("CT2020071410001250302");
            clsTerm2.setTermNo(3);
            clsTermList.add(clsTerm2);
            return clsTermList;
        });

    }

    @Test
    public void negotiateRepayConfirm() {
        String req = "{\"bizSerial\":\"17033173463791345\",\"negotiateDate\":1701403565242,\"negotiateRepaymentAdjustInfoList\":[{\"guaranteeAdjust\":-1350,\"interestAdjust\":-669,\"penAdjust\":0,\"principalAdjust\":0,\"stageNo\":2,\"stagePlanNo\":\"CH2023111710000140301\"},{\"guaranteeAdjust\":-1353,\"interestAdjust\":-334,\"penAdjust\":0,\"principalAdjust\":0,\"stageNo\":3,\"stagePlanNo\":\"CH2023111710000140302\"}],\"negotiateStagePlanList\":[{\"amount\":22333,\"leftAmount\":22333,\"paidAmount\":0,\"repaymentDate\":1701080325385,\"stageNo\":1},{\"amount\":22333,\"leftAmount\":22333,\"paidAmount\":0,\"repaymentDate\":1701080325385,\"stageNo\":2},{\"amount\":22333,\"leftAmount\":22333,\"paidAmount\":0,\"repaymentDate\":1701080325385,\"stageNo\":3}]}";

        ClsNegotiateRepayContext<NegotiateRepaymentConfirmReq, NegotiateRepaymentResp> context = new ClsNegotiateRepayContext<>();
        context.setReqInfo(JSON.parseObject(req, NegotiateRepaymentConfirmReq.class));

        IProcessFilter.ExecuteStatus executeStatus = negotiateRepayConfirmCheckFilter.process(context);

        NegotiateRepaymentResp resp = (NegotiateRepaymentResp) context.getRespInfo();

        if (IProcessFilter.ExecuteStatus.STOP.equals(executeStatus)) {
            Assert.assertNotNull(resp);
            Assert.assertEquals(RespCode.S_000.name(), resp.getCode());
        }

        executeStatus = negotiateRepayConfirmProcessFilter.process(context);
        resp = (NegotiateRepaymentResp) context.getRespInfo();

        Assert.assertNotNull(resp);
        Assert.assertEquals(RespCode.S_000.name(), resp.getCode());
    }

}
