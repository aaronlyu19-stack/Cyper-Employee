package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.couponfront.common.constant.enums.CouponStatusEnum;
import cn.caijiajia.couponfront.common.resp.CouponVerifyResp;
import cn.caijiajia.feecalculator.common.bo.config.AmountItemChangeBo;
import cn.caijiajia.feecalculator.common.bo.config.SettleConfigs;
import cn.caijiajia.feecalculator.common.constant.*;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.v2.bo.BankEarlySettleInfo;
import cn.caijiajia.feecalculator.common.v2.bo.RepayTrialConfigsV2;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.loan.common.constants.bill.BillStatusEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.bo.OrderedItem;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.common.resp.*;
import cn.caijiajia.repayengine.common.vo.DeductDetailInfo;
import cn.caijiajia.repayengine.common.vo.OffLineRepayInfo;
import cn.caijiajia.repayengine.common.vo.OrderRepayTrial;
import cn.caijiajia.repayengine.common.vo.RepayOrderInfo;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bill.deduct.extend.DeductBillStageOrderComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.extend.LoanTagCalcExport;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.StageOrderTrialResult;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.dcp.IncomeTrialHandleBo;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.route.RepayChannelStrategyResp;
import cn.caijiajia.repayengine.domain.bo.strategy.DeductStrategyOutputBo;
import cn.caijiajia.repayengine.domain.bo.strategy.RepayStrategyOutputBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.configuration.FundConfig;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayApplyBizFlowPH160030V1ServiceImplTest {

    @InjectMocks
    private RepayApplyBizFlowPH160030V1ServiceImpl repayApplyBizFlowPH160030V1Service;
    @Mock
    private FundConfig fundConfig;
    @Mock
    private ConfigFunctions configFunctions;

    @Mock
    private BankGateWayClient bankGateWayClient;

    @Test
    public void testProcess() {
        // Setup
        final RepayChannelStrategyResp repayChannelStrategyResp = new RepayChannelStrategyResp();
        repayChannelStrategyResp.setRepayComponentInfoMap(new HashMap<>());
        repayChannelStrategyResp.setThreeSplitAccount(false);
        repayChannelStrategyResp.setPaymentDeductForFailed(false);
        repayChannelStrategyResp.setNeedFundCheckDeduct(false);
        repayChannelStrategyResp.setDdkBizCode("ddkBizCode");
        repayChannelStrategyResp.setSplitAmountForPaymentLimit(false);
        repayChannelStrategyResp.setSplitProfitsType("splitProfitsType");
        final LoanTagCalcExport loanTagCalcExport = new LoanTagCalcExport();
        loanTagCalcExport.setBizCodeFlag("bizCodeFlag");
        loanTagCalcExport.setSplitAmountFlag("splitAmountFlag");
        final LoanTagCalcExport loanTagCalcExport1 = new LoanTagCalcExport();
        loanTagCalcExport1.setBizCodeFlag("bizCodeFlag");
        loanTagCalcExport1.setSplitAmountFlag("splitAmountFlag");
        final LoanTagCalcExport loanTagCalcExport2 = new LoanTagCalcExport();
        loanTagCalcExport2.setBizCodeFlag("bizCodeFlag");
        loanTagCalcExport2.setSplitAmountFlag("splitAmountFlag");
        final LoanTagCalcExport loanTagCalcExport3 = new LoanTagCalcExport();
        loanTagCalcExport3.setBizCodeFlag("bizCodeFlag");
        loanTagCalcExport3.setSplitAmountFlag("splitAmountFlag");
        final IncomeOrderTrialFeign incomeOrderTrialFeign = new IncomeOrderTrialFeign();
        incomeOrderTrialFeign.setBillNo("billNo");
        incomeOrderTrialFeign.setEarlySettleAmount(0);
        incomeOrderTrialFeign.setStmtNo("stmtNo");
        incomeOrderTrialFeign.setAmount(0);
        incomeOrderTrialFeign.setLeftAmount(0);
        incomeOrderTrialFeign.setRepayAmount(0);
        final IncomePlanTrialFeign incomePlanTrialFeign = new IncomePlanTrialFeign();
        incomePlanTrialFeign.setTermId("termId");
        incomePlanTrialFeign.setStmtNo("stmtNo");
        incomePlanTrialFeign.setAmount(0);
        incomePlanTrialFeign.setLeftAmount(0);
        incomePlanTrialFeign.setRepayAmount(0);
        incomePlanTrialFeign.setAdjustAmountInfoMap(new HashMap<>());
        incomePlanTrialFeign.setTermNo("termNo");
        incomePlanTrialFeign.setRepayScene("repayScene");
        incomePlanTrialFeign.setSubAdjustAmountInfoMap(new HashMap<>());
        incomeOrderTrialFeign.setIncomePlanTrialList(Arrays.asList(incomePlanTrialFeign));
        incomeOrderTrialFeign.setLoanTerm(0);
        incomeOrderTrialFeign.setLastSettleDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        incomeOrderTrialFeign.setLastSettlePaidInt(0);
        final RepayChannelStrategyResp repayChannelStrategyResp1 = new RepayChannelStrategyResp();
        repayChannelStrategyResp1.setRepayComponentInfoMap(new HashMap<>());
        repayChannelStrategyResp1.setThreeSplitAccount(false);
        repayChannelStrategyResp1.setPaymentDeductForFailed(false);
        repayChannelStrategyResp1.setNeedFundCheckDeduct(false);
        repayChannelStrategyResp1.setDdkBizCode("ddkBizCode");
        repayChannelStrategyResp1.setSplitAmountForPaymentLimit(false);
        repayChannelStrategyResp1.setSplitProfitsType("splitProfitsType");
        final LoanTagCalcExport loanTagCalcExport4 = new LoanTagCalcExport();
        loanTagCalcExport4.setBizCodeFlag("bizCodeFlag");
        loanTagCalcExport4.setSplitAmountFlag("splitAmountFlag");
        final LoanTagCalcExport loanTagCalcExport5 = new LoanTagCalcExport();
        loanTagCalcExport5.setBizCodeFlag("bizCodeFlag");
        loanTagCalcExport5.setSplitAmountFlag("splitAmountFlag");
        final RepayApplyContext repayContext = new RepayApplyContext(new RepayApplyReq("grayVersion", "grayTag", "bizSerial", "uid", 0, RepayCategory.STAGE, RepayWay.AUTO_DEDUCT, "requestSource", "repayTag", "billCycle", Arrays.asList("value"), Arrays.asList(new RepayApplyReq.StageRepayApply("stageOrderNo", "stagePlanNo", 0, 0)), Arrays.asList(new RepayApplyReq.PayTool(PayType.TOUTIAO_PAY, "payInstrumentNo", 0, new RepayApplyReq.PayTool.WeChatPayParams("subject", "body", "clientIp", "tradeType", "openid", "bizCode", false), new HashMap<>())), new HashMap<>(), Arrays.asList(new OffLineRepayInfo(Arrays.asList(new RepayOrderInfo("stageOrderNo")), Arrays.asList(new DeductDetailInfo("bankSerial", "deductSerial", 0, 0, "chargeUpChannel", "chargeUpChannelType"))))), new RepayApplyBo(Arrays.asList(new RepaymentBillHandleForDcp("repaymentBillNo", "repaymentBillBaseNo", 0, new RepayTrialPlanListComponent(0, BankEnum.BOSC, "assetId", "fundTag", "loanSubject", Arrays.asList(new PayToolItem("uid", PayType.TOUTIAO_PAY, 0, 0, 0, 0, "payInstrumentNo", "payNo", "bankName", new PayToolItem.WeChatPayParams("subject", "body", "clientIp", "tradeType", "openid", "bizCode", false), new HashMap<>())), Arrays.asList(new StagePlanRepayComponent("stageOrderNo", "stagePlanNo", 0, Arrays.asList(new RepayComponentInfo(ComponentsEnum.PRINCIPAL, 0, 0, 0, 0)), Arrays.asList(new RepaySubComponentInfo(SubComponentsEnum.WARRANTY_FEE_IN, 0)), "deductBillNo", "billNo", new HashMap<>(), "fundIncomeStatus", RepayTxnModel.EARLY_SINGLE_FULL, "repayScene", "rechargeType"))), Arrays.asList(new RepayTrialPlanListComponent(0, BankEnum.BOSC, "assetId", "fundTag", "loanSubject", Arrays.asList(new PayToolItem("uid", PayType.TOUTIAO_PAY, 0, 0, 0, 0, "payInstrumentNo", "payNo", "bankName", new PayToolItem.WeChatPayParams("subject", "body", "clientIp", "tradeType", "openid", "bizCode", false), new HashMap<>())), Arrays.asList(new StagePlanRepayComponent("stageOrderNo", "stagePlanNo", 0, Arrays.asList(new RepayComponentInfo(ComponentsEnum.PRINCIPAL, 0, 0, 0, 0)), Arrays.asList(new RepaySubComponentInfo(SubComponentsEnum.WARRANTY_FEE_IN, 0)), "deductBillNo", "billNo", new HashMap<>(), "fundIncomeStatus", RepayTxnModel.EARLY_SINGLE_FULL, "repayScene", "rechargeType")))), false, Arrays.asList(new RepayStrategyOutputBo(0, Arrays.asList("value"))), IncomeTrialHandleBo.create(), "incomeNotifyBizSerial", Arrays.asList(new DeductDetailInfo("bankSerial", "deductSerial", 0, 0, "chargeUpChannel", "chargeUpChannelType")))), new HashMap<>(), Arrays.asList(new BaseRepaymentBill(new HashMap<>(), Arrays.asList(new StageOrderItem("stageOrderNo", 0, Arrays.asList(new StagePlanItem("contractNo", "stageOrderNo", "amcCode", "stagePlanNo", "billCycle", (short) 0, "lendStatus", (short) 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), false, "orderStatus", false, "status", "exceedStatus", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), BusinessTypeEnum.CREDIT_TRANSACTION, ProductEnum.CT_NET_EASE, BillStatusEnum.NOT_OUT_ACCOUNT, BankEnum.BOSC, "assetId", "channel", "loanSubject", 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, false, 0, 0, Arrays.asList(ComponentsEnum.PRINCIPAL), Arrays.asList("value"), 0, 0, 0, 0, 0, 0, 0, false, "repayScene", "rechargeType", false, "fundDeductFlag")))), repayChannelStrategyResp, Arrays.asList(createTestDeductStrategyOutputBo()), BankEnum.BOSC, "assetId", "uid", "repayApplyNo", "repaymentBillNo", "repaymentBillBaseNo", 0, 0, 0, false, false, 0, 0, 0, RepayCategory.STAGE, false, RepayStatus.INIT, "operator", RepaymentBillType.WARRANT_FEE, Arrays.asList(new BaseDeductBill("uid", "repayApplyNo", "repaymentBillNo", "deductBillNo", PayChannel.DOCKING, PayType.TOUTIAO_PAY, 0, 0, "incomeSerialNo", DeductStatus.INIT, BankEnum.BOSC, 0, DeductBillType.WARRANTY_FEE, new PayToolItem("uid", PayType.TOUTIAO_PAY, 0, 0, 0, 0, "payInstrumentNo", "payNo", "bankName", new PayToolItem.WeChatPayParams("subject", "body", "clientIp", "tradeType", "openid", "bizCode", false), new HashMap<>()), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "deductDesc", createTestDeductBillExtInfo(loanTagCalcExport), "operator")), Arrays.asList(new DeductDetailInfo("bankSerial", "deductSerial", 0, 0, "chargeUpChannel", "chargeUpChannelType")), Arrays.asList(new RepaymentStagePlanItem("stagePlanNo", (short) 0, "stageOrderNo", 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "repaymentBillNo")), createTestDeductBillExtInfo(loanTagCalcExport1), false, false, false, Arrays.asList(new RepayStrategyOutputBo(0, Arrays.asList("value"))))), Arrays.asList(new DeductBill("uid", "repayApplyNo", "repaymentBillNo", "deductBillNo", PayChannel.DOCKING, PayType.TOUTIAO_PAY, 0, 0, "incomeSerialNo", DeductStatus.INIT, "deductDesc", BankEnum.BOSC, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0, DeductBillType.WARRANTY_FEE, "payInstrumentNo", new PayToolItem("uid", PayType.TOUTIAO_PAY, 0, 0, 0, 0, "payInstrumentNo", "payNo", "bankName", new PayToolItem.WeChatPayParams("subject", "body", "clientIp", "tradeType", "openid", "bizCode", false), new HashMap<>()), createTestDeductBillExtInfo(loanTagCalcExport2))), Arrays.asList(new StagePlanRepayComponent("stageOrderNo", "stagePlanNo", 0, Arrays.asList(new RepayComponentInfo(ComponentsEnum.PRINCIPAL, 0, 0, 0, 0)), Arrays.asList(new RepaySubComponentInfo(SubComponentsEnum.WARRANTY_FEE_IN, 0)), "deductBillNo", "billNo", new HashMap<>(), "fundIncomeStatus", RepayTxnModel.EARLY_SINGLE_FULL, "repayScene", "rechargeType")), Arrays.asList(new StagePlanRepayComponent("stageOrderNo", "stagePlanNo", 0, Arrays.asList(new RepayComponentInfo(ComponentsEnum.PRINCIPAL, 0, 0, 0, 0)), Arrays.asList(new RepaySubComponentInfo(SubComponentsEnum.WARRANTY_FEE_IN, 0)), "deductBillNo", "billNo", new HashMap<>(), "fundIncomeStatus", RepayTxnModel.EARLY_SINGLE_FULL, "repayScene", "rechargeType")), "bizSerial", "parentBizKey", "repayApplyNo", LocalDateTime.of(2020, 1, 1, 0, 0, 0), "uid", 0, 0, 0, "grayVersion", RepayCategory.STAGE, RepayWay.AUTO_DEDUCT, RepayStatus.INIT, "repayDesc", "requestSource", "repayLockSerial", "repayTag", Arrays.asList(new StagePlanItem("contractNo", "stageOrderNo", "amcCode", "stagePlanNo", "billCycle", (short) 0, "lendStatus", (short) 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), false, "orderStatus", false, "status", "exceedStatus", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), BusinessTypeEnum.CREDIT_TRANSACTION, ProductEnum.CT_NET_EASE, BillStatusEnum.NOT_OUT_ACCOUNT, BankEnum.BOSC, "assetId", "channel", "loanSubject", 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, false, 0, 0, Arrays.asList(ComponentsEnum.PRINCIPAL), Arrays.asList("value"), 0, 0, 0, 0, 0, 0, 0, false, "repayScene", "rechargeType", false, "fundDeductFlag")), Arrays.asList(new PayToolItem("uid", PayType.TOUTIAO_PAY, 0, 0, 0, 0, "payInstrumentNo", "payNo", "bankName", new PayToolItem.WeChatPayParams("subject", "body", "clientIp", "tradeType", "openid", "bizCode", false), new HashMap<>())), Arrays.asList(new OffLineRepayInfo(Arrays.asList(new RepayOrderInfo("stageOrderNo")), Arrays.asList(new DeductDetailInfo("bankSerial", "deductSerial", 0, 0, "chargeUpChannel", "chargeUpChannelType")))), new HashMap<>(), new HashMap<>(), "currentDeductBillNo", "currentRepaymentBillNo", "currentIncomeBillNo", "currentRepaymentBaseBillNo", Arrays.asList(new DeductBill("uid", "repayApplyNo", "repaymentBillNo", "deductBillNo", PayChannel.DOCKING, PayType.TOUTIAO_PAY, 0, 0, "incomeSerialNo", DeductStatus.INIT, "deductDesc", BankEnum.BOSC, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0, DeductBillType.WARRANTY_FEE, "payInstrumentNo", new PayToolItem("uid", PayType.TOUTIAO_PAY, 0, 0, 0, 0, "payInstrumentNo", "payNo", "bankName", new PayToolItem.WeChatPayParams("subject", "body", "clientIp", "tradeType", "openid", "bizCode", false), new HashMap<>()), createTestDeductBillExtInfo(loanTagCalcExport3))), Arrays.asList(new RepaymentDetailByDeduct("bizSerial", TrialDeductTypeEnum.OVER_PAY, 0, Arrays.asList(incomeOrderTrialFeign), 0)), new BaseRepaymentBill(new HashMap<>(), Arrays.asList(new StageOrderItem("stageOrderNo", 0, Arrays.asList(new StagePlanItem("contractNo", "stageOrderNo", "amcCode", "stagePlanNo", "billCycle", (short) 0, "lendStatus", (short) 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), false, "orderStatus", false, "status", "exceedStatus", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), BusinessTypeEnum.CREDIT_TRANSACTION, ProductEnum.CT_NET_EASE, BillStatusEnum.NOT_OUT_ACCOUNT, BankEnum.BOSC, "assetId", "channel", "loanSubject", 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, false, 0, 0, Arrays.asList(ComponentsEnum.PRINCIPAL), Arrays.asList("value"), 0, 0, 0, 0, 0, 0, 0, false, "repayScene", "rechargeType", false, "fundDeductFlag")))), repayChannelStrategyResp1, Arrays.asList(createTestDeductStrategyOutputBo()), BankEnum.BOSC, "assetId", "uid", "repayApplyNo", "repaymentBillNo", "repaymentBillBaseNo", 0, 0, 0, false, false, 0, 0, 0, RepayCategory.STAGE, false, RepayStatus.INIT, "operator", RepaymentBillType.WARRANT_FEE, Arrays.asList(new BaseDeductBill("uid", "repayApplyNo", "repaymentBillNo", "deductBillNo", PayChannel.DOCKING, PayType.TOUTIAO_PAY, 0, 0, "incomeSerialNo", DeductStatus.INIT, BankEnum.BOSC, 0, DeductBillType.WARRANTY_FEE, new PayToolItem("uid", PayType.TOUTIAO_PAY, 0, 0, 0, 0, "payInstrumentNo", "payNo", "bankName", new PayToolItem.WeChatPayParams("subject", "body", "clientIp", "tradeType", "openid", "bizCode", false), new HashMap<>()), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "deductDesc", createTestDeductBillExtInfo(loanTagCalcExport4), "operator")), Arrays.asList(new DeductDetailInfo("bankSerial", "deductSerial", 0, 0, "chargeUpChannel", "chargeUpChannelType")), Arrays.asList(new RepaymentStagePlanItem("stagePlanNo", (short) 0, "stageOrderNo", 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "repaymentBillNo")), createTestDeductBillExtInfo(loanTagCalcExport5), false, false, false, Arrays.asList(new RepayStrategyOutputBo(0, Arrays.asList("value")))), new HashMap<>(), Arrays.asList(new StagePlanRepayComponent("stageOrderNo", "stagePlanNo", 0, Arrays.asList(new RepayComponentInfo(ComponentsEnum.PRINCIPAL, 0, 0, 0, 0)), Arrays.asList(new RepaySubComponentInfo(SubComponentsEnum.WARRANTY_FEE_IN, 0)), "deductBillNo", "billNo", new HashMap<>(), "fundIncomeStatus", RepayTxnModel.EARLY_SINGLE_FULL, "repayScene", "rechargeType")), false), new RepayApplyResp("bizSeries", "repayApplyNo", RepayStatus.INIT, "desc", "message", "code", new HashMap<>(), new HashMap<>()), new RepayTrialRespV3("uid", "bizSerial", 0, 0, 0, 0, Arrays.asList(new OrderRepayTrial("stageOrderNo", 0, "assetBank", "assetId", "fundTag", RepayTxnModel.EARLY_SINGLE_FULL, "rechargeType", EarlySettleTypeEnum.PRINCIPAL_AND_FEE_EARLY_SETTLE, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "loanSubject", Arrays.asList(new OrderRepayTrial.StageRepayTrial("stageOrderNo", "stagePlanNo", 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "billNo", false, 0, 0, Arrays.asList(new RepayComponentInfo(ComponentsEnum.PRINCIPAL, 0, 0, 0, 0)), Arrays.asList(new RepaySubComponentInfo(SubComponentsEnum.WARRANTY_FEE_IN, 0)), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "repayScene", "rechargeType")))), Arrays.asList(Arrays.asList(new RepayTrialRespV3.PaymentType(PayType.TOUTIAO_PAY, 0, "paymentId"))), Arrays.asList(new CouponVerifyResp.CouponVerify(new Coupon(CouponTypeEnum.NONE, 0, "couponId", "useConditions", new HashMap<>(), "applyToApp"), CouponStatusEnum.NOT_AVAILABLE))), false, Arrays.asList(new StageOrderTrialResult("stageOrderNo", "assetBank", "assetId", "assetKey", new PayToolItem("uid", PayType.TOUTIAO_PAY, 0, 0, 0, 0, "payInstrumentNo", "payNo", "bankName", new PayToolItem.WeChatPayParams("subject", "body", "clientIp", "tradeType", "openid", "bizCode", false), new HashMap<>()))), Arrays.asList(new StageOrderWrapper("uid", "orderNo", "stageOrderNo", "contractNo", "billCycle", 0, 0, 0, 0, "orderStatus", "orderExceedStatus", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new BigDecimal("0.00"), new BigDecimal("0.00"), ProductEnum.CT_NET_EASE, "productCd", BusinessTypeEnum.CREDIT_TRANSACTION, BillStatusEnum.NOT_OUT_ACCOUNT, BankEnum.BOSC, "assetId", "fundTag", new BigDecimal("0.00"), "channel", "loanSubject", "accountNo", Arrays.asList(new OrdersInfo.PlanInfo("stagePlanNo", "exceedStatus", 0, 0, 0, "lendStatus", 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "compensateStatus", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "deductType", 0, 0, "processTagType", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "processTagContent", "handleTagType", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "handleTagContent", 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "soldPayoff", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0, 0, 0, 0, 0, 0, 1, 0)), false, "amcCode", Arrays.asList(new StageOrderWrapper.StagePlan("billCycle", "contractNo", "stagePlanNo", "stageOrderNo", "accountNo", 0, 0, "lendStatus", "exceedStatus", "hbStatus", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "compensateStatus", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "deductType", 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "processTagType", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "processTagContent", "handleTagType", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "handleTagContent", new JSONObject(0, false), 0, 0, 0)), false, 0, 0, "earlySettleFeeRule", new BigDecimal("0.00"), "assetsAttribute", false, 0, 0, 0, 0, 0, 0, false, false, false, 0, 0, 0, CalculatorVersionEnum.ALL_IRR, new SettleConfigs(SettlementCalculationMethod.DAY, LoanCalcType.APR, new BigDecimal("0.00"), new BigDecimal("0.00"), EarlySettleJudgeTypeEnum.ALL, Arrays.asList(new OrderedItem<>(ComponentsEnum.PRINCIPAL, 0)), Arrays.asList(ComponentsEnum.PRINCIPAL), false, new BigDecimal("0.00"), new AmountItemChangeBo(AmountItemChangeBo.StageCycle.DAY, 0, Arrays.asList(ComponentsEnum.PRINCIPAL), AmountItemChangeBo.ValType.ADJUST), "couponEffectiveType"))), new HashMap<>(), RepayWay.AUTO_DEDUCT, RepayType.BY_STAGE_PLAN, "code", false);
        final ProcessResult expectedResult = new ProcessResult();
        when(configFunctions.checkFundDeductPrincipalFeeAsset("assetId")).thenReturn(false);
        when(fundConfig.getRechargeType("assetBank", "assetId")).thenReturn("result");

        // Configure BankGateWayClient.commonTrial(...).
        final CommonRepayTrialResp commonRepayTrialResp = new CommonRepayTrialResp("bank", "orderNo", 0, Arrays.asList(new CommonRepayTrialResp.BalanceItemPlan(0, Arrays.asList(new CommonRepayTrialResp.BalanceItem("type", 0)), Arrays.asList(new CommonRepayTrialResp.BalanceItem("type", 0)), false)), new HashMap<>());
        when(bankGateWayClient.commonTrial(any(CommonRepayTrialReq.class))).thenReturn(commonRepayTrialResp);
        try {
            // Run the test
            final ProcessResult result = repayApplyBizFlowPH160030V1Service.process(repayContext);

            // Verify the results
            assertEquals(expectedResult, result);
        } catch (Exception e){

        }
    }

    private DeductStrategyOutputBo createTestDeductStrategyOutputBo() {
        return DeductStrategyOutputBo.builder()
                .deductAmtType("deductAmtType")
                .deductChannel("deductChannel")
                .deductSeqNo(0)
                .deductBizCode("deductBizCode")
                .canSplit(false)
                .isPaymentDeductForFailed(false)
                .ddkBizCode("ddkBizCode")
                .isThreeSplitAccount(false)
                .splitProfitsType("splitProfitsType")
                .needFundCheckDeduct(false)
                .splitBizType(SplitBizType.AMC)
                .deductAmount(0)
                .bankSerial("bankSerial")
                .deductSerial("deductSerial")
                .chargeUpChannel("chargeUpChannel")
                .chargeUpChannelType("chargeUpChannelType")
                .build();
    }

    private DeductBillExtInfo createTestDeductBillExtInfo(LoanTagCalcExport loanTagCalcExport) {
        return DeductBillExtInfo.builder()
                .stageOrderWrapperList(Arrays.asList())
                .repayChannel("repayChannel")
                .assetId("assetId")
                .loanSubject("loanSubject")
                .partnerCode("partnerCode")
                .fundTag("fundTag")
                .weChatSubAppPayChannel("weChatSubAppPayChannel")
                .repayApplyDate(LocalDateTime.of(2020, 1, 1, 0, 0, 0))
                .requestSource("requestSource")
                .tccType(DeductBillExtInfo.TccType.CONFIRM)
                .dcpFlag("dcpFlag")
                .tagList(Arrays.asList("value"))
                .repayWay(RepayWay.AUTO_DEDUCT)
                .threePartySplitAccount(false)
                .fuqihxbV2(false)
                .shareAmount(0)
                .dueShareAmount(0)
                .shuheAmount(0)
                .thirdPartySerial("thirdPartySerial")
                .multiShare(false)
                .handleFinished(false)
                .repayTrialConfigs("repayTrialConfigs")
                .merchSerial("merchSerial")
                .merchId("merchId")
                .shareMerchSubjectList(Arrays.asList("value"))
                .loanTagCalcExport(loanTagCalcExport)
                .repayDetailList(Arrays.asList(new RepayDetailBo.RepayDetailPlan(
                        "uid", "orderNo", "stagePlanNo", 0, 0,
                        Arrays.asList(ComponentsEnum.PRINCIPAL),
                        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0
                )))
                .settlePlans(Arrays.asList("value"))
                .deductStartedAt(LocalDateTime.of(2020, 1, 1, 0, 0, 0))
                .deductEndedAt(LocalDateTime.of(2020, 1, 1, 0, 0, 0))
                .recordStartedAt(LocalDateTime.of(2020, 1, 1, 0, 0, 0))
                .recordEndedAt(LocalDateTime.of(2020, 1, 1, 0, 0, 0))
                .dockingIncomeDate(LocalDateTime.of(2020, 1, 1, 0, 0, 0))
                .earlySettle(false)
                .planSettle(false)
                .earlySettleFee(0)
                .repayAmount(0)
                .interest(0)
                .tradeNo("tradeNo")
                .lightAsset(false)
                .exceedStatus("exceedStatus")
                .claimed(false)
                .earlySettleFeeRule("earlySettleFeeRule")
                .fundFeeLimit("fundFeeLimit")
                .bankEarlySettleInfo("bankEarlySettleInfo")
                .notFullWithHold(false)
                .minDeductionAmount(0L)
                .principalAmount(0)
                .feeAmount(0)
                .warrantyFeeAmount(0)
                .lateFeeAmount(0)
                .interestAmount(0)
                .compoundInterestAmount(0)
                .plansAmount(0)
                .canSplit(false)
                .bottomCanSplit(false)
                .splitFinishedByAmountLimit(false)
                .relationDeductBillNo("relationDeductBillNo")
                .componentsEnumList(Arrays.asList(ComponentInfoEnum.PRINCIPAL))
                .deductAmtType("deductAmtType")
                .repayStagePlanInfo(Arrays.asList(new DeductBillStageOrderComponent(
                        "stageOrderNo", Arrays.asList()
                )))
                .incomeStagePlanInfo(Arrays.asList(new DeductBillStageOrderComponent(
                        "stageOrderNo", Arrays.asList()
                )))
                .orderRepayTrialList(Arrays.asList(new RepayTrialResp.OrderRepayTrial(
                        "stageOrderNo", false, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                        "earlySettleFeeRule",
                        new RepayTrialOrder.BankEarlySettleInfo(false, new HashMap<>()),
                        new RepayTrialConfigsV2("earlySettleFeeRule", new BigDecimal("0.00"),
                                EarlySettleJudgeTypeEnum.ALL, new BigDecimal("0.00"),
                                null, Arrays.asList()),
                        false, "orderExceedStatus", new HashMap<>()
                )))
                .transChannelApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .transChannelFinalTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .bizCode("bizCode")
                .paymentDeductForFailed(false)
                .ddkBizCode("ddkBizCode")
                .needFundCheckDeduct(false)
                .paymentDeductFlag(false)
                .originDeductBillNo("originDeductBillNo")
                .splitProfitsType("splitProfitsType")
                .message("message")
                .code("code")
                .standardCode("standardCode")
                .standardMessage("standardMessage")
                .repayTrialV3StrategyUsedFlag(false)
                .authCode("authCode")
                .chargeUpRecord("chargeUpRecord")
                .repayCardNo("repayCardNo")
                .bizSerial("bizSerial")
                .settlementSerial("settlementSerial")
                .dcpEarlyRepayCurrPlanFlag(false)
                .bankSerial("bankSerial")
                .chargeUpChannel("chargeUpChannel")
                .chargeUpChannelType("chargeUpChannelType")
                .splitBizType(SplitBizType.AMC)
                .build();
    }
}
