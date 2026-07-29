package cn.caijiajia.payment.service.validation;

import cn.caijiajia.payment.common.req.RefreshValidationReq;
import cn.caijiajia.payment.common.resp.RefreshValidationResp;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.base.BaseMockTest;
import cn.caijiajia.payment.service.common.channel.ChannelService;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;

/**
 * 单测
 *
 * @author: wuqingwu
 * @create: 2025/04/15 14:39
 */
public class ValidationServiceTest extends BaseMockTest {

    @InjectMocks
    private ValidationService validationServicel;
    @Mock
    private ChannelService channelService;
    @Mock
    private IPaymentTransRepository paymentTransRepository;



    @Test
    public void testRefreshValidationTrans() {

        // Setup
        final RefreshValidationReq refreshValidationReq = new RefreshValidationReq("uid", Arrays.asList("value"));

        //为空场景
        Mockito.when(paymentTransRepository.listTransTypeOrderNoList(any(), any())).thenReturn(null);
        validationServicel.refreshValidationTrans(refreshValidationReq);

        //非空场景
        PaymentTransInfo praymentTrans = PaymentTransInfo.builder().bizSerial("bizserial").build();
        Mockito.when(paymentTransRepository.listTransTypeOrderNoList(any(), any())).thenReturn(Lists.newArrayList(praymentTrans));
        Mockito.when(paymentTransRepository.listTransTypeBizSerialList(any(), any())).thenReturn(null);
        Mockito.doNothing().when(channelService).refreshValidationTrans(any(), any());
        RefreshValidationResp result = validationServicel.refreshValidationTrans(refreshValidationReq);

        Assert.assertEquals("SUCCESS",result.getStatus());
    }

}
