package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.payment.domain.dto.account.AccountDetailDo;
import cn.caijiajia.payment.repository.dto.TAccountDetail;
import cn.caijiajia.payment.repository.dto.TAccountDetailExample;
import cn.caijiajia.payment.repository.dto.converter.AccountMapping;
import cn.caijiajia.payment.repository.manager.master.IAccountDetailRepository;
import cn.caijiajia.payment.repository.master.TAccountDetailMapper;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 账户详情
 *
 * @author: wuqingwu
 * @create: 2025/05/07 20:22
 */
@Repository
public class AccountDetailRepositoryImpl implements IAccountDetailRepository {
    @Autowired
    private TAccountDetailMapper accountDetailMapper;

    @Override
    public int insertOrUpd(AccountDetailDo accountDetailDo) {
        Args.notNull(accountDetailDo, "accountDetailDo");
        Args.notBlank(accountDetailDo.getAccountId(), "accountDetailDo.getAccountId");
        TAccountDetailExample example = new TAccountDetailExample();
        example.createCriteria().andAccountIdEqualTo(accountDetailDo.getAccountId());
        List<TAccountDetail> tAccountDetails = accountDetailMapper.selectByExample(example);
        TAccountDetail tAccountDetail = AccountMapping.INSTANCE.convertTAccountDetailDo(accountDetailDo);
        if (CollectionUtils.isNotEmpty(tAccountDetails)) {
            tAccountDetail.setAccountId(null);
            return accountDetailMapper.updateByExampleSelective(tAccountDetail, example);
        }
        return accountDetailMapper.insertSelective(tAccountDetail);
    }

    @Override
    public AccountDetailDo getByAccountId(String accountId) {
        Args.notBlank(accountId, "accountId");
        TAccountDetailExample example = new TAccountDetailExample();
        example.createCriteria().andAccountIdEqualTo(accountId);
        List<TAccountDetail> tAccountDetails = accountDetailMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(tAccountDetails)) {
            return AccountMapping.INSTANCE.convertAccountDetailDo(tAccountDetails.get(0));
        }
        return null;
    }
}
