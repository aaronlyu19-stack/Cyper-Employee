package cn.sunline.cls.base.facility.arch.impl;

import cn.sunline.cls.infrastructure.server.repos.RClsTermHis2;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermHis2;
import cn.sunline.cls.base.facility.arch.ClsTermArchService;
import cn.sunline.cls.infrastructure.shared.model.QClsTermHis2;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * <pre>
 * 分期归档相关服务
 * 对应归档表:cls_term_his_2
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/18
 */
@Service
public class ClsTermArchThreeServiceImpl implements ClsTermArchService {

    @Autowired
    private RClsTermHis2 rClsTermHis2;
    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;

    @Override
    public String archTable() {
        return "cls_term_his_2";
    }

    @Override
    public void archTerm(List<ClsTerm> clsTerms) {
        List<ClsTermHis2> clsTermHis2s = this.mapping(clsTerms, this::mappingTerm);
        rClsTermHis2.saveAll(clsTermHis2s);
    }

    @Override
    public void archTermRevert(String billNo) {
        QClsTermHis2 qClsTermHis2 = QClsTermHis2.clsTermHis2;
        new JPAQueryFactory(clsEm).delete(qClsTermHis2).where(qClsTermHis2.billNo.eq(billNo)).execute();
    }

    private ClsTermHis2 mappingTerm(ClsTerm clsTerm) {
        ClsTermHis2 clsTermHis2 = new ClsTermHis2();
        BeanUtils.copyProperties(clsTerm, clsTermHis2);
        clsTermHis2.setOriginalId(clsTerm.getId());
        clsTermHis2.setId(null);
        return clsTermHis2;
    }
}
