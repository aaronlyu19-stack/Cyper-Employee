package cn.sunline.cls.own.batch.datafix.impl;

import cn.caijiajia.feecalculator.common.bo.config.LendConfigs;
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
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/8/28 2:27 PM
 */
@Service
public class LoanExtFixService implements IDataFixService {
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
    @Autowired
    private RClsLoanExt rClsLoanExt;

    private QClsLoanExt qClsLoanExt = QClsLoanExt.clsLoanExt;

    @Override
    public void doFix(DataMigrateDetail dataMigrateDetail) {
        baseTxService.accept(dataMigrateDetail, (DataMigrateDetail detail) -> {
            try {
                String uid = detail.getUid();
                // 订单uid修复数据
                this.process(detail.getBizKey(), detail.getDynamicFields());
                // 更新明细处理状态
                detail.setHandleStatus(DataMigrateDetailStatus.SUCCESS.name());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            } catch (Exception e) {
                log.warn("stmtDay update error,uid：{}", detail.getUid(), e);
                detail.setHandleStatus(DataMigrateDetailStatus.FAILED.name());
                detail.setComment(e.getMessage());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            }
        });


    }

    private void process(String billNo, String dynamicFields) {
        JSONObject jsonObject = JSONObject.parseObject(dynamicFields);

        ClsLoanExt loanExt = new JPAQueryFactory(clsEm).selectFrom(qClsLoanExt).where(qClsLoanExt.billNo.eq(billNo)).fetchFirst();
        if (loanExt == null) {
            return;
        }
        LoanExtBo loanExtBo = JSONObject.parseObject(loanExt.getExtension(), LoanExtBo.class);
        LendConfigs lendConfigs = ObjectUtils.defaultIfNull(loanExtBo.getLendConfigs(), new LendConfigs());
        if (lendConfigs.getDoubleWarrantyPointcut() == null && jsonObject.containsKey("double_warranty_pointcut")) {
            lendConfigs.setDoubleWarrantyPointcut(jsonObject.getBigDecimal("double_warranty_pointcut"));
        }
        if (lendConfigs.getUseDoubleGuarantee() == null && jsonObject.containsKey("use_double_guarantee")) {
            lendConfigs.setUseDoubleGuarantee(jsonObject.getBoolean("use_double_guarantee"));
        }
        if (lendConfigs.getExistWarrantyFee() == null && jsonObject.containsKey("exist_warranty_fee")) {
            lendConfigs.setExistWarrantyFee(jsonObject.getBoolean("exist_warranty_fee"));
        }
        loanExtBo.setLendConfigs(lendConfigs);
        rClsLoanExt.save(loanExt);

    }
}
