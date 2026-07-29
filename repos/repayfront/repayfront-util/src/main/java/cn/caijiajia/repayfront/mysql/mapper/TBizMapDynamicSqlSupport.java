package cn.caijiajia.repayfront.mysql.mapper;

import java.sql.JDBCType;
import java.util.Date;
import javax.annotation.Generated;
import org.mybatis.dynamic.sql.SqlColumn;
import org.mybatis.dynamic.sql.SqlTable;

public final class TBizMapDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    public static final TBizMap TBizMap = new TBizMap();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.id")
    public static final SqlColumn<Long> id = TBizMap.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.key")
    public static final SqlColumn<String> key = TBizMap.key;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.value")
    public static final SqlColumn<String> value = TBizMap.value;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.extend")
    public static final SqlColumn<String> extend = TBizMap.extend;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.edition")
    public static final SqlColumn<Integer> edition = TBizMap.edition;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.created_at")
    public static final SqlColumn<Date> createdAt = TBizMap.createdAt;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.created_by")
    public static final SqlColumn<String> createdBy = TBizMap.createdBy;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.updated_at")
    public static final SqlColumn<Date> updatedAt = TBizMap.updatedAt;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.updated_by")
    public static final SqlColumn<String> updatedBy = TBizMap.updatedBy;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.status")
    public static final SqlColumn<String> status = TBizMap.status;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.expired_at")
    public static final SqlColumn<Date> expiredAt = TBizMap.expiredAt;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.expired_reason")
    public static final SqlColumn<String> expiredReason = TBizMap.expiredReason;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    public static final class TBizMap extends SqlTable {
        public final SqlColumn<Long> id = column("`id`", JDBCType.BIGINT);

        public final SqlColumn<String> key = column("`key`", JDBCType.VARCHAR);

        public final SqlColumn<String> value = column("`value`", JDBCType.VARCHAR);

        public final SqlColumn<String> extend = column("`extend`", JDBCType.CHAR);

        public final SqlColumn<Integer> edition = column("`edition`", JDBCType.INTEGER);

        public final SqlColumn<Date> createdAt = column("`created_at`", JDBCType.TIMESTAMP);

        public final SqlColumn<String> createdBy = column("`created_by`", JDBCType.VARCHAR);

        public final SqlColumn<Date> updatedAt = column("`updated_at`", JDBCType.TIMESTAMP);

        public final SqlColumn<String> updatedBy = column("`updated_by`", JDBCType.VARCHAR);

        public final SqlColumn<String> status = column("`status`", JDBCType.VARCHAR);

        public final SqlColumn<Date> expiredAt = column("`expired_at`", JDBCType.TIMESTAMP);

        public final SqlColumn<String> expiredReason = column("`expired_reason`", JDBCType.VARCHAR);

        public TBizMap() {
            super("`biz_map`");
        }
    }
}