package cn.sunline.cls.base.facility.query;

import cn.sunline.cls.infrastructure.shared.model.ClsLoanLog;
import cn.sunline.cls.infrastructure.shared.model.ClsTermLog;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanLog;
import cn.sunline.cls.infrastructure.shared.model.QClsTermLog;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/6/17 5:57 PM
 */
@Component
public class LedgerInquirer {

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    QClsLoanLog qClsLoanLog = QClsLoanLog.clsLoanLog;
    QClsTermLog qClsTermLog = QClsTermLog.clsTermLog;

    /**
     * 查最新的clsLoanLog
     *
     * @param logUnionId
     * @return
     */
    public ClsLoanLog queryClsLoanLogByLogUnionId(String logUnionId) {
        List<ClsLoanLog> clsLoanLogs = new JPAQueryFactory(em)
                .selectFrom(qClsLoanLog)
                .where(qClsLoanLog.logUnionId.eq(logUnionId))
                .fetch();
        if (clsLoanLogs.size() > 1) {
            RespCode.E_053.exception(String.format("loan_log数据异常,logUnionId:%s", logUnionId));
        }
        return !clsLoanLogs.isEmpty() ? clsLoanLogs.get(0) : null;
    }

    /**
     * 基于logUnionId查询clsTermLog
     *
     * @param logUnionId
     * @return
     */
    public List<ClsTermLog> queryClsTermLogByLogUnionId(String logUnionId) {
        return new JPAQueryFactory(em)
                .selectFrom(qClsTermLog)
                .where(qClsTermLog.logUnionId.eq(logUnionId))
                .fetch();
    }

}
