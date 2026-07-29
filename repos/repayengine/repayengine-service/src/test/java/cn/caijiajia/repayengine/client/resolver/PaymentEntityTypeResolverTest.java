package cn.caijiajia.repayengine.client.resolver;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.config.XdUnsecuredPayChannelResolver;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;

/**
 * Payment 交易主体统一解析测试。
 */
@RunWith(MockitoJUnitRunner.class)
public class PaymentEntityTypeResolverTest {

    @InjectMocks
    private PaymentEntityTypeResolver resolver;
    @Mock
    private GrayApiConfigs grayApiConfigs;
    @Mock
    private XdUnsecuredPayChannelResolver xdUnsecuredPayChannelResolver;

    private DeductBill deductBill;

    /**
     * 初始化通用扣款单测试数据。
     */
    @Before
    public void setUp() {
        deductBill = new DeductBill();
        DeductBillExtInfo extInfo = new DeductBillExtInfo();
        extInfo.setAssetId("XD_ASSET");
        extInfo.setBizCode("BIZ_CODE");
        deductBill.setExtInfo(extInfo);
    }

    /**
     * 验证支付参数生成时即使 payChannel 尚未路由，DOCKING bizCode 仍使用 XD 主体。
     */
    @Test
    public void shouldResolveXdByBizCodeBeforePayChannelPersisted() {
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList())
                .thenReturn(Collections.singletonList("XD_ASSET"));
        Mockito.when(xdUnsecuredPayChannelResolver.resolvePayChannel("BIZ_CODE"))
                .thenReturn(PayChannel.DOCKING);
        deductBill.setPayChannel(PayChannel.PAYMENT);

        Assert.assertEquals(EntityTypeEnum.XD, resolver.resolveEntityType(deductBill));
    }

    /**
     * 验证小贷无担保 PAYMENT bizCode 使用 SH 主体。
     */
    @Test
    public void shouldResolveShForPaymentBizCode() {
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList())
                .thenReturn(Collections.singletonList("XD_ASSET"));
        Mockito.when(xdUnsecuredPayChannelResolver.resolvePayChannel("BIZ_CODE"))
                .thenReturn(PayChannel.PAYMENT);
        deductBill.setPayChannel(PayChannel.DOCKING);

        Assert.assertEquals(EntityTypeEnum.SH, resolver.resolveEntityType(deductBill));
    }

    /**
     * 验证非小贷无担保资金包使用 SH 主体且不解析 bizCode。
     */
    @Test
    public void shouldResolveShForOtherAsset() {
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList())
                .thenReturn(Collections.singletonList("OTHER_ASSET"));
        deductBill.setPayChannel(PayChannel.DOCKING);

        Assert.assertEquals(EntityTypeEnum.SH, resolver.resolveEntityType(deductBill));
        Mockito.verifyNoMoreInteractions(xdUnsecuredPayChannelResolver);
    }
}
