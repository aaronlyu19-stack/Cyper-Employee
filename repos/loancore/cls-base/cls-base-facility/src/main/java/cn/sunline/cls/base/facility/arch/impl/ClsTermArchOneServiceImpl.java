package cn.sunline.cls.base.facility.arch.impl;

import cn.sunline.cls.infrastructure.server.repos.RClsTermHis0;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermHis0;
import cn.sunline.cls.base.facility.arch.ClsTermArchService;
import cn.sunline.cls.infrastructure.shared.model.QClsTermHis0;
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
 * 对应归档表:cls_term_his_0
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/18
 */
@Service
public class ClsTermArchOneServiceImpl implements ClsTermArchService {

    @Autowired
    private RClsTermHis0 rClsTermHis0;
    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;

    @Override
    public String archTable() {
        return "cls_term_his_0";
    }

    @Override
    public void archTerm(List<ClsTerm> clsTerms) {
        List<ClsTermHis0> clsTermHis0s = this.mapping(clsTerms, this::mappingTerm);
        rClsTermHis0.saveAll(clsTermHis0s);
    }

    @Override
    public void archTermRevert(String billNo) {
        QClsTermHis0 qClsTermHis0 = QClsTermHis0.clsTermHis0;
        new JPAQueryFactory(clsEm).delete(qClsTermHis0).where(qClsTermHis0.billNo.eq(billNo)).execute();
    }

    private ClsTermHis0 mappingTerm(ClsTerm clsTerm) {
        ClsTermHis0 clsTermHis0 = new ClsTermHis0();
        BeanUtils.copyProperties(clsTerm, clsTermHis0);
        clsTermHis0.setOriginalId(clsTerm.getId());
        clsTermHis0.setId(null);
        return clsTermHis0;
    }

}
