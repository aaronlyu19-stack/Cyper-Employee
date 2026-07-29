package cn.sunline.cls.own.facility.query;

import cn.hutool.core.lang.TypeReference;
import cn.hutool.json.JSONUtil;
import cn.sunline.cls.base.facility.manager.LoanSnapshotManager;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanSnapshotItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermNewItem;
import cn.sunline.cls.base.service.api.tnq.proto.TnqLoanSnapshotReq;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanSnapshot;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermExt;
import cn.sunline.common.StringUtils;
import cn.sunline.common.service.SystemStatusService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.sunline.cls.base.facility.manager.LoanSnapshotManager.*;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 快照查询服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/9
 */
@Service
public class TnqSnapshotQueryService {

    @Autowired
    private LoanSnapshotManager loanSnapshotManager;
    @Autowired
    private TnqBillQueryService tnqBillQueryService;
    @Autowired
    private SystemStatusService globalManagementService;

    /**
     * 订单快照查询
     *
     * @param req
     * @return
     */
    public List<LoanSnapshotItem> tnqLoanSnapshotQuery(TnqLoanSnapshotReq req) {
        List<ClsLoanSnapshot> clsLoanSnapshots = loanSnapshotManager.queryClsLoanSnapshots(req);
        Date processDate = globalManagementService.getSystemStatus().getBizDateTime();
        return clsLoanSnapshots.stream().map(clsLoanSnapshot -> this.convertLoanSnapshotItem(clsLoanSnapshot, processDate)).collect(Collectors.toList());
    }

    /**
     * 订单数据库快照对象组装接口响应对象
     *
     * @param clsLoanSnapshot 数据库快照对象
     * @return 接口响应对象
     */
    private LoanSnapshotItem convertLoanSnapshotItem(ClsLoanSnapshot clsLoanSnapshot, Date processDate) {
        LoanSnapshotItem loanSnapshotItem = new LoanSnapshotItem();
        loanSnapshotItem.setBillNo(clsLoanSnapshot.getBillNo());
        loanSnapshotItem.setSnapshotType(clsLoanSnapshot.getSnapshotType());
        // 解析分期快照
        List<TermSnapshot> termSnapshots = this.parseTermSnapshots(clsLoanSnapshot.getTermSnapshot());
        List<LoanTermNewItem> loanTermNewItems = termSnapshots.stream().map(clsTermSnapshot -> this.convertTermSnapshotItem(clsTermSnapshot, processDate)).collect(Collectors.toList());
        loanSnapshotItem.setTermSnapshots(loanTermNewItems);
        return loanSnapshotItem;
    }

    /**
     * 解析分期快照
     *
     * @param termSnapshot
     * @return
     */
    private List<TermSnapshot> parseTermSnapshots(String termSnapshot) {
        List<TermSnapshot> termSnapshots = null;
        if (StringUtils.isNotBlank(termSnapshot)) {
            termSnapshots = JSONUtil.toBean(termSnapshot, new TypeReference<List<TermSnapshot>>() {
            }, false);
        }
        if (CollectionUtils.isEmpty(termSnapshots)) {
            termSnapshots = Lists.newArrayList();
        }
        return termSnapshots;
    }

    /**
     * 分期数据库快照对象组装接口响应对象
     *
     * @param termSnapshot 数据库快照对象
     * @return 接口响应对象
     */
    private LoanTermNewItem convertTermSnapshotItem(TermSnapshot termSnapshot, Date processDate) {
        ClsTerm clsTerm = termSnapshot.getClsTerm();
        ClsTermExt clsTermExt = termSnapshot.getClsTermExt();
        LoanTermNewItem termRes = tnqBillQueryService.setTermInfo(clsTerm, null, processDate, clsTermExt);
        tnqBillQueryService.setBnpList(clsTerm.getBillNo(), termRes, clsTerm, processDate, clsTermExt, null);
        return termRes;
    }
}
