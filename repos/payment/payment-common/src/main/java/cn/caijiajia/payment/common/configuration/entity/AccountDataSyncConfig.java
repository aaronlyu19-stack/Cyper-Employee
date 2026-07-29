package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.enums.AccountDataDataGetWayEnum;
import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.common.enums.TaskTypeEnum;
import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.Setter;
import org.assertj.core.util.Lists;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 代付业务相关配置
 */
@Setter
@Getter
public class AccountDataSyncConfig {

    private Map<AccountTypeV2Enum, AccountTypeConfig> accountTypeConfigMap = Maps.newHashMap();

    public static final String ACCOUNT_DATA_SOURCE_CONFIG_INNER_RULE = "INNER_RULE";
    public static final String ACCOUNT_DATA_SOURCE_CONFIG_OUTER = "OUTER";
    public static final String ACCOUNT_DATA_SOURCE_CONFIG_INNER = "OUTER";
    public static final String ACCOUNT_DATA_SOURCE_DEFAULT_CONFIG = "default";
    public static final String ACCOUNT_DATA_SOURCE_GET_METHOD_DP = "DP";
    public static final String ACCOUNT_DATA_SOURCE_GET_METHOD_PAYGW = "paygw";
    public static final String ACCOUNT_DATA_SOURCE_GET_METHOD_FILEGW = "filegw";

    /**
     * 账户类型相关配置信息
     */
    @Setter
    @Getter
    public static class AccountTypeConfig {

        private Map<TaskTypeEnum, AccountDataSourceConfig> accountTypeDataConfigMap = Maps.newHashMap();
    }

    /**
     * 账户数据源配置信息
     */
    @Setter
    @Getter
    public static class AccountDataSourceConfig {

        private InnerRuleConfig innerRuleConfig;

        private InnerDataSourceConfig innerDataSourceConfig;

        private OuterDataSourceConfig outerDataSourceConfig;

    }

    @Setter
    @Getter
    public static class InnerRuleConfig {
        private List<String> bankTypeList = Lists.newArrayList();
        private List<String> accountNoList = Lists.newArrayList();
    }

    @Setter
    @Getter
    public static class InnerDataSourceConfig {
        private Map<String, DataSourceConfig> innerDataSourceConfigMap;
    }

    @Setter
    @Getter
    public static class OuterDataSourceConfig {
        private Map<String, DataSourceConfig> outerDataSourceConfigMap;
    }

    @Setter
    @Getter
    public static class DataSourceConfig {

        private String dataFormat;

        /**
         * DP,filegw or paygw
         */
        private AccountDataDataGetWayEnum getMethod;

        /**
         * 同步账户交易信息时是否需要查询商户号信息
         */
        private boolean needQueryMerchIdInfo = false;

        /**
         * dp 项目id
         */
        private Long dpProjectId;

        private List<DPDataSourceConfig> dpConfig;
        private PayGWDataSourceConfig paygwConfig;
        private FileGWDataSourceConfig filegwConfig;
    }

    @Setter
    @Getter
    public static class DPDataSourceConfig {

        private String sqlContent;

        private String projectId;

        private Map<String, String> sqlFixParam;

    }

    @Setter
    @Getter
    public static class PayGWDataSourceConfig {

        private String appId;

        private String interfaceId;

    }

    @Setter
    @Getter
    public static class FileGWDataSourceConfig {

        private String appId;

        /**
         * 桶名
         */
        private String bucketName;

        private String interfaceId;

    }

    public static Map<TaskTypeEnum, AccountDataSourceConfig> getAccountDataSourceConfigMap(AccountDataSyncConfig accountDataSyncConfig, AccountTypeV2Enum accountTypeV2Enum) {
        Map<AccountTypeV2Enum, AccountDataSyncConfig.AccountTypeConfig> accountTypeConfigMap = accountDataSyncConfig.getAccountTypeConfigMap();
        AccountDataSyncConfig.AccountTypeConfig accountTypeConfig = accountTypeConfigMap.get(accountTypeV2Enum);
        Map<TaskTypeEnum, AccountDataSyncConfig.AccountDataSourceConfig> accountTypeDataConfigMap = accountTypeConfig.getAccountTypeDataConfigMap();

        return accountTypeDataConfigMap;
    }

    public static OuterDataSourceConfig getOuterDataSourceConfig(AccountDataSyncConfig accountDataSyncConfig, AccountTypeV2Enum accountTypeV2Enum, TaskTypeEnum taskTypeEnum) {
        Map<TaskTypeEnum, AccountDataSyncConfig.AccountDataSourceConfig> accountTypeDataConfigMap = AccountDataSyncConfig.getAccountDataSourceConfigMap(accountDataSyncConfig, accountTypeV2Enum);
        AccountDataSyncConfig.AccountDataSourceConfig accountDataSourceConfig = accountTypeDataConfigMap.get(taskTypeEnum);
        if (Objects.isNull(accountDataSourceConfig)) {
            return null;
        }
        return accountDataSourceConfig.getOuterDataSourceConfig();
    }

    public static InnerDataSourceConfig getInnerDataSourceConfig(AccountDataSyncConfig accountDataSyncConfig, AccountTypeV2Enum accountTypeV2Enum, TaskTypeEnum taskTypeEnum) {
        Map<TaskTypeEnum, AccountDataSyncConfig.AccountDataSourceConfig> accountTypeDataConfigMap = AccountDataSyncConfig.getAccountDataSourceConfigMap(accountDataSyncConfig, accountTypeV2Enum);
        AccountDataSyncConfig.AccountDataSourceConfig accountDataSourceConfig = accountTypeDataConfigMap.get(taskTypeEnum);
        if (accountDataSourceConfig == null) {
            return null;
        }
        return accountDataSourceConfig.getInnerDataSourceConfig();
    }

    public static InnerRuleConfig getInnerRuleConfig(AccountDataSyncConfig accountDataSyncConfig, AccountTypeV2Enum accountTypeV2Enum, TaskTypeEnum taskTypeEnum) {
        Map<TaskTypeEnum, AccountDataSyncConfig.AccountDataSourceConfig> accountTypeDataConfigMap = AccountDataSyncConfig.getAccountDataSourceConfigMap(accountDataSyncConfig, accountTypeV2Enum);
        AccountDataSyncConfig.AccountDataSourceConfig accountDataSourceConfig = accountTypeDataConfigMap.get(taskTypeEnum);
        if (accountDataSourceConfig == null) {
            return null;
        }
        return accountDataSourceConfig.getInnerRuleConfig();
    }

}
