package cn.caijiajia.payment.client.feign.paygw.impl;

import cn.caijiajia.payment.client.feign.paygw.PayGatewayAdaptor;
import cn.caijiajia.payment.client.wrapper.account.*;
import cn.caijiajia.payment.client.wrapper.paygw.BaseGateWayRequest;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.AccountPayGwConfig;
import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.AccountFileType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.account.AccountFileDo;
import com.alibaba.fastjson.JSON;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class AccountManagePayGwClientImplTest {
    @InjectMocks
    private AccountManagePayGwClientImpl accountManagePayGwClient;
    @Mock
    private PayGatewayAdaptor payGatewayAdaptor;

    @Mock
    private PaymentConfigs paymentConfigs;

    @Test
    public void testApplyOpenAccount() {
        // Setup
        final ApplyOpenAccountRequest applyOpenAccountRequest = new ApplyOpenAccountRequest();
        applyOpenAccountRequest.setOutBizSerial("outBizSerial");
        applyOpenAccountRequest.setMerchantId("merchantId");
        applyOpenAccountRequest.setSocialCreditCode("socialCreditCode");
        applyOpenAccountRequest.setBusinessStartDate(new Date());
        applyOpenAccountRequest.setBusinessEndDate(new Date());
        applyOpenAccountRequest.setRegisterAddress("registerAddress");
        applyOpenAccountRequest.setRegisterCapital(10000L);
        applyOpenAccountRequest.setPhoneNumber("phoneNumber");
        applyOpenAccountRequest.setLegalPersonName("legalPersonName");
        applyOpenAccountRequest.setLegalPersonIdNo("legalPersonIdNo");
        applyOpenAccountRequest.setThirdPartyChannel(ThirdPartyChannel.SMBPAYCL);

        String sdf = "{\"configByChannelMap\":{\"SMBPAYCL\":{\"payGwConfigMap\":{\"UPLOAN_FILE\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.file.path.upload.interface\"},\"APPLY_OPEN_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.enterprise.open.interface\"},\"QUERY_OPEN_RESULT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.open.query.interface\"},\"SECOND_OPEN_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.secondary.account.open.interface\"},\"ACCOUNT_VERIFY\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.pay.check.interface\"},\"QUERY_ACCOUNT_BALANCE\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.balance.query.interface\"},\"ACCOUNT_WITHDRAW\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.withdraw.interface\"},\"QUERY_TRANS_RESULT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.pay.status.query.interface\"},\"FILE_GW_UPLOAD_FILE\":{\"interfaceId\":\"u.payment.smbpaycl.open.account\"}}}}}";
        when(paymentConfigs.getAccountPayGwConfig()).thenReturn(JSON.parseObject(sdf,AccountPayGwConfig.class));

        // Configure PayGatewayAdaptor.sendMsgV2(...).
        final ApplyOpenAccountResponse applyOpenAccountResponse = new ApplyOpenAccountResponse();
        applyOpenAccountResponse.setChannelAccountNo("channelAccountNo");
        applyOpenAccountResponse.setChannelMemberNo("channelMemberNo");
        when(payGatewayAdaptor.sendMsgV2(new BaseGateWayRequest(ThirdPartyChannel.SMBPAYCL, BizTypeEnumV2.MERCH_PAY, "appId", "interfaceId", "reqJsonStr"), ApplyOpenAccountResponse.class)).thenReturn(applyOpenAccountResponse);

        // Run the test
        final ApplyOpenAccountResponse result = accountManagePayGwClient.applyOpenAccount(applyOpenAccountRequest);

        Assert.assertEquals(TransResultStatus.UNKNOWN, result.getTransResultStatusEnum());
    }

    @Test
    public void testAccountVerify() {
        // Setup
        final AccountVerifyRequest accountVerifyRequest = new AccountVerifyRequest();
        accountVerifyRequest.setOutBizSerial("outBizSerial");
        accountVerifyRequest.setMerchantId("merchantId");
        accountVerifyRequest.setAmount(0);
        accountVerifyRequest.setOrigBizSerial("origBizSerial");
        accountVerifyRequest.setOrigTransDate(new Date());

        accountVerifyRequest.setThirdPartyChannel(ThirdPartyChannel.SMBPAYCL);

        String sdf = "{\"configByChannelMap\":{\"SMBPAYCL\":{\"payGwConfigMap\":{\"UPLOAN_FILE\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.file.path.upload.interface\"},\"APPLY_OPEN_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.enterprise.open.interface\"},\"QUERY_OPEN_RESULT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.open.query.interface\"},\"SECOND_OPEN_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.secondary.account.open.interface\"},\"ACCOUNT_VERIFY\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.pay.check.interface\"},\"QUERY_ACCOUNT_BALANCE\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.balance.query.interface\"},\"ACCOUNT_WITHDRAW\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.withdraw.interface\"},\"QUERY_TRANS_RESULT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.pay.status.query.interface\"},\"FILE_GW_UPLOAD_FILE\":{\"interfaceId\":\"u.payment.smbpaycl.open.account\"}}}}}";
        when(paymentConfigs.getAccountPayGwConfig()).thenReturn(JSON.parseObject(sdf,AccountPayGwConfig.class));

        when(payGatewayAdaptor.sendMsgV2(new BaseGateWayRequest(ThirdPartyChannel.CHINAPAY, BizTypeEnumV2.PRE_VALIDATION_CARD, "appId", "interfaceId", "reqJsonStr"), AccountVerifyResponse.class)).thenReturn(new AccountVerifyResponse());

        // Run the test
        final AccountVerifyResponse result = accountManagePayGwClient.accountVerify(accountVerifyRequest);

        // Verify the results
        Assert.assertEquals(TransResultStatus.UNKNOWN, result.getTransResultStatusEnum());
    }

    @Test
    public void testUploadFile() {
        // Setup
        final UploadAccountRequest uploadAccountRequest = new UploadAccountRequest();
        uploadAccountRequest.setOutBizSerial("outBizSerial");
        uploadAccountRequest.setMerchantId("merchantId");
        uploadAccountRequest.setAccountFileDos(Arrays.asList(new AccountFileDo("accountId", "fileNo", AccountFileType.BUSINESS_LICENSE, "fileName", "fileDigest", "bucketName", "ossUrl", "ftpPath", "outBizSerial", "outPath", "extInfo", "createBy", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())));

        uploadAccountRequest.setThirdPartyChannel(ThirdPartyChannel.SMBPAYCL);

        String sdf = "{\"configByChannelMap\":{\"SMBPAYCL\":{\"payGwConfigMap\":{\"UPLOAN_FILE\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.file.path.upload.interface\"},\"APPLY_OPEN_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.enterprise.open.interface\"},\"QUERY_OPEN_RESULT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.open.query.interface\"},\"SECOND_OPEN_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.secondary.account.open.interface\"},\"ACCOUNT_VERIFY\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.pay.check.interface\"},\"QUERY_ACCOUNT_BALANCE\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.balance.query.interface\"},\"ACCOUNT_WITHDRAW\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.withdraw.interface\"},\"QUERY_TRANS_RESULT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.pay.status.query.interface\"},\"FILE_GW_UPLOAD_FILE\":{\"interfaceId\":\"u.payment.smbpaycl.open.account\"}}}}}";
        when(paymentConfigs.getAccountPayGwConfig()).thenReturn(JSON.parseObject(sdf,AccountPayGwConfig.class));


        // Configure PayGatewayAdaptor.sendMsgV2(...).
        final UploadAccountResponse uploadAccountResponse = new UploadAccountResponse();
        uploadAccountResponse.setAccountFileDos(Arrays.asList(new AccountFileDo("accountId", "fileNo", AccountFileType.BUSINESS_LICENSE, "fileName", "fileDigest", "bucketName", "ossUrl", "ftpPath", "outBizSerial", "outPath", "extInfo", "createBy", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())));
        when(payGatewayAdaptor.sendMsgV2(new BaseGateWayRequest(ThirdPartyChannel.CHINAPAY, BizTypeEnumV2.PRE_VALIDATION_CARD, "appId", "interfaceId", "reqJsonStr"), UploadAccountResponse.class)).thenReturn(uploadAccountResponse);

        // Run the test
        final UploadAccountResponse result = accountManagePayGwClient.uploadFile(uploadAccountRequest);

        Assert.assertEquals(TransResultStatus.UNKNOWN, result.getTransResultStatusEnum());
    }

    @Test
    public void testSecondOpenAccount() {
        // Setup
        final SecondOpenAccountRequest secondOpenAccountRequest = new SecondOpenAccountRequest();
        secondOpenAccountRequest.setOutBizSerial("outBizSerial");
        secondOpenAccountRequest.setMerchantId("merchantId");
        secondOpenAccountRequest.setChannelAccountNo("channelAccountNo");
        secondOpenAccountRequest.setChannelMemberNo("channelMemberNo");

        secondOpenAccountRequest.setThirdPartyChannel(ThirdPartyChannel.SMBPAYCL);

        String sdf = "{\"configByChannelMap\":{\"SMBPAYCL\":{\"payGwConfigMap\":{\"UPLOAN_FILE\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.file.path.upload.interface\"},\"APPLY_OPEN_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.enterprise.open.interface\"},\"QUERY_OPEN_RESULT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.open.query.interface\"},\"SECOND_OPEN_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.secondary.account.open.interface\"},\"ACCOUNT_VERIFY\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.pay.check.interface\"},\"QUERY_ACCOUNT_BALANCE\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.balance.query.interface\"},\"ACCOUNT_WITHDRAW\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.withdraw.interface\"},\"QUERY_TRANS_RESULT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.pay.status.query.interface\"},\"FILE_GW_UPLOAD_FILE\":{\"interfaceId\":\"u.payment.smbpaycl.open.account\"}}}}}";
        when(paymentConfigs.getAccountPayGwConfig()).thenReturn(JSON.parseObject(sdf,AccountPayGwConfig.class));


        // Configure PayGatewayAdaptor.sendMsgV2(...).
        final ApplyOpenAccountResponse applyOpenAccountResponse = new ApplyOpenAccountResponse();
        applyOpenAccountResponse.setChannelAccountNo("channelAccountNo");
        applyOpenAccountResponse.setChannelMemberNo("channelMemberNo");
        when(payGatewayAdaptor.sendMsgV2(new BaseGateWayRequest(ThirdPartyChannel.CHINAPAY, BizTypeEnumV2.PRE_VALIDATION_CARD, "appId", "interfaceId", "reqJsonStr"), ApplyOpenAccountResponse.class)).thenReturn(applyOpenAccountResponse);

        // Run the test
        final ApplyOpenAccountResponse result = accountManagePayGwClient.secondOpenAccount(secondOpenAccountRequest);

        Assert.assertEquals(TransResultStatus.UNKNOWN, result.getTransResultStatusEnum());
    }

    @Test
    public void testQueryOpenAccount() {
        // Setup
        final QueryOpenAccountRequest queryOpenAccountRequest = new QueryOpenAccountRequest();
        queryOpenAccountRequest.setOutBizSerial("outBizSerial");
        queryOpenAccountRequest.setOrigBizSerial("origBizSerial");
        queryOpenAccountRequest.setMerchantId("merchantId");

        queryOpenAccountRequest.setThirdPartyChannel(ThirdPartyChannel.SMBPAYCL);

        String sdf = "{\"configByChannelMap\":{\"SMBPAYCL\":{\"payGwConfigMap\":{\"UPLOAN_FILE\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.file.path.upload.interface\"},\"APPLY_OPEN_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.enterprise.open.interface\"},\"QUERY_OPEN_RESULT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.open.query.interface\"},\"SECOND_OPEN_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.secondary.account.open.interface\"},\"ACCOUNT_VERIFY\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.pay.check.interface\"},\"QUERY_ACCOUNT_BALANCE\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.balance.query.interface\"},\"ACCOUNT_WITHDRAW\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.withdraw.interface\"},\"QUERY_TRANS_RESULT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.pay.status.query.interface\"},\"FILE_GW_UPLOAD_FILE\":{\"interfaceId\":\"u.payment.smbpaycl.open.account\"}}}}}";
        when(paymentConfigs.getAccountPayGwConfig()).thenReturn(JSON.parseObject(sdf,AccountPayGwConfig.class));


        // Configure PayGatewayAdaptor.sendMsgV2(...).
        final ApplyOpenAccountResponse applyOpenAccountResponse = new ApplyOpenAccountResponse();
        applyOpenAccountResponse.setChannelAccountNo("channelAccountNo");
        applyOpenAccountResponse.setChannelMemberNo("channelMemberNo");
        when(payGatewayAdaptor.sendMsgV2(new BaseGateWayRequest(ThirdPartyChannel.CHINAPAY, BizTypeEnumV2.PRE_VALIDATION_CARD, "appId", "interfaceId", "reqJsonStr"), ApplyOpenAccountResponse.class)).thenReturn(applyOpenAccountResponse);

        // Run the test
        final ApplyOpenAccountResponse result = accountManagePayGwClient.queryOpenAccount(queryOpenAccountRequest);

        Assert.assertEquals(TransResultStatus.UNKNOWN, result.getTransResultStatusEnum());
    }

    @Test
    public void testQueryAccountBalance() {
        // Setup
        final AccountBalanceRequest accountBalanceRequest = new AccountBalanceRequest();
        accountBalanceRequest.setOutBizSerial("outBizSerial");
        accountBalanceRequest.setMerchantId("merchantId");
        accountBalanceRequest.setChannelAccountNo("channelAccountNo");
        accountBalanceRequest.setChannelMemberNo("channelMemberNo");

        accountBalanceRequest.setThirdPartyChannel(ThirdPartyChannel.SMBPAYCL);

        String sdf = "{\"configByChannelMap\":{\"SMBPAYCL\":{\"payGwConfigMap\":{\"UPLOAN_FILE\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.file.path.upload.interface\"},\"APPLY_OPEN_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.enterprise.open.interface\"},\"QUERY_OPEN_RESULT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.open.query.interface\"},\"SECOND_OPEN_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.secondary.account.open.interface\"},\"ACCOUNT_VERIFY\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.pay.check.interface\"},\"QUERY_ACCOUNT_BALANCE\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.balance.query.interface\"},\"ACCOUNT_WITHDRAW\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.withdraw.interface\"},\"QUERY_TRANS_RESULT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.pay.status.query.interface\"},\"FILE_GW_UPLOAD_FILE\":{\"interfaceId\":\"u.payment.smbpaycl.open.account\"}}}}}";
        when(paymentConfigs.getAccountPayGwConfig()).thenReturn(JSON.parseObject(sdf,AccountPayGwConfig.class));


        // Configure PayGatewayAdaptor.sendMsgV2(...).
        final AccountBalanceResponse accountBalanceResponse = new AccountBalanceResponse();
        accountBalanceResponse.setAccountBalance(0L);
        accountBalanceResponse.setOnWayBalance(0L);
        accountBalanceResponse.setFrozenBalance(0L);
        accountBalanceResponse.setAvailableAmount(0L);
        when(payGatewayAdaptor.sendMsgV2(new BaseGateWayRequest(ThirdPartyChannel.CHINAPAY, BizTypeEnumV2.PRE_VALIDATION_CARD, "appId", "interfaceId", "reqJsonStr"), AccountBalanceResponse.class)).thenReturn(accountBalanceResponse);

        // Run the test
        final AccountBalanceResponse result = accountManagePayGwClient.queryAccountBalance(accountBalanceRequest);

        Assert.assertEquals(TransResultStatus.UNKNOWN.name(), result.getThirdPartyMessage());
    }


    @Test(expected = IllegalArgumentException.class)
    public void testQueryAccountTrans_NullRequest() {
        // 测试参数为空时抛出异常
        accountManagePayGwClient.queryAccountTrans(null);
    }


    @Test
    public void testQueryAccountTrans_SendMsgReturnsNull() {
        // 准备测试数据
        AccountTransRequest request = new AccountTransRequest();
        request.setAppId("APP_ID");
        request.setInterfaceId("INTERFACE_ID");
        request.setThirdPartyChannel(ThirdPartyChannel.SMBPAYCL);
        String sdf = "{\"configByChannelMap\":{\"SMBPAYCL\":{\"payGwConfigMap\":{\"UPLOAN_FILE\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.file.path.upload.interface\"},\"APPLY_OPEN_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.enterprise.open.interface\"},\"QUERY_OPEN_RESULT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.open.query.interface\"},\"QUERY_ACCOUNT_TRANS\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.open.query.interface\"},\"APPLY_UPDATE_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.open.query.interface\"},\"SECOND_OPEN_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.secondary.account.open.interface\"},\"ACCOUNT_VERIFY\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.pay.check.interface\"},\"QUERY_ACCOUNT_BALANCE\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.balance.query.interface\"},\"ACCOUNT_WITHDRAW\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.withdraw.interface\"},\"QUERY_TRANS_RESULT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.pay.status.query.interface\"},\"FILE_GW_UPLOAD_FILE\":{\"interfaceId\":\"u.payment.smbpaycl.open.account\"}}}}}";
        when(paymentConfigs.getAccountPayGwConfig()).thenReturn(JSON.parseObject(sdf,AccountPayGwConfig.class));


        // 模拟依赖方法
        when(payGatewayAdaptor.sendMsgV2(any(BaseGateWayRequest.class), eq(AccountTransResponse.class))).thenReturn(null);

        // 执行测试方法
        AccountTransResponse response = accountManagePayGwClient.queryAccountTrans(request);

        // 验证结果
        assertNotNull(response);
        assertEquals(TransResultStatus.UNKNOWN, response.getTransResultStatusEnum());
        assertEquals(TransResultStatus.UNKNOWN.name(), response.getThirdPartyMessage());
    }

    @Test
    public void testQueryAccountTrans_SuccessResponse() {
        // 准备测试数据
        AccountTransRequest request = new AccountTransRequest();
        request.setAppId("APP_ID");
        request.setInterfaceId("INTERFACE_ID");
        request.setMerchantId("MERCHANT123");
        request.setThirdPartyChannel(ThirdPartyChannel.SMBPAYCL);
        String sdf = "{\"configByChannelMap\":{\"SMBPAYCL\":{\"payGwConfigMap\":{\"UPLOAN_FILE\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.file.path.upload.interface\"},\"APPLY_OPEN_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.enterprise.open.interface\"},\"QUERY_OPEN_RESULT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.open.query.interface\"},\"QUERY_ACCOUNT_TRANS\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.open.query.interface\"},\"APPLY_UPDATE_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.open.query.interface\"},\"SECOND_OPEN_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.secondary.account.open.interface\"},\"ACCOUNT_VERIFY\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.pay.check.interface\"},\"QUERY_ACCOUNT_BALANCE\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.balance.query.interface\"},\"ACCOUNT_WITHDRAW\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.withdraw.interface\"},\"QUERY_TRANS_RESULT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.pay.status.query.interface\"},\"FILE_GW_UPLOAD_FILE\":{\"interfaceId\":\"u.payment.smbpaycl.open.account\"}}}}}";
        when(paymentConfigs.getAccountPayGwConfig()).thenReturn(JSON.parseObject(sdf,AccountPayGwConfig.class));

        AccountTransResponse mockResponse = new AccountTransResponse();
        mockResponse.setTransResultStatusEnum(TransResultStatus.SUCCESS);
        mockResponse.setThirdPartyMessage("Success");

        // 模拟依赖方法
        when(payGatewayAdaptor.sendMsgV2(any(), eq(AccountTransResponse.class))).thenReturn(mockResponse);

        // 执行测试方法
        AccountTransResponse response = accountManagePayGwClient.queryAccountTrans(request);

        // 验证结果
        assertSame(mockResponse, response); // 验证返回的是同一个对象
        assertEquals(TransResultStatus.SUCCESS, response.getTransResultStatusEnum());
    }

    @Test
    public void testQueryAccountTrans_GwConfigRefresh() {
        // 准备测试数据
        AccountTransRequest request = new AccountTransRequest();
        request.setAppId("APP_ID");
        request.setInterfaceId("INTERFACE_ID");
        request.setThirdPartyChannel(ThirdPartyChannel.SMBPAYCL);
        String sdf = "{\"configByChannelMap\":{\"SMBPAYCL\":{\"payGwConfigMap\":{\"UPLOAN_FILE\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.file.path.upload.interface\"},\"APPLY_OPEN_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.enterprise.open.interface\"},\"QUERY_OPEN_RESULT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.open.query.interface\"},\"QUERY_ACCOUNT_TRANS\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.open.query.interface\"},\"APPLY_UPDATE_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.open.query.interface\"},\"SECOND_OPEN_ACCOUNT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.secondary.account.open.interface\"},\"ACCOUNT_VERIFY\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.pay.check.interface\"},\"QUERY_ACCOUNT_BALANCE\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.balance.query.interface\"},\"ACCOUNT_WITHDRAW\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.account.withdraw.interface\"},\"QUERY_TRANS_RESULT\":{\"appId\":\"payment.smbpaycl\",\"interfaceId\":\"payment.smbpaycl.steward.pay.status.query.interface\"},\"FILE_GW_UPLOAD_FILE\":{\"interfaceId\":\"u.payment.smbpaycl.open.account\"}}}}}";
        when(paymentConfigs.getAccountPayGwConfig()).thenReturn(JSON.parseObject(sdf,AccountPayGwConfig.class));

        // 模拟依赖方法
        when(payGatewayAdaptor.sendMsgV2(any(), eq(AccountTransResponse.class))).thenReturn(new AccountTransResponse());

        // 执行测试方法
        AccountTransResponse accountTransResponse = accountManagePayGwClient.queryAccountTrans(request);
        assertNotNull(accountTransResponse);
    }
    
    

}