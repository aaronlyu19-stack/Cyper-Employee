package cn.caijiajia.repayengine.service.assetbank;

import cn.caijiajia.bankgateway.common.dto.EntryNotifyDto;
import cn.caijiajia.payment.common.resp.MerchantResp;
import cn.caijiajia.payment.feignclient.MerchantConfigFeignClient;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;

/**
 * 小贷无担保 Fundcore 出站扣款单转换测试。
 */
@RunWith(MockitoJUnitRunner.class)
public class XdUnsecuredDeductBillRequestServiceTest {

    @InjectMocks
    private XdUnsecuredDeductBillRequestService requestService;
    @Mock
    private MerchantConfigFeignClient merchantConfigFeignClient;
    @Mock
    private GrayApiConfigs grayApiConfigs;

    private DeductBill deductBill;

    /**
     * 初始化通用扣款单测试数据。
     */
    @Before
    public void setUp() {
        deductBill = new DeductBill();
        deductBill.setDeductBillNo("DEDUCT_001");
        deductBill.setPayType(PayType.DEBIT_CARD);
        deductBill.setPayChannel(PayChannel.PAYMENT);
        deductBill.setRealDeductAmount(1000);
        DeductBillExtInfo extInfo = new DeductBillExtInfo();
        extInfo.setBizCode("BIZ_CODE");
        extInfo.setMerchId("MERCHANT_001");
        extInfo.setRepayChannel("ALIPAY");
        deductBill.setExtInfo(extInfo);
    }

    /**
     * 验证 DOCKING 模式保留原扣款渠道且不查询 Payment。
     */
    @Test
    public void shouldKeepDeductChannelForDocking() {
        deductBill.setPayChannel(PayChannel.DOCKING);

        List<EntryNotifyDto.DeductBillReq> result = requestService.convert(Lists.newArrayList(deductBill));

        Assert.assertEquals("DOCKING", result.get(0).getPayChannel());
        Assert.assertEquals("ALIPAY", result.get(0).getDeductChannel());
        Mockito.verifyNoMoreInteractions(merchantConfigFeignClient);
    }

    /**
     * 验证 PAYMENT 模式按商户主体转换扣款渠道。
     */
    @Test
    public void shouldMapMerchantSubjectForPayment() {
        MerchantResp merchantResp = new MerchantResp();
        merchantResp.setMerchantSubject("ShuHe");
        Mockito.when(merchantConfigFeignClient.getMerchantConfigDetail("MERCHANT_001", "ALIPAY"))
                .thenReturn(merchantResp);
        Mockito.when(grayApiConfigs.getXdUnsecuredSubjectChannelMap())
                .thenReturn(Collections.singletonMap("shuhe", "SHKJ"));

        List<EntryNotifyDto.DeductBillReq> result = requestService.convert(Lists.newArrayList(deductBill));

        Assert.assertEquals("PAYMENT", result.get(0).getPayChannel());
        Assert.assertEquals("SHKJ", result.get(0).getDeductChannel());
    }

    /**
     * 验证未知商户主体直接抛出异常。
     */
    @Test(expected = CjjServerException.class)
    public void shouldFailForUnknownMerchantSubject() {
        MerchantResp merchantResp = new MerchantResp();
        merchantResp.setMerchantSubject("unknown");
        Mockito.when(merchantConfigFeignClient.getMerchantConfigDetail("MERCHANT_001", "ALIPAY"))
                .thenReturn(merchantResp);

        requestService.convert(Lists.newArrayList(deductBill));
    }

    /**
     * 验证线下还款保持原字段且跳过配置和 Payment 查询。
     */
    @Test
    public void shouldSkipConfigAndPaymentForOfflineRepay() {
        deductBill.setPayType(PayType.AO_OFFLINE_PAY);

        List<EntryNotifyDto.DeductBillReq> result = requestService.convert(Lists.newArrayList(deductBill));

        Assert.assertEquals("PAYMENT", result.get(0).getPayChannel());
        Assert.assertEquals("ALIPAY", result.get(0).getDeductChannel());
        Mockito.verifyNoMoreInteractions(merchantConfigFeignClient, grayApiConfigs);
    }
}
