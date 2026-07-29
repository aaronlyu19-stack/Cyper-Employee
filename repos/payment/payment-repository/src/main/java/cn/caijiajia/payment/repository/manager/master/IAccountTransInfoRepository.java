package cn.caijiajia.payment.repository.manager.master;

import cn.caijiajia.payment.common.enums.LoanTypeEnum;
import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportDataSourceEnum;
import cn.caijiajia.payment.domain.dto.account.AccountTransInfoDo;
import com.github.pagehelper.PageInfo;

import java.util.Date;
import java.util.List;

public interface IAccountTransInfoRepository {

    PageInfo<AccountTransInfoDo> listByAccountIdStartEndDate(String accountId, Date startDate, Date endDate, Integer pageNum, Integer pageSize, String sort, String order, LoanTypeEnum loanTypeEnum);

    PageInfo<AccountTransInfoDo> listByAccountIdsStartEndDate(List<String> accountIdList, Date startDate, Date endDate, Integer pageNum, Integer pageSize, String sort, String order, AccountTransInfoImportDataSourceEnum dataSourceEnum);

    void insertBatchSelect(List<AccountTransInfoDo> accountTransInfoDoList);

    int deleteByAccountIdsStartEndDate(List<String> accountIdList, Date startDate, Date endDate, AccountTransInfoImportDataSourceEnum importDataSourceEnum);

    List<AccountTransInfoDo> listByAccountId(String accountId, AccountTransInfoImportDataSourceEnum dataSourceEnum, int limit, String sort, String order);

    /**
     * 根据账户id，流水号查询交易明细
     *
     * @param accountId               账户id
     * @param transactionSerialNumber 流水号
     * @return 交易明细对象
     */
    AccountTransInfoDo queryTransInfo(String accountId, String transactionSerialNumber);

}
