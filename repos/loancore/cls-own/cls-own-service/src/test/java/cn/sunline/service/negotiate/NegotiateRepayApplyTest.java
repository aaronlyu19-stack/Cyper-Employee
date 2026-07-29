package cn.sunline.service.negotiate;

import cn.sunline.cls.base.facility.manager.NegotiateManager;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.negotiate.ClsNegotiateRepayContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentApplyReq;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentResp;
import cn.sunline.cls.own.service.tfm.negotiate.apply.NegotiateRepayApplyCheckFilter;
import cn.sunline.cls.own.service.tfm.negotiate.apply.NegotiateRepayApplyProcessFilter;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.service.structure.SystemStatus;
import cn.sunline.dbs.service.SystemStatusServiceImpl;
import cn.sunline.rpc.common.txn.process.IProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.context.annotation.Profile;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

/**
 * @author wuxiaoxing
 * @date 2023/11/30 14:43
 */
@Profile("local")
public class NegotiateRepayApplyTest {

    @InjectMocks
    private NegotiateRepayApplyCheckFilter negotiateRepayApplyCheckFilter;
    @InjectMocks
    private NegotiateRepayApplyProcessFilter negotiateRepayApplyProcessFilter;
    @Mock
    private LoanInquirer loanInquirer;
    @Mock
    private UnifiedParameterFacility unifiedParameterFacility;
    @Mock
    private LoadService loadService;
    @Mock
    private OrderManager orderManager;
    @Mock
    private SystemStatusServiceImpl globalManagementService;
    @Mock
    private NegotiateManager negotiateManager;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Mockito.doNothing().when(negotiateManager).negotiateRepayApply(Mockito.any(),Mockito.any());

        Mockito.when(globalManagementService.getSystemStatus()).thenAnswer(invocationOnMock -> {
            SystemStatus systemStatus = new SystemStatus();
            systemStatus.setBizDate(new Date());
            systemStatus.setBizDateTime(new Date());
            return systemStatus;
        });

        Mockito.when(orderManager.journeyOrder(Mockito.anyList())).thenAnswer(invocationOnMock -> {
            return Lists.newArrayList();
        });

        Mockito.when(loadService.loadOrderByOrigOrderIdList(Mockito.anyString())).thenAnswer(invocationOnMock -> {
            String json = "[]";
            return JSON.parseArray(json, ClsOrder.class);
        });

        Mockito.when(loanInquirer.findLoanByBillNo(Mockito.anyString())).thenAnswer(invocationOnMock -> {
            String json = "{\"advRepayPrin\":0,\"ageCd\":\"1\",\"ageCdHst\":\"3210\",\"ageCdLast\":\"3\",\"ageCdMax\":\"3\",\"agingType\":\"P\",\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"billNo\":\"CT202007141000125\",\"blockCode\":\"1\",\"businessType\":\"CREDIT_TRANSACTION\",\"channel\":\"ZAIMI_STORE\",\"collectBegDate\":\"2020-08-14\",\"collectCnt\":1,\"collectReason\":\"A\",\"compRate\":0E-8,\"createdAt\":1594720621000,\"createdBy\":\"SYS_AUTO\",\"ctdPaidAmt\":0,\"cusOrderNo\":\"316159306907E64472\",\"custId\":\"3e0674ce-02a2-40eb-b9cc-78e44915c05d\",\"cutDayTag\":\"N\",\"cutOverDueStage\":\"M1\",\"cycleChangeCnt\":0,\"cycleDay\":12,\"cycleInterval\":1,\"depositBal\":0,\"exBizOrderId\":\"fa767891-495b-453a-93c0-fabfdbe5da65\",\"expireDate\":\"2021-01-12\",\"fiveTier\":\"A\",\"fiveTierAuto\":\"A\",\"fiveTierManual\":\"A\",\"fundCostIntRate\":0.06700000,\"graceDate\":\"2021-09-18\",\"guaranteeFee\":0,\"id\":37,\"initExpireDate\":\"2021-01-12\",\"initTerm\":6,\"intRate\":0.10000000,\"intRatePeriod\":\"Y\",\"isJointLoan\":\"N\",\"jpaVersion\":74,\"lastActionDate\":\"2020-06-10\",\"lastAgingDate\":\"2020-10-22\",\"lastCycleDate\":\"2020-11-12\",\"lastDdAmt\":0,\"lastLoanAction\":\"A\",\"lendingAmt\":77500,\"lendingDate\":\"2020-10-22\",\"loanAcctNo\":\"CT_GROUP20200714175432205ft00000\",\"loanActionHst\":\"A\",\"loanOrigPrin\":77500,\"loanPrin\":77500,\"loanRegId\":\"2c93134d7332890d01734cbf4f070234\",\"loanServFee\":0,\"loanStatus\":\"N\",\"loanStatusHst\":\"ON\",\"loanTerm\":6,\"nextAgingDate\":\"2021-01-12\",\"nextCycleDate\":\"2020-12-02\",\"org\":\"SHUHE\",\"origSchdAmt\":89872,\"overDueAmt\":63280,\"overDueComp\":0,\"overDueDate\":\"2020-12-02\",\"overDueFee\":0,\"overDueGuaranteeFee\":0,\"overDueInt\":1947,\"overDueLateFee\":0,\"overDueLoanServFee\":0,\"overDueMulctFee\":0,\"overDuePen\":10096,\"overDuePrin\":51237,\"overDueStage\":\"M0\",\"overDueTerm\":4,\"overDueTermServFee\":0,\"overDueTxnFee\":0,\"overdueDays\":10,\"paidAmt\":0,\"paidComp\":0,\"paidGuaranteeFee\":0,\"paidInt\":0,\"paidLateFee\":0,\"paidLoanServFee\":0,\"paidMulctFee\":0,\"paidOutTermNo\":0,\"paidPen\":0,\"paidPreFee\":0,\"paidPrin\":0,\"paidTermFee\":0,\"paidTermServFee\":0,\"paidTxnFee\":0,\"penPurposeRate\":0.00100000,\"penRadix\":\"CTD_PRIN\",\"penRate\":0.00065500,\"penRatePeriod\":\"D\",\"penUpRate\":0E-8,\"pmtDueDate\":\"2021-09-15\",\"productCd\":\"CT_NET_EASE\",\"productGroupCd\":\"CT_GROUP\",\"productSubCd\":\"CT_NET_EASE|CT_NET_EASE_6\",\"repayHst\":\"\",\"repayMethod\":\"AI\",\"returnAmt\":0,\"returnCnt\":0,\"riskIntRate\":0.10000000,\"schdTotalAmt\":89872,\"setupDate\":\"2020-10-22\",\"termFee\":0,\"termNo\":5,\"termServFee\":0,\"terminateDate\":\"2020-11-09\",\"terminateReason\":\"O\",\"totComp\":0,\"totInt\":1947,\"totLateFee\":0,\"totMulctFee\":0,\"totPen\":0,\"totTxnFee\":0,\"uid\":\"3e0674ce-02a2-40eb-b9cc-78e44915c05d\",\"unmemoStatus\":\"N\",\"unpaidAmt\":89872,\"updatedAt\":1636902463000,\"updatedBy\":\"SYS_AUTO\",\"withdrawAmt\":77500,\"withdrawDate\":\"2020-10-22\",\"xfrOutPrin\":26263}";
            return JSON.parseObject(json, ClsLoan.class);
        });
        Mockito.when(unifiedParameterFacility.retrieveParameterObject(Mockito.anyString(), (Class<Serializable>) Mockito.any())).thenAnswer(invocationOnMock -> {
            String json = "{\"approvalStatus\":\"S\",\"description\":\"白条产品组\",\"productGroupCd\":\"CT_GROUP\",\"productGroupName\":\"白条产品组\",\"productGroupType\":\"D\",\"productMap\":{\"CT_NET_EASE\":\"白条\",\"XIANG_HUAN_JI\":\"享换机\"}}";
            return JSON.parseObject(json, ProductGroup.class);
        });
    }

    @Test
    public void negotiateRepaymentApply() {
        NegotiateRepaymentApplyReq applyReq = new NegotiateRepaymentApplyReq();
        applyReq.setBizSerial(UUID.randomUUID().toString());
        applyReq.setNegotiateAmount(30000);
        applyReq.setNegotiateStage(3);
        applyReq.setFirstRepaymentDate(new Date());
        applyReq.setOrderNo("CT202007141000055");

        ClsNegotiateRepayContext<NegotiateRepaymentApplyReq, NegotiateRepaymentResp> context = new ClsNegotiateRepayContext<>();
        context.setReqInfo(applyReq);

        IProcessFilter.ExecuteStatus executeStatus = negotiateRepayApplyCheckFilter.process(context);

        NegotiateRepaymentResp resp = (NegotiateRepaymentResp) context.getRespInfo();

        if (IProcessFilter.ExecuteStatus.STOP.equals(executeStatus)) {
            Assert.assertNotNull(resp);
            Assert.assertEquals(RespCode.S_000.name(), resp.getCode());
        }

        executeStatus = negotiateRepayApplyProcessFilter.process(context);
        resp = (NegotiateRepaymentResp) context.getRespInfo();

        Assert.assertNotNull(resp);
        Assert.assertEquals(RespCode.S_000.name(), resp.getCode());
    }

}
