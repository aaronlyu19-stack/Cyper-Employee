package cn.caijiajia.customercenter.operation.repository;

import cn.caijiajia.customercenter.operation.mapper.ApprovalLogMapper;
import cn.caijiajia.customercenter.operation.po.ApprovalLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 功能描述：审批日志数据操作类
 *
 * @author 刘豪
 * @date 2024/5/1 15:11
 */
@Slf4j
@Repository
public class ApprovalLogRepository extends BaseRepository<ApprovalLog, ApprovalLogMapper> {


    /**
     * 获取审批日志列表。
     *
     * @param condition 查询条件
     * @return 返回一个审批日志列表，这个列表是根据提供的参数条件筛选后的结果，并按照更新时间降序排序。
     */
    public List<ApprovalLog> getApprovalLogs(Condition<ApprovalLog> condition) {

        // 设置排序条件，按照更新时间降序排序
        Hints<ApprovalLog> approvalLogVoHints = new Hints<>();
        approvalLogVoHints.addSort("updated_at", Direction.DESC);

        // 根据条件和排序条件查询并返回审批日志列表
        return this.findAllByConditionHints(condition, approvalLogVoHints);
    }


}
