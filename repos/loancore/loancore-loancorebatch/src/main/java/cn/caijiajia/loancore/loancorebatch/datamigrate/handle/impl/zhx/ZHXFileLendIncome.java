package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.loancore.common.req.LendIncomeReq;
import cn.caijiajia.loancore.component.bo.lend.LendFileIncomeBO;
import cn.caijiajia.loancore.component.mapper.LendMapper;
import cn.caijiajia.loancore.component.service.LendService;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.function.util.ValidateUtil;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * 中禾信文件放款入账处理
 *
 * @author wangzhicheng
 **/
@Component
public class ZHXFileLendIncome{

    @Autowired
    private LendService lendService;

    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;

    public void handle(DataMigrateDetailDO dataMigrateDetail) {
        // 借款文件入账BO转换
        LendFileIncomeBO lendFileIncomeBO = JSON.parseObject(dataMigrateDetail.getDynamicFields(), LendFileIncomeBO.class);
        // BO基础校验
        ValidateUtil.validate(lendFileIncomeBO);
        // 获取客户号
        String customerNo = accountRepositoryProxy.queryCustomerNoByUid(lendFileIncomeBO.getUid());
        // 组装入账请求
        LendIncomeReq lendIncomeReq = LendMapper.INSTANCE.convertLendIncomeReq(UUID.randomUUID().toString(),
                customerNo, lendFileIncomeBO);
        // 资金账入账
        lendService.fundLendIncome(null);
        // 担保账入账
        lendService.lendIncome(lendIncomeReq);
    }

}
