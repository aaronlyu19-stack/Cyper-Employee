package cn.caijiajia.channelcore.difference.ppd.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.repay.PPdRepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayBasicServiceImpl;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2023/12/11 10:49
 */
public class PPdRepayPlanConvertTest {

    @InjectMocks
    private PPdRepayPlanConvert convert;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ICardBasicService cardBasicService;
    @Mock
    private RepayBasicServiceImpl repayBasicServiceImpl;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(PPdSystemConstant.RouteName_Code);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, PPdSystemConstant.RouteName_Code);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, PPdSystemConstant.RouteName_Code);

        UserApply userApply = new UserApply();
        userApply.setSerial(String.valueOf(123));
        userApply.setStatus(CreditStatusEnum.ACCEPTED.name());

        Mockito.when(userApplyWrapMapper.getUserApplyBySerial(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(userApply);

        Mockito.when(userApplyWrapMapper.getUserApplyPassByCuid(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(userApply);

        Mockito.when(cardBasicService.queryByCuidAndChannelAndCardNo(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e->{
                    BindCard bindCard = new BindCard();
                    bindCard.setMobile("13344455566");
                    bindCard.setName("张三");
                    bindCard.setIdNo("1334445556611111111");
                    return bindCard;
                });

        Mockito.when(repayBasicServiceImpl.fundOrderByChannelAndOrderNoAndRepaySuc(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(Lists.newArrayList());

        OrderInfoResp orderInfoResp = JSON.parseObject("{\"accountNo\":\"0131624796392213\",\"annualFeeRate\":26.99000000,\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316247963931543326\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02249167,\"firstInterestDate\":1672848000000,\"interestRate\":0.00065500,\"lendCardId\":\"c5eac112-d471-4359-97ed-11f3a0cb2b02\",\"lendStatus\":\"LENDING\",\"lendTime\":1672891504000,\"orderNo\":\"AS202301051000010\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2249,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7352,\"repaidAt\":1672382939000,\"repaymentDate\":1675526400000,\"stageNo\":1,\"stagePlanNo\":\"AS2023010510000101200\",\"warrantyFee\":0},{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2084,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7517,\"repaidAt\":1672382847000,\"repaymentDate\":1677945600000,\"stageNo\":2,\"stagePlanNo\":\"AS2023010510000101201\",\"warrantyFee\":0},{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":1915,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7686,\"repaidAt\":1672384743000,\"repaymentDate\":1680624000000,\"stageNo\":3,\"stagePlanNo\":\"AS2023010510000101202\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1742,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1742,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":7859,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":7859,\"repaymentDate\":1683216000000,\"stageNo\":4,\"stagePlanNo\":\"AS2023010510000101203\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1565,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1565,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8036,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8036,\"repaymentDate\":1685894400000,\"stageNo\":5,\"stagePlanNo\":\"AS2023010510000101204\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1384,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1384,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8217,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8217,\"repaymentDate\":1688486400000,\"stageNo\":6,\"stagePlanNo\":\"AS2023010510000101205\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1200,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1200,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8401,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8401,\"repaymentDate\":1691164800000,\"stageNo\":7,\"stagePlanNo\":\"AS2023010510000101206\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1011,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1011,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8590,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8590,\"repaymentDate\":1693843200000,\"stageNo\":8,\"stagePlanNo\":\"AS2023010510000101207\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":817,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":817,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8784,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8784,\"repaymentDate\":1696435200000,\"stageNo\":9,\"stagePlanNo\":\"AS2023010510000101208\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":620,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":620,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8981,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8981,\"repaymentDate\":1699113600000,\"stageNo\":10,\"stagePlanNo\":\"AS2023010510000101209\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":418,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":418,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9183,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9183,\"repaymentDate\":1701705600000,\"stageNo\":11,\"stagePlanNo\":\"AS2023010510000101210\",\"warrantyFee\":0},{\"amount\":9605,\"exceedStatus\":\"M0\",\"fee\":211,\"interest\":0,\"lateFee\":0,\"leftAmount\":9605,\"leftFee\":211,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9394,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9394,\"repaymentDate\":1704384000000,\"stageNo\":12,\"stagePlanNo\":\"AS2023010510000101211\",\"warrantyFee\":0}],\"principal\":100000,\"totalStage\":12,\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\"}", OrderInfoResp.class);
        HttpReqContextLocal.get().refreshArgument("serviceData", orderInfoResp);

        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("1111");
        lendOrder.setOrderNo("22222");
        lendOrder.setCreatedAt(new Date());
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        lendOrder.setStage(3);
        lendOrder.setAmount(10000L);
        lendOrder.setLendDate(new Date());

        HttpReqContextLocal.get().refreshArgument("serviceDataOrder", lendOrder);
    }

    @Test
    public void convertorToRequest() {

        PPdRepayPlanRequest ppdRepayPlanRequest = new PPdRepayPlanRequest();
        ppdRepayPlanRequest.setOrderNo("11111");
        ppdRepayPlanRequest.setLoanNo("22222");

        Request result = convert.convertorToRequest(JSON.toJSONString(ppdRepayPlanRequest));

    }

    @Test
    public void convertToDto() {

        // 创建一个RepaplanResponse对象
        RepayPlanResponse repayPlanResponse = JSON.parseObject("{\"canPrepay\":1,\"canPrepayTime\":1676532727000,\"cardNo\":\"6214850120603639\",\"repayPlans\":[{\"actAmount\":0,\"actFee\":0,\"actInterest\":0,\"actLateFee\":0,\"actPrepaymentFee\":0,\"actPrincipal\":0,\"actWarrantyFee\":0,\"amount\":34501,\"billStatus\":1,\"dueTime\":1676476800000,\"fee\":1772,\"interest\":0,\"lateFee\":0,\"periodNo\":1,\"prepaymentFee\":0,\"principal\":32729,\"remark\":\"含本金327.29元，手续费17.72元\",\"startTime\":1673884800000,\"warrantyFee\":0},{\"actAmount\":0,\"actFee\":0,\"actInterest\":0,\"actLateFee\":0,\"actPrepaymentFee\":0,\"actPrincipal\":0,\"actWarrantyFee\":0,\"amount\":34562,\"billStatus\":1,\"dueTime\":1681574400000,\"fee\":1233,\"interest\":0,\"lateFee\":0,\"periodNo\":2,\"prepaymentFee\":0,\"principal\":33329,\"remark\":\"含本金333.29元，手续费12.33元\",\"startTime\":1678982400000,\"warrantyFee\":0},{\"actAmount\":0,\"actFee\":0,\"actInterest\":0,\"actLateFee\":0,\"actPrepaymentFee\":0,\"actPrincipal\":0,\"actWarrantyFee\":0,\"amount\":34564,\"billStatus\":1,\"dueTime\":1684166400000,\"fee\":622,\"interest\":0,\"lateFee\":0,\"periodNo\":3,\"prepaymentFee\":0,\"principal\":33942,\"remark\":\"含本金339.42元，手续费6.22元\",\"startTime\":1681660800000,\"warrantyFee\":0}],\"result\":\"S\",\"thirdOrderNo\":\"123456789555666\",\"userId\":\"2211327134266081285555112144\"}",RepayPlanResponse.class);

        // 调用convertToDto方法
        Response result = convert.convertToDto(repayPlanResponse);

    }

    @Test
    public void exceptionConvert() {
        // Arrange
        ServiceException se = new ServiceException(ChannelBusinessErrorEnum.ORDER_NO_PLAN.getCode());

        // Act
        convert.exceptionConvert(se);


    }
}