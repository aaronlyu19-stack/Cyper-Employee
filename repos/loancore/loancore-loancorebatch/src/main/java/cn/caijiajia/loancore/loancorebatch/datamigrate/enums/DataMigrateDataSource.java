package cn.caijiajia.loancore.loancorebatch.datamigrate.enums;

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
    HBASE
    ;

    public static DataMigrateDataSource valueFrom(String dataSource) {
        return Arrays.stream(DataMigrateDataSource.values())
                .filter(source -> source.name().equals(dataSource))
                .findFirst()
                .orElse(null);
    }
}
