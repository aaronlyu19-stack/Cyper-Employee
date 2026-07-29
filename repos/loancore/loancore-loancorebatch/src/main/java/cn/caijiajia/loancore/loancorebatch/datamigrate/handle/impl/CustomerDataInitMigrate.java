package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl;

import cn.caijiajia.loancore.common.type.OverDueStage;
import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.dal.dao.domain.CustomerSummaryDO;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/12/5 6:33 PM
 */
@Component
@Slf4j
public class CustomerDataInitMigrate implements IDataHandleService {

    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;

    @Override
    @DistLock(lockKeyPreFix = "migrate:customer:", lockKey = "#migrateDetail.uid")
    public void handle(DataMigrateDetailDO migrateDetail) {
        log.info("customerMigrate:" + JSONObject.toJSONString(migrateDetail));
        String uid = migrateDetail.getUid();
        JSONObject jsonObject = JSONObject.parseObject(migrateDetail.getDynamicFields());
        String customerNo = jsonObject.getString("customer_no");
        LocalDateTime createdAt = jsonObject.getObject("created_at", LocalDateTime.class);
        LocalDateTime updatedAt = jsonObject.getObject("updated_at", LocalDateTime.class);
        CustomerSummaryDO customerSummary = accountRepositoryProxy.queryCustomerSummaryByUid(migrateDetail.getUid());
        if (customerSummary == null) {
            customerSummary = new CustomerSummaryDO();
            customerSummary.setCustomerNo(customerNo);
            customerSummary.setUid(uid);
            customerSummary.setOverdueDays(0);
            customerSummary.setLoanPrincipal(0);
            customerSummary.setOverdueStage(OverDueStage.M0);
            customerSummary.setHstMaxOverdueDays(0);
            customerSummary.setHstMaxOverdueStage(OverDueStage.M0);
            customerSummary.setCreatedAt(createdAt);
            customerSummary.setUpdatedAt(updatedAt);
            accountRepositoryProxy.saveCustomer(customerSummary);
        } else {
            // 若已存在，更新客户号，授信时间等字段
            customerSummary.setCreatedAt(createdAt);
            customerSummary.setUpdatedAt(updatedAt);
            customerSummary.setCustomerNo(customerNo);
            accountRepositoryProxy.saveCustomer(customerSummary);
        }
    }
}
