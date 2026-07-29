package cn.sunline.cls.own.batch.datamigrate.enums;

/**
 * <pre>
 * 归档类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/7
 */
public enum ArchType {
    /**
     * 归档订单
     */
    ARCH_LOAN,
    /**
     * 归档用户
     */
    ARCH_USER,
    /**
     * 删除已归档归档订单
     */
    DELETE_ARCHED_LOAN,
    /**
     * 归档订单还款计划快照
     */
    ARCH_LOAN_SNAPSHOT,
    /**
     * 删除已归档归档订单
     */
    DELETE_ARCHED_LOAN_SNAPSHOT,
    /**
     * 回滚已归档订单
     */
    ROLLBACK_ARCHED_LOAN,

    ;
}
