package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.req.ThirdPayParamsForm;
import cn.caijiajia.repayengine.client.resolver.PaymentEntityTypeResolver;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Payment 拉起支付参数的交易主体设置测试。
 */
@RunWith(MockitoJUnitRunner.class)
public class PaymentClientEntityTypeTest {

    private PaymentClient paymentClient;
    @Mock
    private PaymentEntityTypeResolver paymentEntityTypeResolver;
    private DeductBill deductBill;

    /**
     * 初始化扣款单和被测客户端。
     */
    @Before
    public void setUp() {
        paymentClient = new PaymentClient();
        ReflectionTestUtils.setField(paymentClient, "paymentEntityTypeResolver", paymentEntityTypeResolver);
        deductBill = new DeductBill();
        DeductBillExtInfo extInfo = new DeductBillExtInfo();
        extInfo.setAssetId("XD_ASSET");
        extInfo.setBizCode("BIZ_CODE");
        deductBill.setExtInfo(extInfo);
    }

    /**
     * 验证小贷无担保 DOCKING 业务使用 XD 主体。
     */
    @Test
    public void shouldUseXdEntityForDockingBizCode() {
        Mockito.when(paymentEntityTypeResolver.resolveEntityType(deductBill)).thenReturn(EntityTypeEnum.XD);
        ThirdPayParamsForm paramsForm = new ThirdPayParamsForm();

        ReflectionTestUtils.invokeMethod(paymentClient, "refreshEntityType", paramsForm, deductBill);

        Assert.assertEquals(EntityTypeEnum.XD, paramsForm.getEntityTypeEnum());
    }

    /**
     * 验证其他业务使用 SH 主体。
     */
    @Test
    public void shouldUseShEntityForOtherBizCode() {
        Mockito.when(paymentEntityTypeResolver.resolveEntityType(deductBill)).thenReturn(EntityTypeEnum.SH);
        ThirdPayParamsForm paramsForm = new ThirdPayParamsForm();

        ReflectionTestUtils.invokeMethod(paymentClient, "refreshEntityType", paramsForm, deductBill);

        Assert.assertEquals(EntityTypeEnum.SH, paramsForm.getEntityTypeEnum());
    }
}
