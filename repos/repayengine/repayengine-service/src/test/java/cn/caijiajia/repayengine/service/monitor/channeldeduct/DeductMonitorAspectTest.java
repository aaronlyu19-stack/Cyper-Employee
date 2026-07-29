package cn.caijiajia.repayengine.service.monitor.channeldeduct;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.service.configuration.FundConfig;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

/**
 * DeductMonitorAspect 单元测试
 * 测试小贷无担保场景的 repayChannel 取值逻辑
 *
 * @author: Claude Code
 * @create: 2026/02/03
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class DeductMonitorAspectTest {

    @InjectMocks
    private DeductMonitorAspect deductMonitorAspect;

    @Mock
    private GrayApiConfigs grayApiConfigs;

    @Mock
    private FundConfig fundConfig;

    private DeductBill deductBill;
    private RepayQueryResult resp;
    private DeductBillExtInfo extInfo;
    private DeductBillExtInfo respExtInfo;

    /**
     * 测试数据准备
     */
    @Before
    public void setUp() {
        // 初始化 deductBill
        deductBill = new DeductBill();
        deductBill.setPayChannel(PayChannel.PAYMENT);
        deductBill.setPayType(PayType.ALIPAY_SDK);
        deductBill.setAssetBank(BankEnum.BOSC);

        // 初始化 extInfo
        extInfo = new DeductBillExtInfo();
        extInfo.setAssetId("test_asset_001");
        extInfo.setPartnerCode("PARTNER_001");
        deductBill.setExtInfo(extInfo);

        // 初始化 resp
        resp = new RepayQueryResult();
        resp.setResult(RepayQueryResult.RepayResult.SUCCESS);

        // 初始化 respExtInfo
        respExtInfo = new DeductBillExtInfo();
        respExtInfo.setRepayChannel("WECHAT");
        respExtInfo.setWeChatSubAppPayChannel("WECHAT_SUB_APP");
        resp.setDeductBillExtInfo(respExtInfo);
    }

    /**
     * 测试小贷无担保场景 - 返回 assetBank
     */
    @Test
    public void testGetRepayChannel_XdUnsecuredDocking_ReturnAssetBank() throws Exception {
        // 准备测试数据
        deductBill.setPayChannel(PayChannel.DOCKING);
        List<String> xdUnsecuredAssetList = Lists.newArrayList("test_asset_001", "test_asset_002");

        // Mock配置
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList()).thenReturn(xdUnsecuredAssetList);

        // 执行测试 - 使用反射调用私有方法
        String result = invokeGetRepayChannel(deductBill, resp);

        // 验证结果
        Assert.assertEquals("小贷无担保场景应返回assetBank", BankEnum.BOSC.name(), result);
        Mockito.verify(grayApiConfigs, Mockito.times(1)).getXdUnsecuredAssetList();
    }

    /**
     * 测试小贷无担保场景 - assetBank为null时返回null
     */
    @Test
    public void testGetRepayChannel_XdUnsecuredDocking_NullAssetBank() throws Exception {
        // 准备测试数据
        deductBill.setPayChannel(PayChannel.DOCKING);
        deductBill.setAssetBank(null);
        List<String> xdUnsecuredAssetList = Lists.newArrayList("test_asset_001");

        // Mock配置
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList()).thenReturn(xdUnsecuredAssetList);

        // 执行测试
        String result = invokeGetRepayChannel(deductBill, resp);

        // 验证结果
        Assert.assertNull("小贷无担保场景,assetBank为null时应返回null", result);
    }

    /**
     * 测试小贷无担保走Payment - 返回Payment实际扣款渠道
     */
    @Test
    public void testGetRepayChannel_XdUnsecuredPayment_ReturnActualRepayChannel() throws Exception {
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList())
                .thenReturn(Lists.newArrayList("test_asset_001"));

        String result = invokeGetRepayChannel(deductBill, resp);

        Assert.assertEquals("小贷无担保走Payment时应返回实际扣款渠道", "WECHAT", result);
    }

    /**
     * 测试非小贷无担保场景 - 合作方扣款
     */
    @Test
    public void testGetRepayChannel_PartnerChannel_ReturnPartnerCode() throws Exception {
        // 准备测试数据
        deductBill.setPayChannel(PayChannel.PARTNER);
        List<String> xdUnsecuredAssetList = Lists.newArrayList("other_asset_001");

        // Mock配置
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList()).thenReturn(xdUnsecuredAssetList);

        // 执行测试
        String result = invokeGetRepayChannel(deductBill, resp);

        // 验证结果
        Assert.assertEquals("合作方扣款应返回partnerCode", "PARTNER_001", result);
    }

    /**
     * 测试非小贷无担保场景 - 微信支付
     */
    @Test
    public void testGetRepayChannel_WechatPay_ReturnWeChatSubAppChannel() throws Exception {
        // 准备测试数据
        deductBill.setPayType(PayType.WECHAT_PAY);
        List<String> xdUnsecuredAssetList = Lists.newArrayList("other_asset_001");

        // Mock配置
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList()).thenReturn(xdUnsecuredAssetList);

        // 执行测试
        String result = invokeGetRepayChannel(deductBill, resp);

        // 验证结果
        Assert.assertEquals("微信支付应返回微信子商户号", "WECHAT_SUB_APP", result);
    }

    /**
     * 测试非小贷无担保场景 - 其他支付方式
     */
    @Test
    public void testGetRepayChannel_OtherPayChannel_ReturnRepayChannel() throws Exception {
        // 准备测试数据
        deductBill.setPayType(PayType.ALIPAY_SDK);
        List<String> xdUnsecuredAssetList = Lists.newArrayList("other_asset_001");

        // Mock配置
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList()).thenReturn(xdUnsecuredAssetList);

        // 执行测试
        String result = invokeGetRepayChannel(deductBill, resp);

        // 验证结果
        Assert.assertEquals("其他支付方式应返回resp的repayChannel", "WECHAT", result);
    }

    /**
     * 测试小贷无担保场景 - 微信支付
     */
    @Test
    public void testGetRepayChannel_XdUnsecuredPaymentWithWechatPay_ReturnWeChatSubAppChannel() throws Exception {
        // 准备测试数据
        deductBill.setPayType(PayType.WECHAT_PAY);
        List<String> xdUnsecuredAssetList = Lists.newArrayList("test_asset_001");

        // Mock配置
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList()).thenReturn(xdUnsecuredAssetList);

        // 执行测试
        String result = invokeGetRepayChannel(deductBill, resp);

        // 验证结果 - 小贷无担保走Payment时应返回真实微信子商户渠道
        Assert.assertEquals("小贷无担保走Payment时应返回微信子商户渠道", "WECHAT_SUB_APP", result);
    }

    /**
     * 测试边界条件 - 空资产列表
     */
    @Test
    public void testGetRepayChannel_EmptyAssetList() throws Exception {
        // 准备测试数据
        List<String> xdUnsecuredAssetList = Lists.newArrayList();

        // Mock配置
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList()).thenReturn(xdUnsecuredAssetList);

        // 执行测试
        String result = invokeGetRepayChannel(deductBill, resp);

        // 验证结果 - 空列表,非小贷无担保,应返回repayChannel
        Assert.assertEquals("空资产列表应返回repayChannel", "WECHAT", result);
    }

    /**
     * 测试边界条件 - 资产ID不匹配
     */
    @Test
    public void testGetRepayChannel_AssetIdNotMatch() throws Exception {
        // 准备测试数据
        extInfo.setAssetId("unmatched_asset_id");
        List<String> xdUnsecuredAssetList = Lists.newArrayList("test_asset_001", "test_asset_002");

        // Mock配置
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList()).thenReturn(xdUnsecuredAssetList);

        // 执行测试
        String result = invokeGetRepayChannel(deductBill, resp);

        // 验证结果 - 资产ID不匹配,非小贷无担保
        Assert.assertEquals("资产ID不匹配应返回repayChannel", "WECHAT", result);
    }

    /**
     * 测试多个小贷无担保资产ID
     */
    @Test
    public void testGetRepayChannel_MultipleXdUnsecuredAssets() throws Exception {
        // 准备测试数据 - 测试多个资产ID
        deductBill.setPayChannel(PayChannel.DOCKING);
        List<String> xdUnsecuredAssetList = Lists.newArrayList("asset_001", "asset_002", "test_asset_001", "asset_003");

        // Mock配置
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList()).thenReturn(xdUnsecuredAssetList);

        // 执行测试
        String result = invokeGetRepayChannel(deductBill, resp);

        // 验证结果
        Assert.assertEquals("多个小贷无担保资产ID中匹配时应返回assetBank", BankEnum.BOSC.name(), result);
        Mockito.verify(grayApiConfigs, Mockito.times(1)).getXdUnsecuredAssetList();
    }

    /**
     * 测试小贷无担保 + AO线下还款 - 应返回repayChannel而不是assetBank
     */
    @Test
    public void testGetRepayChannel_XdUnsecuredWithAoOfflinePay_ReturnRepayChannel() throws Exception {
        // 准备测试数据 - 设置为AO线下还款
        deductBill.setPayType(PayType.AO_OFFLINE_PAY);
        List<String> xdUnsecuredAssetList = Lists.newArrayList("test_asset_001");

        // Mock配置
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList()).thenReturn(xdUnsecuredAssetList);

        // 执行测试
        String result = invokeGetRepayChannel(deductBill, resp);

        // 验证结果 - 小贷无担保 + AO线下还款,应返回repayChannel而不是assetBank
        Assert.assertEquals("小贷无担保+AO线下还款应返回repayChannel", "WECHAT", result);
        Mockito.verify(grayApiConfigs, Mockito.times(1)).getXdUnsecuredAssetList();
    }

    /**
     * 测试非小贷无担保 + AO线下还款 - 应返回repayChannel
     */
    @Test
    public void testGetRepayChannel_NonXdUnsecuredWithAoOfflinePay_ReturnRepayChannel() throws Exception {
        // 准备测试数据 - 设置为AO线下还款
        deductBill.setPayType(PayType.AO_OFFLINE_PAY);
        List<String> xdUnsecuredAssetList = Lists.newArrayList("other_asset_001");

        // Mock配置
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList()).thenReturn(xdUnsecuredAssetList);

        // 执行测试
        String result = invokeGetRepayChannel(deductBill, resp);

        // 验证结果 - 非小贷无担保 + AO线下还款,应返回repayChannel
        Assert.assertEquals("非小贷无担保+AO线下还款应返回repayChannel", "WECHAT", result);
    }

    /**
     * 反射调用私有方法 getRepayChannel
     */
    private String invokeGetRepayChannel(BaseDeductBill deductBill, RepayQueryResult resp) throws Exception {
        java.lang.reflect.Method method = DeductMonitorAspect.class.getDeclaredMethod(
            "getRepayChannel", BaseDeductBill.class, RepayQueryResult.class
        );
        method.setAccessible(true);
        return (String) method.invoke(deductMonitorAspect, deductBill, resp);
    }
}
