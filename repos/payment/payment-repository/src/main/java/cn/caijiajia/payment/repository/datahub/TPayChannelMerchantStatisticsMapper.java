package cn.caijiajia.payment.repository.datahub;

import cn.caijiajia.payment.repository.dto.datahub.TPayChannelMerchantStatistics;
import org.apache.ibatis.annotations.DeleteProvider;
import org.apache.ibatis.annotations.InsertProvider;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.UpdateProvider;
import org.apache.ibatis.type.JdbcType;
import org.mybatis.dynamic.sql.BasicColumn;
import org.mybatis.dynamic.sql.delete.DeleteDSLCompleter;
import org.mybatis.dynamic.sql.delete.render.DeleteStatementProvider;
import org.mybatis.dynamic.sql.insert.render.InsertStatementProvider;
import org.mybatis.dynamic.sql.insert.render.MultiRowInsertStatementProvider;
import org.mybatis.dynamic.sql.select.CountDSLCompleter;
import org.mybatis.dynamic.sql.select.SelectDSLCompleter;
import org.mybatis.dynamic.sql.select.render.SelectStatementProvider;
import org.mybatis.dynamic.sql.update.UpdateDSL;
import org.mybatis.dynamic.sql.update.UpdateDSLCompleter;
import org.mybatis.dynamic.sql.update.UpdateModel;
import org.mybatis.dynamic.sql.update.render.UpdateStatementProvider;
import org.mybatis.dynamic.sql.util.SqlProviderAdapter;
import org.mybatis.dynamic.sql.util.mybatis3.MyBatis3Utils;

import javax.annotation.Generated;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static cn.caijiajia.payment.repository.datahub.TPayChannelMerchantStatisticsDynamicSqlSupport.etlId;
import static cn.caijiajia.payment.repository.datahub.TPayChannelMerchantStatisticsDynamicSqlSupport.thiParCha;
import static cn.caijiajia.payment.repository.datahub.TPayChannelMerchantStatisticsDynamicSqlSupport.traTyp;
import static cn.caijiajia.payment.repository.datahub.TPayChannelMerchantStatisticsDynamicSqlSupport.merId;
import static cn.caijiajia.payment.repository.datahub.TPayChannelMerchantStatisticsDynamicSqlSupport.merDat;
import static cn.caijiajia.payment.repository.datahub.TPayChannelMerchantStatisticsDynamicSqlSupport.traRes;
import static cn.caijiajia.payment.repository.datahub.TPayChannelMerchantStatisticsDynamicSqlSupport.traCou;
import static cn.caijiajia.payment.repository.datahub.TPayChannelMerchantStatisticsDynamicSqlSupport.traAmoSum;
import static cn.caijiajia.payment.repository.datahub.TPayChannelMerchantStatisticsDynamicSqlSupport.strDat;
import static cn.caijiajia.payment.repository.datahub.TPayChannelMerchantStatisticsDynamicSqlSupport.deaDat;
import static cn.caijiajia.payment.repository.datahub.TPayChannelMerchantStatisticsDynamicSqlSupport.etlCrtTim;
import static cn.caijiajia.payment.repository.datahub.TPayChannelMerchantStatisticsDynamicSqlSupport.etlUpdTim;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

@Mapper
public interface TPayChannelMerchantStatisticsMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    BasicColumn[] selectList = BasicColumn.columnList(etlId, thiParCha, traTyp, merId, merDat, traRes, traCou, traAmoSum, strDat, deaDat, etlCrtTim, etlUpdTim);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    long count(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    @DeleteProvider(type=SqlProviderAdapter.class, method="delete")
    int delete(DeleteStatementProvider deleteStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    int insert(InsertStatementProvider<TPayChannelMerchantStatistics> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    @InsertProvider(type=SqlProviderAdapter.class, method="insertMultiple")
    int insertMultiple(MultiRowInsertStatementProvider<TPayChannelMerchantStatistics> multipleInsertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("TPayChannelMerchantStatisticsResult")
    Optional<TPayChannelMerchantStatistics> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="TPayChannelMerchantStatisticsResult", value = {
        @Result(column="etl_id", property="etlId", jdbcType=JdbcType.BIGINT, id=true),
        @Result(column="thi_par_cha", property="thiParCha", jdbcType=JdbcType.VARCHAR),
        @Result(column="tra_typ", property="traTyp", jdbcType=JdbcType.VARCHAR),
        @Result(column="mer_id", property="merId", jdbcType=JdbcType.VARCHAR),
        @Result(column="mer_dat", property="merDat", jdbcType=JdbcType.DATE),
        @Result(column="tra_res", property="traRes", jdbcType=JdbcType.VARCHAR),
        @Result(column="tra_cou", property="traCou", jdbcType=JdbcType.BIGINT),
        @Result(column="tra_amo_sum", property="traAmoSum", jdbcType=JdbcType.BIGINT),
        @Result(column="str_dat", property="strDat", jdbcType=JdbcType.DATE),
        @Result(column="dea_dat", property="deaDat", jdbcType=JdbcType.DATE),
        @Result(column="etl_crt_tim", property="etlCrtTim", jdbcType=JdbcType.TIMESTAMP),
        @Result(column="etl_upd_tim", property="etlUpdTim", jdbcType=JdbcType.TIMESTAMP)
    })
    List<TPayChannelMerchantStatistics> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    @UpdateProvider(type=SqlProviderAdapter.class, method="update")
    int update(UpdateStatementProvider updateStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, TPayChannelMerchantStatisticsDynamicSqlSupport.TPayChannelMerchantStatistics, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, TPayChannelMerchantStatisticsDynamicSqlSupport.TPayChannelMerchantStatistics, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    default int deleteByPrimaryKey(Long etlId_) {
        return delete(c -> 
            c.where(etlId, isEqualTo(etlId_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    default int insert(TPayChannelMerchantStatistics record) {
        return MyBatis3Utils.insert(this::insert, record, TPayChannelMerchantStatisticsDynamicSqlSupport.TPayChannelMerchantStatistics, c ->
            c.map(etlId).toProperty("etlId")
            .map(thiParCha).toProperty("thiParCha")
            .map(traTyp).toProperty("traTyp")
            .map(merId).toProperty("merId")
            .map(merDat).toProperty("merDat")
            .map(traRes).toProperty("traRes")
            .map(traCou).toProperty("traCou")
            .map(traAmoSum).toProperty("traAmoSum")
            .map(strDat).toProperty("strDat")
            .map(deaDat).toProperty("deaDat")
            .map(etlCrtTim).toProperty("etlCrtTim")
            .map(etlUpdTim).toProperty("etlUpdTim")
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    default int insertMultiple(Collection<TPayChannelMerchantStatistics> records) {
        return MyBatis3Utils.insertMultiple(this::insertMultiple, records, TPayChannelMerchantStatisticsDynamicSqlSupport.TPayChannelMerchantStatistics, c ->
            c.map(etlId).toProperty("etlId")
            .map(thiParCha).toProperty("thiParCha")
            .map(traTyp).toProperty("traTyp")
            .map(merId).toProperty("merId")
            .map(merDat).toProperty("merDat")
            .map(traRes).toProperty("traRes")
            .map(traCou).toProperty("traCou")
            .map(traAmoSum).toProperty("traAmoSum")
            .map(strDat).toProperty("strDat")
            .map(deaDat).toProperty("deaDat")
            .map(etlCrtTim).toProperty("etlCrtTim")
            .map(etlUpdTim).toProperty("etlUpdTim")
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    default int insertSelective(TPayChannelMerchantStatistics record) {
        return MyBatis3Utils.insert(this::insert, record, TPayChannelMerchantStatisticsDynamicSqlSupport.TPayChannelMerchantStatistics, c ->
            c.map(etlId).toPropertyWhenPresent("etlId", record::getEtlId)
            .map(thiParCha).toPropertyWhenPresent("thiParCha", record::getThiParCha)
            .map(traTyp).toPropertyWhenPresent("traTyp", record::getTraTyp)
            .map(merId).toPropertyWhenPresent("merId", record::getMerId)
            .map(merDat).toPropertyWhenPresent("merDat", record::getMerDat)
            .map(traRes).toPropertyWhenPresent("traRes", record::getTraRes)
            .map(traCou).toPropertyWhenPresent("traCou", record::getTraCou)
            .map(traAmoSum).toPropertyWhenPresent("traAmoSum", record::getTraAmoSum)
            .map(strDat).toPropertyWhenPresent("strDat", record::getStrDat)
            .map(deaDat).toPropertyWhenPresent("deaDat", record::getDeaDat)
            .map(etlCrtTim).toPropertyWhenPresent("etlCrtTim", record::getEtlCrtTim)
            .map(etlUpdTim).toPropertyWhenPresent("etlUpdTim", record::getEtlUpdTim)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    default Optional<TPayChannelMerchantStatistics> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, TPayChannelMerchantStatisticsDynamicSqlSupport.TPayChannelMerchantStatistics, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    default List<TPayChannelMerchantStatistics> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, TPayChannelMerchantStatisticsDynamicSqlSupport.TPayChannelMerchantStatistics, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    default List<TPayChannelMerchantStatistics> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, TPayChannelMerchantStatisticsDynamicSqlSupport.TPayChannelMerchantStatistics, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    default Optional<TPayChannelMerchantStatistics> selectByPrimaryKey(Long etlId_) {
        return selectOne(c ->
            c.where(etlId, isEqualTo(etlId_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, TPayChannelMerchantStatisticsDynamicSqlSupport.TPayChannelMerchantStatistics, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    static UpdateDSL<UpdateModel> updateAllColumns(TPayChannelMerchantStatistics record, UpdateDSL<UpdateModel> dsl) {
        return dsl.set(etlId).equalTo(record::getEtlId)
                .set(thiParCha).equalTo(record::getThiParCha)
                .set(traTyp).equalTo(record::getTraTyp)
                .set(merId).equalTo(record::getMerId)
                .set(merDat).equalTo(record::getMerDat)
                .set(traRes).equalTo(record::getTraRes)
                .set(traCou).equalTo(record::getTraCou)
                .set(traAmoSum).equalTo(record::getTraAmoSum)
                .set(strDat).equalTo(record::getStrDat)
                .set(deaDat).equalTo(record::getDeaDat)
                .set(etlCrtTim).equalTo(record::getEtlCrtTim)
                .set(etlUpdTim).equalTo(record::getEtlUpdTim);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    static UpdateDSL<UpdateModel> updateSelectiveColumns(TPayChannelMerchantStatistics record, UpdateDSL<UpdateModel> dsl) {
        return dsl.set(etlId).equalToWhenPresent(record::getEtlId)
                .set(thiParCha).equalToWhenPresent(record::getThiParCha)
                .set(traTyp).equalToWhenPresent(record::getTraTyp)
                .set(merId).equalToWhenPresent(record::getMerId)
                .set(merDat).equalToWhenPresent(record::getMerDat)
                .set(traRes).equalToWhenPresent(record::getTraRes)
                .set(traCou).equalToWhenPresent(record::getTraCou)
                .set(traAmoSum).equalToWhenPresent(record::getTraAmoSum)
                .set(strDat).equalToWhenPresent(record::getStrDat)
                .set(deaDat).equalToWhenPresent(record::getDeaDat)
                .set(etlCrtTim).equalToWhenPresent(record::getEtlCrtTim)
                .set(etlUpdTim).equalToWhenPresent(record::getEtlUpdTim);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    default int updateByPrimaryKey(TPayChannelMerchantStatistics record) {
        return update(c ->
            c.set(thiParCha).equalTo(record::getThiParCha)
            .set(traTyp).equalTo(record::getTraTyp)
            .set(merId).equalTo(record::getMerId)
            .set(merDat).equalTo(record::getMerDat)
            .set(traRes).equalTo(record::getTraRes)
            .set(traCou).equalTo(record::getTraCou)
            .set(traAmoSum).equalTo(record::getTraAmoSum)
            .set(strDat).equalTo(record::getStrDat)
            .set(deaDat).equalTo(record::getDeaDat)
            .set(etlCrtTim).equalTo(record::getEtlCrtTim)
            .set(etlUpdTim).equalTo(record::getEtlUpdTim)
            .where(etlId, isEqualTo(record::getEtlId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: cas_f_payment_pay_channel_merchant_statistics")
    default int updateByPrimaryKeySelective(TPayChannelMerchantStatistics record) {
        return update(c ->
            c.set(thiParCha).equalToWhenPresent(record::getThiParCha)
            .set(traTyp).equalToWhenPresent(record::getTraTyp)
            .set(merId).equalToWhenPresent(record::getMerId)
            .set(merDat).equalToWhenPresent(record::getMerDat)
            .set(traRes).equalToWhenPresent(record::getTraRes)
            .set(traCou).equalToWhenPresent(record::getTraCou)
            .set(traAmoSum).equalToWhenPresent(record::getTraAmoSum)
            .set(strDat).equalToWhenPresent(record::getStrDat)
            .set(deaDat).equalToWhenPresent(record::getDeaDat)
            .set(etlCrtTim).equalToWhenPresent(record::getEtlCrtTim)
            .set(etlUpdTim).equalToWhenPresent(record::getEtlUpdTim)
            .where(etlId, isEqualTo(record::getEtlId))
        );
    }
}