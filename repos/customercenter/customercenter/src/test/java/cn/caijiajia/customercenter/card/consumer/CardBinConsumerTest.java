package cn.caijiajia.customercenter.card.consumer;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.enums.CardTypeEnum;
import cn.caijiajia.customercenter.base.msg.CardBinMsg;
import cn.caijiajia.customercenter.card.bo.BankNameMappingRuleConfig;
import cn.caijiajia.customercenter.card.configuration.CardConfigs;
import cn.caijiajia.customercenter.card.po.CardBin;
import cn.caijiajia.customercenter.card.repository.CardBinRepo;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CardBinConsumer 单元测试类
 *
 * @author Claude Code
 * @date 2025/10/24
 */
public class CardBinConsumerTest extends BaseMockTest {

    @InjectMocks
    private CardBinConsumer cardBinConsumer;

    @Mock
    private CardBinRepo cardBinRepo;

    @Mock
    private CardConfigs configs;

    private CardBinMsg cardBinMsg;

    @Before
    public void setUp() {
        // 初始化基础测试数据
        cardBinMsg = new CardBinMsg();
        cardBinMsg.setCardBin("622202");
        cardBinMsg.setCardType("DEBIT");
        cardBinMsg.setCardNoLength(19);
        cardBinMsg.setBankName("中国工商银行股份有限公司");
        cardBinMsg.setBankShortName("工商银行");
        cardBinMsg.setBankAbbr("ICBC");
        cardBinMsg.setCardName("工银借记卡");
        cardBinMsg.setBankCode("01020000");
    }

    // ==================== receiveCardBinInfo 测试 ====================

    /**
     * 测试接收CardBinMsg：开关关闭，不处理消息
     */
    @Test
    public void testReceiveCardBinInfo_SwitchOff_NoProcessing() {
        // Mock 配置开关为关闭状态
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(0);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证：没有调用任何repository方法
        verify(cardBinRepo, never()).getCardBin(anyString(), anyInt());
        verify(cardBinRepo, never()).save(any(CardBin.class));
    }

    /**
     * 测试接收CardBinMsg：开关打开，参数校验失败（bankName为空）
     */
    @Test
    public void testReceiveCardBinInfo_BankNameBlank_NoProcessing() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);

        // 设置bankName为空
        cardBinMsg.setBankName("");

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证：没有调用repository方法
        verify(cardBinRepo, never()).getCardBin(anyString(), anyInt());
        verify(cardBinRepo, never()).save(any(CardBin.class));
    }

    /**
     * 测试接收CardBinMsg：开关打开，参数校验失败（cardBin为空）
     */
    @Test
    public void testReceiveCardBinInfo_CardBinBlank_NoProcessing() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);

        // 设置cardBin为空
        cardBinMsg.setCardBin(null);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证：没有调用repository方法
        verify(cardBinRepo, never()).getCardBin(anyString(), anyInt());
        verify(cardBinRepo, never()).save(any(CardBin.class));
    }

    /**
     * 测试接收CardBinMsg：开关打开，参数校验失败（cardType为空）
     */
    @Test
    public void testReceiveCardBinInfo_CardTypeBlank_NoProcessing() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);

        // 设置cardType为空
        cardBinMsg.setCardType("");

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证：没有调用repository方法
        verify(cardBinRepo, never()).getCardBin(anyString(), anyInt());
        verify(cardBinRepo, never()).save(any(CardBin.class));
    }

    /**
     * 测试接收CardBinMsg：开关打开，参数校验失败（cardNoLength为null）
     */
    @Test
    public void testReceiveCardBinInfo_CardNoLengthNull_NoProcessing() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);

        // 设置cardNoLength为null
        cardBinMsg.setCardNoLength(null);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证：没有调用repository方法
        verify(cardBinRepo, never()).getCardBin(anyString(), anyInt());
        verify(cardBinRepo, never()).save(any(CardBin.class));
    }

    /**
     * 测试接收CardBinMsg：开关打开，参数校验失败（cardNoLength为负数）
     */
    @Test
    public void testReceiveCardBinInfo_CardNoLengthNegative_NoProcessing() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);

        // 设置cardNoLength为负数
        cardBinMsg.setCardNoLength(-1);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证：没有调用repository方法
        verify(cardBinRepo, never()).getCardBin(anyString(), anyInt());
        verify(cardBinRepo, never()).save(any(CardBin.class));
    }

    /**
     * 测试接收CardBinMsg：开关打开，参数校验失败（cardNoLength为0）
     */
    @Test
    public void testReceiveCardBinInfo_CardNoLengthZero_NoProcessing() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);

        // 设置cardNoLength为0
        cardBinMsg.setCardNoLength(0);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证：没有调用repository方法
        verify(cardBinRepo, never()).getCardBin(anyString(), anyInt());
        verify(cardBinRepo, never()).save(any(CardBin.class));
    }

    /**
     * 测试接收CardBinMsg：开关打开，卡类型不支持
     */
    @Test
    public void testReceiveCardBinInfo_InvalidCardType_NoProcessing() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);

        // 设置不支持的卡类型
        cardBinMsg.setCardType("UNKNOWN");

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证：没有调用repository方法
        verify(cardBinRepo, never()).getCardBin(anyString(), anyInt());
        verify(cardBinRepo, never()).save(any(CardBin.class));
    }

    /**
     * 测试接收CardBinMsg：卡bin已存在，不同步
     */
    @Test
    public void testReceiveCardBinInfo_CardBinExists_NoSync() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);

        // Mock cardBin已存在
        CardBin existingCardBin = new CardBin();
        existingCardBin.setCardBin("622202");
        when(cardBinRepo.getCardBin("622202", 19)).thenReturn(existingCardBin);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证：查询了cardBin，但没有保存
        verify(cardBinRepo, times(1)).getCardBin("622202", 19);
        verify(cardBinRepo, never()).save(any(CardBin.class));
    }

    /**
     * 测试接收CardBinMsg：正常同步，使用bankShortName
     */
    @Test
    public void testReceiveCardBinInfo_SyncWithBankShortName_Success() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);

        // Mock cardBin不存在
        when(cardBinRepo.getCardBin("622202", 19)).thenReturn(null);

        // Mock 配置
        Map<String, String> baofuCodeMapping = new HashMap<>();
        baofuCodeMapping.put("工商银行", "ICBC");
        when(configs.getBaofuBankCodeMapping()).thenReturn(baofuCodeMapping);

        // Mock supernetBankNo查询
        CardBin supernetBankCardBin = new CardBin();
        supernetBankCardBin.setSupernetBankNo("102100099996");
        when(cardBinRepo.findSupernetBankNoByBankName("工商银行")).thenReturn(supernetBankCardBin);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证保存的数据
        ArgumentCaptor<CardBin> captor = ArgumentCaptor.forClass(CardBin.class);
        verify(cardBinRepo, times(1)).save(captor.capture());

        CardBin savedCardBin = captor.getValue();
        assertEquals("622202", savedCardBin.getCardBin());
        assertEquals(19, savedCardBin.getLength().intValue());
        assertEquals("DEBIT", savedCardBin.getCardType());
        assertEquals("工银借记卡", savedCardBin.getCardName());
        assertEquals("01020000", savedCardBin.getUnipayBankCode());
        assertEquals("paymentengine", savedCardBin.getDataSource());
        assertEquals("中国工商银行股份有限公司", savedCardBin.getSupernetBankCode());
        assertEquals("工商银行", savedCardBin.getBankName());
        assertEquals("ICBC", savedCardBin.getBaofuBankCode());
        assertEquals("102100099996", savedCardBin.getSupernetBankNo());
    }

    /**
     * 测试接收CardBinMsg：正常同步，使用bankAbbr
     */
    @Test
    public void testReceiveCardBinInfo_SyncWithBankAbbr_Success() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);

        // 清空bankShortName，使用bankAbbr
        cardBinMsg.setBankShortName(null);

        // Mock cardBin不存在
        when(cardBinRepo.getCardBin("622202", 19)).thenReturn(null);

        // Mock 配置：不设置baofuBankCodeMapping，直接使用bankAbbr
        when(configs.getBaofuBankCodeMapping()).thenReturn(null);

        // Mock supernetBankNo查询为null
        when(cardBinRepo.findSupernetBankNoByBankName(anyString())).thenReturn(null);

        // Mock bankNameMappingRuleConfig
        BankNameMappingRuleConfig ruleConfig = new BankNameMappingRuleConfig();
        Map<String, Map<String, String>> rules = new HashMap<>();
        Map<String, String> equalsRule = new HashMap<>();
        equalsRule.put("中国工商银行股份有限公司", "工商银行");
        rules.put("equals", equalsRule);
        ruleConfig.setRules(rules);
        ruleConfig.setRulePriority(Lists.newArrayList("equals", "contains", "regex"));
        when(configs.getBankNameMappingRuleConfig()).thenReturn(ruleConfig);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证保存的数据
        ArgumentCaptor<CardBin> captor = ArgumentCaptor.forClass(CardBin.class);
        verify(cardBinRepo, times(1)).save(captor.capture());

        CardBin savedCardBin = captor.getValue();
        assertEquals("622202", savedCardBin.getCardBin());
        assertEquals("工商银行", savedCardBin.getBankName());
        assertEquals("ICBC", savedCardBin.getBaofuBankCode()); // 使用了bankAbbr
        assertEquals("", savedCardBin.getSupernetBankNo()); // 没有找到supernetBankNo
    }

    /**
     * 测试接收CardBinMsg：cardName为null时使用空字符串
     */
    @Test
    public void testReceiveCardBinInfo_CardNameNull_UseEmptyString() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);

        // 设置cardName为null
        cardBinMsg.setCardName(null);

        // Mock cardBin不存在
        when(cardBinRepo.getCardBin("622202", 19)).thenReturn(null);

        // Mock 配置
        when(configs.getBankNameMappingRuleConfig()).thenReturn(null);
        when(configs.getBaofuBankCodeMapping()).thenReturn(null);
        when(cardBinRepo.findSupernetBankNoByBankName(anyString())).thenReturn(null);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证保存的数据
        ArgumentCaptor<CardBin> captor = ArgumentCaptor.forClass(CardBin.class);
        verify(cardBinRepo, times(1)).save(captor.capture());

        CardBin savedCardBin = captor.getValue();
        assertEquals("", savedCardBin.getCardName()); // cardName为null时使用空字符串
    }

    /**
     * 测试接收CardBinMsg：bankShortName为空，使用清洗后的bankName
     */
    @Test
    public void testReceiveCardBinInfo_BankShortNameBlank_UseCleanedBankName() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);

        // 设置bankShortName为空
        cardBinMsg.setBankShortName("");

        // Mock cardBin不存在
        when(cardBinRepo.getCardBin("622202", 19)).thenReturn(null);

        // Mock bankNameMappingRuleConfig：contains规则
        BankNameMappingRuleConfig ruleConfig = new BankNameMappingRuleConfig();
        Map<String, Map<String, String>> rules = new HashMap<>();
        Map<String, String> containsRule = new HashMap<>();
        containsRule.put("工商银行", "工行");
        rules.put("contains", containsRule);
        ruleConfig.setRules(rules);
        ruleConfig.setRulePriority(Lists.newArrayList("equals", "contains", "regex"));
        when(configs.getBankNameMappingRuleConfig()).thenReturn(ruleConfig);

        when(configs.getBaofuBankCodeMapping()).thenReturn(null);
        when(cardBinRepo.findSupernetBankNoByBankName("工行")).thenReturn(null);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证保存的数据
        ArgumentCaptor<CardBin> captor = ArgumentCaptor.forClass(CardBin.class);
        verify(cardBinRepo, times(1)).save(captor.capture());

        CardBin savedCardBin = captor.getValue();
        assertEquals("工行", savedCardBin.getBankName()); // 使用了清洗后的银行名称
    }

    /**
     * 测试银行名称清洗：equals规则匹配
     */
    @Test
    public void testReceiveCardBinInfo_BankNameCleaning_EqualsRule() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);
        cardBinMsg.setBankShortName(null);

        // Mock cardBin不存在
        when(cardBinRepo.getCardBin("622202", 19)).thenReturn(null);

        // Mock bankNameMappingRuleConfig：equals规则
        BankNameMappingRuleConfig ruleConfig = new BankNameMappingRuleConfig();
        Map<String, Map<String, String>> rules = new HashMap<>();
        Map<String, String> equalsRule = new HashMap<>();
        equalsRule.put("中国工商银行股份有限公司", "工商银行");
        rules.put("equals", equalsRule);
        ruleConfig.setRules(rules);
        ruleConfig.setRulePriority(Lists.newArrayList("equals", "contains", "regex"));
        when(configs.getBankNameMappingRuleConfig()).thenReturn(ruleConfig);

        when(configs.getBaofuBankCodeMapping()).thenReturn(null);
        when(cardBinRepo.findSupernetBankNoByBankName("工商银行")).thenReturn(null);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证保存的数据
        ArgumentCaptor<CardBin> captor = ArgumentCaptor.forClass(CardBin.class);
        verify(cardBinRepo, times(1)).save(captor.capture());

        CardBin savedCardBin = captor.getValue();
        assertEquals("工商银行", savedCardBin.getBankName()); // equals规则匹配成功
    }

    /**
     * 测试银行名称清洗：contains规则匹配
     */
    @Test
    public void testReceiveCardBinInfo_BankNameCleaning_ContainsRule() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);
        cardBinMsg.setBankShortName(null);

        // Mock cardBin不存在
        when(cardBinRepo.getCardBin("622202", 19)).thenReturn(null);

        // Mock bankNameMappingRuleConfig：contains规则
        BankNameMappingRuleConfig ruleConfig = new BankNameMappingRuleConfig();
        Map<String, Map<String, String>> rules = new HashMap<>();
        Map<String, String> containsRule = new HashMap<>();
        containsRule.put("工商银行", "ICBC");
        rules.put("contains", containsRule);
        ruleConfig.setRules(rules);
        ruleConfig.setRulePriority(Lists.newArrayList("contains"));
        when(configs.getBankNameMappingRuleConfig()).thenReturn(ruleConfig);

        when(configs.getBaofuBankCodeMapping()).thenReturn(null);
        when(cardBinRepo.findSupernetBankNoByBankName("ICBC")).thenReturn(null);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证保存的数据
        ArgumentCaptor<CardBin> captor = ArgumentCaptor.forClass(CardBin.class);
        verify(cardBinRepo, times(1)).save(captor.capture());

        CardBin savedCardBin = captor.getValue();
        assertEquals("ICBC", savedCardBin.getBankName()); // contains规则匹配成功
    }

    /**
     * 测试银行名称清洗：regex规则匹配
     */
    @Test
    public void testReceiveCardBinInfo_BankNameCleaning_RegexRule() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);
        cardBinMsg.setBankShortName(null);

        // Mock cardBin不存在
        when(cardBinRepo.getCardBin("622202", 19)).thenReturn(null);

        // Mock bankNameMappingRuleConfig：regex规则
        BankNameMappingRuleConfig ruleConfig = new BankNameMappingRuleConfig();
        Map<String, Map<String, String>> rules = new HashMap<>();
        Map<String, String> regexRule = new HashMap<>();
        regexRule.put(".*工商银行.*", "ICBC");
        rules.put("regex", regexRule);
        ruleConfig.setRules(rules);
        ruleConfig.setRulePriority(Lists.newArrayList("regex"));
        when(configs.getBankNameMappingRuleConfig()).thenReturn(ruleConfig);

        when(configs.getBaofuBankCodeMapping()).thenReturn(null);
        when(cardBinRepo.findSupernetBankNoByBankName("ICBC")).thenReturn(null);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证保存的数据
        ArgumentCaptor<CardBin> captor = ArgumentCaptor.forClass(CardBin.class);
        verify(cardBinRepo, times(1)).save(captor.capture());

        CardBin savedCardBin = captor.getValue();
        assertEquals("ICBC", savedCardBin.getBankName()); // regex规则匹配成功
    }

    /**
     * 测试银行名称清洗：无规则配置，使用原始bankName
     */
    @Test
    public void testReceiveCardBinInfo_BankNameCleaning_NoRuleConfig() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);
        cardBinMsg.setBankShortName(null);

        // Mock cardBin不存在
        when(cardBinRepo.getCardBin("622202", 19)).thenReturn(null);

        // Mock bankNameMappingRuleConfig为null
        when(configs.getBankNameMappingRuleConfig()).thenReturn(null);

        when(configs.getBaofuBankCodeMapping()).thenReturn(null);
        when(cardBinRepo.findSupernetBankNoByBankName("中国工商银行股份有限公司")).thenReturn(null);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证保存的数据
        ArgumentCaptor<CardBin> captor = ArgumentCaptor.forClass(CardBin.class);
        verify(cardBinRepo, times(1)).save(captor.capture());

        CardBin savedCardBin = captor.getValue();
        assertEquals("中国工商银行股份有限公司", savedCardBin.getBankName()); // 使用原始bankName
    }

    /**
     * 测试银行名称清洗：rulePriority为空，使用原始bankName
     */
    @Test
    public void testReceiveCardBinInfo_BankNameCleaning_EmptyRulePriority() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);
        cardBinMsg.setBankShortName(null);

        // Mock cardBin不存在
        when(cardBinRepo.getCardBin("622202", 19)).thenReturn(null);

        // Mock bankNameMappingRuleConfig：rulePriority为空
        BankNameMappingRuleConfig ruleConfig = new BankNameMappingRuleConfig();
        ruleConfig.setRulePriority(Lists.newArrayList());
        when(configs.getBankNameMappingRuleConfig()).thenReturn(ruleConfig);

        when(configs.getBaofuBankCodeMapping()).thenReturn(null);
        when(cardBinRepo.findSupernetBankNoByBankName("中国工商银行股份有限公司")).thenReturn(null);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证保存的数据
        ArgumentCaptor<CardBin> captor = ArgumentCaptor.forClass(CardBin.class);
        verify(cardBinRepo, times(1)).save(captor.capture());

        CardBin savedCardBin = captor.getValue();
        assertEquals("中国工商银行股份有限公司", savedCardBin.getBankName()); // 使用原始bankName
    }

    /**
     * 测试银行名称清洗：规则映射为空，使用原始bankName
     */
    @Test
    public void testReceiveCardBinInfo_BankNameCleaning_EmptyRuleMapping() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);
        cardBinMsg.setBankShortName(null);

        // Mock cardBin不存在
        when(cardBinRepo.getCardBin("622202", 19)).thenReturn(null);

        // Mock bankNameMappingRuleConfig：规则映射为空
        BankNameMappingRuleConfig ruleConfig = new BankNameMappingRuleConfig();
        Map<String, Map<String, String>> rules = new HashMap<>();
        rules.put("equals", new HashMap<>());
        ruleConfig.setRules(rules);
        ruleConfig.setRulePriority(Lists.newArrayList("equals"));
        when(configs.getBankNameMappingRuleConfig()).thenReturn(ruleConfig);

        when(configs.getBaofuBankCodeMapping()).thenReturn(null);
        when(cardBinRepo.findSupernetBankNoByBankName("中国工商银行股份有限公司")).thenReturn(null);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证保存的数据
        ArgumentCaptor<CardBin> captor = ArgumentCaptor.forClass(CardBin.class);
        verify(cardBinRepo, times(1)).save(captor.capture());

        CardBin savedCardBin = captor.getValue();
        assertEquals("中国工商银行股份有限公司", savedCardBin.getBankName()); // 使用原始bankName
    }

    /**
     * 测试银行名称清洗：规则匹配失败，使用原始bankName
     */
    @Test
    public void testReceiveCardBinInfo_BankNameCleaning_NoRuleMatch() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);
        cardBinMsg.setBankShortName(null);

        // Mock cardBin不存在
        when(cardBinRepo.getCardBin("622202", 19)).thenReturn(null);

        // Mock bankNameMappingRuleConfig：equals规则，但不匹配
        BankNameMappingRuleConfig ruleConfig = new BankNameMappingRuleConfig();
        Map<String, Map<String, String>> rules = new HashMap<>();
        Map<String, String> equalsRule = new HashMap<>();
        equalsRule.put("中国农业银行", "农业银行");
        rules.put("equals", equalsRule);
        ruleConfig.setRules(rules);
        ruleConfig.setRulePriority(Lists.newArrayList("equals"));
        when(configs.getBankNameMappingRuleConfig()).thenReturn(ruleConfig);

        when(configs.getBaofuBankCodeMapping()).thenReturn(null);
        when(cardBinRepo.findSupernetBankNoByBankName("中国工商银行股份有限公司")).thenReturn(null);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证保存的数据
        ArgumentCaptor<CardBin> captor = ArgumentCaptor.forClass(CardBin.class);
        verify(cardBinRepo, times(1)).save(captor.capture());

        CardBin savedCardBin = captor.getValue();
        assertEquals("中国工商银行股份有限公司", savedCardBin.getBankName()); // 使用原始bankName
    }

    /**
     * 测试银行名称清洗：清洗过程抛出异常，使用原始bankName
     * 注意：源代码中对异常进行了捕获和日志记录，不会向外抛出
     */
    @Test
    public void testReceiveCardBinInfo_BankNameCleaning_ExceptionThrown() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);
        cardBinMsg.setBankShortName(null);

        // Mock cardBin不存在
        when(cardBinRepo.getCardBin("622202", 19)).thenReturn(null);

        // Mock bankNameMappingRuleConfig：模拟配置异常的情况
        // 由于源代码中捕获了异常，我们测试异常被捕获后的行为
        BankNameMappingRuleConfig ruleConfig = new BankNameMappingRuleConfig();
        // 设置一个会导致匹配时异常的配置（通过regex规则）
        Map<String, Map<String, String>> rules = new HashMap<>();
        Map<String, String> regexRule = new HashMap<>();
        // 使用无效的正则表达式
        regexRule.put("[", "工商银行"); // 无效正则表达式
        rules.put("regex", regexRule);
        ruleConfig.setRules(rules);
        ruleConfig.setRulePriority(Lists.newArrayList("regex"));
        when(configs.getBankNameMappingRuleConfig()).thenReturn(ruleConfig);

        when(configs.getBaofuBankCodeMapping()).thenReturn(null);
        when(cardBinRepo.findSupernetBankNoByBankName("中国工商银行股份有限公司")).thenReturn(null);

        // 执行测试（异常会被内部捕获，不会向外抛出）
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证保存的数据
        ArgumentCaptor<CardBin> captor = ArgumentCaptor.forClass(CardBin.class);
        verify(cardBinRepo, times(1)).save(captor.capture());

        CardBin savedCardBin = captor.getValue();
        assertEquals("中国工商银行股份有限公司", savedCardBin.getBankName()); // 异常后使用原始bankName
    }

    /**
     * 测试参数校验：捕获IllegalArgumentException
     */
    @Test
    public void testReceiveCardBinInfo_ParamsCheck_IllegalArgumentException() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);

        // 设置cardType为无效值，会触发CardTypeEnum.isValid检查
        cardBinMsg.setCardType("INVALID_TYPE");

        // 执行测试（不应该抛出异常，而是记录日志并返回）
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证：没有调用repository方法
        verify(cardBinRepo, never()).getCardBin(anyString(), anyInt());
        verify(cardBinRepo, never()).save(any(CardBin.class));
    }

    /**
     * 测试完整流程：CREDIT卡类型
     */
    @Test
    public void testReceiveCardBinInfo_CreditCardType_Success() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);

        // 设置为信用卡
        cardBinMsg.setCardType("CREDIT");

        // Mock cardBin不存在
        when(cardBinRepo.getCardBin("622202", 19)).thenReturn(null);

        when(configs.getBankNameMappingRuleConfig()).thenReturn(null);
        when(configs.getBaofuBankCodeMapping()).thenReturn(null);
        when(cardBinRepo.findSupernetBankNoByBankName(anyString())).thenReturn(null);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证保存的数据
        ArgumentCaptor<CardBin> captor = ArgumentCaptor.forClass(CardBin.class);
        verify(cardBinRepo, times(1)).save(captor.capture());

        CardBin savedCardBin = captor.getValue();
        assertEquals("CREDIT", savedCardBin.getCardType()); // 信用卡类型
    }

    /**
     * 测试完整流程：bankCode为null
     */
    @Test
    public void testReceiveCardBinInfo_BankCodeNull_Success() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);

        // 设置bankCode为null
        cardBinMsg.setBankCode(null);

        // Mock cardBin不存在
        when(cardBinRepo.getCardBin("622202", 19)).thenReturn(null);

        when(configs.getBankNameMappingRuleConfig()).thenReturn(null);
        when(configs.getBaofuBankCodeMapping()).thenReturn(null);
        when(cardBinRepo.findSupernetBankNoByBankName(anyString())).thenReturn(null);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证保存的数据
        ArgumentCaptor<CardBin> captor = ArgumentCaptor.forClass(CardBin.class);
        verify(cardBinRepo, times(1)).save(captor.capture());

        CardBin savedCardBin = captor.getValue();
        assertNull(savedCardBin.getUnipayBankCode()); // bankCode为null
    }

    /**
     * 测试完整流程：所有可选字段都为null
     */
    @Test
    public void testReceiveCardBinInfo_AllOptionalFieldsNull_Success() {
        when(configs.getCardOnlineMsgDealSwitch()).thenReturn(1);

        // 设置所有可选字段为null
        cardBinMsg.setCardName(null);
        cardBinMsg.setBankCode(null);
        cardBinMsg.setBankShortName(null);
        cardBinMsg.setBankAbbr(null);

        // Mock cardBin不存在
        when(cardBinRepo.getCardBin("622202", 19)).thenReturn(null);

        when(configs.getBankNameMappingRuleConfig()).thenReturn(null);
        when(configs.getBaofuBankCodeMapping()).thenReturn(null);
        when(cardBinRepo.findSupernetBankNoByBankName(anyString())).thenReturn(null);

        // 执行测试
        cardBinConsumer.receiveCardBinInfo(cardBinMsg);

        // 验证保存的数据
        ArgumentCaptor<CardBin> captor = ArgumentCaptor.forClass(CardBin.class);
        verify(cardBinRepo, times(1)).save(captor.capture());

        CardBin savedCardBin = captor.getValue();
        assertEquals("", savedCardBin.getCardName());
        assertNull(savedCardBin.getUnipayBankCode());
        assertNull(savedCardBin.getBaofuBankCode());
        assertEquals("", savedCardBin.getSupernetBankNo());
    }
}
