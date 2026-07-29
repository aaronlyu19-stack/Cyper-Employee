package cn.sunline.cls.own.batch.datafix.impl;

import cn.sunline.cls.base.facility.common.BaseTxService;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanExt;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanExt;
import cn.sunline.cls.infrastructure.shared.model.DataMigrateDetail;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanExt;
import cn.sunline.cls.own.batch.datafix.IDataFixService;
import cn.sunline.cls.own.batch.datamigrate.DataMigrateTaskService;
import cn.sunline.cls.own.batch.datamigrate.enums.DataMigrateDetailStatus;
import cn.sunline.yer.dictionary.api.pp.protocol.LoanExtBo;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 * desc:存量还享花用户出账日更新
 *
 * @author 1+7
 * @date 2024/5/31 2:56 PM
 */
@Component
public class ReverseGuaranteeEntityService implements IDataFixService {
    // 日志类
    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private BaseTxService baseTxService;
    @Autowired
    private DataMigrateTaskService dataMigrateTaskService;

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;
    @Autowired
    private RClsLoanExt rClsLoanExt;

    private QClsLoanExt qClsLoanExt = QClsLoanExt.clsLoanExt;

    @Override
    public void doFix(DataMigrateDetail dataMigrateDetail) {
        baseTxService.accept(dataMigrateDetail, (DataMigrateDetail detail) -> {
            try {
                String billNo = detail.getBizKey();
                JSONObject jsonObject = JSONObject.parseObject(detail.getDynamicFields());
                // 订单uid修复数据
                this.process(billNo, jsonObject);
                // 更新明细处理状态
                detail.setHandleStatus(DataMigrateDetailStatus.SUCCESS.name());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            } catch (Exception e) {
                log.warn("借据反担保主体更新失败,bill_no：{}", detail.getBizKey(), e);
                detail.setHandleStatus(DataMigrateDetailStatus.FAILED.name());
                detail.setComment(e.getMessage());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            }
        });

    }

    private void process(String billNo, JSONObject jsonObject) {
        ClsLoanExt loanExt = new JPAQueryFactory(clsEm).selectFrom(qClsLoanExt).where(qClsLoanExt.billNo.eq(billNo)).fetchFirst();
        if (loanExt == null) {
            return;
        }
        LoanExtBo loanExtBo = JSONObject.parseObject(loanExt.getExtension(), LoanExtBo.class);
        loanExtBo.setReverseGuaranteeEntity(nullStr(jsonObject.getString("reverse_guarantee")));
        loanExtBo.setUnionMasterReverseGuaranteeEntity(nullStr(jsonObject.getString("union_master_reverse_guarantee")));
        loanExtBo.setUnionUnionReverseGuaranteeEntity(nullStr(jsonObject.getString("union_union_reverse_guarantee")));
        loanExt.setExtension(JSONObject.toJSONString(loanExtBo));
        rClsLoanExt.save(loanExt);
    }
}
