package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.enums.AccountRole;
import cn.caijiajia.payment.common.enums.AccountStatus;
import cn.caijiajia.payment.common.enums.Indicator;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountInitReq;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountListReq;
import cn.caijiajia.payment.common.resp.paymgr.account.AccountVo;
import cn.caijiajia.payment.domain.dto.account.AccountDo;
import cn.caijiajia.payment.repository.dto.TAccount;
import cn.caijiajia.payment.repository.dto.TAccountExample;
import cn.caijiajia.payment.repository.dto.converter.AccountMapping;
import cn.caijiajia.payment.repository.manager.master.IAccountRepository;
import cn.caijiajia.payment.repository.master.TAccountMapper;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 账户表
 *
 * @author: wuqingwu
 * @create: 2025/05/07 15:35
 */
@Repository
public class AccountRepositoryImpl implements IAccountRepository {

    @Autowired
    private TAccountMapper accountMapper;

    @Override
    public AccountDo getByAccountName(String accountName) {
        TAccountExample example = new TAccountExample();
        example.createCriteria().andAccountNameEqualTo(accountName);
        List<TAccount> tAccounts = accountMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(tAccounts)){
            return null;
        }
        return AccountMapping.INSTANCE.convertAccountDo(tAccounts.get(0));
    }


    /**
     * 新增数据
     * @param accountDo 账户信息
     * @return 新增条数
     */


    @Override
    public int insertSelective(AccountDo accountDo) {
        TAccount tAccount = AccountMapping.INSTANCE.convertTAccount(accountDo);
        return accountMapper.insertSelective(tAccount);
    }

    @Override
    public AccountDo getByAccountId(String accountId) {
        TAccountExample example = new TAccountExample();
        example.createCriteria().andAccountIdEqualTo(accountId);
        List<TAccount> tAccounts = accountMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(tAccounts)){
            return null;
        }
        return AccountMapping.INSTANCE.convertAccountDo(tAccounts.get(0));
    }

    @Override
    public int updateByAccountId(AccountDo accountDo) {
        TAccount tAccount = AccountMapping.INSTANCE.convertTAccount(accountDo);

        TAccountExample example = new TAccountExample();
        example.createCriteria().andAccountIdEqualTo(accountDo.getAccountId());

        tAccount.setAccountId(null);
        return accountMapper.updateByExampleSelective(tAccount,example);
    }

    @Override
    public List<AccountDo> getByAccountSubject(String accountSubject) {
        TAccountExample example = new TAccountExample();
        example.createCriteria().andAccountSubjectEqualTo(accountSubject);
        List<TAccount> tAccounts = accountMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(tAccounts)){
            return Lists.newArrayList();
        }
        return AccountMapping.INSTANCE.convertAccountDoList(tAccounts);
    }

    @Override
    public PagingResult<AccountVo> queryPageList(QueryAccountListReq req) {
        TAccountExample example = new TAccountExample();
        example.setOrderByClause("created_at DESC");
        TAccountExample.Criteria criteria = example.createCriteria()
                .andAccountStatusIn(req.getAccountStatusList().stream().map(Enum::name).collect(Collectors.toList()));
        if(StringUtils.isNotBlank(req.getAccountEnabled())){
            criteria.andAccountEnabledEqualTo(req.getAccountEnabled());
        }
        if(StringUtils.isNotBlank(req.getAccountName())){
            criteria.andAccountNameLike(req.getAccountName());
        }
        if(req.getAccountRole() != null){
            criteria.andAccountRoleEqualTo(req.getAccountRole().name());
        }
        if(StringUtils.isNotBlank(req.getAccountSubject())){
            criteria.andAccountSubjectEqualTo(req.getAccountSubject());
        }
        PageInfo<TAccount> tAccountPageInfo = PageHelper.startPage(req.getPageNum(), req.getPageSize())
                .doSelectPageInfo(() -> accountMapper.selectByExample(example));

        return AccountMapping.INSTANCE.convertAccountPagingResult(tAccountPageInfo);
    }

    @Override
    public List<AccountDo> queryAccountList(QueryAccountInitReq req) {
        TAccountExample example = new TAccountExample();
        example.setOrderByClause("created_at DESC");
        TAccountExample.Criteria criteria = example.createCriteria()
                .andAccountStatusIn(req.getAccountStatusList().stream().map(Enum::name).collect(Collectors.toList()));
        if(StringUtils.isNotBlank(req.getAccountSubject())){
            criteria.andAccountSubjectEqualTo(req.getAccountSubject());
        }
        if(StringUtils.isNotBlank(req.getChannelAccountNo())){
            criteria.andChannelAccountNoEqualTo(req.getChannelAccountNo());
        }
        List<TAccount> tAccounts = accountMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(tAccounts)){
            return null;
        }
        return AccountMapping.INSTANCE.convertAccountDoList(tAccounts);
    }

    @Override
    public List<AccountDo> getForWithdraw(PayChannelEnum payChannelEnum, List<AccountRole> accountRoles) {
        TAccountExample example = new TAccountExample();
        example.createCriteria().andAccountChannelEqualTo(payChannelEnum.name())
                .andAccountRoleIn(accountRoles.stream().map(Enum::name).collect(Collectors.toList()))
                .andAccountStatusEqualTo(AccountStatus.SUCCESS.name())
                .andAccountEnabledEqualTo(Indicator.Y.getCode());
        List<TAccount> tAccounts = accountMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(tAccounts)){
            return null;
        }
        return AccountMapping.INSTANCE.convertAccountDoList(tAccounts);
    }

    @Override
    public AccountDo getByWorkOrderNo(String workOrderNo) {
        TAccountExample example = new TAccountExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        List<TAccount> tAccounts = accountMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(tAccounts)){
            return null;
        }
        return AccountMapping.INSTANCE.convertAccountDo(tAccounts.get(0));
    }

    /**
     * 根据账户id查询账户信息
     *  @param accountIds 账户id
     *  @return 账户信息
     *  @author: wuqingwu
     *  @create: 2025/05/07 15:35
     */
    @Override
    public List<AccountDo> getByAccountIds(List<String> accountIds) {
        TAccountExample example = new TAccountExample();
        example.createCriteria().andAccountIdIn(accountIds);
        List<TAccount> tAccounts = accountMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(tAccounts)){
            return Lists.newArrayList();
        }
        return AccountMapping.INSTANCE.convertAccountDoList(tAccounts);
    }
}
