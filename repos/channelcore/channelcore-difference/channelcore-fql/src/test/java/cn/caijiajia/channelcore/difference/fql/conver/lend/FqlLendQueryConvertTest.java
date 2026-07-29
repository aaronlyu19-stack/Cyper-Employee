package cn.caijiajia.channelcore.difference.fql.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.lend.FqlLendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/2/9 15:44
 */
public class FqlLendQueryConvertTest {

    @InjectMocks
    private FqlLendQueryConvert convertor;

    @Mock
    private ILendBasicService lendBasicService;

    @Mock
    private BindCardWrapMapper bindCardWrapMapper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        BindCard bindCard = new BindCard();
        bindCard.setBankName("hhhhh");
        Mockito.when(bindCardWrapMapper.queryByCuidAndChannelAndCardNo(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(bindCard);
    }

    @Test
    public void test() {

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.AQY.getChannel());

        Mockito.when(lendBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString())).thenAnswer(invocationOnMock -> new LendOrder());

        FqlLendQueryRequest fqlLendQueryRequest = new FqlLendQueryRequest();
        fqlLendQueryRequest.setOpenId("111111");
        fqlLendQueryRequest.setFqlOrderId("11111");

        LendQueryRequest lendQueryRequest = (LendQueryRequest) convertor.convertorToRequest(JSON.toJSONString(fqlLendQueryRequest));
        System.out.println(JSON.toJSONString(lendQueryRequest));

        LendQueryResponse lendQueryResponse = JSON.parseObject("{\"result\":\"S\",\"resultTime\":1676532727000,\"thirdOrderNo\":\"123456789555666\",\"userId\":\"2211327134266081285555112144\"}",LendQueryResponse.class);

        HttpReqContextLocal.get().getArguments().put("serviceData", JSON.parseObject("{\"accountNo\":\"0131624805362214\",\"annualFeeRate\":21.99000000,\"assetId\":\"HTBANK\",\"bank\":\"HTBANK\",\"businessType\":\"API_ASSET\",\"calcFeeMethod\":\"EQUAL_PRINCIPAL_AND_FEE\",\"calculatorVersion\":\"ALL_IRR\",\"capitalIRR\":0.06600000,\"channel\":\"AQY\",\"couponWarrantyFeeDownAmount\":0,\"createdAt\":1676532725000,\"cusOrderNo\":\"316248053632G55818\",\"cutDayExceedStatus\":\"M0\",\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.01832500,\"firstInterestDate\":1676476800000,\"interestAprRate\":0.147487326928368,\"interestRate\":0.00098600,\"lendCardId\":\"2fe1dc22-846e-490b-87ad-03934d9e593c\",\"lendConfigs\":{\"realAnnualFeeRate\":0.216264756161889},\"lendStatus\":\"LENDING\",\"orderAmount\":103627,\"orderFee\":3627,\"orderInterest\":0,\"orderLateFee\":0,\"orderLeftAmount\":103627,\"orderLeftFee\":3627,\"orderLeftInterest\":0,\"orderLeftLateFee\":0,\"orderLeftPrincipal\":100000,\"orderLeftWarrantyFee\":0,\"orderNo\":\"AS202302161000016\",\"orderWarrantyFee\":0,\"originAnnualFeeRate\":21.99000000,\"originalOrderWarrantyFee\":0,\"planInfoList\":[{\"aheadRepayDayFeeDownAmount\":61,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":34501,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":1772,\"interest\":0,\"lateFee\":0,\"leftAmount\":34501,\"leftFee\":1772,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":32729,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":32729,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1676476800000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":1,\"stagePlanNo\":\"AS2023021610000160300\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":61,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":34562,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":1233,\"interest\":0,\"lateFee\":0,\"leftAmount\":34562,\"leftFee\":1233,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":33329,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":33329,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1681574400000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":2,\"stagePlanNo\":\"AS2023021610000160301\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":34564,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":622,\"interest\":0,\"lateFee\":0,\"leftAmount\":34564,\"leftFee\":622,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":33942,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":33942,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1684166400000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":3,\"stagePlanNo\":\"AS2023021610000160302\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0}],\"principal\":100000,\"product\":\"API_ASSET_SELF\",\"productCd\":\"API_ASSET_SELF\",\"productGroupCd\":\"DEFAULT_ORDER_GROUP\",\"settleConfigs\":{\"couponEffectiveType\":\"\"},\"snapshot\":{\"calcFeeMethod\":\"EQUAL_PRINCIPAL_AND_FEE\"},\"stage\":3,\"uid\":\"a09f9d99-9e3e-4aaf-bbad-2397fe6da76a\"}",OrdersInfo.class));
        HttpReqContextLocal.get().getArguments().put("serviceDataOrder", JSON.parseObject("{\"amount\":100000,\"bankCardNo\":\"6214850120603637\",\"channel\":\"AQY\",\"createdAt\":1676529735000,\"cuid\":\"2211327134266081285555112144\",\"id\":2266,\"lendDate\":1676476800000,\"lentTime\":1676532727000,\"loanStatus\":\"LEND_SUCCESS\",\"message\":\"已放款\",\"orderNo\":\"AS202302161000016\",\"purpose\":\"装修\",\"serial\":\"123456789555666\",\"stage\":3,\"uid\":\"a09f9d99-9e3e-4aaf-bbad-2397fe6da76a\",\"updatedAt\":1676532727000}",LendOrder.class));

        Response response = convertor.convertToDto(lendQueryResponse);
        System.out.println(JSON.toJSONString(response));

        //公共异常处理
        response = convertor.exceptionConvert(new ServiceException());
        System.out.println(JSON.toJSONString(response));

        response = convertor.exceptionConvert(new BizException());
        System.out.println(JSON.toJSONString(response));

    }
}