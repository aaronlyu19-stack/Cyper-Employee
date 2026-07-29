package cn.caijiajia.payment.repository.master;

import org.mybatis.dynamic.sql.SqlColumn;
import org.mybatis.dynamic.sql.SqlTable;

import javax.annotation.Generated;
import java.sql.JDBCType;
import java.util.Date;

public final class TBizDataStatisticsDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    public static final TBizDataStatistics TBizDataStatistics = new TBizDataStatistics();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.id")
    public static final SqlColumn<Long> id = TBizDataStatistics.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.uid")
    public static final SqlColumn<String> uid = TBizDataStatistics.uid;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.biz_data_code")
    public static final SqlColumn<String> bizDataCode = TBizDataStatistics.bizDataCode;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.pay_channel")
    public static final SqlColumn<String> payChannel = TBizDataStatistics.payChannel;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.trade_date")
    public static final SqlColumn<Date> tradeDate = TBizDataStatistics.tradeDate;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.finger_print")
    public static final SqlColumn<String> fingerPrint = TBizDataStatistics.fingerPrint;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.count")
    public static final SqlColumn<Long> count = TBizDataStatistics.count;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.created_at")
    public static final SqlColumn<Date> createdAt = TBizDataStatistics.createdAt;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.created_by")
    public static final SqlColumn<String> createdBy = TBizDataStatistics.createdBy;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.updated_at")
    public static final SqlColumn<Date> updatedAt = TBizDataStatistics.updatedAt;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.updated_by")
    public static final SqlColumn<String> updatedBy = TBizDataStatistics.updatedBy;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    public static final class TBizDataStatistics extends SqlTable {
        public final SqlColumn<Long> id = column("`id`", JDBCType.BIGINT);

        public final SqlColumn<String> uid = column("`uid`", JDBCType.VARCHAR);

        public final SqlColumn<String> bizDataCode = column("`biz_data_code`", JDBCType.VARCHAR);

        public final SqlColumn<String> payChannel = column("`pay_channel`", JDBCType.VARCHAR);

        public final SqlColumn<Date> tradeDate = column("`trade_date`", JDBCType.DATE);

        public final SqlColumn<String> fingerPrint = column("`finger_print`", JDBCType.CHAR);

        public final SqlColumn<Long> count = column("`count`", JDBCType.BIGINT);

        public final SqlColumn<Date> createdAt = column("`created_at`", JDBCType.TIMESTAMP);

        public final SqlColumn<String> createdBy = column("`created_by`", JDBCType.VARCHAR);

        public final SqlColumn<Date> updatedAt = column("`updated_at`", JDBCType.TIMESTAMP);

        public final SqlColumn<String> updatedBy = column("`updated_by`", JDBCType.VARCHAR);

        public TBizDataStatistics() {
            super("`biz_data_statistics`");
        }
    }
}