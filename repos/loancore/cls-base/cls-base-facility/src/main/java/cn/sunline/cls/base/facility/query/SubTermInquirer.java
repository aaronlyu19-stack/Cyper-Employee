package cn.sunline.cls.base.facility.query;

import cn.sunline.cls.infrastructure.shared.model.ClsSubTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsSubTermExt;
import cn.sunline.cls.infrastructure.shared.model.QClsSubTerm;
import cn.sunline.cls.infrastructure.shared.model.QClsSubTermExt;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 子分期查询器
 * @author zfl
 * @date 2025/6/16 15:12
 */
@Service
public class SubTermInquirer {

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    private final QClsSubTerm qClsSubTerm = QClsSubTerm.clsSubTerm;

    private final QClsSubTermExt qClsSubTermExt = QClsSubTermExt.clsSubTermExt;

    /**
     * 根据主单编号查询子单
     *
     * @param mainBillNo 主借据编号
     * @return 子单
     */
    public Map<String, List<ClsSubTerm>> findSubTermByMainBillNo(String mainBillNo) {
        List<ClsSubTerm> clsSubTerms = new JPAQueryFactory(em).selectFrom(qClsSubTerm)
                .where(qClsSubTerm.mainBillNo.eq(mainBillNo)).fetch();
        if (CollectionUtils.isEmpty(clsSubTerms)) {
            return null;
        }
        return clsSubTerms.stream().collect(Collectors.groupingBy(ClsSubTerm::getSubBillNo));
    }

    /**
     * 根据主单编号查询子单
     *
     * @param mainBillNo 主借据编号
     * @return 子单
     */
    public Map<Integer, List<ClsSubTerm>> findSubTermByMainBillNoGroupByTermNo(String mainBillNo) {
        List<ClsSubTerm> clsSubTerms = new JPAQueryFactory(em).selectFrom(qClsSubTerm)
                .where(qClsSubTerm.mainBillNo.eq(mainBillNo)).fetch();
        if (CollectionUtils.isEmpty(clsSubTerms)) {
            return null;
        }
        return clsSubTerms.stream().collect(Collectors.groupingBy(ClsSubTerm::getTermNo));
    }

    /**
     * 根据主单编号查询子单
     *
     * @param mainBillNo 主借据编号
     * @param termNo     账期
     * @return 子单
     */
    public Map<Integer, List<ClsSubTerm>> findSubTermByMainBillNoGroupByTermNo(String mainBillNo, List<Integer> termNo) {
        if(CollectionUtils.isEmpty(termNo)){
            return findSubTermByMainBillNoGroupByTermNo(mainBillNo);
        }
        List<ClsSubTerm> clsSubTerms = new JPAQueryFactory(em).selectFrom(qClsSubTerm)
                .where(qClsSubTerm.mainBillNo.eq(mainBillNo))
                .where(qClsSubTerm.termNo.in(termNo))
                .fetch();
        if (CollectionUtils.isEmpty(clsSubTerms)) {
            return null;
        }
        return clsSubTerms.stream().collect(Collectors.groupingBy(ClsSubTerm::getTermNo));
    }

    /**
     * 根据主单编号查询子单
     *
     * @param subBillNo 子借据编号
     * @return 子单
     */
    public List<ClsSubTerm> findSubTermBySubBillNo(String subBillNo) {
        return new JPAQueryFactory(em).selectFrom(qClsSubTerm)
                .where(qClsSubTerm.subBillNo.eq(subBillNo)).fetch();
    }

    /**
     * 根据主单编号查询子单
     *
     * @param mainBillNo 主借据编号
     * @return 子单
     */
    public Map<Integer, List<ClsSubTermExt>> findSubTermExtByMainBillNo(String mainBillNo) {
        List<ClsSubTermExt> clsSubTermExts = new JPAQueryFactory(em).selectFrom(qClsSubTermExt)
                .where(qClsSubTermExt.mainBillNo.eq(mainBillNo)).fetch();
        if (CollectionUtils.isEmpty(clsSubTermExts)) {
            return null;
        }
        return clsSubTermExts.stream().collect(Collectors.groupingBy(ClsSubTermExt::getTermNo));
    }

    /**
     * 根据主单编号查询子单
     *
     * @param mainBillNo 主借据编号
     * @param termNos     账期
     * @return 子单
     */
    public Map<Integer, List<ClsSubTermExt>> findSubTermExtByMainBillNo(String mainBillNo,List< Integer> termNos) {
        if(CollectionUtils.isEmpty(termNos)){
            return findSubTermExtByMainBillNo(mainBillNo);
        }
        List<ClsSubTermExt> clsSubTermExts = new JPAQueryFactory(em).selectFrom(qClsSubTermExt)
                .where(qClsSubTermExt.mainBillNo.eq(mainBillNo))
                .where(qClsSubTermExt.termNo.in(termNos))
                .fetch();
        if (CollectionUtils.isEmpty(clsSubTermExts)) {
            return null;
        }
        return clsSubTermExts.stream().collect(Collectors.groupingBy(ClsSubTermExt::getTermNo));
    }
}
