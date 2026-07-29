package cn.caijiajia.repayengine.service.impl.function;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.FeignMethodUrlConst;
import cn.caijiajia.repayengine.service.configuration.Configs;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 配置单测
 *
 * @author: wuqingwu
 * @create: 2025/01/20 10:25
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
@MockitoSettings(strictness = Strictness.WARN)
public class ConfigFunctionsTest {

    @InjectMocks
    private ConfigFunctions configFunctions;
    @Mock
    private Configs configs;

    /**
     * 测试通知资金incomeNotifyList接口流水号变更灰度uid - 命中灰度
     */
    @Test
    public void testGrayNotifyListBizSerial_Hit() {
        // 准备测试数据
        String uid = "test123456";
        List<String> grayUidList = Lists.newArrayList("test", "user");

        // Mock配置
        Mockito.when(configs.getNotifyListBizSerialGrayUid()).thenReturn(grayUidList);

        // 执行测试
        boolean result = configFunctions.grayNotifyListBizSerial(uid);

        // 验证结果
        Assert.assertTrue(result);
        Mockito.verify(configs, Mockito.times(1)).getNotifyListBizSerialGrayUid();
    }

    /**
     * 测试通知资金incomeNotifyList接口流水号变更灰度uid - 未命中灰度
     */
    @Test
    public void testGrayNotifyListBizSerial_Miss() {
        // 准备测试数据
        String uid = "other123456";
        List<String> grayUidList = Lists.newArrayList("test", "user");

        // Mock配置
        Mockito.when(configs.getNotifyListBizSerialGrayUid()).thenReturn(grayUidList);

        // 执行测试
        boolean result = configFunctions.grayNotifyListBizSerial(uid);

        // 验证结果
        Assert.assertFalse(result);
        Mockito.verify(configs, Mockito.times(1)).getNotifyListBizSerialGrayUid();
    }

    /**
     * 测试通知资金incomeNotifyList接口流水号变更灰度uid - 空配置列表
     */
    @Test
    public void testGrayNotifyListBizSerial_EmptyList() {
        // 准备测试数据
        String uid = "test123456";
        List<String> grayUidList = Lists.newArrayList();

        // Mock配置
        Mockito.when(configs.getNotifyListBizSerialGrayUid()).thenReturn(grayUidList);

        // 执行测试
        boolean result = configFunctions.grayNotifyListBizSerial(uid);

        // 验证结果
        Assert.assertFalse(result);
        Mockito.verify(configs, Mockito.times(1)).getNotifyListBizSerialGrayUid();
    }

    /**
     * 测试通知资金incomeNotifyList接口流水号变更灰度uid - 多个前缀匹配
     */
    @Test
    public void testGrayNotifyListBizSerial_MultiplePrefix() {
        // 准备测试数据
        String uid = "user987654";
        List<String> grayUidList = Lists.newArrayList("test", "user", "admin");

        // Mock配置
        Mockito.when(configs.getNotifyListBizSerialGrayUid()).thenReturn(grayUidList);

        // 执行测试
        boolean result = configFunctions.grayNotifyListBizSerial(uid);

        // 验证结果
        Assert.assertTrue(result);
        Mockito.verify(configs, Mockito.times(1)).getNotifyListBizSerialGrayUid();
    }

    /**
     * 测试repayResult消息异步判断 - uid为空，返回true（走异步）
     */
    @Test
    public void testCheckRepayResultAsyncByUidPrefix_UidIsNull() {
        // 执行测试
        boolean result = configFunctions.checkRepayResultAsyncByUidPrefix(null);

        // 验证结果：uid为空，应该返回true（保持现状，走异步）
        Assert.assertTrue(result);
    }

    /**
     * 测试repayResult消息异步判断 - uid为空字符串，返回true（走异步）
     */
    @Test
    public void testCheckRepayResultAsyncByUidPrefix_UidIsEmpty() {
        // 执行测试
        boolean result = configFunctions.checkRepayResultAsyncByUidPrefix("");

        // 验证结果：uid为空字符串，应该返回true（保持现状，走异步）
        Assert.assertTrue(result);
    }

    /**
     * 测试repayResult消息异步判断 - 配置为空，返回true（全量走异步）
     */
    @Test
    public void testCheckRepayResultAsyncByUidPrefix_ConfigIsEmpty() {
        // 准备测试数据
        String uid = "123456";
        List<String> uidPrefixList = Lists.newArrayList();

        // Mock配置
        Mockito.when(configs.getRepayResultMsgAsynRepayUids()).thenReturn(uidPrefixList);

        // 执行测试
        boolean result = configFunctions.checkRepayResultAsyncByUidPrefix(uid);

        // 验证结果：配置为空，应该返回true（全量走异步）
        Assert.assertTrue(result);
        Mockito.verify(configs, Mockito.times(1)).getRepayResultMsgAsynRepayUids();
    }

    /**
     * 测试repayResult消息异步判断 - uid命中前缀，返回true（走异步）
     */
    @Test
    public void testCheckRepayResultAsyncByUidPrefix_UidMatch() {
        // 准备测试数据
        String uid = "123456";
        List<String> uidPrefixList = Lists.newArrayList("1", "2", "88");

        // Mock配置
        Mockito.when(configs.getRepayResultMsgAsynRepayUids()).thenReturn(uidPrefixList);

        // 执行测试
        boolean result = configFunctions.checkRepayResultAsyncByUidPrefix(uid);

        // 验证结果：uid命中前缀"1"，应该返回true（走异步）
        Assert.assertTrue(result);
        Mockito.verify(configs, Mockito.times(1)).getRepayResultMsgAsynRepayUids();
    }

    /**
     * 测试repayResult消息异步判断 - uid不命中前缀，返回false（走同步）
     */
    @Test
    public void testCheckRepayResultAsyncByUidPrefix_UidNotMatch() {
        // 准备测试数据
        String uid = "888888";
        List<String> uidPrefixList = Lists.newArrayList("1", "2", "3");

        // Mock配置
        Mockito.when(configs.getRepayResultMsgAsynRepayUids()).thenReturn(uidPrefixList);

        // 执行测试
        boolean result = configFunctions.checkRepayResultAsyncByUidPrefix(uid);

        // 验证结果：uid不命中任何前缀，应该返回false（走同步）
        Assert.assertFalse(result);
        Mockito.verify(configs, Mockito.times(1)).getRepayResultMsgAsynRepayUids();
    }

    /**
     * 测试repayResult消息异步判断 - 多个前缀配置，命中其中一个
     */
    @Test
    public void testCheckRepayResultAsyncByUidPrefix_MultiplePrefix() {
        // 准备测试数据
        String uid = "888999";
        List<String> uidPrefixList = Lists.newArrayList("1", "2", "3", "88");

        // Mock配置
        Mockito.when(configs.getRepayResultMsgAsynRepayUids()).thenReturn(uidPrefixList);

        // 执行测试
        boolean result = configFunctions.checkRepayResultAsyncByUidPrefix(uid);

        // 验证结果：uid命中前缀"88"，应该返回true（走异步）
        Assert.assertTrue(result);
        Mockito.verify(configs, Mockito.times(1)).getRepayResultMsgAsynRepayUids();
    }

    /**
     * 测试repayResult消息异步判断 - 前缀列表包含空字符串
     */
    @Test
    public void testCheckRepayResultAsyncByUidPrefix_PrefixContainsEmpty() {
        // 准备测试数据
        String uid = "888999";
        List<String> uidPrefixList = Lists.newArrayList("", "1", "2");

        // Mock配置
        Mockito.when(configs.getRepayResultMsgAsynRepayUids()).thenReturn(uidPrefixList);

        // 执行测试
        boolean result = configFunctions.checkRepayResultAsyncByUidPrefix(uid);

        // 验证结果：uid不命中"1"和"2"，空字符串被忽略，应该返回false（走同步）
        Assert.assertFalse(result);
        Mockito.verify(configs, Mockito.times(1)).getRepayResultMsgAsynRepayUids();
    }

    /**
     * 测试repayResult消息异步判断 - 全量异步配置（0-9全覆盖）
     */
    @Test
    public void testCheckRepayResultAsyncByUidPrefix_FullAsync() {
        // 准备测试数据
        String uid = "555666";
        List<String> uidPrefixList = Lists.newArrayList("0", "1", "2", "3", "4", "5", "6", "7", "8", "9");

        // Mock配置
        Mockito.when(configs.getRepayResultMsgAsynRepayUids()).thenReturn(uidPrefixList);

        // 执行测试
        boolean result = configFunctions.checkRepayResultAsyncByUidPrefix(uid);

        // 验证结果：uid命中前缀"5"，应该返回true（走异步）
        Assert.assertTrue(result);
        Mockito.verify(configs, Mockito.times(1)).getRepayResultMsgAsynRepayUids();
    }


}
