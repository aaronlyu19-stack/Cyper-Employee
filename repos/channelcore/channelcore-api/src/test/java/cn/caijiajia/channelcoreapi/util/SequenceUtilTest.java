package cn.caijiajia.channelcoreapi.util;


import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.config.SeqGenerateRule;
import cn.caijiajia.channelcoreapi.constants.SequenceKeyEnum;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.sequence.client.SequenceClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * SequenceUtil 单元测试类
 *
 * @author liuchenglong
 * @date 2025-10-11 17:17
 */
@ExtendWith(MockitoExtension.class)
class SequenceUtilTest {

    @InjectMocks
    private SequenceUtil sequenceUtil;

    @Mock
    private SequenceClient sequenceClient;

    @Mock
    private ChannelApiConfigs channelApiConfigs;


    /**
     * TC001: channel 为空，抛出 ApiBizException
     */
    @Test
    void testGetSeqNo_ChannelIsNull() {
        assertThrows(ApiBizException.class, () -> sequenceUtil.getSeqNo(null, SequenceKeyEnum.GUARANTEE_DEDUCT_APPLY));
    }

    /**
     * TC002: sequenceKeyEnum 为 null，抛出 ApiBizException
     */
    @Test
    void testGetSeqNo_SequenceKeyEnumIsNull() {
        assertThrows(ApiBizException.class, () -> sequenceUtil.getSeqNo("channel", null));
    }

    /**
     * TC003: channelSeqGenerateRule 为空，返回 null
     */
    @Test
    void testGetSeqNo_ChannelSeqGenerateRuleIsNull() {
        when(channelApiConfigs.getChannelSeqGenerateRule()).thenReturn(null);
        assertNull(sequenceUtil.getSeqNo("channel", SequenceKeyEnum.GUARANTEE_DEDUCT_APPLY));
    }

    /**
     * TC004: channelSeqGenerateRule 不包含 channel，返回 null
     */
    @Test
    void testGetSeqNo_ChannelSeqGenerateRuleDoesNotContainChannel() {
        Map<String, Map<String, SeqGenerateRule>> channelSeqGenerateRule = new HashMap<>();
        when(channelApiConfigs.getChannelSeqGenerateRule()).thenReturn(channelSeqGenerateRule);
        assertNull(sequenceUtil.getSeqNo("channel", SequenceKeyEnum.GUARANTEE_DEDUCT_APPLY));
    }

    /**
     * TC005: seqGenerateRule 为 null，返回 null
     */
    @Test
    void testGetSeqNo_SeqGenerateRuleIsNull() {
        Map<String, Map<String, SeqGenerateRule>> channelSeqGenerateRule = new HashMap<>();
        channelSeqGenerateRule.put("channel", new HashMap<>());
        when(channelApiConfigs.getChannelSeqGenerateRule()).thenReturn(channelSeqGenerateRule);
        assertNull(sequenceUtil.getSeqNo("channel", SequenceKeyEnum.GUARANTEE_DEDUCT_APPLY));
    }

    /**
     * TC006: sequenceClient.getBatchSeqNum() 抛出异常，抛出 ApiBizException
     */
    @Test
    void testGetSeqNo_GetBatchSeqNumThrowsException() {
        Map<String, Map<String, SeqGenerateRule>> channelSeqGenerateRule = new HashMap<>();
        Map<String, SeqGenerateRule> ruleMap = new HashMap<>();
        ruleMap.put("GUARANTEE_DEDUCT_APPLY", SeqGenerateRule.builder().prefix("PRE").dateStyle("yyyyMMdd").length(10).build());
        channelSeqGenerateRule.put("channel", ruleMap);
        when(channelApiConfigs.getChannelSeqGenerateRule()).thenReturn(channelSeqGenerateRule);
        when(sequenceClient.getBatchSeqNum("GUARANTEE_DEDUCT_APPLY")).thenThrow(new RuntimeException("异常"));
        assertThrows(ApiBizException.class, () -> sequenceUtil.getSeqNo("channel", SequenceKeyEnum.GUARANTEE_DEDUCT_APPLY));
    }

    /**
     * TC007: suffixLength <= 0，抛出 ApiBizException
     */
    @Test
    void testGetSeqNo_SuffixLengthInvalid() {
        Map<String, Map<String, SeqGenerateRule>> channelSeqGenerateRule = new HashMap<>();
        Map<String, SeqGenerateRule> ruleMap = new HashMap<>();
        ruleMap.put("GUARANTEE_DEDUCT_APPLY", SeqGenerateRule.builder().prefix("PREFIX").dateStyle("yyyyMMdd").length(5).build());
        channelSeqGenerateRule.put("channel", ruleMap);
        when(channelApiConfigs.getChannelSeqGenerateRule()).thenReturn(channelSeqGenerateRule);
        Map<String, Object> sequenceData = new HashMap<>();
        sequenceData.put("date", System.currentTimeMillis());
        sequenceData.put("value", 1);
        when(sequenceClient.getBatchSeqNum("GUARANTEE_DEDUCT_APPLY")).thenReturn(sequenceData);
        assertThrows(ApiBizException.class, () -> sequenceUtil.getSeqNo("channel", SequenceKeyEnum.GUARANTEE_DEDUCT_APPLY));
    }

    /**
     * TC008: 正常流程，返回格式化后的序列号
     */
    @Test
    void testGetSeqNo_NormalFlow() {
        Map<String, Map<String, SeqGenerateRule>> channelSeqGenerateRule = new HashMap<>();
        Map<String, SeqGenerateRule> ruleMap = new HashMap<>();
        ruleMap.put("GUARANTEE_DEDUCT_APPLY", SeqGenerateRule.builder().prefix("PRE").dateStyle("yyyyMMdd").length(20).build());
        channelSeqGenerateRule.put("channel", ruleMap);
        when(channelApiConfigs.getChannelSeqGenerateRule()).thenReturn(channelSeqGenerateRule);
        Map<String, Object> sequenceData = new HashMap<>();
        sequenceData.put("date", System.currentTimeMillis());
        sequenceData.put("value", 1);
        when(sequenceClient.getBatchSeqNum("GUARANTEE_DEDUCT_APPLY")).thenReturn(sequenceData);
        String result = sequenceUtil.getSeqNo("channel", SequenceKeyEnum.GUARANTEE_DEDUCT_APPLY);
        assertNotNull(result);
        assertTrue(result.startsWith("PRE"));
    }
}