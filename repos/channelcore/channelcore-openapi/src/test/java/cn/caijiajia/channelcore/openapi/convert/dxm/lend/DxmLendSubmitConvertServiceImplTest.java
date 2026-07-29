package cn.caijiajia.channelcore.openapi.convert.dxm.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmResponse;
import cn.caijiajia.channelcore.openapi.filedhandle.dxm.DxmCreditApplyFieldHandleServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import com.alibaba.fastjson.JSON;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author wuxiaoxing
 * @date 2023/12/5 18:22
 */
public class DxmLendSubmitConvertServiceImplTest {

    @InjectMocks
    private DxmLendSubmitConvertServiceImpl convertService;

    @Mock
    private LendBasicServiceImpl lendBasicService;

    @Spy
    private DxmCreditApplyFieldHandleServiceImpl dxmCreditApplyFieldHandleService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertorToRequest() {

        String req = "{\"data\":{\"reqSn\":\"11111\",\"timestamp\":\"22222\",\"bizMsg\":{\"loanOrderId\":\"dxm1233\",\"transactionId\":\"dxm1233\",\"customerId\":123456654214,\"sessionId\":\"dxm1233\",\"principalAmount\":50000,\"periods\":12,\"repaymentMethod\":22,\"payBankcardInfo\":{\"bankcard\":\"6222023605477761762\",\"bankName\":\"招商银行\",\"name\":\"萧翔\"},\"basicInfo\":{\"customerId\":123456654214,\"prcid\":\"42010119810218205X\",\"bankcard\":\"6222023605477761762\",\"name\":\"萧翔\",\"phone\":\"13004711513\"},\"expanding\":{\"unionLoanUsed\":\"02\",\"taxMonthlyIncomeSectionxF\":\"02\",\"careerType\":\"05\",\"userHighestEducation\":\"08\",\"userMarriageStatus\":\"03\"}}}}";

        // replace with specific object for testing
        RestFulRequestBody requestBody = new LendSubmitRequest(); // replace with specific RestFulRequestBody object for testing

        LendSubmitRequest result = (LendSubmitRequest) convertService.convertorToRequest(req, requestBody);

        Assert.assertEquals(result, requestBody);
        Assert.assertEquals(result.getOriginRequest(), req);
    }

    @Test
    public void convertToDto() {
        // Prepare test data
        DefaultResponseBody responseBody = new DefaultResponseBody();
        responseBody.setResult(RespChannelCoreCode.STATUS_S.getCode());
        LendSubmitRequest request = new LendSubmitRequest();


        // Call the method to be tested
        DxmResponse result = (DxmResponse) convertService.convertToDto(responseBody, null, request);

        System.out.println(JSON.toJSONString(result));
    }

    @Test
    public void exceptionConvert() {
        // Arrange
        LendSubmitRequest lendSubmitRequest = new LendSubmitRequest();
        lendSubmitRequest.setThirdOrderNo("orderNo");
        LendOrder lendOrder = new LendOrder();
        Mockito.when(lendBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(null);

        // Act
        DxmResponse response = (DxmResponse) convertService.exceptionConvert(new RuntimeException(), lendSubmitRequest);
        System.out.println(JSON.toJSONString(response));


    }
}