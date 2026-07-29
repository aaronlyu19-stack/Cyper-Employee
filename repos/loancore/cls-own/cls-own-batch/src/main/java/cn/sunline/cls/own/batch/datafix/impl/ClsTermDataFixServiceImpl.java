package cn.sunline.cls.own.batch.datafix.impl;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.datafix.ClsLedgerRepairService;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFix;
import cn.sunline.cls.infrastructure.shared.model.QClsTermFix;
import cn.sunline.cls.own.batch.datafix.ClsTermDataFixService;
import cn.sunline.cls.base.facility.datafix.constants.TermFixStatus;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * <pre>
 * 修复分期数据
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/24
 */
@Service
public class ClsTermDataFixServiceImpl implements ClsTermDataFixService {

    public Logger log = LoggerFactory.getLogger(getClass());

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;
    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;
    @Autowired
    private ClsLedgerRepairService clsLedgerRepairService;


    @Override
    public void fixData(String fixType) {
        QClsTermFix qClsTermFix = QClsTermFix.clsTermFix;
        List<ClsTermFix> clsTermFixes = new JPAQueryFactory(clsEm).select(qClsTermFix).from(qClsTermFix)
                .where(qClsTermFix.fixType.eq(fixType).and(qClsTermFix.fixStatus.eq(TermFixStatus.INIT.name()))
                ).limit(loanCoreAppConfig.getTermFixConfig().getLimit()).fetch();
        if (CollectionUtils.isEmpty(clsTermFixes)) {
            log.warn("no need fix data by type: {}", fixType);
            return;
        }
        clsTermFixes.forEach(clsLedgerRepairService::doDataFix);
    }

}
