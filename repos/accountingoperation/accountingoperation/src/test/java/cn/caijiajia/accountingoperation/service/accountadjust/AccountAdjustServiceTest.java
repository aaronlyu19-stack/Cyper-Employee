package cn.caijiajia.accountingoperation.service.accountadjust;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.bo.adjust.AccountAdjustWorkOrderExtBO;
import cn.caijiajia.accountingoperation.common.bo.AccountAdjustBo;
import cn.caijiajia.accountingoperation.common.constants.ConfirmScenceEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderLockEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.adjust.AdjustExceedEnum;
import cn.caijiajia.accountingoperation.common.constants.adjust.RequestTypeEnum;
import cn.caijiajia.accountingoperation.common.dto.AccountAdjustPlanInfoDto;
import cn.caijiajia.accountingoperation.common.req.accountadjust.AccountAdjustWorkOrderReq;
import cn.caijiajia.accountingoperation.common.req.accountadjust.customer.StartWorkOrderReq;
import cn.caijiajia.accountingoperation.domain.AccountAdjustWorkOrder;
import cn.caijiajia.feecalculator.common.bo.config.AmountItemChangeBo;
import cn.caijiajia.feecalculator.common.bo.config.LendConfigs;
import cn.caijiajia.feecalculator.common.bo.config.PenaltyConfigs;
import cn.caijiajia.feecalculator.common.bo.config.SettleConfigs;
import cn.caijiajia.feecalculator.common.constant.*;
import cn.caijiajia.loan.common.Coupon;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.AheadRepayDayReduceFeeType;
import cn.caijiajia.loan.common.constants.CouponTypeEnum;
import cn.caijiajia.loan.common.constants.OrderTypeEnum;
import cn.caijiajia.loan.common.req.order.AccountAdjustOrderReq;
import cn.caijiajia.loan.common.resp.order.StageOrderSnapshotResp;
import cn.caijiajia.productconfig.common.bo.OrderedItem;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.assertEquals;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2022-04-20 3:26 下午
 */
@Ignore
public class AccountAdjustServiceTest extends BaseTest {

    @Autowired
    private AccountAdjustService accountAdjustService;
    @Autowired
    private AccountAdjustWorkOrderRepository accountAdjustWorkOrderRepository;

    /**
     * 调账结清，推送到资金组
     */
    @Ignore
    @Test
    public void adjustSettleSendBankgateway(){
        AccountAdjustWorkOrder order = accountAdjustWorkOrderRepository.queryWorkOrderRecoredByWorkOrderNo("xxx");
        AccountAdjustOrderReq accountAdjustOrderReq = new AccountAdjustOrderReq();
        accountAdjustOrderReq.setOrderNo(order.getOrderNo());// CH202204151000018
        accountAdjustOrderReq.setAdjustSerial(UUID.randomUUID().toString());
        AccountAdjustWorkOrder accountAdjustWorkOrder = accountAdjustWorkOrderRepository.queryWorkOrderRecoredByWorkOrderNo(order.getWorkOrderNo());
        accountAdjustService.adjustSettleSendBankgateway("", "", accountAdjustWorkOrder, null);
    }

    @Test
    public void testStartWorkOrder() {
        // Setup
        final AccountAdjustWorkOrderReq workOrderReq = new AccountAdjustWorkOrderReq("stageOrderNo", "adjustDirection", "adjustDimension", "adjustType", "adjustReason", 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "description", Arrays.asList("value"), Arrays.asList(new AccountAdjustPlanInfoDto("stagePlanNo", "exceedStatus", "obtainedLabel", Arrays.asList(new AccountAdjustPlanInfoDto.AdjustComponentInfo(ComponentsEnum.PRINCIPAL, 0, 0, 0, "showColor", 0)))), 1);

        // Run the test
        accountAdjustService.startWorkOrder(workOrderReq);

    }

    @Test
    public void testBuildAccountAdjustFeeAccountInfos1() {
        // Setup
        final LoanInfoNewItemFeign loanInfoNewItemFeign = new LoanInfoNewItemFeign();
        loanInfoNewItemFeign.setUid("uid");
        loanInfoNewItemFeign.setBillNo("billNo");
        loanInfoNewItemFeign.setCusOrderNo("cusOrderNo");
        loanInfoNewItemFeign.setExBizOrderId("exBizOrderId");
        loanInfoNewItemFeign.setProductCd("productCd");
        loanInfoNewItemFeign.setProductName("productName");
        loanInfoNewItemFeign.setProductSubCd("productSubCd");
        loanInfoNewItemFeign.setBank("bank");
        loanInfoNewItemFeign.setLendFundCode("lendFundCode");
        loanInfoNewItemFeign.setAssetId("assetId");
        final List<LoanInfoNewItemFeign> ordersInfos = Arrays.asList(loanInfoNewItemFeign);
        final List<AccountAdjustBo.AccountAdjustTransLogInfo> accountAdjustTransLogInfos = Arrays.asList(new AccountAdjustBo.AccountAdjustTransLogInfo("workOrderNo", "uid", "accountNo", "stageOrderNo", "stagePlanNo", "feeDirection", "interestDirection", "lateFeeDirection", "principalDirection", "warrantyFeeDirection", "amcFeeDirection", WorkOrderLockEnum.DOING, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "extend", 0));
        final List<AccountAdjustBo.AccountAdjustFeeAccountInfo> expectedResult = Arrays.asList(new AccountAdjustBo.AccountAdjustFeeAccountInfo("uid", "accountNo", "stageOrderNo", "stagePlanNo", "bankName", 0, 0, 0, 0, 0, 0, 0, "extend"));

        // Run the test
        final List<AccountAdjustBo.AccountAdjustFeeAccountInfo> result = accountAdjustService.buildAccountAdjustFeeAccountInfos(ordersInfos, accountAdjustTransLogInfos);

        // Verify the results
        Assert.assertNotNull(result);
    }

    @Test
    public void testBuildAccountAdjustBoByCustomer() {
        // Setup
        final StartWorkOrderReq.AccountAdjustTrial accountAdjustTrial = new StartWorkOrderReq.AccountAdjustTrial();
        accountAdjustTrial.setOrderNo("orderNo");
        accountAdjustTrial.setFeeTotal(0);
        accountAdjustTrial.setMaxAdjustAmount(0);
        accountAdjustTrial.setAdjustAmount(0);
        accountAdjustTrial.setTotalLeftFee(0);
        accountAdjustTrial.setTotalLeftInterest(0);
        accountAdjustTrial.setTotalLeftLateFee(0);
        accountAdjustTrial.setTotalLeftWarrantyFee(0);
        accountAdjustTrial.setTotalLeftEarlySettle(0);
        accountAdjustTrial.setTotalLeftAmcFee(0);
        final StartWorkOrderReq startWorkOrderReq = new StartWorkOrderReq(RequestTypeEnum.O, 0L, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, AdjustExceedEnum.O, 0, DirectionEnum.DOWN, "adjustType", "adjustReason", 0, "description", Arrays.asList("value"), "annexSource", 1, Arrays.asList(accountAdjustTrial), "bizSerial", "operator", "realOperator");
        final TnqBillRespFeignV2 byUidBillsV2 = new TnqBillRespFeignV2();
        byUidBillsV2.setLoanCount(0L);
        final LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = new LoanInfoNewItemFeignV2();
        loanInfoNewItemFeignV2.setUid("uid");
        loanInfoNewItemFeignV2.setBillNo("billNo");
        loanInfoNewItemFeignV2.setCusOrderNo("cusOrderNo");
        loanInfoNewItemFeignV2.setExBizOrderId("exBizOrderId");
        loanInfoNewItemFeignV2.setProductGroupCd("productGroupCd");
        loanInfoNewItemFeignV2.setProductCd("productCd");
        loanInfoNewItemFeignV2.setProductName("productName");
        loanInfoNewItemFeignV2.setProductSubCd("productSubCd");
        loanInfoNewItemFeignV2.setBank("bank");
        loanInfoNewItemFeignV2.setLendFundCode("lendFundCode");
        byUidBillsV2.setLoanList(Arrays.asList(loanInfoNewItemFeignV2));

        final AccountAdjustWorkOrderExtBO accountAdjustWorkOrderExtBO = new AccountAdjustWorkOrderExtBO(0, 1, "adjustDimension", "adjustSource", "uid", ConfirmScenceEnum.FPN_CONFIRM);
        final AccountAdjustBo expectedResult = new AccountAdjustBo(new AccountAdjustBo.AccountAdjustWorkOrderInfo("workOrderNo", "bizSerial", "taskNo", "reason", "orderReason", "stageOrderNo", "stagePlanNo", "operator", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "auditor", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "rejectReason", WorkOrderStatusEnum.PENDING, "message", "extend", 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "adjustDirection", 0, 1, "adjustDimension", "adjustSource", "systemSource", "uid", "realOperator", "busiType", "busiExtend"), Arrays.asList(new AccountAdjustBo.AccountAdjustFeeAccountInfo("uid", "accountNo", "stageOrderNo", "stagePlanNo", "bankName", 0, 0, 0, 0, 0, 0, 0, "extend")), Arrays.asList(new AccountAdjustBo.AccountAdjustTransLogInfo("workOrderNo", "uid", "accountNo", "stageOrderNo", "stagePlanNo", "feeDirection", "interestDirection", "lateFeeDirection", "principalDirection", "warrantyFeeDirection", "amcFeeDirection", WorkOrderLockEnum.DOING, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "extend", 0)), ConfirmScenceEnum.FPN_CONFIRM, "orderNo", "stagePlanNo", "taskId", "phoneNumber", WorkOrderTypeEnum.OFFLINE_REPAY_RESERVE, "description", 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, new OrdersInfo(Arrays.asList(new OrdersInfo.PlanInfo("stagePlanNo", "exceedStatus", 0, 0, 0, "lendStatus", 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "compensateStatus", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "deductType", 0, 0, "processTagType", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "processTagContent", "handleTagType", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "handleTagContent", 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "soldPayoff", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0, 0, 0, 0, 0, 0, 1, 0)), "accountNo", "bank", "assetId", "businessType", 1, "exceedStatus", "cutDayExceedStatus", new BigDecimal("0.00"), new BigDecimal("0.00"), new BigDecimal("0.00"), new BigDecimal("0.00"), OrderTypeEnum.NORMAL, new StageOrderSnapshotResp(0, 0, 0, "calcFeeMethod", "hasFirstStageExtraFee", "useRequestFeeRate", 0), new BigDecimal("0.00"), new BigDecimal("0.00"), "lendCardId", "lendStatus", "cusOrderNo", "orderNo", 0, 0, "uid", "channel", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "soldTo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "product", "calcFeeMethod", 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, AheadRepayDayReduceFeeType.SYSTEM, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "lendFundCode", new Coupon(CouponTypeEnum.NONE, 0, "couponId", "useConditions"), new BigDecimal("0.00"), new BigDecimal("0.00"), new BigDecimal("0.00"), CalculatorVersionEnum.ALL_IRR, new LendConfigs(), new SettleConfigs(SettlementCalculationMethod.DAY, LoanCalcType.APR, new BigDecimal("0.00"), new BigDecimal("0.00"), EarlySettleJudgeTypeEnum.ALL, Arrays.asList(new OrderedItem<>(ComponentsEnum.PRINCIPAL, 0)), Arrays.asList(ComponentsEnum.PRINCIPAL), false, new BigDecimal("0.00"), new AmountItemChangeBo(AmountItemChangeBo.StageCycle.DAY, 0, Arrays.asList(ComponentsEnum.PRINCIPAL), AmountItemChangeBo.ValType.ADJUST), "couponEffectiveType"), new PenaltyConfigs(new BigDecimal("0.00"), "penaltyComponents", new AmountItemChangeBo(AmountItemChangeBo.StageCycle.DAY, 0, Arrays.asList(ComponentsEnum.PRINCIPAL), AmountItemChangeBo.ValType.ADJUST)), "productGroupCd", "productCd", 0, 0, "isLending", "negotiateStatus", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), Arrays.asList(new OrdersInfo.NegotiatePlanInfo(0, "termStatus", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0, 0, 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "payFlag")), "whetherAmc", "amcCompany", 0, 0));

        // Run the test
        final AccountAdjustBo result = accountAdjustService.buildAccountAdjustBoByCustomer(startWorkOrderReq, byUidBillsV2, 0, accountAdjustWorkOrderExtBO);

        // Verify the results
        Assert.assertNotNull(result);
    }
}
