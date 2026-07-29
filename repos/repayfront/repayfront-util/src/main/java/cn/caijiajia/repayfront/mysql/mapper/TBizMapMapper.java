package cn.caijiajia.repayfront.mysql.mapper;

import static cn.caijiajia.repayfront.mysql.mapper.TBizMapDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.*;

import cn.caijiajia.repayfront.mysql.domain.TBizMap;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import javax.annotation.Generated;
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

@Mapper
public interface TBizMapMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    BasicColumn[] selectList = BasicColumn.columnList(id, key, value, extend, edition, status, expiredAt, expiredReason, createdAt, createdBy, updatedAt, updatedBy);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    long count(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    @DeleteProvider(type=SqlProviderAdapter.class, method="delete")
    int delete(DeleteStatementProvider deleteStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    int insert(InsertStatementProvider<TBizMap> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    @InsertProvider(type=SqlProviderAdapter.class, method="insertMultiple")
    int insertMultiple(MultiRowInsertStatementProvider<TBizMap> multipleInsertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("TBizMapResult")
    Optional<TBizMap> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="TBizMapResult", value = {
        @Result(column="id", property="id", jdbcType=JdbcType.BIGINT, id=true),
        @Result(column="key", property="key", jdbcType=JdbcType.VARCHAR),
        @Result(column="value", property="value", jdbcType=JdbcType.VARCHAR),
        @Result(column="extend", property="extend", jdbcType=JdbcType.CHAR),
        @Result(column="edition", property="edition", jdbcType=JdbcType.INTEGER),
        @Result(column="created_at", property="createdAt", jdbcType=JdbcType.TIMESTAMP),
        @Result(column="created_by", property="createdBy", jdbcType=JdbcType.VARCHAR),
        @Result(column="updated_at", property="updatedAt", jdbcType=JdbcType.TIMESTAMP),
        @Result(column="updated_by", property="updatedBy", jdbcType=JdbcType.VARCHAR)
    })
    List<TBizMap> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    @UpdateProvider(type=SqlProviderAdapter.class, method="update")
    int update(UpdateStatementProvider updateStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, TBizMap, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, TBizMap, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    default int insert(TBizMap record) {
        return MyBatis3Utils.insert(this::insert, record, TBizMap, c ->
            c.map(id).toProperty("id")
            .map(key).toProperty("key")
            .map(value).toProperty("value")
            .map(extend).toProperty("extend")
            .map(edition).toProperty("edition")
            .map(status).toProperty("status")
            .map(expiredAt).toProperty("expiredAt")
            .map(expiredReason).toProperty("expiredReason")
            .map(createdAt).toProperty("createdAt")
            .map(createdBy).toProperty("createdBy")
            .map(updatedAt).toProperty("updatedAt")
            .map(updatedBy).toProperty("updatedBy")
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    default int insertMultiple(Collection<TBizMap> records) {
        return MyBatis3Utils.insertMultiple(this::insertMultiple, records, TBizMap, c ->
            c.map(id).toProperty("id")
            .map(key).toProperty("key")
            .map(value).toProperty("value")
            .map(extend).toProperty("extend")
            .map(edition).toProperty("edition")
            .map(status).toProperty("status")
            .map(expiredAt).toProperty("expiredAt")
            .map(expiredReason).toProperty("expiredReason")
            .map(createdAt).toProperty("createdAt")
            .map(createdBy).toProperty("createdBy")
            .map(updatedAt).toProperty("updatedAt")
            .map(updatedBy).toProperty("updatedBy")
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    default int insertSelective(TBizMap record) {
        return MyBatis3Utils.insert(this::insert, record, TBizMap, c ->
            c.map(id).toPropertyWhenPresent("id", record::getId)
            .map(key).toPropertyWhenPresent("key", record::getKey)
            .map(value).toPropertyWhenPresent("value", record::getValue)
            .map(extend).toPropertyWhenPresent("extend", record::getExtend)
            .map(edition).toPropertyWhenPresent("edition", record::getEdition)
            .map(status).toPropertyWhenPresent("status", record::getStatus)
            .map(expiredAt).toPropertyWhenPresent("expiredAt", record::getExpiredAt)
            .map(expiredReason).toPropertyWhenPresent("expiredReason", record::getExpiredReason)
            .map(createdAt).toPropertyWhenPresent("createdAt", record::getCreatedAt)
            .map(createdBy).toPropertyWhenPresent("createdBy", record::getCreatedBy)
            .map(updatedAt).toPropertyWhenPresent("updatedAt", record::getUpdatedAt)
            .map(updatedBy).toPropertyWhenPresent("updatedBy", record::getUpdatedBy)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    default Optional<TBizMap> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, TBizMap, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    default List<TBizMap> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, TBizMap, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    default List<TBizMap> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, TBizMap, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    default Optional<TBizMap> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, TBizMap, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    static UpdateDSL<UpdateModel> updateAllColumns(TBizMap record, UpdateDSL<UpdateModel> dsl) {
        return dsl.set(id).equalTo(record::getId)
                .set(key).equalTo(record::getKey)
                .set(value).equalTo(record::getValue)
                .set(extend).equalTo(record::getExtend)
                .set(edition).equalTo(record::getEdition)
                .set(status).equalTo(record::getStatus)
                .set(expiredAt).equalTo(record::getExpiredAt)
                .set(expiredReason).equalTo(record::getExpiredReason)
                .set(createdAt).equalTo(record::getCreatedAt)
                .set(createdBy).equalTo(record::getCreatedBy)
                .set(updatedAt).equalTo(record::getUpdatedAt)
                .set(updatedBy).equalTo(record::getUpdatedBy);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    static UpdateDSL<UpdateModel> updateSelectiveColumns(TBizMap record, UpdateDSL<UpdateModel> dsl) {
        return dsl.set(id).equalToWhenPresent(record::getId)
                .set(key).equalToWhenPresent(record::getKey)
                .set(value).equalToWhenPresent(record::getValue)
                .set(extend).equalToWhenPresent(record::getExtend)
                .set(edition).equalToWhenPresent(record::getEdition)
                .set(status).equalToWhenPresent(record::getStatus)
                .set(expiredAt).equalToWhenPresent(record::getExpiredAt)
                .set(expiredReason).equalToWhenPresent(record::getExpiredReason)
                .set(createdAt).equalToWhenPresent(record::getCreatedAt)
                .set(createdBy).equalToWhenPresent(record::getCreatedBy)
                .set(updatedAt).equalToWhenPresent(record::getUpdatedAt)
                .set(updatedBy).equalToWhenPresent(record::getUpdatedBy);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    default int updateByPrimaryKey(TBizMap record) {
        return update(c ->
            c.set(key).equalTo(record::getKey)
            .set(value).equalTo(record::getValue)
            .set(extend).equalTo(record::getExtend)
            .set(edition).equalTo(record::getEdition)
            .set(status).equalTo(record::getStatus)
            .set(expiredAt).equalTo(record::getExpiredAt)
            .set(expiredReason).equalTo(record::getExpiredReason)
            .set(createdAt).equalTo(record::getCreatedAt)
            .set(createdBy).equalTo(record::getCreatedBy)
            .set(updatedAt).equalTo(record::getUpdatedAt)
            .set(updatedBy).equalTo(record::getUpdatedBy)
            .where(id, isEqualTo(record::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: biz_map")
    default int updateByPrimaryKeySelective(TBizMap record) {
        return update(c ->
            c.set(key).equalToWhenPresent(record::getKey)
            .set(value).equalToWhenPresent(record::getValue)
            .set(extend).equalToWhenPresent(record::getExtend)
            .set(edition).equalToWhenPresent(record::getEdition)
            .set(status).equalToWhenPresent(record::getStatus)
            .set(expiredAt).equalToWhenPresent(record::getExpiredAt)
            .set(expiredReason).equalToWhenPresent(record::getExpiredReason)
            .set(createdAt).equalToWhenPresent(record::getCreatedAt)
            .set(createdBy).equalToWhenPresent(record::getCreatedBy)
            .set(updatedAt).equalToWhenPresent(record::getUpdatedAt)
            .set(updatedBy).equalToWhenPresent(record::getUpdatedBy)
            .where(id, isEqualTo(record::getId))
        );
    }
}