package cn.sunline.cls.base.facility.arch.impl;

import cn.sunline.cls.infrastructure.server.repos.RClsTermHis1;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermHis1;
import cn.sunline.cls.base.facility.arch.ClsTermArchService;
import cn.sunline.cls.infrastructure.shared.model.QClsTermHis1;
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
 * 对应归档表:cls_term_his_1
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/18
 */
@Service
public class ClsTermArchTwoServiceImpl implements ClsTermArchService {

    @Autowired
    private RClsTermHis1 rClsTermHis1;
    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;

    @Override
    public String archTable() {
        return "cls_term_his_1";
    }

    @Override
    public void archTerm(List<ClsTerm> clsTerms) {
        List<ClsTermHis1> clsTermHis1s = this.mapping(clsTerms, this::mappingTerm);
        rClsTermHis1.saveAll(clsTermHis1s);
    }

    @Override
    public void archTermRevert(String billNo) {
        QClsTermHis1 qClsTermHis1 = QClsTermHis1.clsTermHis1;
        new JPAQueryFactory(clsEm).delete(qClsTermHis1).where(qClsTermHis1.billNo.eq(billNo)).execute();
    }

    private ClsTermHis1 mappingTerm(ClsTerm clsTerm) {
        ClsTermHis1 clsTermHis1 = new ClsTermHis1();
        BeanUtils.copyProperties(clsTerm, clsTermHis1);
        clsTermHis1.setOriginalId(clsTerm.getId());
        clsTermHis1.setId(null);
        return clsTermHis1;
    }
}
