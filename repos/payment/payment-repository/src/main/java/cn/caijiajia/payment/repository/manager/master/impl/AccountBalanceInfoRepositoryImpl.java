package cn.caijiajia.payment.repository.manager.master.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;

import cn.caijiajia.payment.domain.dto.account.AccountBalanceInfoDo;
import cn.caijiajia.payment.repository.dto.AccountBalanceSnapshot;
import cn.caijiajia.payment.repository.dto.AccountBalanceSnapshotExample;
import cn.caijiajia.payment.repository.manager.master.IAccountBalanceInfoRepository;
import cn.caijiajia.payment.repository.master.AccountBalanceSnapshotMapper;

@Slf4j
@Repository
public class AccountBalanceInfoRepositoryImpl implements IAccountBalanceInfoRepository {

    @Autowired
    private AccountBalanceSnapshotMapper accountBalanceSnapshotMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public PageInfo<AccountBalanceInfoDo> listByAccountIdStartEndDate(String accountId, Date startDate, Date endDate, Integer pageNum, Integer pageSize, String sort, String order) {
        Args.notBlank(accountId, "accountId");
        if (ObjectUtils.isEmpty(pageNum)) {
            pageNum = 1;
        }
        if (ObjectUtils.isEmpty(pageSize)) {
            pageSize = 1000;
        }
        if (StringUtils.isBlank(sort) || StringUtils.isBlank(order)) {
            order = "desc";
            sort = "bank_transaction_date";
        }

        AccountBalanceSnapshotExample example = new AccountBalanceSnapshotExample();
        example.setOrderByClause(sort + " " + order);
        AccountBalanceSnapshotExample.Criteria criteria = example.createCriteria()
                .andAccountIdEqualTo(accountId);
        if (!Objects.isNull(startDate)) {
            criteria.andBankTransactionDateGreaterThanOrEqualTo(startDate);
        }
        if (!Objects.isNull(endDate)) {
            criteria.andBankTransactionDateLessThanOrEqualTo(endDate);
        }

        Page<AccountBalanceSnapshot> accountBalanceSnapshotPage = PageHelper.startPage(pageNum, pageSize);
        accountBalanceSnapshotMapper.selectByExample(example);

        return map2AccountBalanceInfoDoPageInfo(accountBalanceSnapshotPage);
    }

    @Override
    public AccountBalanceInfoDo getByAccountIdBankTransactionDate(String accountId, Date bankTransactionDate) {
        Args.notBlank(accountId, "accountId");
        Args.notNull(bankTransactionDate, "bankTransactionDate");

        AccountBalanceSnapshotExample example = new AccountBalanceSnapshotExample();
        example.createCriteria()
                .andAccountIdEqualTo(accountId)
                .andBankTransactionDateEqualTo(bankTransactionDate);

        List<AccountBalanceSnapshot> accountBalanceSnapshotList = accountBalanceSnapshotMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(accountBalanceSnapshotList)) {
            return null;
        }
        return map2AccountBalanceInfoDo(accountBalanceSnapshotList.get(0));
    }

    @Override
    public void insertOrUpdateBatchSelect(List<AccountBalanceInfoDo> accountBalanceInfoDoList) {
        if (CollectionUtils.isEmpty(accountBalanceInfoDoList)) {
            return;
        }

        accountBalanceInfoDoList.forEach(accountBalanceInfoDo -> {
            try {
                AccountBalanceSnapshot accountBalanceSnapshot = map2AccountBalanceSnapshot(accountBalanceInfoDo);

                String accountId = accountBalanceSnapshot.getAccountId();
                Date bankTransactionDate = accountBalanceSnapshot.getBankTransactionDate();
                AccountBalanceInfoDo accountBalanceInfoDoDB = this.getByAccountIdBankTransactionDate(accountId, bankTransactionDate);

                if (Objects.isNull(accountBalanceInfoDoDB)) {
                    accountBalanceSnapshotMapper.insertSelective(accountBalanceSnapshot);
                } else {
                    accountBalanceSnapshot.setId(accountBalanceInfoDoDB.getId());
                    accountBalanceSnapshot.setAccountId(null);
                    accountBalanceSnapshot.setBankTransactionDate(null);
                    accountBalanceSnapshot.setCreatedBy(null);
                    accountBalanceSnapshotMapper.updateByPrimaryKeySelective(accountBalanceSnapshot);
                }
            } catch (Exception e) {
                log.warn("AccountTransInfoRepositoryImpl insertBatchSelect error accountBalanceInfoDo={}", accountBalanceInfoDo, e);
            }
        });
    }

    @Override
    public int deleteByAccountIdBankTransactionDate(String accountId, Date bankTransactionDate) {
        Args.notBlank(accountId, "accountId");
        Args.notNull(bankTransactionDate, "bankTransactionDate");

        AccountBalanceSnapshotExample example = new AccountBalanceSnapshotExample();
        example.createCriteria()
                .andAccountIdEqualTo(accountId)
                .andBankTransactionDateEqualTo(bankTransactionDate);

        return accountBalanceSnapshotMapper.deleteByExample(example);
    }

    private AccountBalanceSnapshot map2AccountBalanceSnapshot(AccountBalanceInfoDo accountBalanceInfoDo) {
        AccountBalanceSnapshot accountBalanceSnapshot = modelMapper.map(accountBalanceInfoDo, AccountBalanceSnapshot.class);
        if (Objects.nonNull(accountBalanceInfoDo.getExtJson())) {
            accountBalanceSnapshot.setExtJson(JSONObject.toJSONString(accountBalanceInfoDo.fetchExtend()));
        }
        return accountBalanceSnapshot;
    }

    private AccountBalanceInfoDo map2AccountBalanceInfoDo(AccountBalanceSnapshot accountBalanceSnapshot) {
        AccountBalanceInfoDo accountBalanceInfoDo = modelMapper.map(accountBalanceSnapshot, AccountBalanceInfoDo.class);
        if (!StringUtils.isBlank(accountBalanceSnapshot.getExtJson())) {
            accountBalanceInfoDo.setExtJson(JSONObject.parseObject(accountBalanceSnapshot.getExtJson(), AccountBalanceInfoDo.ExtJson.class));
        }
        return accountBalanceInfoDo;
    }

    public PageInfo<AccountBalanceInfoDo> map2AccountBalanceInfoDoPageInfo(Page<AccountBalanceSnapshot> accountBalanceSnapshotPage) {
        List<AccountBalanceSnapshot> accountBalanceSnapshotList = accountBalanceSnapshotPage.getResult();
        List<AccountBalanceInfoDo> accountBalanceInfoDoDoList = Lists.newArrayList();
        if (!CollectionUtils.isEmpty(accountBalanceSnapshotList)) {
            accountBalanceInfoDoDoList = accountBalanceSnapshotList.stream()
                    .map(this::map2AccountBalanceInfoDo)
                    .collect(Collectors.toList());
        }
        PageInfo<AccountBalanceInfoDo> pageInfo = new PageInfo<>(accountBalanceInfoDoDoList);
        int pageNumResp = accountBalanceSnapshotPage.getPageNum();
        pageInfo.setPageNum(pageNumResp);
        pageInfo.setPageSize(accountBalanceSnapshotPage.getPageSize());
        // 总页数
        int pages = accountBalanceSnapshotPage.getPages();
        pageInfo.setPages(pages);
        pageInfo.setTotal(accountBalanceSnapshotPage.getTotal());
        pageInfo.setHasNextPage(pageNumResp < pages);
        return pageInfo;
    }

}