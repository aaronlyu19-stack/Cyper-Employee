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
 * 对应归档表:cls_term_his_2
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/18
 */
@Service
public class ClsTermArchThreeQueryServiceImpl implements ClsTermArchQueryService {

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;

    @Override
    public String archTable() {
        return "cls_term_his_2";
    }

    @Override
    public List<ClsTerm> queryArchClsTerm(String billNo) {
        QClsTermHis2 clsTermHis2 = QClsTermHis2.clsTermHis2;
        List<ClsTermHis2> clsTermHis2s = new JPAQueryFactory(clsEm).select(clsTermHis2).from(clsTermHis2)
                .where(clsTermHis2.billNo.eq(billNo)).fetch();
        return this.mapping(clsTermHis2s, this::mappingTerm);
    }

    @Override
    public List<ClsTerm> queryArchClsTerm(List<String> billNos) {
        QClsTermHis2 clsTermHis2 = QClsTermHis2.clsTermHis2;
        List<ClsTermHis2> clsTermHis2s = new JPAQueryFactory(clsEm).select(clsTermHis2).from(clsTermHis2)
                .where(clsTermHis2.billNo.in(billNos))
                .orderBy(clsTermHis2.termNo.asc()).fetch();
        return this.mapping(clsTermHis2s, this::mappingTerm);
    }

    @Override
    public List<ClsTerm> queryArchClsTermByTermIds(List<String> termIds) {
        QClsTermHis2 clsTermHis2 = QClsTermHis2.clsTermHis2;
        List<ClsTermHis2> clsTermHis2s = new JPAQueryFactory(clsEm).select(clsTermHis2).from(clsTermHis2)
                .where(clsTermHis2.termId.in(termIds))
                .orderBy(clsTermHis2.termNo.asc()).fetch();
        return this.mapping(clsTermHis2s, this::mappingTerm);
    }

    private ClsTerm mappingTerm(ClsTermHis2 clsTermHis2) {
        ClsTerm clsTerm = new ClsTerm();
        BeanUtils.copyProperties(clsTermHis2, clsTerm);
        clsTerm.setId(clsTermHis2.getOriginalId());
        return clsTerm;
    }
}
