package cn.caijiajia.channelcore.components.common.datamigrate.enums;

import java.util.Arrays;

/**
 * <pre>
 * 数据迁移数据源
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/5
 */
public enum DataMigrateDataSource {

    /**
     * hive
     */
    HIVE,
    DP,
    /**
     * hbase
     */
    HBASE;

    /**
     * 根据数据源名称获取枚举
     *
     * @param dataSource 数据源名称
     * @return DataMigrateDataSource
     */
    public static DataMigrateDataSource valueFrom(String dataSource) {
        return Arrays.stream(DataMigrateDataSource.values())
                .filter(source -> source.name().equals(dataSource))
                .findFirst()
                .orElse(null);
    }
}
