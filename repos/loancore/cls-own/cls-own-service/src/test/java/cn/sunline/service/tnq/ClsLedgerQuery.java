package cn.sunline.service.tnq;

import cn.sunline.cls.infrastructure.shared.model.*;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2021/12/6.
 */
@Component
public class ClsLedgerQuery {

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    /**
     * 查最新的clsLoanLog
     * @param billNo
     * @return
     */
    public ClsLoanLog queryClsLoanLog(String billNo){
        QClsLoanLog qClsLoanLog = QClsLoanLog.clsLoanLog;
        return new JPAQueryFactory(em)
                .selectFrom(qClsLoanLog)
                .where(qClsLoanLog.billNo.eq(billNo))
                .orderBy(qClsLoanLog.id.desc())
                .fetchFirst();
    }

    /**
     * 查最新的clsTermLog
     * @param billNo
     * @param termId
     * @return
     */
    public ClsTermLog queryClsTermLog(String billNo, String termId){
        QClsTermLog qClsTermLog = QClsTermLog.clsTermLog;
        return new JPAQueryFactory(em)
                .selectFrom(qClsTermLog)
                .where(qClsTermLog.billNo.eq(billNo), qClsTermLog.termId.eq(termId))
                .orderBy(qClsTermLog.id.desc())
                .fetchFirst();
    }

    /**
     * 查询分期
     * @param billNo
     * @param termId
     * @return
     */
    public ClsTerm queryClsTerm(String billNo, String termId){
        QClsTerm qClsTerm = QClsTerm.clsTerm;
        return new JPAQueryFactory(em)
                .selectFrom(qClsTerm)
                .where(qClsTerm.billNo.eq(billNo), qClsTerm.termId.eq(termId))
                .fetchOne();
    }

    /**
     * 查询订单
     * @param billNo
     * @return
     */
    public ClsLoan queryClsLoan(String billNo){
        QClsLoan qClsLoan = QClsLoan.clsLoan;
        return new JPAQueryFactory(em)
                .selectFrom(qClsLoan)
                .where(qClsLoan.billNo.eq(billNo))
                .fetchOne();
    }

}
