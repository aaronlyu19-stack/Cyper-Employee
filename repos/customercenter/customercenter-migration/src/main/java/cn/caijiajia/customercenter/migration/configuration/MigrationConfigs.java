package cn.caijiajia.customercenter.migration.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.customercenter.base.util.MapUtil;
import cn.caijiajia.customercenter.migration.bo.KafkaInitConfBo;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 迁移配置
 *
 * @author 付晓飞
 * @date 2024/8/17 下午1:50
 */
@AppConf
@Getter
public class MigrationConfigs {

    /**
     * 客户中心数据迁移kafka配置
     */
    @ConfElement(name = "customercenter_data_migration_kafka_connect_conf")
    private KafkaInitConfBo kafkaInitConfBo;

    /**
     * 客户中心消费kafka消息开关
     */
    @ConfElement(name = "customercenter_data_migration_kafka_switch_conf")
    private Map<String, Integer> dataMigrationKafkaSwitch;

    /**
     * 客户中心接受personas增量消息同步开关
     */
    @ConfElement(name = "customercenter_personas_increment_msg")
    private Map<String, Integer> personasIncrementMsg = new HashMap<>();

    /**
     * 数据同步配置
     */
    @ConfElement(name = "customercenter_history_data_syn_conf")
    private Map<String, DataSynConf> historyDataSynConf = new HashMap<>(0);

    /**
     * 客户中心用户职业信息映射
     */
    @ConfElement(name = "customercenter_occupation_info_mapper")
    private Map<String, String> customerOccupationInfoMapper = new HashMap<>(0);

    /**
     * 数据比对配置
     */
    @ConfElement(name = "customercenter_data_compare_conf")
    private Map<String, DataCompareConf> dataCompareConf = new HashMap<>(0);

    /**
     * 数据比对时，需要过滤的字段
     */
    @ConfElement(name = "customercenter_compare_exclude_fields")
    private Map<String, Set<String>> compareExcludeFields = new HashMap<>();

    /**
     * 数据同步重试次数
     *  key: increment(增量同步)，compare(数据比对)
     */
    @ConfElement(name = "customercenter_data_syn_retry_times")
    private Map<String, Integer> retryTimes = MapUtil.of("increment", 3, "compare", 3);

    /**
     * 数据同步配置模型
     *
     * @author 付晓飞
     * @date 2024/7/18 上午11:02
     */
    @Getter
    @Setter
    public static class DataSynConf {

        /**
         * 异常处理数据条数
         */
        private int dataNumber = 200;

        /**
         * 停止同步时的id
         */
        private long maxId = Long.MAX_VALUE;

    }

    /**
     * 数据比对配置模型
     *
     * @author 付晓飞
     * @date 2024/7/18 上午11:02
     */
    @Getter
    @Setter
    public static class DataCompareConf {

        /**
         * 处理数据条数
         */
        private int dataNumber = 2000;

        /**
         * 停止同步时的id
         */
        private long maxId = Long.MAX_VALUE;

        /**
         * 增量同步开始的增量数据表中的id
         */
        private long compareBeginId = 0;

        private int retryTimes = 5;

    }

    /**
     * feignclient 配置
     */
    @ConfElement(name = "customercenter_increment_gray_config")
    private Map<String, MigrationGrayConfig> migrationGrayConfigs = new HashMap<>();

    /**
     * 迁移 配置
     */
    @Setter
    public static class MigrationGrayConfig {

        /**
         * 是否关闭同步
         */
        private boolean noSyn;

        /**
         * 关闭同步灰度uid前缀
         * （doubleWrite 为 true，此字段为空时，为全量灰度）
         */
        private String noSynPrefix;

        /**
         * 判断当前操作是否为不同步的灰度操作。
         * 不同步灰度是指在系统中为了保证数据一致性和可靠性，对特定前缀的键进行不同步操作的一种策略。
         * 此方法用于判断当前操作的键是否属于不同步灰度的范围。
         *
         * @param key 待判断的键。
         * @return 如果当前操作是双写灰度操作，返回true；否则返回false。
         */
        public boolean isNoSynGray(String key) {
            return isGray(key, noSyn, noSynPrefix);
        }

        /**
         * 判断当前请求是否为灰度发布的关键字检查。
         *
         * @param key            请求的关键字，用于匹配灰度发布规则。
         * @param graySwitch          指示当前请求是否为写操作。只有写操作才会进行灰度规则检查。
         * @param keyPrefix 灰度发布的写操作关键字前缀，用于定义灰度规则。
         * @return 如果请求是灰度发布的，则返回true；否则返回false。
         * 方法的工作原理是：如果当前操作是写操作，并且配置了灰度发布的关键字前缀，
         * 则检查请求的关键字是否以配置的前缀之一开始。如果匹配，则认为当前请求是灰度发布的。
         */
        private boolean isGray(String key, boolean graySwitch, String keyPrefix) {
            if (!graySwitch) {
                return false;
            }
            // keyPrefix 为空 代表着全量
            if (keyPrefix == null) {
                return true;
            }
            String[] split = keyPrefix.split(",");
            for (String s : split) {
                if (key.startsWith(s)) {
                    return true;
                }
            }
            return false;
        }

    }

    /**
     * 过滤特殊字符和表情unicode列表
     */
    @ConfElement(name = "customer_filter_codepoint_list")
    private Map<String, List<String>> codePointList;

    @Getter
    @ConfElement(name = "personas_id_card_id")
    private Integer idCardId = 0;

}
