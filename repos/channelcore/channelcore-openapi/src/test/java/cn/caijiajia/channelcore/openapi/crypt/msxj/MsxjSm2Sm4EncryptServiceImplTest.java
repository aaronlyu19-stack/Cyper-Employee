package cn.caijiajia.channelcore.openapi.crypt.msxj;

import cn.caijiajia.channelcore.config.service.ServiceFetchCommon;
import cn.caijiajia.channelcore.config.service.sign.ISignService;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;
import cn.caijiajia.channelcore.openapi.sign.msxj.MsxjSm2SignServiceImpl;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2024/6/26 15:19
 */
@Ignore
public class MsxjSm2Sm4EncryptServiceImplTest {

    @InjectMocks
    private MsxjSm2Sm4EncryptServiceImpl encryptService;

    @Mock
    private ServiceFetchCommon serviceFetchCommon;

    @Spy
    private MsxjSm2SignServiceImpl msxjSm2SignService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        List<ISignService> signServiceList = Lists.newArrayList();
        signServiceList.add(msxjSm2SignService);
        ReflectionTestUtils.setField(serviceFetchCommon, "signServiceList", signServiceList);
    }

    @Test
    public void encrypt() {
        String param = "{\"data\":{\"fundOrgCode\":\"HTBANK\",\"repayPlan\":[{\"clearDate\":\"2024-06-05\",\"endDate\":\"2024-07-11\",\"termCashFee\":0,\"termCapital\":960.31,\"graceDate\":\"2024-07-11\",\"termServiceFee\":0,\"termTotalAmt\":1205.49,\"term\":1,\"termInsuranceFee\":157.18,\"termInterest\":88.00,\"startDate\":\"2024-06-12\",\"termOtherFee\":0.00,\"payDate\":\"2024-07-11\",\"status\":\"PAY_OFF\"},{\"clearDate\":\"2024-06-05\",\"endDate\":\"2024-08-11\",\"termCashFee\":0,\"termCapital\":967.35,\"graceDate\":\"2024-08-11\",\"termServiceFee\":0,\"termTotalAmt\":1205.49,\"term\":2,\"termInsuranceFee\":157.18,\"termInterest\":80.96,\"startDate\":\"2024-07-12\",\"termOtherFee\":0.00,\"payDate\":\"2024-08-11\",\"status\":\"PAY_OFF\"},{\"clearDate\":\"2024-06-05\",\"endDate\":\"2024-09-11\",\"termCashFee\":0,\"termCapital\":974.45,\"graceDate\":\"2024-09-11\",\"termServiceFee\":0,\"termTotalAmt\":1205.49,\"term\":3,\"termInsuranceFee\":157.18,\"termInterest\":73.86,\"startDate\":\"2024-08-12\",\"termOtherFee\":0.00,\"payDate\":\"2024-09-11\",\"status\":\"PAY_OFF\"},{\"clearDate\":\"2024-06-05\",\"endDate\":\"2024-10-11\",\"termCashFee\":0,\"termCapital\":981.59,\"graceDate\":\"2024-10-11\",\"termServiceFee\":0,\"termTotalAmt\":1205.49,\"term\":4,\"termInsuranceFee\":157.18,\"termInterest\":66.72,\"startDate\":\"2024-09-12\",\"termOtherFee\":0.00,\"payDate\":\"2024-10-11\",\"status\":\"PAY_OFF\"},{\"clearDate\":\"2024-06-05\",\"endDate\":\"2024-11-11\",\"termCashFee\":0,\"termCapital\":988.79,\"graceDate\":\"2024-11-11\",\"termServiceFee\":0,\"termTotalAmt\":1205.49,\"term\":5,\"termInsuranceFee\":157.18,\"termInterest\":59.52,\"startDate\":\"2024-10-12\",\"termOtherFee\":0.00,\"payDate\":\"2024-11-11\",\"status\":\"PAY_OFF\"},{\"endDate\":\"2024-12-11\",\"termCashFee\":0,\"termCapital\":996.04,\"graceDate\":\"2024-12-11\",\"termServiceFee\":0,\"termTotalAmt\":1205.49,\"term\":6,\"termInsuranceFee\":157.18,\"termInterest\":52.27,\"startDate\":\"2024-11-12\",\"termOtherFee\":0.00,\"payDate\":\"2024-12-11\",\"status\":\"LENDING\"},{\"endDate\":\"2025-01-11\",\"termCashFee\":0,\"termCapital\":1003.35,\"graceDate\":\"2025-01-11\",\"termServiceFee\":0,\"termTotalAmt\":1205.49,\"term\":7,\"termInsuranceFee\":157.18,\"termInterest\":44.96,\"startDate\":\"2024-12-12\",\"termOtherFee\":0.00,\"payDate\":\"2025-01-11\",\"status\":\"LENDING\"},{\"endDate\":\"2025-02-11\",\"termCashFee\":0,\"termCapital\":1010.70,\"graceDate\":\"2025-02-11\",\"termServiceFee\":0,\"termTotalAmt\":1205.49,\"term\":8,\"termInsuranceFee\":157.18,\"termInterest\":37.61,\"startDate\":\"2025-01-12\",\"termOtherFee\":0.00,\"payDate\":\"2025-02-11\",\"status\":\"LENDING\"},{\"endDate\":\"2025-03-11\",\"termCashFee\":0,\"termCapital\":1018.12,\"graceDate\":\"2025-03-11\",\"termServiceFee\":0,\"termTotalAmt\":1205.49,\"term\":9,\"termInsuranceFee\":157.18,\"termInterest\":30.19,\"startDate\":\"2025-02-12\",\"termOtherFee\":0.00,\"payDate\":\"2025-03-11\",\"status\":\"LENDING\"},{\"endDate\":\"2025-04-11\",\"termCashFee\":0,\"termCapital\":1025.58,\"graceDate\":\"2025-04-11\",\"termServiceFee\":0,\"termTotalAmt\":1205.49,\"term\":10,\"termInsuranceFee\":157.18,\"termInterest\":22.73,\"startDate\":\"2025-03-12\",\"termOtherFee\":0.00,\"payDate\":\"2025-04-11\",\"status\":\"LENDING\"},{\"endDate\":\"2025-05-11\",\"termCashFee\":0,\"termCapital\":1033.10,\"graceDate\":\"2025-05-11\",\"termServiceFee\":0,\"termTotalAmt\":1205.49,\"term\":11,\"termInsuranceFee\":157.18,\"termInterest\":15.21,\"startDate\":\"2025-04-12\",\"termOtherFee\":0.00,\"payDate\":\"2025-05-11\",\"status\":\"LENDING\"},{\"endDate\":\"2025-06-11\",\"termCashFee\":0,\"termCapital\":1040.62,\"graceDate\":\"2025-06-11\",\"termServiceFee\":0,\"termTotalAmt\":1205.42,\"term\":12,\"termInsuranceFee\":157.17,\"termInterest\":7.63,\"startDate\":\"2025-05-12\",\"termOtherFee\":0.00,\"payDate\":\"2025-06-11\",\"status\":\"LENDING\"}],\"loanNo\":\"msxj_l_03\",\"totalCapital\":12000.00,\"totalCashFee\":0,\"partnerApplyNo\":\"msxj00201\",\"source\":0,\"totalInsuranceFee\":1886.15,\"totalServiceFee\":0,\"rejectReason\":\"已放款\",\"totalAmt\":14465.81,\"interest\":0.35990000,\"applyNo\":\"msxj00201\",\"loanResult\":1,\"fundOrgName\":\"华通银行\",\"loanNoticeScene\":0,\"partnerLoanNo\":\"msxj_l_03\",\"totalInterest\":579.66,\"uniqueId\":\"msxj002\",\"totalOtherFee\":0.00},\"method\":\"msxf.cash.result.notice\",\"requestId\":\"3fd7a3dc95104d91890c3782340b4cd6\",\"appid\":\"DC_HB\",\"signType\":\"SM2+SM4\",\"version\":\"1.0\",\"timestamp\":\"2024-06-26 15:18:22\"}";

//        EncryptDecryptConfigWithBLOBs encryptDecryptConfig = JSON.parseObject("{\"channel\":\"MSXJ\",\"createBy\":\"SYSTEM\",\"createdAt\":1682060257000,\"encoding\":\"UTF-8\",\"encrypt\":true,\"encryptAlgorithm\":\"SM4/CBC/PKCS7Padding\",\"encryptConfig\":true,\"encryptFieldPath\":\"$.data\",\"encryptKeyAlgorithm\":\"SM4\",\"encryptKeyFieldPath\":\"$.secretKey\",\"encryptType\":\"SM4\",\"extInfo\":\"{\\\"iv\\\":\\\"DC_HB00000000000\\\",\\\"secretKey\\\":\\\"qaUfC5ETWzeVLpjK\\\",\\\"fileSecretKey\\\":\\\"18ba98362b5b4c86b5d9cef3dd5bf8cf\\\"}\",\"id\":24,\"innerPrk\":\"coFdYIlPqZ0cttO0eclhd003bHkRPlY3l4YGt34L7FM=\",\"innerPuk\":\"BLzWp8zVZCEVjfmJWyVKV0nwslgE2qN1wskNrTeVmms500es50YD7RQ8tKktvc0QRiNc9Yk3if8lvLHbF/vGj1c=\",\"methodFieldPath\":\"$.method\",\"outerPuk\":\"BPwx2ViyWaRO5vZAZugejL5Z/6ebXUsD68RrtmgueOlU2VJdq6a1q6dBfbVeAgsEcbu07rTFQmpnOhCRadjpt5A=\",\"sign\":true,\"signEncoding\":\"UTF-8\",\"signEncryptType\":\"MSXJ_SM2_SM4\",\"signField\":\"sign\",\"signFieldPath\":\"$.sign\",\"signFields\":\"appid=${appid}&data=${data}&method=${method}&requestId=${requestId}&secretKey=${secretKey}&signType=${signType}&timestamp=${timestamp}&version=${version}\",\"signType\":\"SM2\",\"type\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1719372790000}",EncryptDecryptConfigWithBLOBs.class);
        EncryptDecryptConfigWithBLOBs encryptDecryptConfig = JSON.parseObject("{\"channel\":\"MSXJ\",\"createBy\":\"SYSTEM\",\"createdAt\":1682060257000,\"encoding\":\"UTF-8\",\"encrypt\":true,\"encryptAlgorithm\":\"SM4/CBC/PKCS7Padding\",\"encryptConfig\":true,\"encryptFieldPath\":\"$.data\",\"encryptKeyAlgorithm\":\"SM4\",\"encryptKeyFieldPath\":\"$.secretKey\",\"encryptType\":\"SM4\",\"extInfo\":\"{\\\"iv\\\":\\\"DC_HB00000000000\\\",\\\"secretKey\\\":\\\"qaUfC5ETWzeVLpjK\\\",\\\"fileSecretKey\\\":\\\"18ba98362b5b4c86b5d9cef3dd5bf8cf\\\"}\",\"id\":25,\"innerPrk\":\"coFdYIlPqZ0cttO0eclhd003bHkRPlY3l4YGt34L7FM=\",\"innerPuk\":\"BLzWp8zVZCEVjfmJWyVKV0nwslgE2qN1wskNrTeVmms500es50YD7RQ8tKktvc0QRiNc9Yk3if8lvLHbF/vGj1c=\",\"methodFieldPath\":\"$.method\",\"outerPuk\":\"BPwx2ViyWaRO5vZAZugejL5Z/6ebXUsD68RrtmgueOlU2VJdq6a1q6dBfbVeAgsEcbu07rTFQmpnOhCRadjpt5A=\",\"sign\":true,\"signEncoding\":\"UTF-8\",\"signEncryptType\":\"MSXJ_SM2_SM4\",\"signField\":\"sign\",\"signFieldPath\":\"$.sign\",\"signFields\":\"code=${code}&data=${data}&message=${message}&requestId=${requestId}&secretKey=${secretKey}\",\"signType\":\"SM2\",\"type\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1719372790000}",EncryptDecryptConfigWithBLOBs.class);

        encryptDecryptConfig.setInnerPrk("coFdYIlPqZ0cttO0eclhd003bHkRPlY3l4YGt34L7FM=");
        encryptDecryptConfig.setInnerPuk("BLzWp8zVZCEVjfmJWyVKV0nwslgE2qN1wskNrTeVmms500es50YD7RQ8tKktvc0QRiNc9Yk3if8lvLHbF/vGj1c=");
        encryptDecryptConfig.setOuterPuk("BPwx2ViyWaRO5vZAZugejL5Z/6ebXUsD68RrtmgueOlU2VJdq6a1q6dBfbVeAgsEcbu07rTFQmpnOhCRadjpt5A=");
        encryptDecryptConfig.setExtInfo("{\"iv\":\"DC_HB00000000000\",\"secretKey\":\"qaUfC5ETWzeVLpjK\",\"fileSecretKey\":\"18ba98362b5b4c86b5d9cef3dd5bf8cf\"}");

        System.out.println(JSON.toJSONString(encryptDecryptConfig));
    }
}