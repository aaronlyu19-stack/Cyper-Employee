package cn.sunline.cls.base.facility.manager;

import cn.hutool.json.JSONUtil;
import cn.sunline.cls.base.service.api.tnq.proto.TnqLoanSnapshotReq;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanSnapshot;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.param.enums.SnapshotType;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Comparator;
import java.util.List;

/**
 * <pre>
 * 订单快照管理类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/9
 */
@Component
public class LoanSnapshotManager {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private RClsLoanSnapshot rClsLoanSnapshot;
    @PersistenceContext(unitName = "default")
    private EntityManager em;

    private QClsLoanSnapshot qClsLoanSnapshot = QClsLoanSnapshot.clsLoanSnapshot;

    /**
     * 保存订单快照
     *
     * @param loan          订单数据
     * @param termSnapshots 分期快照
     * @param snapshotType  快照类型
     */
    public void saveLoanSnapshot(ClsLoan loan, List<TermSnapshot> termSnapshots, SnapshotType snapshotType) {
        if (loan == null || snapshotType == null || CollectionUtils.isEmpty(termSnapshots)) {
            logger.warn("LoanSnapshot param error");
            return;
        }
        ClsLoanSnapshot clsLoanSnapshot = new ClsLoanSnapshot();
        clsLoanSnapshot.setUid(loan.getUid());
        clsLoanSnapshot.setBillNo(loan.getBillNo());
        clsLoanSnapshot.setSnapshotType(snapshotType.name());
        clsLoanSnapshot.setTermSnapshot(JSONUtil.toJsonStr(termSnapshots));
        rClsLoanSnapshot.save(clsLoanSnapshot);
    }

    /**
     * 订单快照查询
     *
     * @param req
     * @return
     */
    public List<ClsLoanSnapshot> queryClsLoanSnapshots(TnqLoanSnapshotReq req) {
        List<ClsLoanSnapshot> clsLoanSnapshots = new JPAQueryFactory(em)
                .selectFrom(qClsLoanSnapshot)
                .where(qClsLoanSnapshot.uid.eq(req.getUid()), qClsLoanSnapshot.snapshotType.eq(req.getSnapshotType()), qClsLoanSnapshot.billNo.in(req.getBillNos()))
                .fetch();
        if (CollectionUtils.isNotEmpty(clsLoanSnapshots)) {
            clsLoanSnapshots.sort(Comparator.comparing(ClsLoanSnapshot::getCreatedAt).reversed());
        } else {
            clsLoanSnapshots = Lists.newArrayList();
        }
        return clsLoanSnapshots;
    }


    /**
     * <pre>
     * 分期快照数据
     * </pre>
     *
     * @author wangtaotao
     * @date 2022/3/9
     */
    @Getter
    @Setter
    public static class TermSnapshot {

        /**
         * 分期数据
         */
        private ClsTerm clsTerm;
        /**
         * 分期扩展数据
         */
        private ClsTermExt clsTermExt;
    }
}
