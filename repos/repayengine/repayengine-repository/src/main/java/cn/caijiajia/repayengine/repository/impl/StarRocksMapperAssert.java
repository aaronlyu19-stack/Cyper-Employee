package cn.caijiajia.repayengine.repository.impl;

/**
 * REQ-34526 RE大表治理：StarRocks Mapper 装配校验工具。
 *
 * <p>StarRocks 数据源按环境选择性装配，repository 在真正访问 StarRocks 前统一校验 Mapper，
 * 避免因配置切换后 Mapper 未初始化导致空指针错误难以定位。
 *
 * @author wangtaotao
 * @date 2026-06-15
 */
final class StarRocksMapperAssert {

    /**
     * 工具类不允许实例化。
     */
    private StarRocksMapperAssert() {
    }

    /**
     * 校验 StarRocks Mapper 是否已初始化。
     *
     * @param mapper StarRocks Mapper Bean，可空
     * @param tableName 业务表名，用于错误提示
     * @param <T> Mapper 类型
     * @return 已初始化的 Mapper
     */
    static <T> T required(T mapper, String tableName) {
        if (mapper == null) {
            throw new IllegalStateException("StarRocks mapper 未初始化: " + tableName);
        }
        return mapper;
    }
}
