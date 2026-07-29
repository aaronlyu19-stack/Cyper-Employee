package cn.caijiajia.loancore.dal.common.repository;

import cn.caijiajia.loancore.function.util.IntegerUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.OptimisticLockException;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaUpdate;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.lang.reflect.Field;
import java.util.Date;
import java.util.List;

/**
 * <pre>
 * 存储层基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Repository
public interface BaseRepository<T, ID> extends JpaRepository<T, ID>, JpaSpecificationExecutor<T> {

    Logger logger = LoggerFactory.getLogger(BaseRepository.class);

    /**
     * 根据用户ID查询相关实体列表
     *
     * @param uid 用户ID，用于查询符合条件的实体
     * @return 包含所有匹配实体的列表，如果没有找到则可能返回空列表
     */
    List<T> findByUid(String uid);

    Page<T> findByUid(String uid, Pageable pageable);

    /**
     * 根据用户ID删除数据
     *
     * @param uid
     * @return
     */
    int deleteByUid(String uid);

    /**
     * 更新实体
     *
     * @param em          EntityManager
     * @param entity      实体对象
     * @param entityClass 实体对象类
     * @return 影响行数
     */
    @Transactional(rollbackFor = Exception.class)
    default int updateEntity(EntityManager em, T entity, Class<T> entityClass) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        final CriteriaUpdate<T> update = cb.createCriteriaUpdate(entityClass);
        Root<T> entityRoot = update.from(entityClass);
        Long id = null;
        Integer version = null;
        String uid = null;

        final JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(entity));
        // 当前类型所有属性
        final Field[] declaredFields = entityClass.getDeclaredFields();
        for (Field field : declaredFields) {
            if (field.isSynthetic()) {
                continue;
            }
            field.setAccessible(true);
            final String name = field.getName();
            final Object object = jsonObject.getObject(name, field.getType());
            if (object != null) {
                update.set(entityRoot.get(name), object);
                if ("uid".equals(name)) {
                    uid = (String) object;
                }
            }
        }
        // 父类所有属性
        final Class<? super T> superclass = entityClass.getSuperclass();
        final Field[] superclassDeclaredFields = superclass.getDeclaredFields();
        for (Field field : superclassDeclaredFields) {
            if (field.isSynthetic()) {
                continue;
            }
            field.setAccessible(true);
            final String name = field.getName();
            final Object object = jsonObject.getObject(name, field.getType());
            if (object != null) {
                if ("id".equals(name)) {
                    id = (Long) object;
                    update.set(entityRoot.get(name), object);
                } else if ("jpaVersion".equals(name)) {
                    version = (Integer) object;
                    update.set(entityRoot.get(name), version + 1);
                } else if ("updatedAt".equals(name)) {
                    update.set(entityRoot.get(name), new Date());
                } else {
                    update.set(entityRoot.get(name), object);
                }
            }
        }

        if (id != null && version != null && StringUtils.isNotBlank(uid)) {
            Predicate conditionId = cb.equal(entityRoot.get("id"), id);
            Predicate conditionVersion = cb.equal(entityRoot.get("jpaVersion"), version);
            Predicate conditionUid = cb.equal(entityRoot.get("uid"), uid);
            update.where(conditionId, conditionVersion, conditionUid);
            final int i = em.createQuery(update).executeUpdate();
            em.flush();
            em.clear();
            if (i == 0) {
                throw new OptimisticLockException("更新失败，可能原因：id=" + id + ",本��jpaVersion=" + version + ",当前jpaVersion=" + entityRoot.get("jpaVersion") + ",uid=" + uid + ",tableName:" + entityClass.getSimpleName());
            }
            return i;
        }
        return IntegerUtil.ZERO;
    }

    /**
     * 更新实体（包含空值字段）
     *
     * @param em          EntityManager
     * @param entity      实体对象
     * @param entityClass 实体对象类
     * @return 影响行数
     */
    @Transactional(rollbackFor = Exception.class)
    default int updateEntityWithNull(EntityManager em, T entity, Class<T> entityClass) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        final CriteriaUpdate<T> update = cb.createCriteriaUpdate(entityClass);
        Root<T> entityRoot = update.from(entityClass);
        Long id = null;
        Integer version = null;
        String uid = null;

        final JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(entity));
        // 当前类型所有属性
        final Field[] declaredFields = entityClass.getDeclaredFields();
        for (Field field : declaredFields) {
            if (field.isSynthetic()) {
                continue;
            }
            field.setAccessible(true);
            final String name = field.getName();
            final Object object = jsonObject.getObject(name, field.getType());
            // 包含空值字段更新
            update.set(entityRoot.get(name), object);
            if ("uid".equals(name) && object != null) {
                uid = (String) object;
            }
        }
        // 父类所有属性
        final Class<? super T> superclass = entityClass.getSuperclass();
        final Field[] superclassDeclaredFields = superclass.getDeclaredFields();
        for (Field field : superclassDeclaredFields) {
            if (field.isSynthetic()) {
                continue;
            }
            field.setAccessible(true);
            final String name = field.getName();
            final Object object = jsonObject.getObject(name, field.getType());
            if ("id".equals(name)) {
                id = object != null ? (Long) object : null;
                if (object != null) {
                    update.set(entityRoot.get(name), object);
                }
            } else if ("jpaVersion".equals(name)) {
                version = object != null ? (Integer) object : null;
                if (object != null) {
                    update.set(entityRoot.get(name), version + 1);
                }
            } else if ("updatedAt".equals(name)) {
                update.set(entityRoot.get(name), new Date());
            } else {
                // 包含空值字段更新
                update.set(entityRoot.get(name), object);
            }
        }

        if (id != null && version != null && StringUtils.isNotBlank(uid)) {
            Predicate conditionId = cb.equal(entityRoot.get("id"), id);
            Predicate conditionVersion = cb.equal(entityRoot.get("jpaVersion"), version);
            Predicate conditionUid = cb.equal(entityRoot.get("uid"), uid);
            update.where(conditionId, conditionVersion, conditionUid);
            final int i = em.createQuery(update).executeUpdate();
            em.flush();
            em.clear();
            if (i == 0) {
                throw new OptimisticLockException("更新失败，可能原因：id=" + id + ",本次jpaVersion=" + version + ",当前jpaVersion=" + entityRoot.get("jpaVersion") + ",uid=" + uid + ",tableName:" + entityClass.getSimpleName());
            }
            return i;
        }
        return IntegerUtil.ZERO;
    }
}