package cn.caijiajia.payment.repository.manager.master;

import cn.caijiajia.payment.domain.dto.account.AccountDetailDo;

/**
 * 账户详情
 *
 * @author: wuqingwu
 * @create: 2025/05/07 20:22
 */
public interface IAccountDetailRepository {
    int insertOrUpd(AccountDetailDo accountDetailDo);

    AccountDetailDo getByAccountId(String accountId);

}
