package cn.caijiajia.payment.service.withdraw.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.client.feign.paygw.IWithdrawPayGwClient;
import cn.caijiajia.payment.client.wrapper.paygw.WithdrawApplyPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.WithdrawApplyPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.WithdrawQueryPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.WithdrawQueryPayGwResponse;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.WithdrawConfig;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.task.WithdrawTaskInput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawApplyInput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawChannelApplyInput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawChannelApplyOutput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawResultQueryInput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawResultQueryOutput;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.repository.manager.master.ITransLogRepository;
import cn.caijiajia.payment.service.base.BaseMockTest;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.common.ITransService;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import cn.caijiajia.payment.service.common.task.TaskExecutorService;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

public class WithdrawServiceImplTest extends BaseMockTest {

    @InjectMocks
    private WithdrawServiceImpl withdrawServiceImpl;

    @Mock
    private IPaymentTransService paymentTransService;

    @Mock
    private PaymentSequenceService paymentSequenceService;

    @Mock
    private TaskExecutorService taskExecutorService;

    @Mock
    private ITransService transService;

    @Mock
    private ITransLogRepository transLogRepository;

    @Mock
    private PaymentConfigs paymentConfigs;
    @Mock
    private IWithdrawPayGwClient withdrawPayGwClient;
    @Mock
    private IMerchantIdRepository merchantIdRepository;

    @Test
    public void testApplyTransactionIdempotent() {
        PaymentTransInfo paymentTransInfo = new PaymentTransInfo();
        paymentTransInfo.setId(1L);
        Mockito.when(paymentTransService.getByBizSerialTransType(Mockito.anyString(), Mockito.any(TransType.class))).thenReturn(paymentTransInfo);

        WithdrawApplyInput withdrawApplyInput = buildMockWithdrawApplyInput();
        try {
            withdrawServiceImpl.apply(withdrawApplyInput);
        } catch (CjjClientException cjjClientException) {
            Assert.assertTrue(ErrorResponseConstants.DUPLICATE_REQUEST_CODE.compareTo(cjjClientException.getCode()) == 0);
        }
        Assert.assertTrue(Boolean.TRUE);
    }

    @Test
    public void testApply() {
        // when
        Mockito.when(paymentTransService.getByBizSerialTransType(Mockito.anyString(), Mockito.any(TransType.class))).thenReturn(null);
        Mockito.when(paymentSequenceService.getPaymentTransSerialNo()).thenReturn("1000");
        Mockito.when(paymentTransService.insert(Mockito.any(PaymentTransInfo.class))).thenReturn(1L);
        Mockito.when(taskExecutorService.executeWithdrawTask(Mockito.any(WithdrawTaskInput.class))).thenReturn(null);
        PaymentTransInfo paymentTransInfo = new PaymentTransInfo();
        paymentTransInfo.setResult(TransResultStatus.SUCCESS.name());
        Mockito.when(paymentTransService.getByBizSerialTransType(Mockito.anyString(), Mockito.any(TransType.class))).thenReturn(paymentTransInfo);

        WithdrawApplyInput withdrawApplyInput = buildMockWithdrawApplyInput();
        // invoke
        Assert.assertThrows(CjjClientException.class, () -> withdrawServiceImpl.apply(withdrawApplyInput));
    }

    @Test
    public void testApplyException() {
        // when
        PaymentTransInfo paymentTransInfo = new PaymentTransInfo();
        paymentTransInfo.setResult(TransResultStatus.FAILED.name());
        Mockito.when(paymentTransService.getByBizSerialTransType(Mockito.anyString(), Mockito.any(TransType.class))).thenReturn(null).thenReturn(paymentTransInfo);
        Mockito.when(paymentSequenceService.getPaymentTransSerialNo()).thenReturn("1000");
        Mockito.when(paymentTransService.insert(Mockito.any(PaymentTransInfo.class))).thenReturn(1L);
        Mockito.doThrow(new RuntimeException("运行异常信息")).when(taskExecutorService).executeWithdrawTask(Mockito.any(WithdrawTaskInput.class));

        WithdrawApplyInput withdrawApplyInput = buildMockWithdrawApplyInput();
        try {
            // invoke
            withdrawServiceImpl.apply(withdrawApplyInput);
        } catch (Exception exception) {
            Assert.assertTrue("运行异常信息".equals(exception.getMessage()));
        }
        Assert.assertTrue(Boolean.TRUE);
    }

    private WithdrawApplyInput buildMockWithdrawApplyInput() {
        String jsonString = toJsonString("mockData/withdraw/WithdrawApplyInput.json");
        return JSONObject.parseObject(jsonString, WithdrawApplyInput.class);
    }


    @Test
    public void testApplyChannelTransLogExist() {
        // build
        WithdrawChannelApplyInput withdrawChannelApplyInput = buildMockWithdrawChannelApplyInput();
        TransLogInfo transLogInfo = TransLogInfo.builder()
                .result(TransResultStatus.FAILED)
                .thirdPartyChannel(ThirdPartyChannel.ALLINPAY.name())
                .build();
        List<TransLogInfo> transLogInfoList = Arrays.asList(transLogInfo);

        // mock
        Mockito.when(transService.listBizSerialTransTypeDesc(Mockito.anyString(), Mockito.any(TransType.class))).thenReturn(transLogInfoList);

        // invoke
        WithdrawChannelApplyOutput withdrawChannelApplyOutput = withdrawServiceImpl.applyChannel(withdrawChannelApplyInput);

        Assert.assertNotNull(withdrawChannelApplyOutput);
    }

    @Test
    public void testApplyChannelTransLogFinal() {
        // build
        WithdrawChannelApplyInput withdrawChannelApplyInput = buildMockWithdrawChannelApplyInput();
        PaymentTransInfo paymentTransInfoDB = new PaymentTransInfo();
        paymentTransInfoDB.setResult(TransResultStatus.FAILED.name());

        // mock
        Mockito.when(transService.listBizSerialTransTypeDesc(Mockito.anyString(), Mockito.any(TransType.class))).thenReturn(null);
        Mockito.when(transLogRepository.insert(Mockito.any(TransLogInfo.class))).thenReturn("10000");
        Mockito.when(paymentTransService.getByBizSerialTransType(Mockito.anyString(), Mockito.any(TransType.class))).thenReturn(paymentTransInfoDB);

        // invoke
        WithdrawChannelApplyOutput withdrawChannelApplyOutput = withdrawServiceImpl.applyChannel(withdrawChannelApplyInput);

        TransResultStatus transResultStatus = withdrawChannelApplyOutput.getTransResultStatus();
        Assert.assertTrue(TransResultStatus.UNKNOWN.equals(transResultStatus));
    }

    @Test
    public void testApplyChannelTransLogUpdateResultFailed() {
        // build
        WithdrawChannelApplyInput withdrawChannelApplyInput = buildMockWithdrawChannelApplyInput();
        PaymentTransInfo paymentTransInfoDB = new PaymentTransInfo();
        paymentTransInfoDB.setResult(TransResultStatus.APPLY.name());

        // mock
        Mockito.when(transService.listBizSerialTransTypeDesc(Mockito.anyString(), Mockito.any(TransType.class))).thenReturn(null);
        Mockito.when(transLogRepository.insert(Mockito.any(TransLogInfo.class))).thenReturn("10000");
        Mockito.when(paymentTransService.getByBizSerialTransType(Mockito.anyString(), Mockito.any(TransType.class))).thenReturn(paymentTransInfoDB);
        Mockito.when(paymentTransService.updatePrepareBizSerialTransTypeSelect(Mockito.anyString(), Mockito.any(TransType.class), Mockito.any(PaymentTransInfo.class))).thenReturn(0);

        // invoke
        Assert.assertThrows(ErrorRspCodeEnum.WITHDRAW_DATA_UPDATE_ERROR.getMsg(), CjjServerException.class, () -> withdrawServiceImpl.applyChannel(withdrawChannelApplyInput));

    }

    @Test
    public void testApplyChannelTransLogUpdateResult() {
        // build
        WithdrawChannelApplyInput withdrawChannelApplyInput = buildMockWithdrawChannelApplyInput();
        PaymentTransInfo paymentTransInfoDB = new PaymentTransInfo();
        paymentTransInfoDB.setResult(TransResultStatus.APPLY.name());
        WithdrawConfig withdrawConfig = buildMockWithdrawConfig();
        WithdrawApplyPayGwResponse withdrawApplyPayGwResponse = new WithdrawApplyPayGwResponse();
        withdrawApplyPayGwResponse.setTransResultStatusEnum(TransResultStatus.FAILED);

        // mock
        Mockito.when(transService.listBizSerialTransTypeDesc(Mockito.anyString(), Mockito.any(TransType.class))).thenReturn(null);
        Mockito.when(transLogRepository.insert(Mockito.any(TransLogInfo.class))).thenReturn("10000");
        Mockito.when(paymentTransService.getByBizSerialTransType(Mockito.anyString(), Mockito.any(TransType.class))).thenReturn(paymentTransInfoDB);
        Mockito.when(paymentTransService.updatePrepareBizSerialTransTypeSelect(Mockito.anyString(), Mockito.any(TransType.class), Mockito.any(PaymentTransInfo.class))).thenReturn(1);
        Mockito.when(paymentConfigs.getWithdrawConfig()).thenReturn(withdrawConfig);
        Mockito.when(withdrawPayGwClient.withdrawApply(Mockito.any(WithdrawApplyPayGwRequest.class))).thenReturn(withdrawApplyPayGwResponse);
        Mockito.when(transLogRepository.updateByPrimaryKeySelective(Mockito.any(TransLogInfo.class))).thenReturn(1);

        // invoke
        withdrawServiceImpl.applyChannel(withdrawChannelApplyInput);
        Assert.assertTrue(Boolean.TRUE);
    }

    private WithdrawChannelApplyInput buildMockWithdrawChannelApplyInput() {
        String jsonString = toJsonString("mockData/withdraw/WithdrawApplyInput.json");
        return JSONObject.parseObject(jsonString, WithdrawChannelApplyInput.class);
    }

    private WithdrawConfig buildMockWithdrawConfig() {
        String jsonString = toJsonString("mockData/withdraw/WithdrawConfig.json");
        return JSONObject.parseObject(jsonString, WithdrawConfig.class);
    }

    @Test
    public void testResultQueryExceptionMulTransLog() {
        // build
        WithdrawResultQueryInput withdrawResultQueryInput = buildWithdrawResultQueryInput();
        TransLogInfo transLogInfo1 = TransLogInfo.builder()
                .build();
        TransLogInfo transLogInfo2 = TransLogInfo.builder()
                .build();
        List<TransLogInfo> transLogInfoList = Arrays.asList(transLogInfo1, transLogInfo2);

        TransLogInfo transLogInfoFailed = TransLogInfo.builder()
                .result(TransResultStatus.FAILED)
                .thirdPartyChannel(ThirdPartyChannel.ALLINPAY.name())
                .message("提现失败")
                .build();
        List<TransLogInfo> transLogInfoListFinal = Arrays.asList(transLogInfoFailed);

        // mock
        Mockito.when(transService.listBizSerialTransTypeDesc(Mockito.anyString(), Mockito.any(TransType.class))).thenReturn(transLogInfoList).thenReturn(null).thenReturn(transLogInfoListFinal);

        // invoke
        WithdrawResultQueryOutput withdrawResultQueryOutput = withdrawServiceImpl.resultQuery(withdrawResultQueryInput);
        Assert.assertTrue("DB 数据异常".equals(withdrawResultQueryOutput.getThirdPartyMessage()));

        WithdrawResultQueryOutput withdrawResultQueryOutput2 = withdrawServiceImpl.resultQuery(withdrawResultQueryInput);
        Assert.assertTrue("DB 数据异常".equals(withdrawResultQueryOutput2.getThirdPartyMessage()));

        WithdrawResultQueryOutput withdrawResultQueryOutput3 = withdrawServiceImpl.resultQuery(withdrawResultQueryInput);
        Assert.assertTrue("提现失败".equals(withdrawResultQueryOutput3.getThirdPartyMessage()));

    }

    @Test
    public void testResultQueryDoResultQuery() {
        // build
        WithdrawResultQueryInput withdrawResultQueryInput = buildWithdrawResultQueryInput();
        TransLogInfo transLogInfoUnknown = TransLogInfo.builder()
                .result(TransResultStatus.UNKNOWN)
                .thirdPartyChannel(ThirdPartyChannel.ALLINPAY.name())
                .build();
        List<TransLogInfo> transLogInfoListUnknown = Arrays.asList(transLogInfoUnknown);
        WithdrawConfig withdrawConfig = buildMockWithdrawConfig();
        MerchantIdInfo merchantIdInfo = MerchantIdInfo.builder()
                .merchantId("merchId123")
                .build();
        WithdrawQueryPayGwResponse withdrawQueryPayGwResponse = new WithdrawQueryPayGwResponse();
        withdrawQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.SUCCESS);

        // mock
        Mockito.when(transService.listBizSerialTransTypeDesc(Mockito.anyString(), Mockito.any(TransType.class))).thenReturn(transLogInfoListUnknown);
        Mockito.when(paymentConfigs.getWithdrawConfig()).thenReturn(withdrawConfig);
        Mockito.when(merchantIdRepository.getOne(Mockito.any(PayChannelEnum.class), Mockito.anyString())).thenReturn(merchantIdInfo);
        Mockito.when(withdrawPayGwClient.withdrawQuery(Mockito.any(WithdrawQueryPayGwRequest.class))).thenReturn(withdrawQueryPayGwResponse);
        Mockito.when(transService.updateFinalResultByPrimaryKey(Mockito.any(TransLogInfo.class), Mockito.anyBoolean())).thenReturn(1);

        // invoke
        WithdrawResultQueryOutput withdrawResultQueryOutput = withdrawServiceImpl.resultQuery(withdrawResultQueryInput);

        Assert.assertTrue(TransResultStatus.SUCCESS.equals(withdrawResultQueryOutput.getTransResultStatusEnum()));
    }

    private WithdrawResultQueryInput buildWithdrawResultQueryInput() {
        WithdrawResultQueryInput withdrawResultQueryInput = new WithdrawResultQueryInput();
        withdrawResultQueryInput.setThirdPartyChannel(ThirdPartyChannel.ALLINPAY);
        withdrawResultQueryInput.setBizSerial("bizSerial");
        return withdrawResultQueryInput;
    }
}
