package cn.caijiajia.payment.service;

import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.signcontract.ISignContractRepository;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.channel.ChannelService;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.*;

/**
 * Name: ChannelServiceTest<br>
 * Date: 2018/3/30<br>
 * Time: 下午4:14<br>
 *
 * @author yaocheng
 */
@Ignore
public class ChannelServiceTest {

    @InjectMocks
    ChannelService channelService;

    @Mock
    private PaymentTransMapper paymentTransMapper;

    @Mock
    private TransLogMapper transLogMapper;

    @Mock
    private ISignContractRepository signContractRepository;

    @Mock
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    @Mock
    private TransactionTemplate transactionTemplate;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 协议验卡渠道选择测试
     */
    @Test
    public void filterValidationSuccessChannelTest() {
        Set<ValidationChannel> successChannels = Sets.newHashSet();
        List<ValidationChannel> validationChannels = Lists.newArrayList();
        List<ValidationChannel> result = channelService.filterValidationSuccessChannel(validationChannels, successChannels);
        Assert.assertTrue(CollectionUtils.isEmpty(result));


        successChannels = Sets.newHashSet(ValidationChannel.ALLINPAY);
        validationChannels = Lists.newArrayList(ValidationChannel.ALLINPAY);
        result = channelService.filterValidationSuccessChannel(validationChannels, successChannels);
        Assert.assertTrue(CollectionUtils.isEmpty(result));


        successChannels = Sets.newHashSet(ValidationChannel.ALLINPAY);
        validationChannels = Lists.newArrayList(ValidationChannel.ALLINPAY, ValidationChannel.BAOFOOPAY);
        result = channelService.filterValidationSuccessChannel(validationChannels, successChannels);
        Assert.assertEquals(1, result.size());
        for (ValidationChannel channel : result) {
            Assert.assertSame(ValidationChannel.BAOFOOPAY, channel);
        }

        successChannels = Sets.newHashSet(ValidationChannel.ALLINPAY, ValidationChannel.FUIOUPAY);
        validationChannels = Lists.newArrayList(ValidationChannel.ALLINPAY, ValidationChannel.BAOFOOPAY);
        result = channelService.filterValidationSuccessChannel(validationChannels, successChannels);
        Assert.assertEquals(1, result.size());
        for (ValidationChannel channel : result) {
            Assert.assertSame(ValidationChannel.BAOFOOPAY, channel);
        }
    }

    @Test
    public void validationUidTestNormal() throws Exception {
        String uid = "12a-sas-fsg3232";

        Method method = PowerMockito.method(ChannelService.class, "validationUid");
        method.invoke(channelService, uid);

    }

    @Test
    public void validationUidTestException() throws Exception {
        String uid = "jxd12a-sas-fsg3232";
        String message = null;

        try {
            Method method = PowerMockito.method(ChannelService.class, "validationUid");
            method.invoke(channelService, uid);
        } catch (Exception e) {
            message = e.getCause().getMessage();
        }

        Assert.assertSame("不支持该UID的验卡", message);
        Assert.assertNotSame("不支持该UID的验卡_test", message);
    }

    @Test
    public void testRefreshValidationTrans_WithValidOrderNoListAndUid_ShouldUpdateSuccessfully() {
        // Given
        List<String> orderNoList = Lists.newArrayList("order1", "order2", "order3");
        String uid = "testUid";

        // When
        channelService.refreshValidationTrans(orderNoList, uid);

        // Then
        verify(paymentTransMapper, times(1)).batchUpdUidByOrderNo(orderNoList, uid);
        verify(transLogMapper, times(1)).batchUpdUidByTransSerial(orderNoList, uid);

        // Verify that insertOrUpdateContract is called for each orderNo
        for (String orderNo : orderNoList) {
            PaymentTransInfo expectedPaymentTransInfo = new PaymentTransInfo();
            expectedPaymentTransInfo.setOrderNo(orderNo);
            verify(signContractRepository, times(1)).insertOrUpdateContract(expectedPaymentTransInfo, Boolean.TRUE);
        }
    }


    @Test
    public void testRefreshValidationTrans_WithNullUid_ShouldUpdateSuccessfully() {
        // Given
        List<String> orderNoList = Lists.newArrayList("order1", "order2");
        String uid = null;

        // When
        channelService.refreshValidationTrans(orderNoList, uid);

        // Then
        verify(paymentTransMapper, times(1)).batchUpdUidByOrderNo(orderNoList, uid);
        verify(transLogMapper, times(1)).batchUpdUidByTransSerial(orderNoList, uid);

        // Verify that insertOrUpdateContract is called for each orderNo
        for (String orderNo : orderNoList) {
            PaymentTransInfo expectedPaymentTransInfo = new PaymentTransInfo();
            expectedPaymentTransInfo.setOrderNo(orderNo);
            verify(signContractRepository, times(1)).insertOrUpdateContract(expectedPaymentTransInfo, Boolean.TRUE);
        }
    }

    @Test
    public void testRefreshValidationTrans_WithSingleOrderNo_ShouldUpdateSuccessfully() {
        // Given
        List<String> orderNoList = Lists.newArrayList("singleOrder");
        String uid = "testUid";

        // When
        channelService.refreshValidationTrans(orderNoList, uid);

        // Then
        verify(paymentTransMapper, times(1)).batchUpdUidByOrderNo(orderNoList, uid);
        verify(transLogMapper, times(1)).batchUpdUidByTransSerial(orderNoList, uid);

        PaymentTransInfo expectedPaymentTransInfo = new PaymentTransInfo();
        expectedPaymentTransInfo.setOrderNo("singleOrder");
        verify(signContractRepository, times(1)).insertOrUpdateContract(expectedPaymentTransInfo, Boolean.TRUE);
    }

    // Test to verify transactional behavior
    @Test
    public void testRefreshValidationTrans_TransactionalBehavior() {
        // Given
        List<String> orderNoList = Lists.newArrayList("order1");
        String uid = "testUid";

        // When
        channelService.refreshValidationTrans(orderNoList, uid);

        // Then - All operations should be called exactly once
        verify(paymentTransMapper, times(1)).batchUpdUidByOrderNo(orderNoList, uid);
        verify(transLogMapper, times(1)).batchUpdUidByTransSerial(orderNoList, uid);
        verify(signContractRepository, times(1)).insertOrUpdateContract(any(PaymentTransInfo.class), eq(Boolean.TRUE));
    }

    // Test to verify exception handling (if any operation fails)
    @Test
    public void testRefreshValidationTrans_WithMapperException_ShouldHandleGracefully() {
        // Given
        List<String> orderNoList = Lists.newArrayList("order1");
        String uid = "testUid";

        doThrow(new RuntimeException("Database error"))
                .when(paymentTransMapper)
                .batchUpdUidByOrderNo(orderNoList, uid);

        // When
        try {
            channelService.refreshValidationTrans(orderNoList, uid);
        } catch (Exception e) {
            // Expected exception due to transaction rollback
        }

        // Then
        verify(paymentTransMapper, times(1)).batchUpdUidByOrderNo(orderNoList, uid);
        // Other operations should not be called due to transaction rollback
        verify(transLogMapper, never()).batchUpdUidByTransSerial(anyList(), anyString());
        verify(signContractRepository, never()).insertOrUpdateContract(any(PaymentTransInfo.class), anyBoolean());
    }

}

