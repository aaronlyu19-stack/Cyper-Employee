package cn.caijiajia.accountingoperation.service.manualdeduct;

import cn.caijiajia.accountingoperation.base.BaseUnitTest;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.submit.ManualDeductSubmitTCJRProcess;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.req.OrderInfoQueryByUserReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.*;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductInfoQueryResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionHisQueryResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionSubmitResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionTrailResp;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.proxy.ChannelCoreProxy;
import cn.caijiajia.accountingoperation.proxy.LoanProxy;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.channelcore.entity.webvo.defaults.YzfWithHoldApplyResp;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.req.repay.RepayTrialReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.common.resp.repay.RepayTrialResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.standingbook.feignclient.AssetLabelFeignClient;
import cn.caijiajia.accountingoperation.service.AccountBillWorkShopService;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.ReqTypeEnum;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.CommonRuleElementObject;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.spy;

/**
 * @description: ManualDeductCommonService
 * @author: xiajiyun
 * @createDate: 2021-08-09 11:29 上午
 */
@Ignore
public class ManualDeductCommonServiceTest extends BaseUnitTest {

    @Autowired
    private ManualDeductSubmitTCJRProcess manualDeductSubmitTCJRProcess;
    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Autowired
    private LoanProxy loanProxy;

    @Mock
    private LoanRpcService loanRpcService;

    @Mock
    private LoanFeignClientProxy loanFeignClientProxy;

    @Mock
    private PersonasFeignClientProxy personasFeignClientProxy;

    @Mock
    private AssetLabelFeignClient assetLabelFeignClient;

    @Mock
    private ChannelCoreProxy channelCoreProxy;

    @Mock
    private AccountBillWorkShopService accountBillWorkShopService;

    private void mock() {
        // 订单信息
        String orderInfo = "{\"ordersInfoList\":[{\"planInfoList\":[{\"stagePlanNo\":\"CH2021032410000690600\",\"exceedStatus\":\"M1\",\"fee\":416,\"interest\":0,\"lateFee\":0,\"lendStatus\":\"LENDING\",\"principal\":8162,\"repaidAt\":null,\"repaymentDate\":1619193600000,\"amount\":8578,\"stageNo\":1,\"leftPrincipal\":6562,\"leftFee\":416,\"leftInterest\":0,\"leftLateFee\":0,\"leftAmount\":6978,\"prepaymentFee\":0,\"leftPrepaymentFee\":0,\"warrantyFee\":0,\"leftWarrantyFee\":0,\"compoundInterest\":null,\"leftCompoundInterest\":null,\"compensateStatus\":\"NOT_COMPENSATED\",\"compensateDate\":null,\"deductType\":\"MANUAL_PARTIAL_DEDUCT\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"processTagType\":null,\"processTagTime\":null,\"processTagContent\":null,\"handleTagType\":null,\"handleTagTime\":null,\"handleTagContent\":null,\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"workOrderFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"paidAmount\":1600,\"paidPrincipal\":1600,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidWarrantyFee\":0,\"paidPrepaymentFee\":0,\"paidCompound\":0,\"schdTotRebatePrinAmt\":0,\"leftRebatePrinAmt\":0,\"rebatedPrinAmt\":0,\"schdTotRebateInterestAmt\":0,\"leftRebateInterestAmt\":0,\"rebatedInterestAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"leftRebateGuarFeeAmt\":0,\"rebatedGuarFeeAmt\":0,\"schdTotRebateAmt\":0,\"leftRebateAmt\":0,\"rebatedAmt\":0},{\"stagePlanNo\":\"CH2021032410000690601\",\"exceedStatus\":\"M0\",\"fee\":348,\"interest\":0,\"lateFee\":0,\"lendStatus\":\"LENDING\",\"principal\":8230,\"repaidAt\":null,\"repaymentDate\":1621785600000,\"amount\":8578,\"stageNo\":2,\"leftPrincipal\":8230,\"leftFee\":348,\"leftInterest\":0,\"leftLateFee\":0,\"leftAmount\":8578,\"prepaymentFee\":0,\"leftPrepaymentFee\":0,\"warrantyFee\":0,\"leftWarrantyFee\":0,\"compoundInterest\":null,\"leftCompoundInterest\":null,\"compensateStatus\":\"NOT_COMPENSATED\",\"compensateDate\":null,\"deductType\":null,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"processTagType\":null,\"processTagTime\":null,\"processTagContent\":null,\"handleTagType\":null,\"handleTagTime\":null,\"handleTagContent\":null,\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"workOrderFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"paidAmount\":0,\"paidPrincipal\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidWarrantyFee\":0,\"paidPrepaymentFee\":0,\"paidCompound\":0,\"schdTotRebatePrinAmt\":0,\"leftRebatePrinAmt\":0,\"rebatedPrinAmt\":0,\"schdTotRebateInterestAmt\":0,\"leftRebateInterestAmt\":0,\"rebatedInterestAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"leftRebateGuarFeeAmt\":0,\"rebatedGuarFeeAmt\":0,\"schdTotRebateAmt\":0,\"leftRebateAmt\":0,\"rebatedAmt\":0},{\"stagePlanNo\":\"CH2021032410000690602\",\"exceedStatus\":\"M0\",\"fee\":280,\"interest\":0,\"lateFee\":0,\"lendStatus\":\"LENDING\",\"principal\":8298,\"repaidAt\":null,\"repaymentDate\":1624464000000,\"amount\":8578,\"stageNo\":3,\"leftPrincipal\":8298,\"leftFee\":280,\"leftInterest\":0,\"leftLateFee\":0,\"leftAmount\":8578,\"prepaymentFee\":0,\"leftPrepaymentFee\":0,\"warrantyFee\":0,\"leftWarrantyFee\":0,\"compoundInterest\":null,\"leftCompoundInterest\":null,\"compensateStatus\":\"NOT_COMPENSATED\",\"compensateDate\":null,\"deductType\":null,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"processTagType\":null,\"processTagTime\":null,\"processTagContent\":null,\"handleTagType\":null,\"handleTagTime\":null,\"handleTagContent\":null,\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"workOrderFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"paidAmount\":0,\"paidPrincipal\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidWarrantyFee\":0,\"paidPrepaymentFee\":0,\"paidCompound\":0,\"schdTotRebatePrinAmt\":0,\"leftRebatePrinAmt\":0,\"rebatedPrinAmt\":0,\"schdTotRebateInterestAmt\":0,\"leftRebateInterestAmt\":0,\"rebatedInterestAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"leftRebateGuarFeeAmt\":0,\"rebatedGuarFeeAmt\":0,\"schdTotRebateAmt\":0,\"leftRebateAmt\":0,\"rebatedAmt\":0},{\"stagePlanNo\":\"CH2021032410000690603\",\"exceedStatus\":\"M0\",\"fee\":211,\"interest\":0,\"lateFee\":0,\"lendStatus\":\"LENDING\",\"principal\":8367,\"repaidAt\":null,\"repaymentDate\":1627056000000,\"amount\":8578,\"stageNo\":4,\"leftPrincipal\":8367,\"leftFee\":211,\"leftInterest\":0,\"leftLateFee\":0,\"leftAmount\":8578,\"prepaymentFee\":0,\"leftPrepaymentFee\":0,\"warrantyFee\":0,\"leftWarrantyFee\":0,\"compoundInterest\":null,\"leftCompoundInterest\":null,\"compensateStatus\":\"NOT_COMPENSATED\",\"compensateDate\":null,\"deductType\":null,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"processTagType\":null,\"processTagTime\":null,\"processTagContent\":null,\"handleTagType\":null,\"handleTagTime\":null,\"handleTagContent\":null,\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"workOrderFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"paidAmount\":0,\"paidPrincipal\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidWarrantyFee\":0,\"paidPrepaymentFee\":0,\"paidCompound\":0,\"schdTotRebatePrinAmt\":0,\"leftRebatePrinAmt\":0,\"rebatedPrinAmt\":0,\"schdTotRebateInterestAmt\":0,\"leftRebateInterestAmt\":0,\"rebatedInterestAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"leftRebateGuarFeeAmt\":0,\"rebatedGuarFeeAmt\":0,\"schdTotRebateAmt\":0,\"leftRebateAmt\":0,\"rebatedAmt\":0},{\"stagePlanNo\":\"CH2021032410000690604\",\"exceedStatus\":\"M0\",\"fee\":141,\"interest\":0,\"lateFee\":0,\"lendStatus\":\"LENDING\",\"principal\":8437,\"repaidAt\":null,\"repaymentDate\":1629734400000,\"amount\":8578,\"stageNo\":5,\"leftPrincipal\":8437,\"leftFee\":141,\"leftInterest\":0,\"leftLateFee\":0,\"leftAmount\":8578,\"prepaymentFee\":0,\"leftPrepaymentFee\":0,\"warrantyFee\":0,\"leftWarrantyFee\":0,\"compoundInterest\":null,\"leftCompoundInterest\":null,\"compensateStatus\":\"NOT_COMPENSATED\",\"compensateDate\":null,\"deductType\":null,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"processTagType\":null,\"processTagTime\":null,\"processTagContent\":null,\"handleTagType\":null,\"handleTagTime\":null,\"handleTagContent\":null,\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"workOrderFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"paidAmount\":0,\"paidPrincipal\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidWarrantyFee\":0,\"paidPrepaymentFee\":0,\"paidCompound\":0,\"schdTotRebatePrinAmt\":0,\"leftRebatePrinAmt\":0,\"rebatedPrinAmt\":0,\"schdTotRebateInterestAmt\":0,\"leftRebateInterestAmt\":0,\"rebatedInterestAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"leftRebateGuarFeeAmt\":0,\"rebatedGuarFeeAmt\":0,\"schdTotRebateAmt\":0,\"leftRebateAmt\":0,\"rebatedAmt\":0},{\"stagePlanNo\":\"CH2021032410000690605\",\"exceedStatus\":\"M0\",\"fee\":71,\"interest\":0,\"lateFee\":0,\"lendStatus\":\"LENDING\",\"principal\":8506,\"repaidAt\":null,\"repaymentDate\":1632412800000,\"amount\":8577,\"stageNo\":6,\"leftPrincipal\":8506,\"leftFee\":71,\"leftInterest\":0,\"leftLateFee\":0,\"leftAmount\":8577,\"prepaymentFee\":0,\"leftPrepaymentFee\":0,\"warrantyFee\":0,\"leftWarrantyFee\":0,\"compoundInterest\":null,\"leftCompoundInterest\":null,\"compensateStatus\":\"NOT_COMPENSATED\",\"compensateDate\":null,\"deductType\":null,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"processTagType\":null,\"processTagTime\":null,\"processTagContent\":null,\"handleTagType\":null,\"handleTagTime\":null,\"handleTagContent\":null,\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"workOrderFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"paidAmount\":0,\"paidPrincipal\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidWarrantyFee\":0,\"paidPrepaymentFee\":0,\"paidCompound\":0,\"schdTotRebatePrinAmt\":0,\"leftRebatePrinAmt\":0,\"rebatedPrinAmt\":0,\"schdTotRebateInterestAmt\":0,\"leftRebateInterestAmt\":0,\"rebatedInterestAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"leftRebateGuarFeeAmt\":0,\"rebatedGuarFeeAmt\":0,\"schdTotRebateAmt\":0,\"leftRebateAmt\":0,\"rebatedAmt\":0}],\"accountNo\":\"01316159983604\",\"bank\":\"SHTRUST\",\"assetId\":\"SHTRUST_1\",\"businessType\":\"CASH\",\"exceedDay\":103,\"exceedStatus\":\"M4\",\"cutDayExceedStatus\":\"M1\",\"feeRate\":0.00832500,\"annualFeeRate\":9.99000000,\"capitalIRR\":0.35990000,\"originAnnualFeeRate\":9.99000000,\"orderType\":null,\"snapshot\":{\"productId\":4,\"groupId\":5,\"firstStageExtraFee\":null,\"calcFeeMethod\":\"EQUAL_PRINCIPAL_AND_FEE\",\"hasFirstStageExtraFee\":null,\"useRequestFeeRate\":null,\"merchantFee\":null},\"interestRate\":0.00098600,\"lateFeeRate\":null,\"lendCardId\":\"74e6e725-5f72-4438-b1d0-73e749cfd1c6\",\"lendStatus\":\"EXCEED\",\"cusOrderNo\":\"316159983613O55847\",\"orderNo\":\"CH202103241000069\",\"principal\":50000,\"stage\":6,\"uid\":\"ee7c3e9d-7381-4f17-ad07-6a39635b54cf\",\"channel\":\"HNB\",\"firstInterestDate\":1616515200000,\"settleDate\":null,\"soldTo\":null,\"soldTime\":null,\"product\":null,\"calcFeeMethod\":\"EQUAL_PRINCIPAL_AND_FEE\",\"earlySettleReduceAmount\":null,\"refundAmount\":null,\"refundedAmount\":null,\"compensateRefundedAmount\":null,\"orderAmount\":51467,\"orderFee\":1467,\"orderInterest\":0,\"orderWarrantyFee\":0,\"orderLateFee\":0,\"orderLeftPrincipal\":48400,\"orderLeftAmount\":49867,\"orderLeftFee\":1467,\"orderLeftInterest\":0,\"orderLeftWarrantyFee\":0,\"orderLeftLateFee\":0,\"aheadRepayDayReduceFeeType\":null,\"createdAt\":1616571425000,\"lendFundCode\":null,\"coupon\":null,\"lpr\":null,\"interestAprRate\":0.058677592203336,\"upperLimitOfRate\":null,\"calculatorVersion\":\"ALL_IRR\",\"lendConfigs\":null,\"settleConfigs\":null,\"penaltyConfigs\":null,\"productGroupCd\":\"CASH_GROUP\",\"productCd\":\"CASH\"}]}";
        StageOrdersResp stageOrdersResp = JSONObject.parseObject(orderInfo, StageOrdersResp.class);
        doReturn(stageOrdersResp).when(loanRpcService).getOrdersInfo(any(StageOrdersReq.class));
        loanProxy.setLoanRpcService(loanRpcService);

        // 试算的还款信息
        String repayInfoTrial = "{\"totalAmount\":49867,\"repayAmount\":49867,\"originTotalPrincipal\":48400,\"originTotalFee\":1467,\"originTotalWarrantyFee\":0,\"originTotalLateFee\":0,\"originTotalInterest\":0,\"originTotalEarlySettleFee\":null,\"totalPrincipal\":48400,\"totalFee\":1467,\"totalWarrantyFee\":0,\"totalLateFee\":0,\"totalInterest\":0,\"totalEarlySettleFee\":0,\"reduceTotalFee\":0,\"reduceTotalWarrantyFee\":0,\"planRepayTrialList\":[{\"uid\":\"ee7c3e9d-7381-4f17-ad07-6a39635b54cf\",\"stageOrderNo\":\"CH202103241000069\",\"bank\":\"SHTRUST\",\"stagePlanNo\":\"CH2021032410000690600\",\"stageNo\":1,\"status\":\"LENDING\",\"exceedStatus\":\"M1\",\"totalAmount\":6978,\"amount\":6978,\"originPrincipal\":6562,\"originFee\":416,\"originWarrantyFee\":0,\"originLateFee\":0,\"originInterest\":0,\"originEarlySettleFee\":0,\"principal\":6562,\"fee\":416,\"warrantyFee\":0,\"lateFee\":0,\"interest\":0,\"earlySettleFee\":0,\"calcEarlySettlePrincipal\":null,\"merchantFee\":null,\"planAdjustInfoBo\":null},{\"uid\":\"ee7c3e9d-7381-4f17-ad07-6a39635b54cf\",\"stageOrderNo\":\"CH202103241000069\",\"bank\":\"SHTRUST\",\"stagePlanNo\":\"CH2021032410000690601\",\"stageNo\":2,\"status\":\"LENDING\",\"exceedStatus\":\"M0\",\"totalAmount\":8578,\"amount\":8578,\"originPrincipal\":8230,\"originFee\":348,\"originWarrantyFee\":0,\"originLateFee\":0,\"originInterest\":0,\"originEarlySettleFee\":0,\"principal\":8230,\"fee\":348,\"warrantyFee\":0,\"lateFee\":0,\"interest\":0,\"earlySettleFee\":0,\"calcEarlySettlePrincipal\":null,\"merchantFee\":null,\"planAdjustInfoBo\":null},{\"uid\":\"ee7c3e9d-7381-4f17-ad07-6a39635b54cf\",\"stageOrderNo\":\"CH202103241000069\",\"bank\":\"SHTRUST\",\"stagePlanNo\":\"CH2021032410000690602\",\"stageNo\":3,\"status\":\"LENDING\",\"exceedStatus\":\"M0\",\"totalAmount\":8578,\"amount\":8578,\"originPrincipal\":8298,\"originFee\":280,\"originWarrantyFee\":0,\"originLateFee\":0,\"originInterest\":0,\"originEarlySettleFee\":0,\"principal\":8298,\"fee\":280,\"warrantyFee\":0,\"lateFee\":0,\"interest\":0,\"earlySettleFee\":0,\"calcEarlySettlePrincipal\":null,\"merchantFee\":null,\"planAdjustInfoBo\":null},{\"uid\":\"ee7c3e9d-7381-4f17-ad07-6a39635b54cf\",\"stageOrderNo\":\"CH202103241000069\",\"bank\":\"SHTRUST\",\"stagePlanNo\":\"CH2021032410000690603\",\"stageNo\":4,\"status\":\"LENDING\",\"exceedStatus\":\"M0\",\"totalAmount\":8578,\"amount\":8578,\"originPrincipal\":8367,\"originFee\":211,\"originWarrantyFee\":0,\"originLateFee\":0,\"originInterest\":0,\"originEarlySettleFee\":0,\"principal\":8367,\"fee\":211,\"warrantyFee\":0,\"lateFee\":0,\"interest\":0,\"earlySettleFee\":0,\"calcEarlySettlePrincipal\":null,\"merchantFee\":null,\"planAdjustInfoBo\":null},{\"uid\":\"ee7c3e9d-7381-4f17-ad07-6a39635b54cf\",\"stageOrderNo\":\"CH202103241000069\",\"bank\":\"SHTRUST\",\"stagePlanNo\":\"CH2021032410000690604\",\"stageNo\":5,\"status\":\"LENDING\",\"exceedStatus\":\"M0\",\"totalAmount\":8578,\"amount\":8578,\"originPrincipal\":8437,\"originFee\":141,\"originWarrantyFee\":0,\"originLateFee\":0,\"originInterest\":0,\"originEarlySettleFee\":0,\"principal\":8437,\"fee\":141,\"warrantyFee\":0,\"lateFee\":0,\"interest\":0,\"earlySettleFee\":0,\"calcEarlySettlePrincipal\":null,\"merchantFee\":null,\"planAdjustInfoBo\":null},{\"uid\":\"ee7c3e9d-7381-4f17-ad07-6a39635b54cf\",\"stageOrderNo\":\"CH202103241000069\",\"bank\":\"SHTRUST\",\"stagePlanNo\":\"CH2021032410000690605\",\"stageNo\":6,\"status\":\"LENDING\",\"exceedStatus\":\"M0\",\"totalAmount\":8577,\"amount\":8577,\"originPrincipal\":8506,\"originFee\":71,\"originWarrantyFee\":0,\"originLateFee\":0,\"originInterest\":0,\"originEarlySettleFee\":0,\"principal\":8506,\"fee\":71,\"warrantyFee\":0,\"lateFee\":0,\"interest\":0,\"earlySettleFee\":0,\"calcEarlySettlePrincipal\":null,\"merchantFee\":null,\"planAdjustInfoBo\":null}]}";
        RepayTrialResp repayTrialResp = JSONObject.parseObject(repayInfoTrial, RepayTrialResp.class);
        doReturn(repayTrialResp).when(loanFeignClientProxy).repayInfoTrial(any(RepayTrialReq.class));
        loanProxy.setLoanFeignClientProxy(loanFeignClientProxy);

        // 客户信息
        String customerStr = "{\"customerNo\":\"013161599836\",\"identificationNo\":\"341021198512120530\",\"mobile\":\"13706720479\",\"name\":\"乔美玲\",\"uid\":\"ee7c3e9d-7381-4f17-ad07-6a39635b54cf\"}";
        CustomerInfoRes customerInfoRes = JSONObject.parseObject(customerStr, CustomerInfoRes.class);
        doReturn(customerInfoRes).when(personasFeignClientProxy).find(any(OrderInfoQueryByUserReq.class));
        manualDeductCommonService.setPersonasFeignClientProxy(personasFeignClientProxy);

        // 获取标
//        String assetLabelStr = "{\"hasMore\":false,\"page\":1,\"pageCount\":1,\"pageSize\":20,\"recordCount\":1,\"records\":[{\"assetBank\":\"ZBANK\",\"assetId\":\"ZBANK\",\"id\":62,\"labelAttribute\":{\"assignee\":\"assignee-03\",\"buyBackAmount\":1213,\"considerationRatio\":60,\"projectName\":\"projectName33\"},\"obtainedLabel\":\"TRANSFER\",\"obtainedLabelAt\":1576252800000,\"orderNo\":\"BT20191128000086\",\"ownedLabel\":\"111\",\"ownedLabelAt\":1576252800000,\"stageNo\":1}]}";
//        PagingResult pagingResult = JSONObject.parseObject(assetLabelStr, PagingResult.class);
//        doReturn(pagingResult).when(assetLabelFeignClient).queryAssetLabelList(any(QueryAssetLabelListReq.class));
//        manualDeductCommonService.setAssetLabelFeignClient(assetLabelFeignClient);
    }

    /**
     * 人工扣款查询
     */
    @Test
    public void manualOrderQuery() {
        mock();
        String str = "{\"orderNo\":\"CH202103241000069\",\"deductTag\":\"A\"}";
        ManualDeductInfoQueryReq manualDeductInfoQueryReq = JSONObject.parseObject(str, ManualDeductInfoQueryReq.class);
        ManualDeductInfoQueryResp manualDeductInfoQueryResp = manualDeductCommonService.manualOrderQuery(manualDeductInfoQueryReq);
        System.out.println("结果" + JSON.toJSON(manualDeductInfoQueryResp));
    }

    /**
     * 人工扣款试算
     */
    @Test
    public void manualDeductTrail(){
        mock();
        String str = "{\n" +
                "    \"trailDate\": \"2022-06-28\",\n" +
                "    \"uid\": \"ee7c3e9d-7381-4f17-ad07-6a39635b54cf\",\n" +
                "    \"trailOrderInfoList\": [\n" +
                "        {\n" +
                "            \"orderNo\": \"CH202103241000069\",\n" +
                "            \"stagePlanNo\": \"CH2021032410000690601\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"orderNo\": \"CH202103241000069\",\n" +
                "            \"stagePlanNo\": \"CH2021032410000690602\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"orderNo\": \"CH202103241000069\",\n" +
                "            \"stagePlanNo\": \"CH2021032410000690603\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"orderNo\": \"CH202103241000069\",\n" +
                "            \"stagePlanNo\": \"CH2021032410000690604\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"orderNo\": \"CH202103241000069\",\n" +
                "            \"stagePlanNo\": \"CH2021032410000690605\"\n" +
                "        }\n" +
                "    ],\n" +
                "    \"deductTag\": \"A\",\n" +
                "    \"operator\": \"wangzhicheng\"\n" +
                "}";
        ManualDeductionTrailReq manualDeductionTrailReq = JSONObject.parseObject(str,ManualDeductionTrailReq.class);
        ManualDeductionTrailResp manualDeductionTrailResp = manualDeductCommonService.manualDeductTrail(manualDeductionTrailReq);
        System.out.println("结果"+JSON.toJSON(manualDeductionTrailResp));
    }

    /**
     * 人工扣款试算提交
     */
    @Test
    public void manualDeductSubmit(){
        mock();
        ManualDeductionSubmitReq submitReq = new ManualDeductionSubmitReq();
        ManualDeductionSubmitInput manualDeductionSubmitInput = new ManualDeductionSubmitInput();

        submitReq.setUid("ee7c3e9d-7381-4f17-ad07-6a39635b54cf");
        submitReq.setDeductTag("A");
        submitReq.setDeductCardId("2701792e-36d2-4974-bf05-1a2ea0aafba4");
        submitReq.setDeductAmount(43025);
        submitReq.setIsRequired("N");
        submitReq.setCardNumberBeEmpty("N");
        List<TrailOrderInfo> trailOrderInfoList = new ArrayList<>();

        TrailOrderInfo trailOrderInfo1 = new TrailOrderInfo();
        trailOrderInfo1.setOrderNo("CH202103241000069");
        trailOrderInfo1.setStagePlanNo("CH2021032410000690601");

        TrailOrderInfo trailOrderInfo2 = new TrailOrderInfo();
        trailOrderInfo2.setOrderNo("CH202103241000069");
        trailOrderInfo2.setStagePlanNo("CH2021032410000690602");

        TrailOrderInfo trailOrderInfo3 = new TrailOrderInfo();
        trailOrderInfo3.setOrderNo("CH202103241000069");
        trailOrderInfo3.setStagePlanNo("CH2021032410000690603");

        TrailOrderInfo trailOrderInfo4 = new TrailOrderInfo();
        trailOrderInfo4.setOrderNo("CH202103241000069");
        trailOrderInfo4.setStagePlanNo("CH2021032410000690604");

        TrailOrderInfo trailOrderInfo5 = new TrailOrderInfo();
        trailOrderInfo5.setOrderNo("CH202103241000069");
        trailOrderInfo5.setStagePlanNo("CH2021032410000690605");

        trailOrderInfoList.add(trailOrderInfo1);
        trailOrderInfoList.add(trailOrderInfo2);
        trailOrderInfoList.add(trailOrderInfo3);
        trailOrderInfoList.add(trailOrderInfo4);
        trailOrderInfoList.add(trailOrderInfo5);

        submitReq.setTrailOrderInfoList(trailOrderInfoList);
        manualDeductionSubmitInput.setManualDeductionSubmitReq(submitReq);
        manualDeductionSubmitInput.setBatch(false);
        manualDeductionSubmitInput.setBatchNo("");
        ManualDeductionSubmitResp manualDeductionSubmitResp = manualDeductCommonService.manualDeductSubmit(manualDeductionSubmitInput);
        System.out.println("结果"+JSON.toJSON(manualDeductionSubmitResp));
    }


    /**
     * 人工扣扣-历史查询
     */
    @Test
    public void manualDeductHistory(){
        mock();
        String str = "{\"uid\":\"ee7c3e9d-7381-4f17-ad07-6a39635b54cf\",\"currentPage\":1,\"pageSize\":70}";
        ManualDeductionHisQueryReq manualDeductionHisQueryReq = JSONObject.parseObject(str, ManualDeductionHisQueryReq.class);
        ManualDeductionHisQueryResp manualDeductionHisQueryResp = manualDeductCommonService.manualDeductHistory(manualDeductionHisQueryReq);
        System.out.println(JSON.toJSONString(manualDeductionHisQueryResp));
    }


    private void mockManualDeductSubmitTCJRProcess(String orderNo){
        YzfWithHoldApplyResp yzfWithHoldApplyResp = new YzfWithHoldApplyResp();
        yzfWithHoldApplyResp.setOrderNo(orderNo);
        yzfWithHoldApplyResp.setDeductSeqNo("mock111");
        yzfWithHoldApplyResp.setResult("S");
        yzfWithHoldApplyResp.setReasonCode("成功mock222");
        yzfWithHoldApplyResp.setReasonMsg("成功mock333");
        doReturn(yzfWithHoldApplyResp).when(channelCoreProxy).withHoldApply(any(String.class), any(String.class));
        manualDeductCommonService.setChannelCoreProxy(channelCoreProxy);
    }

    /**
     * 处理甜橙提交流程
     */
    @Test
    public void manualDeductSubmitTCJRProcess(){
        String orderNo = "CH202103241000069";
        mockManualDeductSubmitTCJRProcess(orderNo);

        ManualDeductContext manualDeductContext = new ManualDeductContext();
        manualDeductContext.setSceneCode("test");
        manualDeductContext.setDeductNo("Test001");
        manualDeductContext.setBatchNo(UUID.randomUUID().toString());
        ManualDeductionSubmitReq submitReq = new ManualDeductionSubmitReq();
        submitReq.setUid("a7e1c959-01f9-49cf-b27e-ec10465a22f3");
        submitReq.setDeductAmount(101);
        submitReq.setDeductCardId("63fc2199-8aa4-4a9c-b2af-0484b7a80cf7");
        submitReq.setDeductTag("A");
        submitReq.setOperator("test");
        submitReq.setIsRequired("Y");
        List<TrailOrderInfo> trailOrderInfoList = new ArrayList<>();
        // 要还的订单
        TrailOrderInfo trailOrderInfo = new TrailOrderInfo();
        trailOrderInfo.setOrderNo(orderNo);
        trailOrderInfo.setStagePlanNo("CH2021032410000690600");
        trailOrderInfoList.add(trailOrderInfo);
        submitReq.setTrailOrderInfoList(trailOrderInfoList);
        manualDeductContext.setSubmitReq(submitReq);
        manualDeductSubmitTCJRProcess.process(null, manualDeductContext);
    }
    @Test
    public void checkManualDeductTimeTest() {
        manualDeductCommonService.checkManualDeductTime(null);
    }

    /**
     * 测试getManualDeductAmount - operator为空的场景
     */
    @Test
    public void testGetManualDeductAmount_WhenOperatorIsNull() {
        // 测试 null
        Integer result = manualDeductCommonService.getManualDeductAmount(null);
        Assert.assertEquals(Constants.MANUAL_DEDUCT_MIN_AMOUNT, result);

        // 测试空字符串
        result = manualDeductCommonService.getManualDeductAmount("");
        Assert.assertEquals(Constants.MANUAL_DEDUCT_MIN_AMOUNT, result);

        // 测试空白字符串
        result = manualDeductCommonService.getManualDeductAmount("   ");
        Assert.assertEquals(Constants.MANUAL_DEDUCT_MIN_AMOUNT, result);
    }

    /**
     * 测试getManualDeductAmount - 通用规则为null的场景
     */
    @Test
    public void testGetManualDeductAmount_WhenCommonRuleIsNull() {
        // Mock accountBillWorkShopService 返回 null
        when(accountBillWorkShopService.queryCommonRule()).thenReturn(null);
        ReflectionTestUtils.setField(manualDeductCommonService, "accountBillWorkShopService", accountBillWorkShopService);

        Integer result = manualDeductCommonService.getManualDeductAmount("testOperator");

        Assert.assertEquals(Constants.MANUAL_DEDUCT_MIN_AMOUNT, result);
    }

    /**
     * 测试getManualDeductAmount - manualDeductAmounts列表为空的场景
     */
    @Test
    public void testGetManualDeductAmount_WhenManualDeductAmountsIsEmpty() {
        // 创建 CommonRuleElementObject，但 manualDeductAmounts 为 null
        CommonRuleElementObject commonRule = new CommonRuleElementObject();
        commonRule.setManualDeductAmounts(null);

        when(accountBillWorkShopService.queryCommonRule()).thenReturn(commonRule);
        ReflectionTestUtils.setField(manualDeductCommonService, "accountBillWorkShopService", accountBillWorkShopService);

        Integer result = manualDeductCommonService.getManualDeductAmount("testOperator");

        Assert.assertEquals(Constants.MANUAL_DEDUCT_MIN_AMOUNT, result);

        // 测试列表为空的情况
        commonRule.setManualDeductAmounts(new ArrayList<>());
        result = manualDeductCommonService.getManualDeductAmount("testOperator");

        Assert.assertEquals(Constants.MANUAL_DEDUCT_MIN_AMOUNT, result);
    }

    /**
     * 测试getManualDeductAmount - 找到匹配的部门配置的场景
     */
    @Test
    public void testGetManualDeductAmount_WhenFoundMatchingDepartment() {
        // 创建测试数据
        CommonRuleElementObject commonRule = new CommonRuleElementObject();

        // 使用JSON序列化创建部门配置
        String amountsJson = "[\n" +
                "    {\"key\":\"账务车间\",\"minDeductAmount\":2000},\n" +
                "    {\"key\":\"运营部\",\"minDeductAmount\":5000}\n" +
                "]";
        List<CommonRuleElementObject.ManualDeductAmount> amounts = JSON.parseArray(amountsJson, CommonRuleElementObject.ManualDeductAmount.class);
        commonRule.setManualDeductAmounts(amounts);

        // Mock accountBillWorkShopService
        when(accountBillWorkShopService.queryCommonRule()).thenReturn(commonRule);
        ReflectionTestUtils.setField(manualDeductCommonService, "accountBillWorkShopService", accountBillWorkShopService);

        // 使用 Spy 来 Mock getUserOrgV2byOperator 方法
        ManualDeductCommonService spyService = spy(manualDeductCommonService);
        ReflectionTestUtils.setField(spyService, "accountBillWorkShopService", accountBillWorkShopService);
        doReturn("账务车间").when(spyService).getUserOrgV2byOperator(any(ReqTypeEnum.class), eq("testOperator"));

        Integer result = spyService.getManualDeductAmount("testOperator");

        Assert.assertEquals(Integer.valueOf(2000), result);
    }

    /**
     * 测试getManualDeductAmount - 找不到匹配的部门配置的场景
     */
    @Test
    public void testGetManualDeductAmount_WhenNotFoundMatchingDepartment() {
        // 创建测试数据
        CommonRuleElementObject commonRule = new CommonRuleElementObject();

        // 使用JSON序列化创建部门配置
        String amountsJson = "[{\"key\":\"账务车间\",\"minDeductAmount\":2000}]";
        List<CommonRuleElementObject.ManualDeductAmount> amounts = JSON.parseArray(amountsJson, CommonRuleElementObject.ManualDeductAmount.class);
        commonRule.setManualDeductAmounts(amounts);

        when(accountBillWorkShopService.queryCommonRule()).thenReturn(commonRule);
        ReflectionTestUtils.setField(manualDeductCommonService, "accountBillWorkShopService", accountBillWorkShopService);

        // Mock getUserOrgV2byOperator 返回一个不存在的部门名称
        ManualDeductCommonService spyService = spy(manualDeductCommonService);
        ReflectionTestUtils.setField(spyService, "accountBillWorkShopService", accountBillWorkShopService);
        doReturn("不存在的部门").when(spyService).getUserOrgV2byOperator(any(ReqTypeEnum.class), eq("testOperator"));

        Integer result = spyService.getManualDeductAmount("testOperator");

        Assert.assertEquals(Constants.MANUAL_DEDUCT_MIN_AMOUNT, result);
    }

    /**
     * 测试getManualDeductAmount - 找到配置但minDeductAmount为null的场景
     */
    @Test
    public void testGetManualDeductAmount_WhenMinDeductAmountIsNull() {
        // 创建测试数据
        CommonRuleElementObject commonRule = new CommonRuleElementObject();

        // 使用JSON序列化创建部门配置，minDeductAmount 为 null
        String amountsJson = "[{\"key\":\"账务车间\",\"minDeductAmount\":null}]";
        List<CommonRuleElementObject.ManualDeductAmount> amounts = JSON.parseArray(amountsJson, CommonRuleElementObject.ManualDeductAmount.class);
        commonRule.setManualDeductAmounts(amounts);

        when(accountBillWorkShopService.queryCommonRule()).thenReturn(commonRule);
        ReflectionTestUtils.setField(manualDeductCommonService, "accountBillWorkShopService", accountBillWorkShopService);

        ManualDeductCommonService spyService = spy(manualDeductCommonService);
        ReflectionTestUtils.setField(spyService, "accountBillWorkShopService", accountBillWorkShopService);
        doReturn("账务车间").when(spyService).getUserOrgV2byOperator(any(ReqTypeEnum.class), eq("testOperator"));

        Integer result = spyService.getManualDeductAmount("testOperator");

        Assert.assertEquals(Constants.MANUAL_DEDUCT_MIN_AMOUNT, result);
    }

    /**
     * 测试getManualDeductAmount - 测试多个部门配置中选择正确配置的场景
     */
    @Test
    public void testGetManualDeductAmount_WhenMultipleDepartments() {
        // 创建测试数据
        CommonRuleElementObject commonRule = new CommonRuleElementObject();

        // 使用JSON序列化创建多个部门配置
        String amountsJson = "[\n" +
                "    {\"key\":\"账务车间\",\"minDeductAmount\":2000},\n" +
                "    {\"key\":\"运营部\",\"minDeductAmount\":5000},\n" +
                "    {\"key\":\"风控部\",\"minDeductAmount\":3000}\n" +
                "]";
        List<CommonRuleElementObject.ManualDeductAmount> amounts = JSON.parseArray(amountsJson, CommonRuleElementObject.ManualDeductAmount.class);
        commonRule.setManualDeductAmounts(amounts);

        when(accountBillWorkShopService.queryCommonRule()).thenReturn(commonRule);
        ReflectionTestUtils.setField(manualDeductCommonService, "accountBillWorkShopService", accountBillWorkShopService);

        // 测试选择运营部
        ManualDeductCommonService spyService = spy(manualDeductCommonService);
        ReflectionTestUtils.setField(spyService, "accountBillWorkShopService", accountBillWorkShopService);
        doReturn("运营部").when(spyService).getUserOrgV2byOperator(any(ReqTypeEnum.class), eq("operator1"));

        Integer result = spyService.getManualDeductAmount("operator1");

        Assert.assertEquals(Integer.valueOf(5000), result);

        // 测试选择风控部
        ManualDeductCommonService spyService2 = spy(manualDeductCommonService);
        ReflectionTestUtils.setField(spyService2, "accountBillWorkShopService", accountBillWorkShopService);
        doReturn("风控部").when(spyService2).getUserOrgV2byOperator(any(ReqTypeEnum.class), eq("operator2"));

        result = spyService2.getManualDeductAmount("operator2");

        Assert.assertEquals(Integer.valueOf(3000), result);
    }

    /**
     * 测试getManualDeductAmount - 测试边界值的场景
     */
    @Test
    public void testGetManualDeductAmount_WithBoundaryValues() {
        // 创建测试数据
        CommonRuleElementObject commonRule = new CommonRuleElementObject();

        // 使用JSON序列化创建测试数据
        String amountsJson = "[\n" +
                "    {\"key\":\"最小值部门\",\"minDeductAmount\":1},\n" +
                "    {\"key\":\"最大值部门\",\"minDeductAmount\":" + Integer.MAX_VALUE + "}\n" +
                "]";
        List<CommonRuleElementObject.ManualDeductAmount> amounts = JSON.parseArray(amountsJson, CommonRuleElementObject.ManualDeductAmount.class);
        commonRule.setManualDeductAmounts(amounts);

        when(accountBillWorkShopService.queryCommonRule()).thenReturn(commonRule);
        ReflectionTestUtils.setField(manualDeductCommonService, "accountBillWorkShopService", accountBillWorkShopService);

        // 测试最小值
        ManualDeductCommonService spyService1 = spy(manualDeductCommonService);
        ReflectionTestUtils.setField(spyService1, "accountBillWorkShopService", accountBillWorkShopService);
        doReturn("最小值部门").when(spyService1).getUserOrgV2byOperator(any(ReqTypeEnum.class), eq("operator1"));

        Integer result = spyService1.getManualDeductAmount("operator1");

        Assert.assertEquals(Integer.valueOf(1), result);

        // 测试最大值
        ManualDeductCommonService spyService2 = spy(manualDeductCommonService);
        ReflectionTestUtils.setField(spyService2, "accountBillWorkShopService", accountBillWorkShopService);
        doReturn("最大值部门").when(spyService2).getUserOrgV2byOperator(any(ReqTypeEnum.class), eq("operator2"));

        result = spyService2.getManualDeductAmount("operator2");

        Assert.assertEquals(Integer.valueOf(Integer.MAX_VALUE), result);
    }
}
