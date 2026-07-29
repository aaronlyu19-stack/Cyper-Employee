package cn.sunline.cls.base.facility.query;

import cn.sunline.cls.infrastructure.shared.model.ClsSubLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsSubLoan;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zfl
 * @date 2025/6/16 15:11
 */
@Service
public class SubLoanInquirer {

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    private final QClsSubLoan qSubLoan = QClsSubLoan.clsSubLoan;

    /**
     * 根据主单编号查询子单
     *
     * @param mainBillNo 主借据编号
     * @return 子单
     */
    public List<ClsSubLoan> findSubLoanByMainBillNo(String mainBillNo) {
        return new JPAQueryFactory(em).selectFrom(qSubLoan)
                .where(qSubLoan.mainBillNo.eq(mainBillNo)).fetch();
    }

    /**
     * 查询子借据按照子借据分组
     *
     * @param mainBillNo 主借据号
     * @return 子借据
     */
    public Map<String, ClsSubLoan> findSubLoanByMainBillNoGroupBySubBillNo(String mainBillNo) {
        List<ClsSubLoan> subLoans = this.findSubLoanByMainBillNo(mainBillNo);
        if (CollectionUtils.isEmpty(subLoans)) {
            return null;
        }
        return subLoans.stream().collect(Collectors.toMap(ClsSubLoan::getSubBillNo, Function.identity()));
    }

    /**
     * 根据主单编号查询子单
     *
     * @param subBillNo 子借据编号
     * @return 子单
     */
    public ClsSubLoan findSubLoanBySubBillNo(String subBillNo) {
        return new JPAQueryFactory(em).selectFrom(qSubLoan)
                .where(qSubLoan.subBillNo.eq(subBillNo)).fetchOne();
    }


}
