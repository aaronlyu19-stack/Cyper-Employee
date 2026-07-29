package cn.sunline.cls.base.facility.query;

import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;
import cn.sunline.cls.param.enums.TermStatus;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * 分期查询代理
 * @author zfl
 * @date 2025/4/25 15:57
 */
@Component
public class TermInquirer {

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;

    /**
     * 获取分期计划
     *
     * @param billNos 借据号
     * @param uids    用户uid
     * @return 分期计划
     */
    public List<ClsTerm> queryClsTerms(List<String> billNos, List<String> uids) {
        QClsTerm qClsTerm = QClsTerm.clsTerm;
        return new JPAQueryFactory(clsEm).select(qClsTerm).from(qClsTerm)
                .where(qClsTerm.billNo.in(billNos), qClsTerm.uid.in(uids))
                .fetch();
    }

    /**
     * 获取分期计划
     *
     * @param uid        用户uid
     * @param billNos    借据号
     * @param termStatus 分期状态
     * @return 分期计划
     */
    public List<ClsTerm> queryClsTermsByUidAndBillNosAndTermStatus(String uid, List<String> billNos, List<TermStatus> termStatus) {
        QClsTerm qClsTerm = QClsTerm.clsTerm;
        return new JPAQueryFactory(clsEm).select(qClsTerm).from(qClsTerm)
                .where(qClsTerm.billNo.in(billNos), qClsTerm.termStatus.in(termStatus), qClsTerm.uid.eq(uid))
                .fetch();
    }

    /**
     * 获取分期计划
     *
     * @param billNos    借据号
     * @param termStatus 分期状态
     * @return 分期计划
     */
    public List<ClsTerm> queryClsTermsByBillNosAndTermStatus(List<String> billNos, List<TermStatus> termStatus) {
        QClsTerm qClsTerm = QClsTerm.clsTerm;
        return new JPAQueryFactory(clsEm).select(qClsTerm).from(qClsTerm)
                .where(qClsTerm.billNo.in(billNos), qClsTerm.termStatus.in(termStatus))
                .fetch();
    }

    /**
     * 获取分期计划
     *
     * @param billNos 借据号
     * @return 分期计划
     */
    public List<ClsTerm> queryClsTermsByBillNos(List<String> billNos) {
        QClsTerm qTerm = QClsTerm.clsTerm;
        return new JPAQueryFactory(clsEm).selectFrom(qTerm)
                .where(qTerm.billNo.in(billNos))
                .orderBy(qTerm.termNo.asc().nullsFirst()).fetch();

    }

    /**
     * 根据分期号查询分期计划
     *
     * @param termIds 分期号
     * @return 分期计划
     */
    public List<ClsTerm> queryClsTermByTermIds(List<String> termIds) {
        QClsTerm qClsTerm = QClsTerm.clsTerm;
        return new JPAQueryFactory(clsEm).select(qClsTerm).from(qClsTerm)
                .where(qClsTerm.termId.in(termIds)).fetch();
    }

}
