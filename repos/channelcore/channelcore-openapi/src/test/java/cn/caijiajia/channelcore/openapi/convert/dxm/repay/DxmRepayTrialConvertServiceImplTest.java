package cn.caijiajia.channelcore.openapi.convert.dxm.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmResponse;
import cn.caijiajia.channelcore.openapi.service.dxm.DxmRepayService;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import com.alibaba.fastjson.JSON;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 10:43
 */
public class DxmRepayTrialConvertServiceImplTest {

    @InjectMocks
    private DxmRepayTrialConvertServiceImpl dxmRepayTrialConvertService;

    @Mock
    private DxmRepayService dxmRepayService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        Mockito.when(dxmRepayService.getRepayPeriodNos(Mockito.any(),Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> "1");
    }

    @Test
    public void convertorToRequest() {
        // create mock objects
        RestFulRequestBody requestBody = new RepayTrialRequest();
        Object req = new Object();

        // call the method to be tested
        RepayTrialRequest result = (RepayTrialRequest) dxmRepayTrialConvertService.convertorToRequest(req, requestBody);

        // verify the result
        Assert.assertEquals("1", result.getPeriodNos());

        System.out.println(JSON.toJSONString(result));
    }

    @Test
    public void convertToDto() {

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "DXM");

        String  orderInfoResp = "{\"accountNo\":\"0131624885282218\",\"annualFeeRate\":23.99000000,\"assetId\":\"HTBANK\",\"bank\":\"HTBANK\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316248852838955440\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.01999167,\"firstInterestDate\":1688832000000,\"interestRate\":0.00098600,\"lendCardId\":\"d58a9861-9e97-4068-aceb-c092649a6d65\",\"lendStatus\":\"PAY_OFF\",\"lendTime\":1691566807000,\"orderNo\":\"AS202308091000012\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":89260,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":3208,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":89260,\"prepaymentFee\":0,\"principal\":82007,\"repaidAt\":1690425182000,\"repaymentDate\":1691424000000,\"stageNo\":1,\"stagePlanNo\":\"AS2023080910000120600\",\"warrantyFee\":4045},{\"amount\":89260,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2682,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":89260,\"prepaymentFee\":0,\"principal\":82533,\"repaidAt\":1690456072000,\"repaymentDate\":1691596800000,\"stageNo\":2,\"stagePlanNo\":\"AS2023080910000120601\",\"warrantyFee\":4045},{\"amount\":89260,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2153,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":89260,\"prepaymentFee\":0,\"principal\":83062,\"repaidAt\":1690456610000,\"repaymentDate\":1691596800000,\"stageNo\":3,\"stagePlanNo\":\"AS2023080910000120602\",\"warrantyFee\":4045},{\"amount\":89260,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":1620,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":89260,\"prepaymentFee\":0,\"principal\":83595,\"repaidAt\":1690457063000,\"repaymentDate\":1691596800000,\"stageNo\":4,\"stagePlanNo\":\"AS2023080910000120603\",\"warrantyFee\":4045},{\"amount\":89260,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":1083,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":89260,\"prepaymentFee\":0,\"principal\":84132,\"repaidAt\":1690458018000,\"repaymentDate\":1691596800000,\"stageNo\":5,\"stagePlanNo\":\"AS2023080910000120604\",\"warrantyFee\":4045},{\"amount\":89263,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":543,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":89263,\"prepaymentFee\":0,\"principal\":84671,\"repaidAt\":1690459267000,\"repaymentDate\":1691596800000,\"stageNo\":6,\"stagePlanNo\":\"AS2023080910000120605\",\"warrantyFee\":4049}],\"principal\":500000,\"productCd\":\"API_ASSET_SELF\",\"productGroupCd\":\"DEFAULT_ORDER_GROUP\",\"settleDate\":1690387200000,\"totalStage\":6,\"uid\":\"485238a2-d9f7-477d-bd08-308fea2251ac\"}";
        HttpReqContextLocal.getArgs().put("serviceDataOrderPlan", JSON.parseObject(orderInfoResp, OrderInfoResp.class ));

        String repayTrialResponse = "{\"amount\":4728,\"fee\":1000,\"interest\":0,\"lateFee\":0,\"planRepayTrialList\":[{\"earlySettleFee\":0,\"fee\":1000,\"interest\":0,\"lateFee\":0,\"planRepayAmount\":4728,\"pmtDueDate\":1695484800000,\"postEarlySettleFee\":0,\"postFee\":0,\"postInterest\":0,\"postLateFee\":0,\"postPrincipal\":0,\"postTotalAmount\":0,\"postWarrantyFee\":0,\"principal\":3728,\"stageNo\":1,\"stageOrderNo\":\"AS202308241000055\",\"stagePlanNo\":\"AS2023082410000551200\",\"totalAmount\":4728,\"warrantyFee\":0}],\"prepaymentFee\":0,\"principal\":3728,\"remark\":\"含本金37.28元，手续费10.00元，罚息&滞纳金0.00元\",\"result\":\"S\",\"serial\":\"d3e43b18-e696-43da-8642-058d1798f08b\",\"thirdOrderNo\":\"dxm1236\",\"userId\":\"123456654214\",\"warrantyFee\":0}";
        // Executing the function to be tested
        DxmResponse result = (DxmResponse) dxmRepayTrialConvertService.convertToDto(JSON.parseObject(repayTrialResponse,RepayTrialResponse.class), null, null);

        // Verifying the result
        Assert.assertNotNull(result);

        System.out.println(JSON.toJSONString(result));

    }

    @Test
    public void exceptionConvert() {
        Throwable throwable = new ServiceException("Test Exception");
        RepayTrialRequest request = new RepayTrialRequest();

        DxmResponse response = (DxmResponse) dxmRepayTrialConvertService.exceptionConvert(throwable, request);

        Assert.assertEquals(DxmResCode.WRONG_ERROR.getCode(), response.getData().getRespCode());
        Assert.assertEquals("系统错误", response.getData().getRespMsg());

        // then
        System.out.println(JSON.toJSONString(response));


        response = (DxmResponse) dxmRepayTrialConvertService.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.REPAY_FRONT_CHECK_ERROR.getCode(), "您的还款交易正在处理中，稍后可以通过“还款记录”查询结果～"),request);
        System.out.println(JSON.toJSONString(response));
    }
}