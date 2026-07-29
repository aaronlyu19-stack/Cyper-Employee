package cn.sunline.cls.own.batch.datamigrate.enums;

/**
 * 〈一句话功能简述〉<br>
 *
 * @author 18048474
 * @see [相关类/方法]（可选）
 * @since [产品/模块版本] （可选）
 */
public enum TaskType {
    /**
     * 归档hbase
     */
    ARCH_HBASE,
    /**
     * 修复uid
     */
    FIX_UID,
    /**
     * 归档订单还款计划快照
     */
    ARCH_LOAN_SNAPSHOT,
    /**
     * 存量还享花账户出账日更新
     */
    STMT_DAY_UPDATE,

    /**
     * 存量还享花帐户删除
     */
    STMT_ENJOY_SETUP,

    /**
     * 历史数据更新反担保主体数据
     */
    REVERSE_GUARANTEE,

    /**
     * 调罚息修复
     */
    ADJUST_FIX,
    /**
     * cls_loan_ext表扩展字段修复
     */
    LOAN_EXT_FIX,

    ;

}
