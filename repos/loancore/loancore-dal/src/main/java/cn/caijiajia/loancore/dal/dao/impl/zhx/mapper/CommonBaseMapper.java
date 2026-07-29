package cn.caijiajia.loancore.dal.dao.impl.zhx.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.util.EntityUtil;
import cn.caijiajia.loancore.common.util.FieldReflector;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.BasePo;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.OptimisticLockException;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zfl
 * @date 2025/3/8 18:33
 */
public abstract class CommonBaseMapper<M extends BizBaseMapper<T>, T extends BasePo> {

    private static final String CREATED_AT = "`created_at`";
    private static final String UPDATED_AT = "`updated_at`";
    private static final String CREATED_BY = "`created_by`";
    private static final String UPDATED_BY = "`updated_by`";
    private static final String JPA_VERSION = "`jpa_version`";
    private static final String UID = "`uid`";
    private static final String SYS_AUTO = "SYS_AUTO";
    private static final String ID = "`id`";

    private final Logger logger = LoggerFactory.getLogger(getClass());
    private static final int DEFAULT_BATCH_SIZE = 100;

    @Autowired
    protected M baseMapper;

    public void updateWithOptimisticLock(T entity) {
        String tableName = EntityUtil.getTableName(entity.getClass());
        Map<String, String> columnMappings = EntityUtil
                .getPropertyColumnMappings(entity.getClass());
        Map<String, Object> map = convertEntitySelective(entity, columnMappings);
        int i = baseMapper.batchUpdateWithVersion(Lists.newArrayList(map), tableName);
        if (i != 1) {
            throw new OptimisticLockException(String.format("版本号校验失败:tableName:%s,id:%s,uid:%s,jpaVersion:%s",
                    tableName, map.get(ID), map.get(UID), map.get(JPA_VERSION)));
        }
    }

    public void updateWithNullAndOptimisticLock(T entity) {
        String tableName = EntityUtil.getTableName(entity.getClass());
        Set<String> allColumns = Sets.newHashSet(EntityUtil.getColumnNames(entity.getClass()));
        Map<String, String> columnMappings = EntityUtil
                .getPropertyColumnMappings(entity.getClass())
                .entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));
        List<Map<String, Object>> maps = convertEntities(Lists.newArrayList(entity), allColumns, columnMappings);
        int i = baseMapper.batchUpdateWithVersion(maps, tableName);
        if (i != 1) {
            throw new OptimisticLockException(String.format("版本号校验失败:tableName:%s,id:%s,uid:%s,jpaVersion:%s",
                    tableName, maps.get(0).get(ID), maps.get(0).get(UID), maps.get(0).get(JPA_VERSION)));
        }
    }

    public void batchInsert(List<T> entityList) {
        batchInsert(entityList, DEFAULT_BATCH_SIZE);
    }


    /**
     * 保存
     *
     * @param t 操作对象
     */
    public void saveOrUpdate(T t) {
        if (Objects.isNull(t)) {
            throw new IllegalArgumentException("保存对象不能为 null");
        }
        if (Objects.isNull(t.getId())) {
            insertSelective(t);
        } else {
            updateWithOptimisticLock(t);
        }
    }

    /**
     * 保存（包含空值字段更新）
     *
     * @param t 操作对象
     */
    public void saveOrUpdateWithNull(T t) {
        if (Objects.isNull(t)) {
            throw new IllegalArgumentException("保存对象不能为 null");
        }
        if (Objects.isNull(t.getId())) {
            insertSelective(t);
        } else {
            updateWithNullAndOptimisticLock(t);
        }
    }

    /**
     * 保存或更新
     *
     * @param pos 操作对象
     */
    public void saveOrUpdate(List<T> pos) {
        if (CollectionUtils.isEmpty(pos)) {
            throw new IllegalArgumentException("保存对象不能为 null");
        }
        List<T> updatePos = pos.stream()
                .filter(po -> Objects.nonNull(po.getId()))
                .collect(Collectors.toList());
        List<T> insertPos = pos.stream()
                .filter(po -> Objects.isNull(po.getId()))
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(updatePos)) {
            updateWithOptimisticLock(updatePos);
        }
        if (CollectionUtils.isNotEmpty(insertPos)) {
            batchInsert(insertPos);
        }
    }

    /**
     * 保存或更新（包含空值字段更新）
     *
     * @param pos 操作对象
     */
    public void saveOrUpdateWithNull(List<T> pos) {
        if (CollectionUtils.isEmpty(pos)) {
            throw new IllegalArgumentException("保存对象不能为 null");
        }
        List<T> updatePos = pos.stream()
                .filter(po -> Objects.nonNull(po.getId()))
                .collect(Collectors.toList());
        List<T> insertPos = pos.stream()
                .filter(po -> Objects.isNull(po.getId()))
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(updatePos)) {
            for (T item : updatePos) {
                updateWithNullAndOptimisticLock(item);
            }
        }
        if (CollectionUtils.isNotEmpty(insertPos)) {
            batchInsert(insertPos);
        }
    }

    public void updateWithOptimisticLock(List<T> entityList) {
        updateWithOptimisticLock(entityList, DEFAULT_BATCH_SIZE);
    }

    public void updateWithOptimisticLock(List<T> entityList, int batchSize) {
        if (CollectionUtils.isEmpty(entityList)) {
            throw new IllegalArgumentException("保存对象不能为 null");
        }
        // 获取实体元数据
        for (T item : entityList) {
           updateWithOptimisticLock(item);
        }
    }


    /**
     * 增强版批量插入（解决首条数据字段缺失问题）
     *
     * @param entityList 实体列表
     * @param batchSize  分片大小
     */
    public void batchInsert(List<T> entityList, int batchSize) {
        if (CollectionUtils.isEmpty(entityList)) {
            throw new IllegalArgumentException("保存对象不能为 null");
        }

        // 获取实体元数据
        String tableName = EntityUtil.getTableName(entityList.get(0).getClass());
        Set<String> allColumns = Sets.newHashSet(EntityUtil.getColumnNames(entityList.get(0).getClass()));
        allColumns.remove(ID);
        Map<String, String> columnMappings = EntityUtil
                .getPropertyColumnMappings(entityList.get(0).getClass())
                .entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));

        // 分片处理
        List<List<T>> shards = Lists.partition(entityList, batchSize);
        for (List<T> shard : shards) {
            List<Map<String, Object>> maps = convertEntities(shard, allColumns, columnMappings);
            // ~ 设置默认值
            maps.forEach(
                    CommonBaseMapper::setDefaultValue
            );
            baseMapper.batchInsert(maps, tableName, Lists.newArrayList(allColumns));
        }
    }

    /**
     * 增强版单个插入并将id保存到原对象
     *
     * @param entity 实体列表
     * @return id
     */
    public Long insert(T entity) {
        if (Objects.isNull(entity)) {
            throw new IllegalArgumentException("保存对象不能为 null");
        }

        // 获取实体元数据
        String tableName = EntityUtil.getTableName(entity.getClass());
        Set<String> allColumns = Sets.newHashSet(EntityUtil.getColumnNames(entity.getClass()));
        allColumns.remove(ID);
        Map<String, String> columnMappings = EntityUtil
                .getPropertyColumnMappings(entity.getClass())
                .entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));

        // 分片处理
        Map<String, Object> map = convertEntities(Lists.newArrayList(entity), allColumns, columnMappings).get(0);
        // ~ 设置默认值
        setDefaultValue(map);
        Long l = baseMapper.insert(map, tableName, Lists.newArrayList(allColumns));
        entity.setId((Long) map.get(ID));
        return l;
    }

    /**
     * 增强版单个插入并将id保存到原对象
     * 为空字段不会保存
     *
     * @param entity 实体列表
     * @return id
     */
    public Long insertSelective(T entity) {
        if (Objects.isNull(entity)) {
            throw new IllegalArgumentException("保存对象不能为 null");

        }

        // 获取实体元数据
        String tableName = EntityUtil.getTableName(entity.getClass());
        Map<String, String> columnMappings = EntityUtil
                .getPropertyColumnMappings(entity.getClass());

        // 分片处理
        Map<String, Object> map = convertEntitySelective(entity, columnMappings);
        // ~ 设置默认值
        baseSetDefaultValue(map);
        Long l = baseMapper.insert(map, tableName, Lists.newArrayList(map.keySet()));
        entity.setId((Long) map.get(ID));
        return l;
    }

    /**
     * 批量删除按照
     * @param keys
     * @param <K>
     */
    public <K extends Serializable> void deleteByPrimaryKeys(List<K> keys) {
        baseMapper.deleteByPrimaryKeys(keys);
    }

    /**
     * 设置默认值
     *
     * @param map map
     */
    private static void setDefaultValue(Map<String, Object> map) {
        if (Objects.isNull(map.get(CREATED_AT))) {
            map.put(CREATED_AT, new Date());
        }
        if (Objects.isNull(map.get(UPDATED_AT))) {
            map.put(UPDATED_AT, new Date());
        }
        baseSetDefaultValue(map);
    }

    /**
     * 设置默认值 不包含创建时间更新时间
     *
     * @param map map
     */
    private static void baseSetDefaultValue(Map<String, Object> map) {
        if (Objects.isNull(map.get(CREATED_BY))) {
            map.put(CREATED_BY, SYS_AUTO);
        }
        if (Objects.isNull(map.get(UPDATED_BY))) {
            map.put(UPDATED_BY, SYS_AUTO);
        }
        if (Objects.isNull(map.get(JPA_VERSION))) {
            map.put(JPA_VERSION, 0);
        }
    }

    /**
     * 转换实体为数据库字段值集合
     */
    private List<Map<String, Object>> convertEntities(List<T> entities,
                                                      Set<String> allColumns,
                                                      Map<String, String> columnMappings) {

        return entities.stream().map(entity -> {
            Map<String, Object> fieldMap = new LinkedHashMap<>();
            List<Field> fields = FieldReflector.getAllFields(entity.getClass());
            Map<String, Field> map = fields.stream()
                    .filter(field -> !field.isSynthetic())
                    .collect(Collectors.toMap(Field::getName, Function.identity()));
            allColumns.forEach(
                    column -> {
                        Field field = map.get(columnMappings.get(column));
                        field.setAccessible(true);
                        try {
                            Object value = field.get(entity);
                            fieldMap.put(column, value);
                        } catch (IllegalAccessException e) {
                            logger.warn("获取字段值失败,列:{}", column);
                            throw new RuntimeException(e);
                        }
                    }
            );
            return fieldMap;
        }).collect(Collectors.toList());
    }

    /**
     * 转换实体为数据库字段值集合
     */
    private Map<String, Object> convertEntitySelective(T entity,
                                                Map<String, String> columnMappings) {

        List<Field> fields = FieldReflector.getAllFields(entity.getClass());
        Map<String, Object> fieldMap = new LinkedHashMap<>();
        fields.forEach(field -> {
            if (field.isSynthetic()) {
                return;
            }
            field.setAccessible(true);
            try {
                Object value = field.get(entity);
                if(Objects.isNull(value)){
                    return;
                }
                fieldMap.put(columnMappings.get(field.getName()), value);
            } catch (IllegalAccessException e) {
                logger.warn("convertEntitySelective获取字段值失败,列:{}", field.getName());
                throw new RuntimeException(e);
            }
        });
        return fieldMap;
    }

    /**
     * 获取集合中的第一个元素
     *
     * @param dataList 集合
     * @param <T>      集合类型
     * @return 首个元素
     */
    protected <T> T findFirst(List<T> dataList) {
        return Optional.ofNullable(dataList).filter(CollectionUtils::isNotEmpty).map(list -> list.get(0)).orElse(null);
    }
}
