package cn.caijiajia.fundcore.service.fundcore.income;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.seed.DockingRequest;
import cn.caijiajia.loanutil.enums.BankEnum;

import java.util.List;

/**
 * Created by wangzhiwei on 2019/10/16.
 */
public interface IIncomeService {
    DockingRequest build(ProcessContext processContext, Object o, String bank);

    List<BankEnum> getBanks();
}
