package cn.sunline.cls.base.facility.query;

import cn.sunline.cls.infrastructure.shared.model.*;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 日志查询器
 *
 * @author zfl
 * @date 2025/6/16 15:12
 */
@Service
public class LogInquirer {

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    private final QClsSubTermLog qClsSubTermLog = QClsSubTermLog.clsSubTermLog;

    private final QClsSubTermExtLog qClsSubTermExtLog = QClsSubTermExtLog.clsSubTermExtLog;

    private final QClsLoanLog qClsLoanLog = QClsLoanLog.clsLoanLog;

    private final QClsTermLog qClsTermLog = QClsTermLog.clsTermLog;

    private final QClsTermExtLog qClsTermExtLog = QClsTermExtLog.clsTermExtLog;


    /**
     * 根据主单号查询
     *
     * @param logUnionId 管理编号
     * @return 主单
     */
    public ClsLoanLog findLoanLogByLogUnionId(String logUnionId) {
        return new JPAQueryFactory(em).selectFrom(qClsLoanLog)
                .where(qClsLoanLog.logUnionId.eq(logUnionId)).fetchOne();
    }

    /**
     * 根据管理编号查询分期信息
     *
     * @param logUnionId 关联id
     * @return 分期信息
     */
    public Map<Integer, ClsTermLog> findTermLogByLogUnionId(String logUnionId) {
        List<ClsTermLog> clsTermLogs = findTermLogsByLogUnionId(logUnionId);
        if (CollectionUtils.isEmpty(clsTermLogs)) {
            return new HashMap<>();
        }
        return clsTermLogs.stream()
                .collect(Collectors.toMap(ClsTermLog::getTermNo, clsTermLog -> clsTermLog));
    }

    /**
     * 根据管理编号查询分期信息
     *
     * @param logUnionId 关联id
     * @return 分期信息
     */
    public List<ClsTermLog> findTermLogsByLogUnionId(String logUnionId) {
        return new JPAQueryFactory(em)
                .select(qClsTermLog)
                .from(qClsTermLog)
                .where(qClsTermLog.logUnionId.eq(logUnionId))
                .fetch();
    }

    /**
     * 根据管理编号查询分期扩展信息
     *
     * @param logUnionId 关联id
     * @return 分期扩展信息
     */
    public List<ClsTermExtLog> findTermExtLogsByLogUnionId(String logUnionId) {
        return new JPAQueryFactory(em)
                .select(qClsTermExtLog)
                .from(qClsTermExtLog)
                .where(qClsTermExtLog.logUnionId.eq(logUnionId))
                .fetch();
    }

    /**
     * 根据管理编号查询分期信息
     *
     * @param logUnionId 关联id
     * @return 分期信息
     */
    public List<ClsSubTermLog> findSubTermLogsByLogUnionId(String logUnionId) {
        return new JPAQueryFactory(em).select(qClsSubTermLog).from(qClsSubTermLog)
                .where(qClsSubTermLog.logUnionId.eq(logUnionId)).fetch();
    }

    /**
     * 根据管理编号查询分期信息
     *
     * @param logUnionId 关联id
     * @return 分期信息
     */
    public Map<Integer, ClsSubTermExtLog> findSubTermExtLogsByLogUnionId(String logUnionId) {
        List<ClsSubTermExtLog> clsSubTermExtLogs = new JPAQueryFactory(em).select(qClsSubTermExtLog).from(qClsSubTermExtLog)
                .where(qClsSubTermExtLog.logUnionId.eq(logUnionId)).fetch();
        if (CollectionUtils.isEmpty(clsSubTermExtLogs)) {
            return new HashMap<>();
        }
        return clsSubTermExtLogs.stream()
                .collect(Collectors.toMap(ClsSubTermExtLog::getTermNo, clsSubTermExtLog -> clsSubTermExtLog));
    }
}
