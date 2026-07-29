package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.dao.impl.standard.entity.DataMigrateDetailEntity;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import com.alibaba.fastjson.JSONObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaUpdate;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.lang.reflect.Field;
import java.util.Date;
import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/12/5 4:40 PM
 */
@Repository
public interface DataMigrateDetailRepository extends JpaRepository<DataMigrateDetailEntity, Long> {

    @Query("select t from DataMigrateDetailEntity t where t.taskId in?1 and t.handleStatus = ?2 and mod(t.id,?3) =  ?4")
    List<DataMigrateDetailEntity> queryDataMigrateDetailPage(List<Long> taskIds, String handleStatus, Integer shardingTotal, Integer shardingItem, Pageable pageable);

    @Query("select t from DataMigrateDetailEntity t where t.taskId in?1 and t.handleStatus = ?2 and mod(t.id,?3) =  ?4")
    List<DataMigrateDetailEntity> queryDataMigrateDetail(List<Long> taskIds, String handleStatus, Integer shardingTotal, Integer shardingItem);

    /**
     * 更新实体
     *
     * @param em          EntityManager
     * @param entity      实体对象
     * @param entityClass 实体对象类
     * @return 影响行数
     */
    @Transactional(rollbackFor = Exception.class)
    default int updateEntity(EntityManager em, DataMigrateDetailEntity entity, Class<DataMigrateDetailEntity> entityClass) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        final CriteriaUpdate<DataMigrateDetailEntity> update = cb.createCriteriaUpdate(entityClass);
        Root<DataMigrateDetailEntity> entityRoot = update.from(entityClass);
        Long id = null;
        Integer version = null;

        final JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(entity));
        // 当前类型所有属性
        final Field[] declaredFields = entityClass.getDeclaredFields();
        for (Field field : declaredFields) {
            field.setAccessible(true);
            final String name = field.getName();
            final Object object = jsonObject.getObject(name, field.getType());
            if (object != null) {
                update.set(entityRoot.get(name), object);
            }
        }
        // 父类所有属性
        final Class<? super DataMigrateDetailEntity> superclass = entityClass.getSuperclass();
        final Field[] superclassDeclaredFields = superclass.getDeclaredFields();
        for (Field field : superclassDeclaredFields) {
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

        if (id != null && version != null) {
            Predicate conditionId = cb.equal(entityRoot.get("id"), id);
            Predicate conditionVersion = cb.equal(entityRoot.get("jpaVersion"), version);
            update.where(conditionId, conditionVersion);
            final int i = em.createQuery(update).executeUpdate();
            em.flush();
            em.clear();
            return i;
        }
        return IntegerUtil.ZERO;
    }
}
