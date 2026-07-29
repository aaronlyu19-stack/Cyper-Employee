package cn.caijiajia.channelcore.test.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.jingdong.conver.lend.JingdongLendQueryConvert;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongOutDTO;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Date;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class JingdongLendQueryConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private JingdongLendQueryConvert jingdongLendQueryConvert;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private ICreditQueryService creditQueryService;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        LendOrder lendOrder=new LendOrder();
        lendOrder.setAmount(100000L);
        when(lendBasicService, "queryBySerialAndChannel", any(), any()).thenReturn(lendOrder);
        when(creditQueryService, "creditQuery", any(),any()).thenReturn(new QueryCreditResponse() {
        });
        HttpReqContextLocal.getArgs().put("serviceDataOrder",lendOrder);
        jingdongLendQueryConvert.convertorToRequest(JSONObject.parseObject("{\n" +
                "    \"userId\":\"b3acbbf927054284beefba31a0f0eb51\",\n" +
                "    \"applyNo\":\"1220714450350840\",\n" +
                "    \"paymentNo\":\"21220718460074247\",\n" +
                "    \"paymentAmount\":\"5000000\",\n" +
                "    \"paymentTime\":\"20220718171256\",\n" +
                "    \"loanPeriod\":\"12\",\n" +
                "    \"productId\":\"1917980058\"\n" +
                "}"));

        LendQueryResponse lendQueryResponse = new LendQueryResponse();
        lendQueryResponse.setResult("F");
        jingdongLendQueryConvert.convertToDto(lendQueryResponse);

        //公共异常处理
        ServiceException serviceException = new ServiceException();
        serviceException.setErrorCode("aaa");
        jingdongLendQueryConvert.exceptionConvert(serviceException);
        jingdongLendQueryConvert.exceptionConvert(new BizException());
        jingdongLendQueryConvert.exceptionConvert(new TerminationException(JingdongOutDTO.builder()
                .build()));

    }

    public void test1() throws Exception {
        HttpReqContextLocal.creation();
        LendOrder lendOrder=new LendOrder();
        lendOrder.setAmount(100000L);
        lendOrder.setCreatedAt(new Date());
        lendOrder.setLentTime(new Date());
        when(lendBasicService, "queryBySerialAndChannel", any(), any()).thenReturn(lendOrder);
        when(creditQueryService, "creditQuery", any(),any()).thenReturn(new QueryCreditResponse() {
        });
        when(configsUtil, "getChannelParam", any()).thenReturn(new JSONObject() {
        });
        HttpReqContextLocal.getArgs().put("serviceDataOrder",lendOrder);
        jingdongLendQueryConvert.convertorToRequest(JSONObject.parseObject("{\n" +
                "    \"userId\":\"b3acbbf927054284beefba31a0f0eb51\",\n" +
                "    \"applyNo\":\"1220714450350840\",\n" +
                "    \"paymentNo\":\"21220718460074247\",\n" +
                "    \"paymentAmount\":\"5000000\",\n" +
                "    \"paymentTime\":\"20220718171256\",\n" +
                "    \"loanPeriod\":\"12\",\n" +
                "    \"productId\":\"1917980058\"\n" +
                "}"));

        LendQueryResponse lendQueryResponse = new LendQueryResponse();
        lendQueryResponse.setResult("S");
        OrdersInfo ordersInfo = JSON.parseObject("{\"accountNo\":\"0131624796392213\",\"annualFeeRate\":26.99000000,\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"businessType\":\"API_ASSET\",\"calcFeeMethod\":\"EQUAL_PRINCIPAL_AND_FEE\",\"calculatorVersion\":\"ALL_IRR\",\"capitalIRR\":0.05360000,\"channel\":\"SKZX\",\"couponWarrantyFeeDownAmount\":0,\"createdAt\":1672891504000,\"cusOrderNo\":\"316247963931543326\",\"cutDayExceedStatus\":\"M0\",\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02249167,\"firstInterestDate\":1672848000000,\"interestAprRate\":0.152150268335064,\"interestRate\":0.00065500,\"lendCardId\":\"c5eac112-d471-4359-97ed-11f3a0cb2b02\",\"lendConfigs\":{\"realAnnualFeeRate\":0.269908576560569},\"lendStatus\":\"LENDING\",\"orderAmount\":115216,\"orderFee\":15216,\"orderInterest\":0,\"orderLateFee\":0,\"orderLeftAmount\":86413,\"orderLeftFee\":8968,\"orderLeftInterest\":0,\"orderLeftLateFee\":0,\"orderLeftPrincipal\":77445,\"orderLeftWarrantyFee\":0,\"orderNo\":\"AS202301051000010\",\"orderWarrantyFee\":0,\"originAnnualFeeRate\":26.99000000,\"originalOrderWarrantyFee\":0,\"planInfoList\":[{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2249,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":9601,\"paidCompound\":0,\"paidFee\":2249,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":7352,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":7352,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaidAt\":1672382939000,\"repaymentDate\":1675526400000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":1,\"stagePlanNo\":\"AS2023010510000101200\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2084,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":9601,\"paidCompound\":0,\"paidFee\":2084,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":7517,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":7517,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaidAt\":1672382847000,\"repaymentDate\":1677945600000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":2,\"stagePlanNo\":\"AS2023010510000101201\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":1915,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":9601,\"paidCompound\":0,\"paidFee\":1915,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":7686,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":7686,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaidAt\":1672384743000,\"repaymentDate\":1680624000000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":3,\"stagePlanNo\":\"AS2023010510000101202\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":1742,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1742,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":7859,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":7859,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1683216000000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":4,\"stagePlanNo\":\"AS2023010510000101203\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":1565,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1565,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8036,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":8036,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1685894400000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":5,\"stagePlanNo\":\"AS2023010510000101204\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":1384,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1384,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8217,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":8217,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1688486400000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":6,\"stagePlanNo\":\"AS2023010510000101205\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":1200,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1200,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8401,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":8401,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1691164800000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":7,\"stagePlanNo\":\"AS2023010510000101206\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":1011,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1011,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8590,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":8590,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1693843200000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":8,\"stagePlanNo\":\"AS2023010510000101207\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":817,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":817,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8784,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":8784,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1696435200000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":9,\"stagePlanNo\":\"AS2023010510000101208\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":620,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":620,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8981,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":8981,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1699113600000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":10,\"stagePlanNo\":\"AS2023010510000101209\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":418,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":418,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9183,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":9183,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1701705600000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":11,\"stagePlanNo\":\"AS2023010510000101210\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9605,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":211,\"interest\":0,\"lateFee\":0,\"leftAmount\":9605,\"leftFee\":211,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9394,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":9394,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1704384000000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":12,\"stagePlanNo\":\"AS2023010510000101211\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0}],\"principal\":100000,\"product\":\"API_ASSET_SELF\",\"productCd\":\"API_ASSET_SELF\",\"productGroupCd\":\"DEFAULT_ORDER_GROUP\",\"settleConfigs\":{\"couponEffectiveType\":\"\"},\"snapshot\":{\"calcFeeMethod\":\"EQUAL_PRINCIPAL_AND_FEE\"},\"stage\":12,\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\"}",OrdersInfo.class);
        HttpReqContextLocal.getArgs().put("serviceData",ordersInfo);
        jingdongLendQueryConvert.convertToDto(lendQueryResponse);

        //公共异常处理
        ServiceException serviceException = new ServiceException();
        serviceException.setErrorCode("aaa");
        jingdongLendQueryConvert.exceptionConvert(serviceException);
        jingdongLendQueryConvert.exceptionConvert(new BizException());
        jingdongLendQueryConvert.exceptionConvert(new TerminationException(JingdongOutDTO.builder()
                .build()));

    }


}
