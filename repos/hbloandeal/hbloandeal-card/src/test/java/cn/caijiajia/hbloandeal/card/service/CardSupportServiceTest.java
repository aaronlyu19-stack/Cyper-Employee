package cn.caijiajia.hbloandeal.card.service;

import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.base.vo.CardVo;
import cn.caijiajia.customercenter.feignclient.CustomerCardFeignClient;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.CardListShowInfoConfBo;
import cn.caijiajia.hbloandeal.bo.card.CardDetailsConfBo;
import cn.caijiajia.hbloandeal.bo.card.CardView;
import cn.caijiajia.hbloandeal.card.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.common.enums.UnbindCardCheckResultEnums;
import cn.caijiajia.hbloandeal.common.resp.CardDetailsResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.card.query.CardV2QueryService;
import cn.caijiajia.hbloandeal.service.card.query.SignCardProcessor;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * CardSupportService getCardDetails 方法单元测试
 *
 * @author 黄昊
 * @date 2025/12/25
 */
public class CardSupportServiceTest extends BaseMockTest {

    @InjectMocks
    private CardSupportService cardSupportService;

    @Mock
    private CustomerCardFeignClient customerCardFeignClient;

    @Mock
    private CustomerFeignClient customerFeignClient;

    @Mock
    private Configs configs;

    @Mock
    private CardV2QueryService cardV2QueryService;

    @Mock
    private SignCardProcessor signCardProcessor;

    private static final String TEST_CARD_ID = "card123456";
    private static final String TEST_UID = "uid123456";

    @Before
    public void setUp() {
        // 设置 ThreadLocal 中的 uid
        ParameterThreadLocal.setUid(TEST_UID);

        // 初始化基础配置
        initBaseConfig();
    }

    /**
     * 初始化基础配置
     */
    private void initBaseConfig() {
        // 卡详情配置
        CardDetailsConfBo confBo = new CardDetailsConfBo();
        confBo.setCheckUnbindCard(true);
        confBo.setCheckUnbindTimeOut(500);
        confBo.setPageTopTip("温馨提示：请确保卡片信息准确");

        // 卡视图配置
        Map<String, CardView> cardViewSettings = new HashMap<>();
        CardView cardView = new CardView();
        cardView.setLogo("https://example.com/logo.png");
        cardView.setStartColor("#FF0000");
        cardView.setEndColor("#00FF00");
        cardViewSettings.put("招商银行", cardView);

        // 卡列表显示信息配置
        CardListShowInfoConfBo cardListShowInfoConf = new CardListShowInfoConfBo();
        cardListShowInfoConf.setDebitUnbindTips("解绑后将无法使用该卡进行还款");

        when(configs.getCardDetailsConfBo()).thenReturn(confBo);
        when(configs.getCardViewSettings()).thenReturn(cardViewSettings);
        when(configs.getCardListShowInfoConf()).thenReturn(cardListShowInfoConf);
    }

    /**
     * 创建测试用的CardVo对象
     */
    private CardVo createTestCardVo() {
        CardVo cardVo = new CardVo();
        cardVo.setCardId(TEST_CARD_ID);
        cardVo.setCardNo("6214851234566789");
        cardVo.setBankName("招商银行");
        cardVo.setMobile("13800138000");
        cardVo.setName("张三");
        cardVo.setCertificateNo("110101199001011234");
        cardVo.setUid(TEST_UID);
        return cardVo;
    }

    /**
     * 创建测试用的CustomerMainDto对象
     */
    private CustomerMainDto createTestCustomerMainDto() {
        CustomerMainDto customerMainDto = new CustomerMainDto();
        customerMainDto.setUid(TEST_UID);
        customerMainDto.setName("张三");
        return customerMainDto;
    }

    /**
     * 测试：正常获取银行卡详情 - 成功场景
     */
    @Test
    public void testGetCardDetails_Success() {
        // 准备测试数据
        CardVo cardVo = createTestCardVo();
        CardWrapperResp cardWrapperResp = new CardWrapperResp();
        cardWrapperResp.setCardVo(cardVo);

        CustomerMainDto customerMainDto = createTestCustomerMainDto();

        // Mock 返回值
        ResponseData<CardWrapperResp> cardResponseData = new ResponseData<>();
        cardResponseData.setCode(200);
        cardResponseData.setData(cardWrapperResp);

        ResponseData<CustomerMainDto> customerResponseData = new ResponseData<>();
        customerResponseData.setCode(200);
        customerResponseData.setData(customerMainDto);

        when(customerCardFeignClient.getCardByCardId(TEST_CARD_ID)).thenReturn(cardResponseData);
        when(customerFeignClient.queryMainInfo(TEST_UID)).thenReturn(customerResponseData);
        when(cardV2QueryService.getBankLogo(anyString(), anyMap())).thenReturn("https://example.com/logo.png");
        when(cardV2QueryService.getStartColor(anyString(), anyMap())).thenReturn("#FF0000");
        when(cardV2QueryService.getEndColor(anyString(), anyMap())).thenReturn("#00FF00");
        when(signCardProcessor.process(anyString(), anyList())).thenReturn(new HashMap<>());

        // 执行测试
        CardDetailsResp result = cardSupportService.getCardDetails(TEST_CARD_ID);

        // 断言验证
        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getCardInfo());
        Assert.assertEquals("招商银行", result.getCardInfo().getBankName());
        Assert.assertEquals(TEST_CARD_ID, result.getCardInfo().getCardId());
        Assert.assertEquals("6789", result.getCardInfo().getShortCardNo());
        Assert.assertEquals(Boolean.TRUE, result.getUserNameConsistent());
        Assert.assertEquals("解绑后将无法使用该卡进行还款", result.getDebitUnbindTips());
        Assert.assertEquals("温馨提示：请确保卡片信息准确", result.getPageTopTip());
    }

    /**
     * 测试：查询银行卡信息失败 - 返回null
     */
    @Test(expected = CjjClientException.class)
    public void testGetCardDetails_CardQueryFail_ReturnNull() {
        // Mock 返回值
        ResponseData<CardWrapperResp> cardResponseData = new ResponseData<>();
        cardResponseData.setCode(200);
        cardResponseData.setData(null);

        when(customerCardFeignClient.getCardByCardId(TEST_CARD_ID)).thenReturn(cardResponseData);

        // 执行测试 - 应该抛出异常
        cardSupportService.getCardDetails(TEST_CARD_ID);
    }

    /**
     * 测试：查询银行卡信息失败 - CardVo为null
     */
    @Test(expected = CjjClientException.class)
    public void testGetCardDetails_CardVoIsNull() {
        // Mock 返回值
        ResponseData<CardWrapperResp> cardResponseData = new ResponseData<>();
        cardResponseData.setCode(200);
        CardWrapperResp cardWrapperResp = new CardWrapperResp();
        cardWrapperResp.setCardVo(null);
        cardResponseData.setData(cardWrapperResp);

        when(customerCardFeignClient.getCardByCardId(TEST_CARD_ID)).thenReturn(cardResponseData);

        // 执行测试 - 应该抛出异常
        cardSupportService.getCardDetails(TEST_CARD_ID);
    }

    /**
     * 测试：查询用户主信息失败
     */
    @Test(expected = CjjClientException.class)
    public void testGetCardDetails_CustomerQueryFail() {
        // 准备测试数据
        CardVo cardVo = createTestCardVo();
        CardWrapperResp cardWrapperResp = new CardWrapperResp();
        cardWrapperResp.setCardVo(cardVo);

        // Mock 返回值
        ResponseData<CardWrapperResp> cardResponseData = new ResponseData<>();
        cardResponseData.setCode(200);
        cardResponseData.setData(cardWrapperResp);

        ResponseData<CustomerMainDto> customerResponseData = new ResponseData<>();
        customerResponseData.setCode(200);
        customerResponseData.setData(null);

        when(customerCardFeignClient.getCardByCardId(TEST_CARD_ID)).thenReturn(cardResponseData);
        when(customerFeignClient.queryMainInfo(TEST_UID)).thenReturn(customerResponseData);

        // 执行测试 - 应该抛出异常
        cardSupportService.getCardDetails(TEST_CARD_ID);
    }

    /**
     * 测试：用户姓名不一致场景
     */
    @Test
    public void testGetCardDetails_UserNameNotConsistent() {
        // 准备测试数据
        CardVo cardVo = createTestCardVo();
        CardWrapperResp cardWrapperResp = new CardWrapperResp();
        cardWrapperResp.setCardVo(cardVo);

        CustomerMainDto customerMainDto = createTestCustomerMainDto();
        customerMainDto.setName("李四"); // 修改姓名不一致

        // Mock 返回值
        ResponseData<CardWrapperResp> cardResponseData = new ResponseData<>();
        cardResponseData.setCode(200);
        cardResponseData.setData(cardWrapperResp);

        ResponseData<CustomerMainDto> customerResponseData = new ResponseData<>();
        customerResponseData.setCode(200);
        customerResponseData.setData(customerMainDto);

        when(customerCardFeignClient.getCardByCardId(TEST_CARD_ID)).thenReturn(cardResponseData);
        when(customerFeignClient.queryMainInfo(TEST_UID)).thenReturn(customerResponseData);
        when(cardV2QueryService.getBankLogo(anyString(), anyMap())).thenReturn("https://example.com/logo.png");
        when(cardV2QueryService.getStartColor(anyString(), anyMap())).thenReturn("#FF0000");
        when(cardV2QueryService.getEndColor(anyString(), anyMap())).thenReturn("#00FF00");
        when(signCardProcessor.process(anyString(), anyList())).thenReturn(new HashMap<>());

        // 执行测试
        CardDetailsResp result = cardSupportService.getCardDetails(TEST_CARD_ID);

        // 断言验证 - 姓名不一致
        Assert.assertNotNull(result);
        Assert.assertEquals(Boolean.FALSE, result.getUserNameConsistent());
    }

    /**
     * 测试：用户姓名为空场景
     */
    @Test
    public void testGetCardDetails_UserNameIsBlank() {
        // 准备测试数据
        CardVo cardVo = createTestCardVo();
        CardWrapperResp cardWrapperResp = new CardWrapperResp();
        cardWrapperResp.setCardVo(cardVo);

        CustomerMainDto customerMainDto = createTestCustomerMainDto();
        customerMainDto.setName(""); // 设置用户姓名为空

        // Mock 返回值
        ResponseData<CardWrapperResp> cardResponseData = new ResponseData<>();
        cardResponseData.setCode(200);
        cardResponseData.setData(cardWrapperResp);

        ResponseData<CustomerMainDto> customerResponseData = new ResponseData<>();
        customerResponseData.setCode(200);
        customerResponseData.setData(customerMainDto);

        when(customerCardFeignClient.getCardByCardId(TEST_CARD_ID)).thenReturn(cardResponseData);
        when(customerFeignClient.queryMainInfo(TEST_UID)).thenReturn(customerResponseData);
        when(cardV2QueryService.getBankLogo(anyString(), anyMap())).thenReturn("https://example.com/logo.png");
        when(cardV2QueryService.getStartColor(anyString(), anyMap())).thenReturn("#FF0000");
        when(cardV2QueryService.getEndColor(anyString(), anyMap())).thenReturn("#00FF00");
        when(signCardProcessor.process(anyString(), anyList())).thenReturn(new HashMap<>());

        // 执行测试
        CardDetailsResp result = cardSupportService.getCardDetails(TEST_CARD_ID);

        // 断言验证 - 姓名为空返回不一致
        Assert.assertNotNull(result);
        Assert.assertEquals(Boolean.FALSE, result.getUserNameConsistent());
    }

    /**
     * 测试：解绑卡校验开关关闭场景
     */
    @Test
    public void testGetCardDetails_UnbindCheckSwitchOff() {
        // 准备测试数据
        CardVo cardVo = createTestCardVo();
        CardWrapperResp cardWrapperResp = new CardWrapperResp();
        cardWrapperResp.setCardVo(cardVo);

        CustomerMainDto customerMainDto = createTestCustomerMainDto();

        // 关闭解绑卡校验开关
        CardDetailsConfBo confBo = new CardDetailsConfBo();
        confBo.setCheckUnbindCard(false);
        confBo.setCheckUnbindTimeOut(500);
        confBo.setPageTopTip("温馨提示：请确保卡片信息准���");
        when(configs.getCardDetailsConfBo()).thenReturn(confBo);

        // Mock 返回值
        ResponseData<CardWrapperResp> cardResponseData = new ResponseData<>();
        cardResponseData.setCode(200);
        cardResponseData.setData(cardWrapperResp);

        ResponseData<CustomerMainDto> customerResponseData = new ResponseData<>();
        customerResponseData.setCode(200);
        customerResponseData.setData(customerMainDto);

        when(customerCardFeignClient.getCardByCardId(TEST_CARD_ID)).thenReturn(cardResponseData);
        when(customerFeignClient.queryMainInfo(TEST_UID)).thenReturn(customerResponseData);
        when(cardV2QueryService.getBankLogo(anyString(), anyMap())).thenReturn("https://example.com/logo.png");
        when(cardV2QueryService.getStartColor(anyString(), anyMap())).thenReturn("#FF0000");
        when(cardV2QueryService.getEndColor(anyString(), anyMap())).thenReturn("#00FF00");
        when(signCardProcessor.process(anyString(), anyList())).thenReturn(new HashMap<>());

        // 执行测试
        CardDetailsResp result = cardSupportService.getCardDetails(TEST_CARD_ID);

        // 断言验证 - 解绑校验码应该是 UNKNOWN
        Assert.assertNotNull(result);
        Assert.assertEquals(UnbindCardCheckResultEnums.UNKNOWN.name(), result.getUnbindCheckCode());
    }

    /**
     * 测试：解绑卡校验超时场景
     */
    @Test
    public void testGetCardDetails_UnbindCheckTimeout() {
        // 准备测试数据
        CardVo cardVo = createTestCardVo();
        CardWrapperResp cardWrapperResp = new CardWrapperResp();
        cardWrapperResp.setCardVo(cardVo);

        CustomerMainDto customerMainDto = createTestCustomerMainDto();

        // 设置超时时间���0，模拟超时场景
        CardDetailsConfBo confBo = new CardDetailsConfBo();
        confBo.setCheckUnbindCard(true);
        confBo.setCheckUnbindTimeOut(0);
        confBo.setPageTopTip("温馨提示：请确保卡片信息准确");
        when(configs.getCardDetailsConfBo()).thenReturn(confBo);

        // Mock 返回值
        ResponseData<CardWrapperResp> cardResponseData = new ResponseData<>();
        cardResponseData.setCode(200);
        cardResponseData.setData(cardWrapperResp);

        ResponseData<CustomerMainDto> customerResponseData = new ResponseData<>();
        customerResponseData.setCode(200);
        customerResponseData.setData(customerMainDto);

        when(customerCardFeignClient.getCardByCardId(TEST_CARD_ID)).thenReturn(cardResponseData);
        when(customerFeignClient.queryMainInfo(TEST_UID)).thenReturn(customerResponseData);
        when(cardV2QueryService.getBankLogo(anyString(), anyMap())).thenReturn("https://example.com/logo.png");
        when(cardV2QueryService.getStartColor(anyString(), anyMap())).thenReturn("#FF0000");
        when(cardV2QueryService.getEndColor(anyString(), anyMap())).thenReturn("#00FF00");
        when(signCardProcessor.process(anyString(), anyList())).thenReturn(new HashMap<>());

        // 执行测试
        CardDetailsResp result = cardSupportService.getCardDetails(TEST_CARD_ID);

        // 断言验证 - 超时情况下应该返回空的 UnbindCheckResult
        Assert.assertNotNull(result);
        // 超时后会返回空对象，unbindCheckCode为null
        Assert.assertNull(result.getUnbindCheckCode());
    }

    /**
     * 测试：卡号脱敏处理
     */
    @Test
    public void testGetCardDetails_CardNoMasking() {
        // 准备测试数据
        CardVo cardVo = createTestCardVo();
        CardWrapperResp cardWrapperResp = new CardWrapperResp();
        cardWrapperResp.setCardVo(cardVo);

        CustomerMainDto customerMainDto = createTestCustomerMainDto();

        // Mock 返回值
        ResponseData<CardWrapperResp> cardResponseData = new ResponseData<>();
        cardResponseData.setCode(200);
        cardResponseData.setData(cardWrapperResp);

        ResponseData<CustomerMainDto> customerResponseData = new ResponseData<>();
        customerResponseData.setCode(200);
        customerResponseData.setData(customerMainDto);

        when(customerCardFeignClient.getCardByCardId(TEST_CARD_ID)).thenReturn(cardResponseData);
        when(customerFeignClient.queryMainInfo(TEST_UID)).thenReturn(customerResponseData);
        when(cardV2QueryService.getBankLogo(anyString(), anyMap())).thenReturn("https://example.com/logo.png");
        when(cardV2QueryService.getStartColor(anyString(), anyMap())).thenReturn("#FF0000");
        when(cardV2QueryService.getEndColor(anyString(), anyMap())).thenReturn("#00FF00");
        when(signCardProcessor.process(anyString(), anyList())).thenReturn(new HashMap<>());

        // 执行测试
        CardDetailsResp result = cardSupportService.getCardDetails(TEST_CARD_ID);

        // 断言验证 - 卡号应该被脱敏，只显示后4位
        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getCardInfo());
        Assert.assertEquals("6789", result.getCardInfo().getShortCardNo());
        // 脱敏后的卡号应该包含 *
        Assert.assertTrue(result.getCardInfo().getCardNo().contains("*"));
    }

    /**
     * 测试：需要重新签约卡场景
     */
    @Test
    public void testGetCardDetails_NeedSignCard() {
        // 准备测试数据
        CardVo cardVo = createTestCardVo();
        CardWrapperResp cardWrapperResp = new CardWrapperResp();
        cardWrapperResp.setCardVo(cardVo);

        CustomerMainDto customerMainDto = createTestCustomerMainDto();

        // Mock 返回值
        ResponseData<CardWrapperResp> cardResponseData = new ResponseData<>();
        cardResponseData.setCode(200);
        cardResponseData.setData(cardWrapperResp);

        ResponseData<CustomerMainDto> customerResponseData = new ResponseData<>();
        customerResponseData.setCode(200);
        customerResponseData.setData(customerMainDto);

        // Mock 需要重新签约
        Map<String, Boolean> signCardMap = new HashMap<>();
        signCardMap.put("6214851234566789", true);

        when(customerCardFeignClient.getCardByCardId(TEST_CARD_ID)).thenReturn(cardResponseData);
        when(customerFeignClient.queryMainInfo(TEST_UID)).thenReturn(customerResponseData);
        when(cardV2QueryService.getBankLogo(anyString(), anyMap())).thenReturn("https://example.com/logo.png");
        when(cardV2QueryService.getStartColor(anyString(), anyMap())).thenReturn("#FF0000");
        when(cardV2QueryService.getEndColor(anyString(), anyMap())).thenReturn("#00FF00");
        when(signCardProcessor.process(anyString(), anyList())).thenReturn(signCardMap);

        // 执行测试
        CardDetailsResp result = cardSupportService.getCardDetails(TEST_CARD_ID);

        // 断言验证 - needSignCard应该为true
        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getCardInfo());
        Assert.assertEquals(Boolean.TRUE, result.getCardInfo().getNeedSignCard());
    }

    /**
     * 测试：卡号为null的异常场景
     */
    @Test(expected = CjjClientException.class)
    public void testGetCardDetails_CardWrapperRespIsNull() {
        // Mock 返回值 - CardWrapperResp整个对象为null
        ResponseData<CardWrapperResp> cardResponseData = new ResponseData<>();
        cardResponseData.setCode(200);
        cardResponseData.setData(null);

        when(customerCardFeignClient.getCardByCardId(TEST_CARD_ID)).thenReturn(cardResponseData);

        // 执行测试 - 应该抛出异常
        cardSupportService.getCardDetails(TEST_CARD_ID);
    }

    /**
     * 测试：用户信息CustomerMainDto为null的异常场景
     */
    @Test(expected = CjjClientException.class)
    public void testGetCardDetails_CustomerMainDtoIsNull() {
        // 准备测试数据
        CardVo cardVo = createTestCardVo();
        CardWrapperResp cardWrapperResp = new CardWrapperResp();
        cardWrapperResp.setCardVo(cardVo);

        // Mock 返回值
        ResponseData<CardWrapperResp> cardResponseData = new ResponseData<>();
        cardResponseData.setCode(200);
        cardResponseData.setData(cardWrapperResp);

        ResponseData<CustomerMainDto> customerResponseData = new ResponseData<>();
        customerResponseData.setCode(200);
        customerResponseData.setData(null); // CustomerMainDto为null

        when(customerCardFeignClient.getCardByCardId(TEST_CARD_ID)).thenReturn(cardResponseData);
        when(customerFeignClient.queryMainInfo(TEST_UID)).thenReturn(customerResponseData);

        // 执行测试 - 应该抛出异常
        cardSupportService.getCardDetails(TEST_CARD_ID);
    }
}
