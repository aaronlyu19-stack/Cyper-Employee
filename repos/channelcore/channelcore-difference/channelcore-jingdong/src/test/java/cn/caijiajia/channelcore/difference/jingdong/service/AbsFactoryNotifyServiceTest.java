package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.jingdong.absfactory.constant.ResponseCode;
import cn.caijiajia.channelcore.difference.jingdong.absfactory.entity.AbsFactoryBaseRequest;
import cn.caijiajia.channelcore.difference.jingdong.absfactory.entity.AbsFactoryBaseResponse;
import cn.caijiajia.channelcore.difference.jingdong.absfactory.entity.AbsFactoryConfig;
import cn.caijiajia.channelcore.difference.jingdong.absfactory.service.AbsFactoryNotifyService;
import cn.caijiajia.channelcore.difference.jingdong.absfactory.util.AbsFactorySecurityManager;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.integration.http.feign.customercenter.CustomerCenterDelegator;
import cn.caijiajia.channelcore.integration.http.feign.egressgateway.EgressGatewayDelegator;
import cn.caijiajia.channelcore.integration.http.feign.sequence.SequenceDelegator;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
class AbsFactoryNotifyServiceTest {

    @Mock
    private EgressGatewayDelegator egressGatewayDelegator;
    @Mock
    private SequenceDelegator sequenceDelegator;
    @Mock
    private CustomerCenterDelegator customerCenterDelegator;
    @Mock
    private AbsFactoryConfig absFactoryConfig;
    @InjectMocks
    private AbsFactoryNotifyService absFactoryNotifyService;
    @Mock
    private AbsFactorySecurityManager absFactorySecurityManager;

    public AbsFactoryNotifyServiceTest() {
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试 creditApplyNotify 方法，验证是否正确调用依赖对象的方法并返回正确的结果。
     */
    @Test
    public void testCreditApplyNotify() {
        // 准备测试数据
        LendOrder lendOrder = new LendOrder();
        lendOrder.setUid("testUid");
        lendOrder.setSerial("testLawId");
        lendOrder.setAmount(10000L);

        CustomerMainDto customerMainDto = new CustomerMainDto();
        customerMainDto.setName("testName");
        customerMainDto.setCertificateNo("testCertNo");
        customerMainDto.setLatestMobile("testMobile");

        when(customerCenterDelegator.queryMainInfo(lendOrder.getUid())).thenReturn(customerMainDto);
        when(absFactoryConfig.getAssetsOrgCode()).thenReturn("testOrgCode");
        when(absFactoryConfig.getAssetsProNo()).thenReturn("testProNo");
        when(absFactoryConfig.getCreditApplyUrl()).thenReturn("testCreditApplyUrl");
        when(absFactoryConfig.getUserBankCard()).thenReturn("testBankCard");

        final Map<String, Object> batchSeqNumMap = Maps.newHashMap();
        batchSeqNumMap.put("value", 1L);
        when(sequenceDelegator.getBatchSeqNum("ABS_FACTORY_TRADE")).thenReturn(batchSeqNumMap);

        AbsFactoryBaseResponse mockResponse = new AbsFactoryBaseResponse();
        mockResponse.setCode(ResponseCode.CF0002.getCode());
        when(egressGatewayDelegator.post(anyString(), anyString(), any(), any())).thenReturn(JSON.toJSONString(mockResponse));

        // 执行测试方法
        AbsFactoryBaseResponse response = absFactoryNotifyService.creditApply(lendOrder);

        // 验证结果
        assertNotNull(response);
        assertEquals(mockResponse.getCode(), response.getCode());
    }

    /**
     * 测试 creditQueryNotify 方法，验证是否正确调用依赖对象的方法并返回正确的结果。
     */
    @Test
    public void testCreditQueryNotify() {
        // 准备测试数据
        String outTradeNo = "testOutTradeNo";
        String applicationNo = "testApplicationNo";

        when(absFactoryConfig.getAssetsOrgCode()).thenReturn("testOrgCode");
        when(absFactoryConfig.getAssetsProNo()).thenReturn("testProNo");
        when(absFactoryConfig.getCreditQueryUrl()).thenReturn("testCreditQueryUrl");

        AbsFactoryBaseResponse mockResponse = new AbsFactoryBaseResponse();
        mockResponse.setCode(ResponseCode.CF0002.getCode());
        when(egressGatewayDelegator.post(anyString(), anyString(), any(), any())).thenReturn(JSON.toJSONString(mockResponse));

        // 执行测试方法
        AbsFactoryBaseResponse response = absFactoryNotifyService.creditQuery(outTradeNo, applicationNo);

        // 验证结果
        assertNotNull(response);
        assertEquals(mockResponse.getCode(), response.getCode());
    }

    /**
     * 测试 notify 方法，验证是否正确构建请求对象、调用外部请求和返回正确的结果。
     */
    @Test
    public void testNotify() {
        // 准备测试数据
        String methodNotifyUrl = "testMethodNotifyUrl";
        Object requestBody = new Object();

        when(absFactoryConfig.getAssetsOrgCode()).thenReturn("testOrgCode");
        when(absFactoryConfig.getAssetsProNo()).thenReturn("testProNo");
        AbsFactoryBaseResponse mockResponse = new AbsFactoryBaseResponse();
        mockResponse.setCode(ResponseCode.CF0002.getCode());
        when(egressGatewayDelegator.post(anyString(), anyString(), any(), any())).thenReturn(JSON.toJSONString(mockResponse));

        // 执行测试方法
        AbsFactoryBaseResponse response = absFactoryNotifyService.notify(methodNotifyUrl, requestBody);

        // 验证结果
        assertNotNull(response);
        assertEquals(mockResponse.getCode(), response.getCode());
    }

    /**
     * 测试 encrypt 方法，验证是否正确对请求参数进行加密。
     *
     * @throws Exception
     */
    @Test
    public void testEncrypt() throws Exception {
        // 准备测试数据
        AbsFactoryBaseRequest baseRequest = new AbsFactoryBaseRequest();
        baseRequest.setBizContent("testBizContent");

        when(absFactorySecurityManager.signEnvelop(anyString())).thenReturn("encryptedBizContent");

        // 使用反射调用私有方法
        Method encryptMethod = AbsFactoryNotifyService.class.getDeclaredMethod("encrypt", AbsFactoryBaseRequest.class);
        encryptMethod.setAccessible(true);
        AbsFactoryBaseRequest encryptedRequest = (AbsFactoryBaseRequest) encryptMethod.invoke(absFactoryNotifyService, baseRequest);

        // 验证结果
        assertNotNull(encryptedRequest);
        assertEquals("encryptedBizContent", encryptedRequest.getBizContent());
    }

    /**
     * 测试 decrypt 方法，验证是否正确对响应参数进行解密。
     */
    @Test
    public void testDecrypt() {
        // 准备测试数据
        String respData = "{\"code\":\"CF0000\",\"bizContent\":\"encryptedBizContent\"}";
        when(absFactorySecurityManager.designEnvelop(anyString())).thenReturn("decryptedBizContent");

        // 执行测试方法
        AbsFactoryBaseResponse decryptedResponse = absFactoryNotifyService.decrypt(respData);

        // 验证结果
        assertNotNull(decryptedResponse);
        assertEquals("decryptedBizContent", decryptedResponse.getBizContent());
    }

    /**
     * 测试 geneOutTradeNo 方法，验证是否正确生成业务流水号。
     *
     * @throws Exception 异常
     */
    @Test
    public void testGeneOutTradeNo() throws Exception {
        // 准备测试数据
        Map<String, Object> batchSeqNumMap = Maps.newHashMap();
        batchSeqNumMap.put("value", 1L);

        when(sequenceDelegator.getBatchSeqNum(anyString())).thenReturn(batchSeqNumMap);
        when(absFactoryConfig.getAssetsOrgCode()).thenReturn("testOrgCode");

        // 使用反射调用私有方法
        Method method = AbsFactoryNotifyService.class.getDeclaredMethod("geneOutTradeNo");
        method.setAccessible(true);
        String outTradeNo = (String) method.invoke(absFactoryNotifyService);

        // 验证结果
        assertNotNull(outTradeNo);
    }

}