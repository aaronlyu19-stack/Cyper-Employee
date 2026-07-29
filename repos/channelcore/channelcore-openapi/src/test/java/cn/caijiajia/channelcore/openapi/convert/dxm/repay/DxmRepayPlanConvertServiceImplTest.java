package cn.caijiajia.channelcore.openapi.convert.dxm.repay;

import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import com.alibaba.fastjson.JSON;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/5 19:11
 */
public class DxmRepayPlanConvertServiceImplTest {

    @InjectMocks
    private DxmRepayPlanConvertServiceImpl dxmRepayPlanConvertService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertorToRequest() {
    }

    @Test
    public void convertToDto() {

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "DXM");

        String  orderInfoResp = "{\"accountNo\":\"0131624885282218\",\"annualFeeRate\":23.99000000,\"assetId\":\"HTBANK\",\"bank\":\"HTBANK\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316248852838955440\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.01999167,\"firstInterestDate\":1688832000000,\"interestRate\":0.00098600,\"lendCardId\":\"d58a9861-9e97-4068-aceb-c092649a6d65\",\"lendStatus\":\"PAY_OFF\",\"lendTime\":1691566807000,\"orderNo\":\"AS202308091000012\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":89260,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":3208,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":89260,\"prepaymentFee\":0,\"principal\":82007,\"repaidAt\":1690425182000,\"repaymentDate\":1691424000000,\"stageNo\":1,\"stagePlanNo\":\"AS2023080910000120600\",\"warrantyFee\":4045},{\"amount\":89260,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2682,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":89260,\"prepaymentFee\":0,\"principal\":82533,\"repaidAt\":1690456072000,\"repaymentDate\":1691596800000,\"stageNo\":2,\"stagePlanNo\":\"AS2023080910000120601\",\"warrantyFee\":4045},{\"amount\":89260,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2153,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":89260,\"prepaymentFee\":0,\"principal\":83062,\"repaidAt\":1690456610000,\"repaymentDate\":1691596800000,\"stageNo\":3,\"stagePlanNo\":\"AS2023080910000120602\",\"warrantyFee\":4045},{\"amount\":89260,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":1620,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":89260,\"prepaymentFee\":0,\"principal\":83595,\"repaidAt\":1690457063000,\"repaymentDate\":1691596800000,\"stageNo\":4,\"stagePlanNo\":\"AS2023080910000120603\",\"warrantyFee\":4045},{\"amount\":89260,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":1083,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":89260,\"prepaymentFee\":0,\"principal\":84132,\"repaidAt\":1690458018000,\"repaymentDate\":1691596800000,\"stageNo\":5,\"stagePlanNo\":\"AS2023080910000120604\",\"warrantyFee\":4045},{\"amount\":89263,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":543,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":89263,\"prepaymentFee\":0,\"principal\":84671,\"repaidAt\":1690459267000,\"repaymentDate\":1691596800000,\"stageNo\":6,\"stagePlanNo\":\"AS2023080910000120605\",\"warrantyFee\":4049}],\"principal\":500000,\"productCd\":\"API_ASSET_SELF\",\"productGroupCd\":\"DEFAULT_ORDER_GROUP\",\"settleDate\":1690387200000,\"totalStage\":6,\"uid\":\"485238a2-d9f7-477d-bd08-308fea2251ac\"}";

        HttpReqContextLocal.getArgs().put("serviceData", JSON.parseObject(orderInfoResp,OrderInfoResp.class ));

        // Act
        Object result = dxmRepayPlanConvertService.convertToDto(null, null, null);

        System.out.println(JSON.toJSONString(result));
    }

    @Test
    public void exceptionConvert() {
        // 创建测试数据
        Throwable throwable = new ServiceException("error code", "系统错误");
        RepayPlanRequest request = new RepayPlanRequest();


        // 创建模拟对象和预期结果
        DxmResCode expectedResCode = DxmResCode.WRONG_ERROR;
        String expectedErrorMessage = "系统错误";

        // 调用被测方法
        DxmResponse actualResponse = (DxmResponse) dxmRepayPlanConvertService.exceptionConvert(throwable, request);

        // 断言结果
        Assert.assertEquals(expectedResCode.getCode(), actualResponse.getData().getRespCode());
        Assert.assertEquals(expectedErrorMessage, actualResponse.getData().getRespMsg());

        System.out.println(JSON.toJSONString(actualResponse));
    }
}