package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.FixRepayTimeDo;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import cn.caijiajia.loancore.repository.RepayRepositoryProxy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 中禾信还款时间修复
 * @description: ZHXRepayTimeFix
 * @author: zfl
 * @create: 2025-10-13 17:43
 **/
@Slf4j
@Component
public class ZHXRepayTimeFix implements IDataHandleService {

    @Autowired
    private RepayRepositoryProxy repayRepositoryProxy;

    @Override
    public void handle(DataMigrateDetailDO dataMigrateDetail) {
        String dynamicFields = dataMigrateDetail.getDynamicFields();
        FixRepayTimeDo fixRepayTimeDo = transferObj(dynamicFields, FixRepayTimeDo.class);
        if(Objects.isNull(fixRepayTimeDo.getTransTime())){
            log.warn("还款时间为空");
            return;
        }
        repayRepositoryProxy.fixRepayTime(fixRepayTimeDo);
    }


}
