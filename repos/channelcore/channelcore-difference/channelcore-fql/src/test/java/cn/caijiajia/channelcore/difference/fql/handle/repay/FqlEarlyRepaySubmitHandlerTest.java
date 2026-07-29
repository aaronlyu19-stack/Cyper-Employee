package cn.caijiajia.channelcore.difference.fql.handle.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepaySubmitHandlerService;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.repay.FqlEarlyRepaySubmitRequest;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.service.common.card.impl.CardBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/13 17:24
 */
public class FqlEarlyRepaySubmitHandlerTest {

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private LendBasicServiceImpl lendBasicService;

    @Mock
    private LoanDelegator loanDelegator;

    @Mock
    private CardBasicServiceImpl cardBasicService;

    @Mock
    private RepaySubmitHandlerService repaySubmitHandlerService;

    @InjectMocks
    private FqlEarlyRepaySubmitHandler fqlEarlyRepaySubmitHandler;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void verifyParameter() {
    }

    @Test
    public void handle() {
        // Mock input
        FqlEarlyRepaySubmitRequest request = new FqlEarlyRepaySubmitRequest();
        request.setRepayList("AS2023030211855251200");

        // Mock configuration
        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setRepayConfig(new RepayConfig());
        channelConfig.getRepayConfig().setCanPrepay(0);
        Mockito.when(configsUtil.fetchChannelConfigV1(Mockito.anyString())).thenReturn(channelConfig);

        List<LendOrder> lendOrderList = Lists.newArrayList();
        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo("AS202303021185525");
        lendOrderList.add(lendOrder);

        Mockito.when(lendBasicService.queryUnPayOffOrdersByCuidAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(lendOrderList);

        String ordersResp = "{\"ordersInfoList\":[{\"accountNo\":\"011919566382204\",\"annualFeeRate\":35.99000000,\"assetId\":\"FMBANK_ZSPH_36\",\"bank\":\"FMBANK\",\"businessType\":\"API_ASSET\",\"calcFeeMethod\":\"EQUAL_PRINCIPAL_AND_FEE\",\"calculatorVersion\":\"ALL_IRR\",\"capitalIRR\":0.23990000,\"channel\":\"VIVO\",\"couponWarrantyFeeDownAmount\":0,\"createdAt\":1677754657000,\"cusOrderNo\":\"19195663833268162\",\"cutDayExceedStatus\":\"M0\",\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02999167,\"firstInterestDate\":1677686400000,\"interestAprRate\":0.205485056452824,\"interestRate\":0.00098600,\"lendCardId\":\"bee60172-3d01-4617-8b84-fa98ec86b09f\",\"lendConfigs\":{\"realAnnualFeeRate\":0.359927293823636,\"realFundRate\":0.239930845858468},\"lendStatus\":\"LENDING\",\"orderAmount\":192881,\"orderFee\":21548,\"orderInterest\":0,\"orderLateFee\":0,\"orderLeftAmount\":48224,\"orderLeftFee\":1754,\"orderLeftInterest\":0,\"orderLeftLateFee\":0,\"orderLeftPrincipal\":43633,\"orderLeftWarrantyFee\":2837,\"orderNo\":\"AS202303021185525\",\"orderWarrantyFee\":11333,\"originAnnualFeeRate\":35.99000000,\"originalOrderWarrantyFee\":11333,\"planInfoList\":[{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":16073,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"AUTO_DEDUCT\",\"exceedStatus\":\"M0\",\"fee\":3199,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":16073,\"paidCompound\":0,\"paidFee\":3199,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":11930,\"paidWarrantyFee\":944,\"prepaymentFee\":0,\"principal\":11930,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaidAt\":1680394691000,\"repaymentDate\":1680364800000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":1,\"stagePlanNo\":\"AS2023030211855251200\",\"warrantyFee\":944,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":16073,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"AUTO_DEDUCT\",\"exceedStatus\":\"M0\",\"fee\":2961,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":16073,\"paidCompound\":0,\"paidFee\":2961,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":12168,\"paidWarrantyFee\":944,\"prepaymentFee\":0,\"principal\":12168,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaidAt\":1682986929000,\"repaymentDate\":1682956800000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":2,\"stagePlanNo\":\"AS2023030211855251201\",\"warrantyFee\":944,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":16073,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"AUTO_DEDUCT\",\"exceedStatus\":\"M0\",\"fee\":2718,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":16073,\"paidCompound\":0,\"paidFee\":2718,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":12411,\"paidWarrantyFee\":944,\"prepaymentFee\":0,\"principal\":12411,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaidAt\":1685663301000,\"repaymentDate\":1685635200000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":3,\"stagePlanNo\":\"AS2023030211855251202\",\"warrantyFee\":944,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":16073,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"AUTO_DEDUCT\",\"exceedStatus\":\"M0\",\"fee\":2469,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":16073,\"paidCompound\":0,\"paidFee\":2469,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":12660,\"paidWarrantyFee\":944,\"prepaymentFee\":0,\"principal\":12660,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaidAt\":1688256322000,\"repaymentDate\":1688227200000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":4,\"stagePlanNo\":\"AS2023030211855251203\",\"warrantyFee\":944,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":16073,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"AUTO_DEDUCT\",\"exceedStatus\":\"M0\",\"fee\":2216,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":16073,\"paidCompound\":0,\"paidFee\":2216,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":12913,\"paidWarrantyFee\":944,\"prepaymentFee\":0,\"principal\":12913,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaidAt\":1690932865000,\"repaymentDate\":1690905600000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":5,\"stagePlanNo\":\"AS2023030211855251204\",\"warrantyFee\":944,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":16073,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"AUTO_DEDUCT\",\"exceedStatus\":\"M0\",\"fee\":1958,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":16073,\"paidCompound\":0,\"paidFee\":1958,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":13171,\"paidWarrantyFee\":944,\"prepaymentFee\":0,\"principal\":13171,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaidAt\":1693616051000,\"repaymentDate\":1693584000000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":6,\"stagePlanNo\":\"AS2023030211855251205\",\"warrantyFee\":944,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":16073,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"AUTO_DEDUCT\",\"exceedStatus\":\"M0\",\"fee\":1695,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":16073,\"paidCompound\":0,\"paidFee\":1695,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":13434,\"paidWarrantyFee\":944,\"prepaymentFee\":0,\"principal\":13434,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaidAt\":1696204420000,\"repaymentDate\":1696176000000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":7,\"stagePlanNo\":\"AS2023030211855251206\",\"warrantyFee\":944,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":16073,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"AUTO_DEDUCT\",\"exceedStatus\":\"M0\",\"fee\":1426,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":16073,\"paidCompound\":0,\"paidFee\":1426,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":13703,\"paidWarrantyFee\":944,\"prepaymentFee\":0,\"principal\":13703,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaidAt\":1698885735000,\"repaymentDate\":1698854400000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":8,\"stagePlanNo\":\"AS2023030211855251207\",\"warrantyFee\":944,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":16073,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"AUTO_DEDUCT\",\"exceedStatus\":\"M0\",\"fee\":1152,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":16073,\"paidCompound\":0,\"paidFee\":1152,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":13977,\"paidWarrantyFee\":944,\"prepaymentFee\":0,\"principal\":13977,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaidAt\":1701476122000,\"repaymentDate\":1701446400000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":9,\"stagePlanNo\":\"AS2023030211855251208\",\"warrantyFee\":944,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":16073,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":873,\"interest\":0,\"lateFee\":0,\"leftAmount\":16073,\"leftFee\":873,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":14256,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":944,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":14256,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1704124800000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":10,\"stagePlanNo\":\"AS2023030211855251209\",\"warrantyFee\":944,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":16073,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":588,\"interest\":0,\"lateFee\":0,\"leftAmount\":16073,\"leftFee\":588,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":14541,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":944,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":14541,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1706803200000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":11,\"stagePlanNo\":\"AS2023030211855251210\",\"warrantyFee\":944,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":16078,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":293,\"interest\":0,\"lateFee\":0,\"leftAmount\":16078,\"leftFee\":293,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":14836,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":949,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":14836,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1709308800000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":12,\"stagePlanNo\":\"AS2023030211855251211\",\"warrantyFee\":949,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0}],\"principal\":160000,\"product\":\"API_ASSET_SELF\",\"productCd\":\"API_ASSET_SELF\",\"productGroupCd\":\"DEFAULT_ORDER_GROUP\",\"settleConfigs\":{\"couponEffectiveType\":\"\"},\"snapshot\":{\"calcFeeMethod\":\"EQUAL_PRINCIPAL_AND_FEE\"},\"stage\":12,\"uid\":\"bcbd4fc1-21a7-40b0-a501-9f4180c0a070\"}]}";
        StageOrdersResp stageOrdersResp = JSON.parseObject(ordersResp, StageOrdersResp.class);
        stageOrdersResp.getOrdersInfoList().get(0).getPlanInfoList().get(0).setLendStatus(StagePlanStatus.LENDING.name());
        Mockito.when(loanDelegator.getOrdersInfo(Mockito.anyString(), Mockito.anyList(), Mockito.anyList(), Mockito.anyBoolean()))
                .thenReturn(stageOrdersResp);

        BindCard bindCard = new BindCard();
        // set properties of bindCard

        Mockito.when(cardBasicService.queryByCuidAndChannelAndSerial(Mockito.anyString(), Mockito.anyString(), Mockito.anyString())).thenReturn(bindCard);

        // Mock handle method
        RepaySubmitRequest repaySubmitRequest = RepaySubmitRequest.builder()
                .userId(request.getOpenId())
                .thirdOrderNo("111111")
                .repaymentId(request.getFqlTransId())
                .repayFrom(RepayWay.MANUAL_REPAY)
                .cardNo(bindCard.getBankCardNo())
                .mobile(bindCard.getMobile())
                .userName(bindCard.getName())
                .certificateNo(bindCard.getIdNo())
                .periodNos("all")
                .extInfo(JSON.toJSONString(request))
                .build();
        Mockito.when(repaySubmitHandlerService.handle(repaySubmitRequest)).thenReturn(DefaultResponseBody.builder().result(RespChannelCoreCode.STATUS_P.getCode()).build());

        // Execute the method to test
        DefaultResponseBody response = fqlEarlyRepaySubmitHandler.handle(request);


    }

    @Test
    public void convertToDo() {
    }

    @Test
    public void convertToDto() {
    }
}