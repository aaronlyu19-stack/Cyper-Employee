package cn.caijiajia.payment.repository.datahub;

import org.mybatis.dynamic.sql.SqlColumn;
import org.mybatis.dynamic.sql.SqlTable;

import javax.annotation.Generated;
import java.sql.JDBCType;
import java.util.Date;

public final class TPayChannelMerchantStatisticsDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    public static final TPayChannelMerchantStatistics TPayChannelMerchantStatistics = new TPayChannelMerchantStatistics();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: cas_f_payment_pay_channel_merchant_statistics.etl_id")
    public static final SqlColumn<Long> etlId = TPayChannelMerchantStatistics.etlId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: cas_f_payment_pay_channel_merchant_statistics.thi_par_cha")
    public static final SqlColumn<String> thiParCha = TPayChannelMerchantStatistics.thiParCha;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: cas_f_payment_pay_channel_merchant_statistics.tra_typ")
    public static final SqlColumn<String> traTyp = TPayChannelMerchantStatistics.traTyp;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: cas_f_payment_pay_channel_merchant_statistics.mer_id")
    public static final SqlColumn<String> merId = TPayChannelMerchantStatistics.merId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: cas_f_payment_pay_channel_merchant_statistics.mer_dat")
    public static final SqlColumn<Date> merDat = TPayChannelMerchantStatistics.merDat;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: cas_f_payment_pay_channel_merchant_statistics.tra_res")
    public static final SqlColumn<String> traRes = TPayChannelMerchantStatistics.traRes;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: cas_f_payment_pay_channel_merchant_statistics.tra_cou")
    public static final SqlColumn<Long> traCou = TPayChannelMerchantStatistics.traCou;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: cas_f_payment_pay_channel_merchant_statistics.tra_amo_sum")
    public static final SqlColumn<Long> traAmoSum = TPayChannelMerchantStatistics.traAmoSum;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: cas_f_payment_pay_channel_merchant_statistics.str_dat")
    public static final SqlColumn<Date> strDat = TPayChannelMerchantStatistics.strDat;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: cas_f_payment_pay_channel_merchant_statistics.dea_dat")
    public static final SqlColumn<Date> deaDat = TPayChannelMerchantStatistics.deaDat;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: cas_f_payment_pay_channel_merchant_statistics.etl_crt_tim")
    public static final SqlColumn<Date> etlCrtTim = TPayChannelMerchantStatistics.etlCrtTim;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: cas_f_payment_pay_channel_merchant_statistics.etl_upd_tim")
    public static final SqlColumn<Date> etlUpdTim = TPayChannelMerchantStatistics.etlUpdTim;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    public static final class TPayChannelMerchantStatistics extends SqlTable {
        public final SqlColumn<Long> etlId = column("`etl_id`", JDBCType.BIGINT);

        public final SqlColumn<String> thiParCha = column("`thi_par_cha`", JDBCType.VARCHAR);

        public final SqlColumn<String> traTyp = column("`tra_typ`", JDBCType.VARCHAR);

        public final SqlColumn<String> merId = column("`mer_id`", JDBCType.VARCHAR);

        public final SqlColumn<Date> merDat = column("`mer_dat`", JDBCType.DATE);

        public final SqlColumn<String> traRes = column("`tra_res`", JDBCType.VARCHAR);

        public final SqlColumn<Long> traCou = column("`tra_cou`", JDBCType.BIGINT);

        public final SqlColumn<Long> traAmoSum = column("`tra_amo_sum`", JDBCType.BIGINT);

        public final SqlColumn<Date> strDat = column("`str_dat`", JDBCType.DATE);

        public final SqlColumn<Date> deaDat = column("`dea_dat`", JDBCType.DATE);

        public final SqlColumn<Date> etlCrtTim = column("`etl_crt_tim`", JDBCType.TIMESTAMP);

        public final SqlColumn<Date> etlUpdTim = column("`etl_upd_tim`", JDBCType.TIMESTAMP);

        public TPayChannelMerchantStatistics() {
            super("`cas_f_payment_pay_channel_merchant_statistics`");
        }
    }
}