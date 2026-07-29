package cn.caijiajia.payment.repository.manager.master;

import cn.caijiajia.payment.domain.dto.account.AccountBalanceInfoDo;
import com.github.pagehelper.PageInfo;

import java.util.Date;
import java.util.List;

public interface IAccountBalanceInfoRepository {

    PageInfo<AccountBalanceInfoDo> listByAccountIdStartEndDate(String accountId, Date startDate, Date endDate, Integer pageNum, Integer pageSize, String sort, String order);

    AccountBalanceInfoDo getByAccountIdBankTransactionDate(String accountId, Date bankTransactionDate);

    void insertOrUpdateBatchSelect(List<AccountBalanceInfoDo> accountBalanceInfoDoList);

    int deleteByAccountIdBankTransactionDate(String accountId, Date bankTransactionDate);
}
