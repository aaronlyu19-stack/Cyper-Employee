package cn.caijiajia.payment.repository.manager.master;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.enums.AccountRole;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountInitReq;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountListReq;
import cn.caijiajia.payment.common.resp.paymgr.account.AccountVo;
import cn.caijiajia.payment.domain.dto.account.AccountDo;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;

import java.util.List;

/**
 * 账户表操作
 *
 * @author: wuqingwu
 * @create: 2025/05/07 15:34
 */
public interface IAccountRepository {

    /**
     * 根据账户查询，唯一
     * @param accountName 账户明称
     * @return 账户
     */
    AccountDo getByAccountName(String accountName);


    int insertSelective(AccountDo accountDo);

    AccountDo getByAccountId(String accountId);

    int updateByAccountId(AccountDo build);

    List<AccountDo> getByAccountSubject(String accountSubject);

    PagingResult<AccountVo> queryPageList(QueryAccountListReq req);

    List<AccountDo> queryAccountList(QueryAccountInitReq req);

    List<AccountDo> getForWithdraw(PayChannelEnum payChannelEnum, List<AccountRole> accountRoles);

    AccountDo getByWorkOrderNo(String workOrderNo);

    /**
     * 根据账户id查询账户信息
     *  @param accountIds 账户id
     *  @return 账户信息
     *  @author: wuqingwu
     *  @create: 2025/05/07 15:35
     */
    List<AccountDo> getByAccountIds(List<String> accountIds);
}
