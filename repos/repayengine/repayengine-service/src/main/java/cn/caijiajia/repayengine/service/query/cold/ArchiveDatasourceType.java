package cn.caijiajia.repayengine.service.query.cold;

import org.apache.commons.lang3.StringUtils;

/**
 * REQ-34526 RE大表治理：归档冷数据源类型。
 */
public enum ArchiveDatasourceType {

    COLD_MYSQL,
    STARROCKS;

    /**
     * 按配置值解析归档冷数据源类型。
     *
     * @param value 配置中的数据源类型值
     * @return 归档冷数据源类型
     */
    public static ArchiveDatasourceType parse(String value) {
        for (ArchiveDatasourceType type : values()) {
            if (StringUtils.equalsIgnoreCase(type.name(), value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("不支持的归档冷数据源类型: " + value);
    }
}
