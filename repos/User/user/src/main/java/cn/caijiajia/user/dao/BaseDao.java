package cn.caijiajia.user.dao;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import cn.caijiajia.dal.jdbc.mybatis.plus.util.EntityUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * BaseDao
 * <p>
 * 约定：
 * 查询：find开头，新增：save开头，更新：update开头，新增或更新：saveOrUpdate开头，删除：delete开头
 * </p>
 *
 * @author huangchengkang
 * @date 2022/3/7 12:57
 */
public abstract class BaseDao<Entity,Mapper extends BaseMapper<Entity>> extends BaseRepository<Entity,Mapper> implements InitializingBean {

    /**
     * 按条件存在
     *
     * @param condition 条件
     * @return boolean
     */
    public boolean existByCondition(Condition<Entity> condition) {
        return countByCondition(condition) > 0;
    }


    /**
     * 按条件查找
     *
     * @param condition 条件
     * @return {@link Entity}
     */
    public Entity findOneByCondition(Condition<Entity> condition) {
        Hints<Entity> hints = new Hints<>();
        hints.limit(1);
        return findOneByConditionHints(condition, hints);
    }

    /**
     * 通过条件提示查找
     *
     * @param condition 条件
     * @param hints     提示
     * @return {@link Entity}
     */
    public Entity findOneByConditionHints(Condition<Entity> condition, Hints<Entity> hints) {

        if (Objects.nonNull(hints)) {
            hints.limit(1);
        }
        List<Entity> allByConditionHints = findAllByConditionHints(condition, hints);
        if (CollectionUtils.isEmpty(allByConditionHints)) {
            return null;
        }
        return allByConditionHints.get(0);
    }

    /**
     * 按条件查找所有
     *
     * @param condition 条件
     * @param limit     限度
     * @return {@link List}<{@link Entity}>
     */
    public List<Entity> findAllByCondition(Condition<Entity> condition, int limit) {
        Hints<Entity> hints = new Hints<>();
        hints.limit(limit);
        return findAllByConditionHints(condition, hints);
    }

    /**
     * 按条件查找
     *
     * @param condition 条件
     * @return {@link Entity}
     */
    public Entity findLastOneByCondition(Condition<Entity> condition) {
        Hints<Entity> hints = new Hints<>();
        hints.limit(1);
        hints.addSort("id", Direction.DESC);
        return findOneByConditionHints(condition, hints);
    }

    /**
     * 按实体查找
     *
     * @param entity 实体
     * @return {@link Entity}
     */
    public Entity findLastOneByEntity(Entity entity) {
        Hints<Entity> hints = new Hints<>();
        hints.limit(1);
        hints.addSort("id", Direction.DESC);
        return findOneByEntityHints(entity, hints);
    }

    /**
     * 按实体查找
     *
     * @param entity 实体
     * @return {@link Entity}
     */
    public Entity findOneByEntity(Entity entity) {
        Hints<Entity> hints = new Hints<>();
        hints.limit(1);
        return findOneByEntityHints(entity, hints);
    }

    /**
     * 按实体提示查找
     *
     * @param entity 实体
     * @param hints  提示
     * @return {@link Entity}
     */
    public Entity findOneByEntityHints(Entity entity, Hints<Entity> hints) {
        if (Objects.nonNull(hints)) {
            hints.limit(1);
        }
        List<Entity> allByEntityHints = findAllByEntityHints(entity, hints);
        if (CollectionUtils.isEmpty(allByEntityHints)) {
            return null;
        }
        return allByEntityHints.get(0);
    }

    /**
     * 按实体查找所有
     *
     * @param entity 实体
     * @param limit  限度
     * @return {@link List}<{@link Entity}>
     */
    public List<Entity> findAllByEntity(Entity entity, int limit) {
        Hints<Entity> hints = new Hints<>();
        hints.limit(limit);
        return findAllByEntityHints(entity, hints);
    }

    /**
     * 全部保存
     * 保存数组中第一个对象不为空的字段。
     * 如果数组中  array[0].field1 = null 而且  array[1].field1 != null, 则批量保存不会保存field1字段
     * 如果需要保存数组中所有为空的字段，请使用  saveByHints(entity, new Hints().ignoreNullValue(false))
     *
     * @param entities 实体
     * @return int
     */
    @Override
    public int saveAll(Iterable<Entity> entities) {
        if (Objects.nonNull(entities) && entities.iterator().hasNext()) {
            return baseMapper.saveAll(entities);
        }
        return 0;
    }

    /**
     * 全部保存
     *
     * @param entities        实体
     * @param ignoreNullValue 忽略null值
     * @return int
     */
    public int saveAll(Iterable<Entity> entities, boolean ignoreNullValue) {
        if (Objects.nonNull(entities) && entities.iterator().hasNext()) {
            // 默认忽略空值
            return baseMapper.saveAllByHints(entities,
                    new Hints<>().ignoreNullValue(ignoreNullValue));
        }
        return 0;
    }


    /**
     * 保存批次
     *
     * @param entities 实体
     */
    public void saveBatch(Iterable<Entity> entities) {
        if (Objects.nonNull(entities) && entities.iterator().hasNext()) {
            Hints<Entity> hints = new Hints<>();
            saveBatchByHints(entities, hints);;
        }
    }

    /**
     * 保存批次
     *
     * @param entities        实体
     * @param ignoreNullValue 忽略null值
     */
    public void saveBatch(Iterable<Entity> entities, boolean ignoreNullValue) {
        if (Objects.nonNull(entities) && entities.iterator().hasNext()) {
            Hints<Entity> hints = new Hints<>();
            hints.ignoreNullValue(ignoreNullValue);
            saveBatchByHints(entities, hints);;
        }
    }

    /**
     * 按主键更新
     *
     * @param entity          实体
     * @param ignoreNullValue 忽略null值
     * @return int
     */

    public int updateByPrimaryKey(Entity entity, boolean ignoreNullValue) {
        if (ignoreNullValue){
            return baseMapper.updateByPrimaryKey(entity);
        }else {
            return baseMapper.updateByPrimaryKeyHints(entity,
                    new Hints<>().ignoreNullValue(false));
        }
    }


    /**
     * update
     *
     * @param entity          实体
     * @param condition       条件
     * @param ignoreNullValue 忽略null值
     * @return int
     */
    public int update(Entity entity, Condition<Entity> condition, boolean ignoreNullValue) {
        if (ignoreNullValue){
            return baseMapper.update(entity, condition);
        }else {
            return baseMapper.updateByHints(entity,condition,
                    new Hints<>().ignoreNullValue(false));
        }
    }

    /**
     * 按主键全部更新
     *
     * @param entities 实体
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateAllByPrimaryKey(Iterable<Entity> entities) {
        for (Entity next : entities) {
            baseMapper.updateByPrimaryKey(next);
        }
    }

    /**
     * 按主键全部更新
     *
     * @param entities        实体
     * @param ignoreNullValue 忽略null值
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateAllByPrimaryKey(Iterable<Entity> entities, boolean ignoreNullValue) {
        for (Entity next : entities) {
            updateByPrimaryKey(next, ignoreNullValue);
        }
    }

    /**
     * 按主键全部更新
     *
     * @param entities 实体
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateBatchByPrimaryKey(Iterable<Entity> entities) {
        updateBatchByPrimaryKeyHints(entities, new Hints<>());
    }

    /**
     * 按主键全部更新
     *
     * @param entities        实体
     * @param ignoreNullValue 忽略null值
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateBatchByPrimaryKey(Iterable<Entity> entities, boolean ignoreNullValue) {
        updateBatchByPrimaryKeyHints(entities, new Hints<>().ignoreNullValue(ignoreNullValue));
    }

    /**
     * 全部按主键保存或更新
     *
     * @param entities 实体
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateAllByPrimaryKey(Iterable<Entity> entities) {
        for (Entity next : entities) {
            saveOrUpdate(next);
        }
    }

    /**
     * 全部按主键保存或更新
     *
     * @param entities        实体
     * @param ignoreNullValue 忽略null值
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateAllByPrimaryKey(Iterable<Entity> entities, boolean ignoreNullValue) {
        for (Entity next : entities) {
            saveOrUpdate(next, ignoreNullValue);
        }
    }

    /**
     * 保存或更新
     *
     * @param entity 实体
     * @return int
     */
    public int saveOrUpdate(Entity entity) {
        Object id = getPrimaryKeyValue(entity);
        if (Objects.isNull(id)) {
            return save(entity);
        } else {
            return updateByPrimaryKey(entity);
        }
    }

    /**
     * 保存或更新
     *
     * @param entity          实体
     * @param ignoreNullValue 忽略null值
     * @return int
     */
    public int saveOrUpdate(Entity entity, boolean ignoreNullValue) {
        Object id = getPrimaryKeyValue(entity);
        if (Objects.isNull(id)) {
            return save(entity);
        } else {
            return updateByPrimaryKey(entity, ignoreNullValue);
        }
    }

    /**
     * 查找主键列表
     *
     * @param entity 实体
     * @return {@link List}<{@link K}>
     */
    public <K extends Serializable> List<K> findPrimaryKeys(Entity entity) {
        return findPrimaryKeys(entity, new Hints<>());
    }

    /**
     * 查找主键
     *
     * @param entity 实体
     * @param limit  限度
     * @return {@link List}<{@link K}>
     */
    public <K extends Serializable> List<K> findPrimaryKeys(Entity entity, int limit) {
        return findPrimaryKeys(entity, new Hints<Entity>().limit(limit));
    }


    /**
     * 查找主键
     *
     * @param entity 实体
     * @param hints  提示
     * @return {@link List}<{@link K}>
     */
    public <K extends Serializable> List<K> findPrimaryKeys(Entity entity, Hints<Entity> hints) {
        if (Objects.isNull(hints)){
            hints = new Hints<>();
        }
        Class<Entity> entityClass = getEntityClass();
        hints.setSelectPropertyName(getPrimaryKeyColumnName(entityClass));
        List<Entity> entitys = baseMapper.findColumn(entity,hints);
        return getPrimaryKeyValues(entityClass, entitys);
    }

    /**
     * 查找主键列表 by condition.
     *
     * @param condition 条件
     * @return {@link List}<{@link K}>
     */
    public <K extends Serializable> List<K> findPrimaryKeys(Condition<Entity> condition) {
        return findPrimaryKeys(condition, new Hints<>());
    }

    /**
     * 查找主键列表 by condition.
     *
     * @param condition 条件
     * @param limit     限度
     * @return {@link List}<{@link K}>
     */
    public <K extends Serializable> List<K> findPrimaryKeys(Condition<Entity> condition, int limit) {
        return findPrimaryKeys(condition , new Hints<Entity>().limit(limit));
    }

    /**
     * 查找主键列表 by condition.
     *
     * @param condition 条件
     * @param hints     提示
     * @return {@link List}<{@link K}>
     */
    public <K extends Serializable> List<K> findPrimaryKeys(Condition<Entity> condition, Hints<Entity> hints) {
        if (Objects.isNull(hints)){
            hints = new Hints<>();
        }

        Class<Entity> entityClass = getEntityClass();
        hints.setSelectPropertyName(getPrimaryKeyColumnName(entityClass));
        List<Entity> entitys = baseMapper.findColumnByCondition(condition,hints);
        return getPrimaryKeyValues(entityClass, entitys);
    }


    private String getPrimaryKeyColumnName(Class entityClass) {
        Field primaryKeyField = EntityUtil.getPrimaryKeyField(entityClass);
        if (Objects.isNull(primaryKeyField)){
            throw new RuntimeException("Entity [" + entityClass.getSimpleName() + "] Not Found @Id field!");
        }
        return EntityUtil.getColumnName(primaryKeyField)
                .replace("`","");
    }
    private Object getPrimaryKeyValue(Entity entity) {
        Field primaryKeyField = EntityUtil.getPrimaryKeyField(entity.getClass());
        if (Objects.isNull(primaryKeyField)){
            throw new RuntimeException("Entity [" + entity.getClass().getSimpleName() + "] Not Found @Id field!");
        }
        // 匹配到主键
        try {
            return FieldUtils.readField(primaryKeyField, entity, true);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    private <K extends Serializable> List<K> getPrimaryKeyValues(Class<Entity> entityClass, List<Entity> entitys) {
        if (CollectionUtils.isEmpty(entitys)){
            return Collections.emptyList();
        }

        List<K> keys = new ArrayList<>();
        try {
            Field primaryKeyField = EntityUtil.getPrimaryKeyField(entityClass);
            if (!primaryKeyField.isAccessible()){
                primaryKeyField.setAccessible(true);
            }
            for (Entity column : entitys) {
                keys.add((K) primaryKeyField.get(column));
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        return keys;
    }


    /**
     * 获取第二个范型 Mapper 的class
     *
     * @return
     */
    protected Class<Mapper> getMapperClass() {
        return (Class<Mapper>) getParameterizedType(1);
    }

    /**
     * 获取第一个范型 Entity 的class
     *
     * @return
     */
    protected Class<Entity> getEntityClass() {
        return (Class<Entity>) getParameterizedType(0);
    }

    private Type getParameterizedType(int index) {
        return ((ParameterizedType) this.getClass().getGenericSuperclass()).getActualTypeArguments()[index];
    }

    /**
     * 规范验证
     */
    @Override
    public void afterPropertiesSet() {
        // 检查Dao类命名规范
        Class<? extends BaseDao> checkClass = getClass();
        if (!StringUtils.endsWith(checkClass.getSimpleName(), "Dao")){
            throw new IllegalStateException("命名不规范，Dao类必须以Dao结尾命名：" + checkClass.getName());
        }

        // 检查Dao的public方法命名规范
        Method[] methods = checkClass.getMethods();
        for (Method method : methods) {
            // 排除BaseDao以及其父类方法
            if (!Objects.equals(method.getDeclaringClass(), BaseDao.class)
                    && BaseDao.class.isAssignableFrom(method.getDeclaringClass())){
                if (!StringUtils.startsWithAny(method.getName(),
                        "find", "save", "update", "delete", "exist", "is","count")){
                    throw new IllegalStateException("Dao方法["+method+"]命名不规范，请按照以下规则命名：" +
                            "查询：find开头，新增：save开头，更新：update开头，新增或更新：saveOrUpdate开头，删除：delete开头");
                }
            }
        }
    }
}
