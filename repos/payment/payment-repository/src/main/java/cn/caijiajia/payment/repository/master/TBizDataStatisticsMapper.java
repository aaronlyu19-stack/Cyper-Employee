package cn.caijiajia.payment.repository.master;

import cn.caijiajia.payment.repository.dto.TBizDataStatistics;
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

import static cn.caijiajia.payment.repository.master.TBizDataStatisticsDynamicSqlSupport.bizDataCode;
import static cn.caijiajia.payment.repository.master.TBizDataStatisticsDynamicSqlSupport.count;
import static cn.caijiajia.payment.repository.master.TBizDataStatisticsDynamicSqlSupport.createdAt;
import static cn.caijiajia.payment.repository.master.TBizDataStatisticsDynamicSqlSupport.createdBy;
import static cn.caijiajia.payment.repository.master.TBizDataStatisticsDynamicSqlSupport.fingerPrint;
import static cn.caijiajia.payment.repository.master.TBizDataStatisticsDynamicSqlSupport.id;
import static cn.caijiajia.payment.repository.master.TBizDataStatisticsDynamicSqlSupport.payChannel;
import static cn.caijiajia.payment.repository.master.TBizDataStatisticsDynamicSqlSupport.tradeDate;
import static cn.caijiajia.payment.repository.master.TBizDataStatisticsDynamicSqlSupport.uid;
import static cn.caijiajia.payment.repository.master.TBizDataStatisticsDynamicSqlSupport.updatedAt;
import static cn.caijiajia.payment.repository.master.TBizDataStatisticsDynamicSqlSupport.updatedBy;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

@Mapper
public interface TBizDataStatisticsMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    BasicColumn[] selectList = BasicColumn.columnList(id, uid, bizDataCode, payChannel, tradeDate, fingerPrint, count, createdAt, createdBy, updatedAt, updatedBy);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    long count(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    @DeleteProvider(type=SqlProviderAdapter.class, method="delete")
    int delete(DeleteStatementProvider deleteStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    int insert(InsertStatementProvider<TBizDataStatistics> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    @InsertProvider(type=SqlProviderAdapter.class, method="insertMultiple")
    int insertMultiple(MultiRowInsertStatementProvider<TBizDataStatistics> multipleInsertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("TBizDataStatisticsResult")
    Optional<TBizDataStatistics> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="TBizDataStatisticsResult", value = {
        @Result(column="id", property="id", jdbcType=JdbcType.BIGINT, id=true),
        @Result(column="uid", property="uid", jdbcType=JdbcType.VARCHAR),
        @Result(column="biz_data_code", property="bizDataCode", jdbcType=JdbcType.VARCHAR),
        @Result(column="pay_channel", property="payChannel", jdbcType=JdbcType.VARCHAR),
        @Result(column="trade_date", property="tradeDate", jdbcType=JdbcType.DATE),
        @Result(column="finger_print", property="fingerPrint", jdbcType=JdbcType.CHAR),
        @Result(column="count", property="count", jdbcType=JdbcType.BIGINT),
        @Result(column="created_at", property="createdAt", jdbcType=JdbcType.TIMESTAMP),
        @Result(column="created_by", property="createdBy", jdbcType=JdbcType.VARCHAR),
        @Result(column="updated_at", property="updatedAt", jdbcType=JdbcType.TIMESTAMP),
        @Result(column="updated_by", property="updatedBy", jdbcType=JdbcType.VARCHAR)
    })
    List<TBizDataStatistics> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    @UpdateProvider(type=SqlProviderAdapter.class, method="update")
    int update(UpdateStatementProvider updateStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, TBizDataStatisticsDynamicSqlSupport.TBizDataStatistics, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, TBizDataStatisticsDynamicSqlSupport.TBizDataStatistics, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    default int insert(TBizDataStatistics record) {
        return MyBatis3Utils.insert(this::insert, record, TBizDataStatisticsDynamicSqlSupport.TBizDataStatistics, c ->
            c.map(id).toProperty("id")
            .map(uid).toProperty("uid")
            .map(bizDataCode).toProperty("bizDataCode")
            .map(payChannel).toProperty("payChannel")
            .map(tradeDate).toProperty("tradeDate")
            .map(fingerPrint).toProperty("fingerPrint")
            .map(count).toProperty("count")
            .map(createdAt).toProperty("createdAt")
            .map(createdBy).toProperty("createdBy")
            .map(updatedAt).toProperty("updatedAt")
            .map(updatedBy).toProperty("updatedBy")
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    default int insertMultiple(Collection<TBizDataStatistics> records) {
        return MyBatis3Utils.insertMultiple(this::insertMultiple, records, TBizDataStatisticsDynamicSqlSupport.TBizDataStatistics, c ->
            c.map(id).toProperty("id")
            .map(uid).toProperty("uid")
            .map(bizDataCode).toProperty("bizDataCode")
            .map(payChannel).toProperty("payChannel")
            .map(tradeDate).toProperty("tradeDate")
            .map(fingerPrint).toProperty("fingerPrint")
            .map(count).toProperty("count")
            .map(createdAt).toProperty("createdAt")
            .map(createdBy).toProperty("createdBy")
            .map(updatedAt).toProperty("updatedAt")
            .map(updatedBy).toProperty("updatedBy")
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    default int insertSelective(TBizDataStatistics record) {
        return MyBatis3Utils.insert(this::insert, record, TBizDataStatisticsDynamicSqlSupport.TBizDataStatistics, c ->
            c.map(id).toPropertyWhenPresent("id", record::getId)
            .map(uid).toPropertyWhenPresent("uid", record::getUid)
            .map(bizDataCode).toPropertyWhenPresent("bizDataCode", record::getBizDataCode)
            .map(payChannel).toPropertyWhenPresent("payChannel", record::getPayChannel)
            .map(tradeDate).toPropertyWhenPresent("tradeDate", record::getTradeDate)
            .map(fingerPrint).toPropertyWhenPresent("fingerPrint", record::getFingerPrint)
            .map(count).toPropertyWhenPresent("count", record::getCount)
            .map(createdAt).toPropertyWhenPresent("createdAt", record::getCreatedAt)
            .map(createdBy).toPropertyWhenPresent("createdBy", record::getCreatedBy)
            .map(updatedAt).toPropertyWhenPresent("updatedAt", record::getUpdatedAt)
            .map(updatedBy).toPropertyWhenPresent("updatedBy", record::getUpdatedBy)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    default Optional<TBizDataStatistics> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, TBizDataStatisticsDynamicSqlSupport.TBizDataStatistics, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    default List<TBizDataStatistics> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, TBizDataStatisticsDynamicSqlSupport.TBizDataStatistics, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    default List<TBizDataStatistics> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, TBizDataStatisticsDynamicSqlSupport.TBizDataStatistics, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    default Optional<TBizDataStatistics> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, TBizDataStatisticsDynamicSqlSupport.TBizDataStatistics, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    static UpdateDSL<UpdateModel> updateAllColumns(TBizDataStatistics record, UpdateDSL<UpdateModel> dsl) {
        return dsl.set(id).equalTo(record::getId)
                .set(uid).equalTo(record::getUid)
                .set(bizDataCode).equalTo(record::getBizDataCode)
                .set(payChannel).equalTo(record::getPayChannel)
                .set(tradeDate).equalTo(record::getTradeDate)
                .set(fingerPrint).equalTo(record::getFingerPrint)
                .set(count).equalTo(record::getCount)
                .set(createdAt).equalTo(record::getCreatedAt)
                .set(createdBy).equalTo(record::getCreatedBy)
                .set(updatedAt).equalTo(record::getUpdatedAt)
                .set(updatedBy).equalTo(record::getUpdatedBy);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    static UpdateDSL<UpdateModel> updateSelectiveColumns(TBizDataStatistics record, UpdateDSL<UpdateModel> dsl) {
        return dsl.set(id).equalToWhenPresent(record::getId)
                .set(uid).equalToWhenPresent(record::getUid)
                .set(bizDataCode).equalToWhenPresent(record::getBizDataCode)
                .set(payChannel).equalToWhenPresent(record::getPayChannel)
                .set(tradeDate).equalToWhenPresent(record::getTradeDate)
                .set(fingerPrint).equalToWhenPresent(record::getFingerPrint)
                .set(count).equalToWhenPresent(record::getCount)
                .set(createdAt).equalToWhenPresent(record::getCreatedAt)
                .set(createdBy).equalToWhenPresent(record::getCreatedBy)
                .set(updatedAt).equalToWhenPresent(record::getUpdatedAt)
                .set(updatedBy).equalToWhenPresent(record::getUpdatedBy);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    default int updateByPrimaryKey(TBizDataStatistics record) {
        return update(c ->
            c.set(uid).equalTo(record::getUid)
            .set(bizDataCode).equalTo(record::getBizDataCode)
            .set(payChannel).equalTo(record::getPayChannel)
            .set(tradeDate).equalTo(record::getTradeDate)
            .set(fingerPrint).equalTo(record::getFingerPrint)
            .set(count).equalTo(record::getCount)
            .set(createdAt).equalTo(record::getCreatedAt)
            .set(createdBy).equalTo(record::getCreatedBy)
            .set(updatedAt).equalTo(record::getUpdatedAt)
            .set(updatedBy).equalTo(record::getUpdatedBy)
            .where(id, isEqualTo(record::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_data_statistics")
    default int updateByPrimaryKeySelective(TBizDataStatistics record) {
        return update(c ->
            c.set(uid).equalToWhenPresent(record::getUid)
            .set(bizDataCode).equalToWhenPresent(record::getBizDataCode)
            .set(payChannel).equalToWhenPresent(record::getPayChannel)
            .set(tradeDate).equalToWhenPresent(record::getTradeDate)
            .set(fingerPrint).equalToWhenPresent(record::getFingerPrint)
            .set(count).equalToWhenPresent(record::getCount)
            .set(createdAt).equalToWhenPresent(record::getCreatedAt)
            .set(createdBy).equalToWhenPresent(record::getCreatedBy)
            .set(updatedAt).equalToWhenPresent(record::getUpdatedAt)
            .set(updatedBy).equalToWhenPresent(record::getUpdatedBy)
            .where(id, isEqualTo(record::getId))
        );
    }
}