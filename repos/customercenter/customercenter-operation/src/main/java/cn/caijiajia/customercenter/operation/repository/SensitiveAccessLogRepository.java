package cn.caijiajia.customercenter.operation.repository;

import cn.caijiajia.customercenter.operation.mapper.SensitiveAccessLogMapper;
import cn.caijiajia.customercenter.operation.po.SensitiveAccessLog;
import cn.caijiajia.customeroperation.common.req.SensitiveAccessQueryReq;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 功能描述：敏感数据查询服务操作
 *
 * @author 刘豪
 * @date 2024/5/1 15:08
 */
@Slf4j
@Repository
public class SensitiveAccessLogRepository extends BaseRepository<SensitiveAccessLog, SensitiveAccessLogMapper> {
    /**
     * 查询敏感访问日志
     *
     * @param queryReq 查询请求对象，包含查询条件、分页信息等
     * @return 返回查询结果的SensitiveAccessLog对象
     */
    public List<SensitiveAccessLog> querySensitiveAccessLogs(SensitiveAccessQueryReq queryReq) {
        // 构建查询条件
        Condition<SensitiveAccessLog> condition = buildSensitiveAccessLogCondition(queryReq);

        // 设置查询提示，如排序条件
        Hints<SensitiveAccessLog> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);

        return this.findAllByConditionHints(condition, hints);


    }

    /**
     * 构建敏感访问日志的查询条件
     *
     * @param queryReq 查询请求对象，包含租户ID、用户ID、访问用户ID、开始时间、结束时间等查询参数
     * @return 返回构建好的敏感访问日志查询条件
     */
    private Condition<SensitiveAccessLog> buildSensitiveAccessLogCondition(SensitiveAccessQueryReq queryReq) {
        // 初始化条件构造器，指定敏感访问日志类
        Condition<SensitiveAccessLog> condition = new Condition<>(SensitiveAccessLog.class);
        // 添加租户ID作为查询条件
        condition.and().andEqual(SensitiveAccessLog::getTenantId, ParameterThreadLocal.getTenantCode());

        // 如果用户ID不为空，添加用户ID作为查询条件
        if (queryReq.getUid() != null) {
            condition.and().andEqual(SensitiveAccessLog::getUid, queryReq.getUid());
        }

        // 如果访问用户ID不为空，添加访问用户ID作为查询条件
        if (queryReq.getAccessUid() != null) {
            condition.and().andEqual(SensitiveAccessLog::getAccessUid, queryReq.getAccessUid());
        }

        // 如果有指定开始时间，添加更新时间大于等于开始时间的条件
        if (queryReq.getStartTime() != null) {
            condition.and().andGreaterThanEqual(SensitiveAccessLog::getUpdatedAt, queryReq.getStartTime());
        }

        // 如果有指定结束时间，添加更新时间小于等于结束时间的条件
        if (queryReq.getEndTime() != null) {
            condition.and().andLessThanEqual(SensitiveAccessLog::getUpdatedAt, queryReq.getEndTime());
        }

        return condition;
    }

}
