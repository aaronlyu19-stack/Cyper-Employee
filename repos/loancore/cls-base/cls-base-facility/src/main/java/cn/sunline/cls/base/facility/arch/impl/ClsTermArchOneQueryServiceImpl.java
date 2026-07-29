package cn.sunline.cls.base.facility.arch.impl;

import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermHis0;
import cn.sunline.cls.infrastructure.shared.model.QClsTermHis0;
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
 * 对应归档表:cls_term_his_0
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/18
 */
@Service
public class ClsTermArchOneQueryServiceImpl implements ClsTermArchQueryService {

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;

    @Override
    public String archTable() {
        return "cls_term_his_0";
    }

    @Override
    public List<ClsTerm> queryArchClsTerm(String billNo) {
        QClsTermHis0 clsTermHis0 = QClsTermHis0.clsTermHis0;
        List<ClsTermHis0> clsTermHis0s = new JPAQueryFactory(clsEm).select(clsTermHis0).from(clsTermHis0)
                .where(clsTermHis0.billNo.eq(billNo)).fetch();
        return this.mapping(clsTermHis0s, this::mappingTerm);
    }

    @Override
    public List<ClsTerm> queryArchClsTerm(List<String> billNos) {
        QClsTermHis0 clsTermHis0 = QClsTermHis0.clsTermHis0;
        List<ClsTermHis0> clsTermHis0s = new JPAQueryFactory(clsEm).select(clsTermHis0).from(clsTermHis0)
                .where(clsTermHis0.billNo.in(billNos))
                .orderBy(clsTermHis0.termNo.asc()).fetch();
        return this.mapping(clsTermHis0s, this::mappingTerm);
    }

    @Override
    public List<ClsTerm> queryArchClsTermByTermIds(List<String> termIds) {
        QClsTermHis0 clsTermHis0 = QClsTermHis0.clsTermHis0;
        List<ClsTermHis0> clsTermHis0s = new JPAQueryFactory(clsEm).select(clsTermHis0).from(clsTermHis0)
                .where(clsTermHis0.termId.in(termIds))
                .orderBy(clsTermHis0.termNo.asc()).fetch();
        return this.mapping(clsTermHis0s, this::mappingTerm);
    }

    private ClsTerm mappingTerm(ClsTermHis0 clsTermHis0) {
        ClsTerm clsTerm = new ClsTerm();
        BeanUtils.copyProperties(clsTermHis0, clsTerm);
        clsTerm.setId(clsTermHis0.getOriginalId());
        return clsTerm;
    }
}
