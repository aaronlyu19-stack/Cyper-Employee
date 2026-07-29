package cn.sunline.cls.own.batch.datafix.impl;

import cn.sunline.cls.base.facility.common.BaseTxService;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.DataMigrateDetail;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.own.batch.datafix.IDataFixService;
import cn.sunline.cls.own.batch.datamigrate.DataMigrateTaskService;
import cn.sunline.cls.own.batch.datamigrate.enums.DataMigrateDetailStatus;
import com.alibaba.fastjson.JSON;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author: Xia Yu
 * @Description: 还享花存量开户删除
 * @Date:Create: in 2024/6/17 11:30
 */
@Service
public class StmtEnjoySetupService implements IDataFixService {

    /**
     * log
     */
    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private BaseTxService baseTxService;
    @Autowired
    private DataMigrateTaskService dataMigrateTaskService;

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;
    private QClsLoanAcct qClsLoanAcct = QClsLoanAcct.clsLoanAcct;

    @Override
    public void doFix(DataMigrateDetail dataMigrateDetail) {
        baseTxService.accept(dataMigrateDetail, (DataMigrateDetail detail) -> {
            try {
                String uid = detail.getUid();
                // 订单uid修复数据
                this.process(uid);
                // 更新明细处理状态
                detail.setHandleStatus(DataMigrateDetailStatus.SUCCESS.name());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            } catch (Exception e) {
                log.warn("stmt setup delete error,uid：{}", detail.getUid(), e);
                detail.setHandleStatus(DataMigrateDetailStatus.FAILED.name());
                detail.setComment(e.getMessage());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            }
        });
    }

    private void process(String uid) {
        List<ClsLoanAcct> dcpGroupLoanAcctList = new JPAQueryFactory(clsEm).selectFrom(qClsLoanAcct).where(qClsLoanAcct.uid.eq(uid).and(qClsLoanAcct.productGroupCd.eq("DCP_GROUP"))).orderBy(qClsLoanAcct.id.asc()).fetch();
        if (CollectionUtils.isEmpty(dcpGroupLoanAcctList)) {
            log.info("对应DCP账户不存在,uid:{}", uid);
            return;
        }
        String str = JSON.toJSONString(dcpGroupLoanAcctList);
        log.info("用户uid:{}， 还享花开户数量[{}], 详情[{}]", uid, dcpGroupLoanAcctList.size(), str);
        // 根据id正排只保留第一个开户
        ClsLoanAcct clsLoanAcct = dcpGroupLoanAcctList.get(0);
        log.info("uid:{}保留开户[{}]", uid, clsLoanAcct.getLoanAcctNo());
        dcpGroupLoanAcctList.remove(0);
        if (CollectionUtils.isEmpty(dcpGroupLoanAcctList)) {
            log.info("对应DCP账户不存在重复开户,uid:{}", uid);
            return;
        }
        // 删除其他的账户
        List<String> deleteLoanAcctNoList = dcpGroupLoanAcctList.stream().map(ClsLoanAcct::getLoanAcctNo).collect(Collectors.toList());
        String deleteLoanAcctNoStr = JSON.toJSONString(deleteLoanAcctNoList);
        log.info("uid:{}删除开户[{}]", uid, deleteLoanAcctNoStr);
        new JPAQueryFactory(clsEm).delete(qClsLoanAcct).where(qClsLoanAcct.loanAcctNo.in(deleteLoanAcctNoList)).execute();
        log.info("uid:{}删除存量完成，数量[{}]", uid, dcpGroupLoanAcctList.size());
    }

}
