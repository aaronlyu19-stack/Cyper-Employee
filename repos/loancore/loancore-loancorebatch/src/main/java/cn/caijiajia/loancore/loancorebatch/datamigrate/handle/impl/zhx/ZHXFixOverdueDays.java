package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.FixOverdueDaysDo;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import cn.caijiajia.loancore.repository.RepayRepositoryProxy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 修复逾期天数
 * @description: ZHXFixOverdueDays
 * @author: zfl
 * @create: 2025-10-23 11:04
 **/
@Service
@Slf4j
public class ZHXFixOverdueDays implements IDataHandleService {

    @Autowired
    private RepayRepositoryProxy repayRepositoryProxy;

    @Override
    public void handle(DataMigrateDetailDO dataMigrateDetail) {
        String dynamicFields = dataMigrateDetail.getDynamicFields();
        FixOverdueDaysDo fixOverdueDays = transferObj(dynamicFields, FixOverdueDaysDo.class);
        repayRepositoryProxy.fixOverDueDays(fixOverdueDays.getUid(),fixOverdueDays.getBillNo());
    }
}
