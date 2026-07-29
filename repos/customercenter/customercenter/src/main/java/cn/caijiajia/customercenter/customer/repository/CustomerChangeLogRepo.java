package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.customer.enums.ChangeLogProcessResultEnum;
import cn.caijiajia.customercenter.customer.mapper.CustomerChangeLogMapper;
import cn.caijiajia.customercenter.customer.po.CustomerChangeLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * 客户信息变更记录表的数据操作类
 *
 * @author 林选伟
 * @date 2024/4/23 12:03
 */
@Repository
public class CustomerChangeLogRepo extends BaseRepository<CustomerChangeLog, CustomerChangeLogMapper> {

    /**
     * 根据用户ID查询所有客户变更成功的日志。
     * <p>
     * 本方法通过构建查询条件和排序提示，以获取指定用户ID的客户变更日志列表。
     * 查询条件专注于用户ID的等值匹配，而排序则是按照日志ID降序排列。
     * 这样可以确保返回的结果集是针对特定用户，并且是最新的变更记录在前。
     *
     * @param uid  用户唯一标识符。作为查询客户变更日志的关键条件。
     * @param from 起始时间
     * @param to   结束时间
     * @return 返回一个包含所有匹配用户ID的客户变更日志的列表。
     */
    public List<CustomerChangeLog> findAllSuccess(String uid, Date from, Date to) {
        // 创建查询条件对象，并指定查询的对象类型为CustomerChangeLog
        Condition<CustomerChangeLog> condition = new Condition<>(CustomerChangeLog.class);
        // 设置查询条件，限定uid字段等于传入的uid参数
        condition.and().andEqual(CustomerChangeLog::getUid, uid);
        if (null != from) {
            condition.and().andGreaterThanEqual(CustomerChangeLog::getCreatedAt, from);
        }
        if (null != to) {
            condition.and().andLessThanEqual(CustomerChangeLog::getCreatedAt, to);
        }
        condition.and().andEqual(CustomerChangeLog::getProcessResult, ChangeLogProcessResultEnum.SUCCESS.name());

        // 创建排序提示对象，并指定按照"id"字段降序排序
        Hints<CustomerChangeLog> hints = new Hints<CustomerChangeLog>().addSort(CustomerChangeLog::getId, Direction.DESC).limit(100);

        // 根据构建的查询条件和排序提示，查询并返回所有匹配的客户变更日志
        return findAllByConditionHints(condition, hints);
    }

    /**
     * 根据ID范围和时间范围查询客户变更日志
     * <p>
     * 用于批量数据修复任务，查询指定ID范围和时间范围内的变更记录
     *
     * @param minId 最小ID
     * @param maxId 最大ID
     * @param from  起始时间
     * @param to    结束时间
     * @return 返回符合条件的客户变更日志列表，按ID正序排序
     */
    public List<CustomerChangeLog> findByIdRangeAndDateRange(Long minId, Long maxId, Date from, Date to) {
        // 创建查询条件对象
        Condition<CustomerChangeLog> condition = new Condition<>(CustomerChangeLog.class);

        // 设置ID范围条件
        condition.and().andGreaterThanEqual(CustomerChangeLog::getId, minId);
        condition.and().andLessThanEqual(CustomerChangeLog::getId, maxId);

        // 设置时间范围条件
        if (null != from) {
            condition.and().andGreaterThanEqual(CustomerChangeLog::getCreatedAt, from);
        }
        if (null != to) {
            condition.and().andLessThanEqual(CustomerChangeLog::getCreatedAt, to);
        }
        condition.and().andEqual(CustomerChangeLog::getProcessResult, ChangeLogProcessResultEnum.SUCCESS.name());

        // 创建排序提示对象，按照ID正序排序
        Hints<CustomerChangeLog> hints = new Hints<CustomerChangeLog>().addSort("id", Direction.ASC);

        // 根据构建的查询条件和排序提示，查询并返回所有匹配的客户变更日志
        return findAllByConditionHints(condition, hints);
    }

    /**
     * 查询指定uid在指定时间之后的变更记录
     * <p>
     * 用于获取问题时间段之后的第一条变更记录，以获取正确的变更后数据
     *
     * @param uid       用户唯一标识符
     * @param afterDate 指定时间
     * @param limit     限制返回的记录数
     * @return 返回符合条件的客户变更日志列表，按创建时间正序排序
     */
    public List<CustomerChangeLog> findByUidAfterDate(String uid, Date afterDate, int limit) {
        // 创建查询条件对象
        Condition<CustomerChangeLog> condition = new Condition<>(CustomerChangeLog.class);

        // 设置查询条件：uid相等且创建时间大于指定时间
        condition.and().andEqual(CustomerChangeLog::getUid, uid);
        condition.and().andGreaterThan(CustomerChangeLog::getCreatedAt, afterDate);

        // 创建排序提示对象，按照创建时间正序排序，并限制返回数量
        Hints<CustomerChangeLog> hints = new Hints<CustomerChangeLog>()
                .addSort("created_at", Direction.ASC)
                .limit(limit);

        // 根据构建的查询条件和排序提示，查询并返回变更日志
        return findAllByConditionHints(condition, hints);
    }
}
