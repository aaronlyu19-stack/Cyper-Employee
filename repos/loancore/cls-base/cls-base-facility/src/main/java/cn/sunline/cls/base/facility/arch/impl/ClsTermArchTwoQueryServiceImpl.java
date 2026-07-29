package cn.sunline.cls.base.facility.arch.impl;

import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.base.facility.arch.ClsTermArchQueryService;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * <pre>
 * 根据借据号查询归档分期信息
 * 对应归档表:cls_term_his_1
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/18
 */
@Service
public class ClsTermArchTwoQueryServiceImpl implements ClsTermArchQueryService {

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;

    @Override
    public String archTable() {
        return "cls_term_his_1";
    }

    @Override
    public List<ClsTerm> queryArchClsTerm(String billNo) {
        QClsTermHis1 clsTermHis1 = QClsTermHis1.clsTermHis1;
        List<ClsTermHis1> clsArchTerms = new JPAQueryFactory(clsEm).select(clsTermHis1).from(clsTermHis1)
                .where(clsTermHis1.billNo.eq(billNo)).fetch();
        return this.mapping(clsArchTerms, this::mappingTerm);
    }

    @Override
    public List<ClsTerm> queryArchClsTerm(List<String> billNos) {
        QClsTermHis1 clsTermHis1 = QClsTermHis1.clsTermHis1;
        List<ClsTermHis1> clsArchTerms = new JPAQueryFactory(clsEm).select(clsTermHis1).from(clsTermHis1)
                .where(clsTermHis1.billNo.in(billNos))
                .orderBy(clsTermHis1.termNo.asc()).fetch();
        return this.mapping(clsArchTerms, this::mappingTerm);
    }

    @Override
    public List<ClsTerm> queryArchClsTermByTermIds(List<String> termIds) {
        QClsTermHis1 clsTermHis1 = QClsTermHis1.clsTermHis1;
        List<ClsTermHis1> clsArchTerms = new JPAQueryFactory(clsEm).select(clsTermHis1).from(clsTermHis1)
                .where(clsTermHis1.termId.in(termIds))
                .orderBy(clsTermHis1.termNo.asc()).fetch();
        return this.mapping(clsArchTerms, this::mappingTerm);
    }

    private ClsTerm mappingTerm(ClsTermHis1 clsTermHis1) {
        ClsTerm clsTerm = new ClsTerm();
        BeanUtils.copyProperties(clsTermHis1, clsTerm);
        clsTerm.setId(clsTermHis1.getOriginalId());
        return clsTerm;
    }
}
