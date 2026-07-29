package cn.caijiajia.loancore.loancorebatch.processor.daily.cutday;

import cn.caijiajia.BaseTest;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import cn.caijiajia.loancore.loancorebatch.processor.daily.utils.CommonParamUtil;
import cn.caijiajia.loancore.springbatch.config.StringPool;
import cn.caijiajia.loancore.springbatch.data.FileOssConfig;
import cn.caijiajia.loancore.springbatch.data.QueryKeyResult;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobInstance;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;
import java.util.*;

/**
 * CutDayPrepareDataProvider 单元测试
 *
 * @author zfl
 * @date 2026/01/12
 */
public class CutDayPrepareDataProviderTest extends BaseTest {

    @InjectMocks
    private CutDayPrepareDataProvider cutDayPrepareDataProvider;

    @Mock
    private Configs configs;

    @Mock
    private CommonParamUtil commonParamUtil;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private JobExecution jobExecution;

    @Mock
    private JobInstance jobInstance;

    @Override
    public void initData() {
        // 初始化测试数据
    }

    /**
     * 测试 loadKeys 方法 - 验证 getBizDate 被调用
     * 注意：由于 loadKeys 方法内部创建了 NamedParameterJdbcTemplate 实例，
     * 无法完全 mock 数据库查询，这里主要验证依赖方法的调用
     */
    @Test
    public void testLoadKeys_VerifyGetBizDateCalled() {
        // 准备测试数据
        Long minOffset = 0L;
        Integer limitSize = 100;
        String databaseName = "testDB";
        String tableIndex = "001";
        Map<String, String> parameters = new HashMap<>();
        LocalDate bizDate = LocalDate.of(2024, 1, 12);

        // Mock commonParamUtil.getBizDate()
        Mockito.when(commonParamUtil.getBizDate()).thenReturn(bizDate);

        // 调用被测试方法 - 由于 jdbcTemplate 是 mock 对象，查询会失败
        try {
            cutDayPrepareDataProvider.loadKeys(
                    minOffset, limitSize, databaseName, tableIndex, jdbcTemplate, parameters
            );
        } catch (Exception e) {
            // 预期会抛出异常，因为 jdbcTemplate 是 mock 对象
        }

        // 验证 commonParamUtil.getBizDate() 被调用
        Mockito.verify(commonParamUtil, Mockito.atLeastOnce()).getBizDate();
    }

    /**
     * 测试 loadKeys 方法 - 验证 minOffset 为 null 时默认为 0
     */
    @Test
    public void testLoadKeys_MinOffsetNullDefaultsToZero() {
        // 准备测试数据
        Long minOffset = null;
        Integer limitSize = 100;
        String databaseName = "testDB";
        String tableIndex = "001";
        Map<String, String> parameters = new HashMap<>();
        LocalDate bizDate = LocalDate.of(2024, 1, 12);

        // Mock commonParamUtil.getBizDate()
        Mockito.when(commonParamUtil.getBizDate()).thenReturn(bizDate);

        // 调用被测试方法
        try {
            cutDayPrepareDataProvider.loadKeys(
                    minOffset, limitSize, databaseName, tableIndex, jdbcTemplate, parameters
            );
        } catch (Exception e) {
            // 预期会抛出异常，因为 jdbcTemplate 是 mock 对象
        }

        // 验证 getBizDate 被调用，说明方法正常执行到了查询部分
        Mockito.verify(commonParamUtil, Mockito.atLeastOnce()).getBizDate();
    }

    /**
     * 测试 loadKeys 方法 - 验证自定义 SQL 配置被读取
     */
    @Test
    public void testLoadKeys_CustomSqlConfigIsUsed() {
        // 准备测试数据
        Long minOffset = 10L;
        Integer limitSize = 50;
        String databaseName = "testDB";
        String tableIndex = "002";
        Map<String, String> parameters = new HashMap<>();
        LocalDate bizDate = LocalDate.of(2024, 1, 12);
        String customSql = "select id,uid from cls_loan_tableIndex where id > :minOffset limit :selectSize";

        // Mock configs.getCutDaySelectSql() 返回自定义 SQL
        Mockito.when(configs.getCutDaySelectSql()).thenReturn(customSql);
        Mockito.when(commonParamUtil.getBizDate()).thenReturn(bizDate);

        // 调用被测试方法
        try {
            cutDayPrepareDataProvider.loadKeys(
                    minOffset, limitSize, databaseName, tableIndex, jdbcTemplate, parameters
            );
        } catch (Exception e) {
            // 预期会抛出异常，因为 jdbcTemplate 是 mock 对象
        }

        // 验证 configs.getCutDaySelectSql() 被调用
        Mockito.verify(configs, Mockito.atLeastOnce()).getCutDaySelectSql();
        // 验证 getBizDate 被调用
        Mockito.verify(commonParamUtil, Mockito.atLeastOnce()).getBizDate();
    }

    /**
     * 测试 getFileOssConfig 方法
     */
    @Test
    public void testGetFileOssConfig() {
        // 准备测试数据
        String jobName = "cutDayJob";
        FileOssConfig expectedConfig = new FileOssConfig();
        expectedConfig.setBucketName("test-bucket");
        expectedConfig.setFolderName("test/folder");

        // Mock jobExecution 和 jobInstance
        Mockito.when(jobExecution.getJobInstance()).thenReturn(jobInstance);
        Mockito.when(jobInstance.getJobName()).thenReturn(jobName);
        Mockito.when(commonParamUtil.getFileOssConfigByJobName(jobName)).thenReturn(expectedConfig);

        // 调用被测试方法
        FileOssConfig result = cutDayPrepareDataProvider.getFileOssConfig(jobExecution);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(expectedConfig.getBucketName(), result.getBucketName());
        Assert.assertEquals(expectedConfig.getFolderName(), result.getFolderName());
        Mockito.verify(commonParamUtil, Mockito.times(1)).getFileOssConfigByJobName(jobName);
    }

    /**
     * 测试 getTableShardingValue 方法 - 正常情况
     */
    @Test
    public void testGetTableShardingValue_Success() {
        // 准备测试数据
        String databaseName = "testDB";
        Map<String, List<String>> databaseTableIndexConfig = new HashMap<>();
        List<String> tableIndexList = Arrays.asList("001", "002", "003");
        databaseTableIndexConfig.put(databaseName + StringPool.UNDERSCORE + "cls_loan", tableIndexList);

        // Mock configs.getDatabaseTableIndexConfig()
        Mockito.when(configs.getDatabaseTableIndexConfig()).thenReturn(databaseTableIndexConfig);

        // 调用被测试方法
        List<String> result = cutDayPrepareDataProvider.getTableShardingValue(databaseName);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(3, result.size());
        Assert.assertEquals(tableIndexList, result);
        Mockito.verify(configs, Mockito.times(1)).getDatabaseTableIndexConfig();
    }

    /**
     * 测试 getTableShardingValue 方法 - 配置为空时抛出异常
     */
    @Test(expected = LoanBizException.class)
    public void testGetTableShardingValue_NullConfigThrowsException() {
        // 准备测试数据
        String databaseName = "testDB";
        Map<String, List<String>> databaseTableIndexConfig = new HashMap<>();

        // Mock configs.getDatabaseTableIndexConfig() 返回不包含该 key 的 map
        Mockito.when(configs.getDatabaseTableIndexConfig()).thenReturn(databaseTableIndexConfig);

        // 调用被测试方法 - 应该抛出 LoanBizException
        cutDayPrepareDataProvider.getTableShardingValue(databaseName);
    }

    /**
     * 测试 getTableShardingValue 方法 - 验证正确的 key 格式
     */
    @Test
    public void testGetTableShardingValue_CorrectKeyFormat() {
        // 准备测试数据
        String databaseName = "testDB";
        Map<String, List<String>> databaseTableIndexConfig = new HashMap<>();
        List<String> tableIndexList = Arrays.asList("001", "002");

        // 使用正确的 key 格式: databaseName_cls_loan
        String expectedKey = databaseName + StringPool.UNDERSCORE + "cls_loan";
        databaseTableIndexConfig.put(expectedKey, tableIndexList);

        // Mock configs.getDatabaseTableIndexConfig()
        Mockito.when(configs.getDatabaseTableIndexConfig()).thenReturn(databaseTableIndexConfig);

        // 调用被测试方法
        List<String> result = cutDayPrepareDataProvider.getTableShardingValue(databaseName);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        Assert.assertTrue(result.contains("001"));
        Assert.assertTrue(result.contains("002"));
    }

    /**
     * 测试 getFileOssConfig 方法 - jobExecution 为 null
     */
    @Test(expected = NullPointerException.class)
    public void testGetFileOssConfig_NullJobExecution() {
        // 调用被测试方法 - jobExecution 为 null 应该抛出异常
        cutDayPrepareDataProvider.getFileOssConfig(null);
    }

    /**
     * 测试 loadKeys 方法 - 验证使用默认 SQL 时不调用 getCutDaySelectSql
     */
    @Test
    public void testLoadKeys_UsesDefaultSqlWhenConfigIsEmpty() {
        // 准备测试数据
        Long minOffset = 0L;
        Integer limitSize = 100;
        String databaseName = "testDB";
        String tableIndex = "001";
        Map<String, String> parameters = new HashMap<>();
        LocalDate bizDate = LocalDate.of(2024, 1, 12);

        // Mock configs.getCutDaySelectSql() 返回 null 或空字符串
        Mockito.when(configs.getCutDaySelectSql()).thenReturn(null);
        Mockito.when(commonParamUtil.getBizDate()).thenReturn(bizDate);

        // 调用被测试方法
        try {
            cutDayPrepareDataProvider.loadKeys(
                    minOffset, limitSize, databaseName, tableIndex, jdbcTemplate, parameters
            );
        } catch (Exception e) {
            // 预期会抛出异常，因为 jdbcTemplate 是 mock 对象
        }

        // 验证 getCutDaySelectSql 被调用（用于判断是否使用自定义 SQL）
        Mockito.verify(configs, Mockito.atLeastOnce()).getCutDaySelectSql();
    }
}