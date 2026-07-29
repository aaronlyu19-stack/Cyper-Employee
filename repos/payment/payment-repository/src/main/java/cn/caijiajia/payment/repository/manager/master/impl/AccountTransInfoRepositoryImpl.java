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

import cn.caijiajia.payment.common.enums.LoanTypeEnum;
import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportDataSourceEnum;
import cn.caijiajia.payment.domain.dto.account.AccountTransInfoDo;
import cn.caijiajia.payment.repository.dto.AccountTransInfo;
import cn.caijiajia.payment.repository.dto.AccountTransInfoExample;
import cn.caijiajia.payment.repository.manager.master.IAccountTransInfoRepository;
import cn.caijiajia.payment.repository.master.AccountTransInfoMapper;

@Slf4j
@Repository
public class AccountTransInfoRepositoryImpl implements IAccountTransInfoRepository {

    @Autowired
    private AccountTransInfoMapper accountTransInfoMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public PageInfo<AccountTransInfoDo> listByAccountIdStartEndDate(String accountId, Date startDate, Date endDate, Integer pageNum, Integer pageSize, String sort, String order, LoanTypeEnum loanTypeEnum) {
        Args.notBlank(accountId, "accountId");
        Args.notNull(startDate, "startDate");
        Args.notNull(endDate, "endDate");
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

        AccountTransInfoExample example = new AccountTransInfoExample();
        example.setOrderByClause(sort + " " + order);
        AccountTransInfoExample.Criteria criteria = example.createCriteria()
                .andAccountIdEqualTo(accountId)
                .andBankTransactionDateBetween(startDate, endDate);
        if (!Objects.isNull(loanTypeEnum)) {
            criteria.andLoanTypeEqualTo(loanTypeEnum.getCode());
        }

        Page<AccountTransInfo> accountTransInfoPage = PageHelper.startPage(pageNum, pageSize);
        accountTransInfoMapper.selectByExample(example);

        return map2AccountTransInfoDoPageInfo(accountTransInfoPage);
    }

    @Override
    public PageInfo<AccountTransInfoDo> listByAccountIdsStartEndDate(List<String> accountIdList, Date startDate, Date endDate, Integer pageNum, Integer pageSize, String sort, String order, AccountTransInfoImportDataSourceEnum dataSourceEnum) {
        Args.notEmpty(accountIdList, "accountIdList");
        Args.notNull(startDate, "startDate");
        Args.notNull(endDate, "endDate");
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

        AccountTransInfoExample example = new AccountTransInfoExample();
        example.setOrderByClause(sort + " " + order);
        AccountTransInfoExample.Criteria criteria = example.createCriteria()
                .andAccountIdIn(accountIdList)
                .andBankTransactionDateBetween(startDate, endDate);
        if (!Objects.isNull(dataSourceEnum)) {
            criteria.andExtEqualTo(dataSourceEnum.getCode());
        }

        Page<AccountTransInfo> accountTransInfoPage = PageHelper.startPage(pageNum, pageSize);
        accountTransInfoMapper.selectByExample(example);

        return map2AccountTransInfoDoPageInfo(accountTransInfoPage);
    }

    @Override
    public void insertBatchSelect(List<AccountTransInfoDo> accountTransInfoDoList) {
        if (CollectionUtils.isEmpty(accountTransInfoDoList)) {
            return;
        }

        List<AccountTransInfo> accountTransInfoList = accountTransInfoDoList.stream()
                .map(accountTransInfoDo -> map2AccountTransInfo(accountTransInfoDo))
                .collect(Collectors.toList());
        accountTransInfoList.forEach(accountTransInfo -> {
            try {
                accountTransInfoMapper.insertSelective(accountTransInfo);
            } catch (Exception e) {
                log.warn("insert error accountTransInfo={}", accountTransInfo, e);
            }
        });
    }

    @Override
    public int deleteByAccountIdsStartEndDate(List<String> accountIdList, Date startDate, Date endDate, AccountTransInfoImportDataSourceEnum importDataSourceEnum) {
        Args.notEmpty(accountIdList, "accountIdList");
        Args.notNull(startDate, "startDate");
        Args.notNull(endDate, "endDate");

        AccountTransInfoExample example = new AccountTransInfoExample();
        AccountTransInfoExample.Criteria criteria = example.createCriteria()
                .andAccountIdIn(accountIdList)
                .andBankTransactionDateBetween(startDate, endDate);

        if (!Objects.isNull(importDataSourceEnum)) {
            criteria.andExtEqualTo(importDataSourceEnum.getCode());
        }

        return accountTransInfoMapper.deleteByExample(example);
    }

    @Override
    public List<AccountTransInfoDo> listByAccountId(String accountId, AccountTransInfoImportDataSourceEnum dataSourceEnum, int limit, String sort, String order) {
        Args.notBlank(accountId, "accountId");

        AccountTransInfoExample example = new AccountTransInfoExample();

        if (StringUtils.isBlank(sort) || StringUtils.isBlank(order)) {
            order = "desc";
            sort = "bank_transaction_date";
        }
        if (limit <= 0) {
            limit = 100;
        }
        example.setOrderByClause(sort + " " + order + " limit " + limit);
        AccountTransInfoExample.Criteria criteria = example.createCriteria()
                .andAccountIdEqualTo(accountId)
                .andExtEqualTo(dataSourceEnum.getCode());
        if (!Objects.isNull(dataSourceEnum)) {
            criteria.andExtEqualTo(dataSourceEnum.getCode());
        }

        List<AccountTransInfo> accountTransInfoList = accountTransInfoMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(accountTransInfoList)) {
            return null;
        }
        return accountTransInfoList.stream().map(this::map2AccountTransInfoDo).collect(Collectors.toList());
    }

    @Override
    public AccountTransInfoDo queryTransInfo(String accountId, String transactionSerialNumber) {
        Args.notBlank(accountId, "accountId");
        Args.notBlank(transactionSerialNumber, "transactionSerialNumber");

        AccountTransInfoExample example = new AccountTransInfoExample();
        example.createCriteria()
                .andAccountIdEqualTo(accountId)
                .andTransactionSerialNumberEqualTo(transactionSerialNumber);
        List<AccountTransInfo> accountTransInfoList = accountTransInfoMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(accountTransInfoList)) {
            return null;
        }

        return map2AccountTransInfoDo(accountTransInfoList.get(0));
    }

    private AccountTransInfoDo map2AccountTransInfoDo(AccountTransInfo accountTransInfo) {
        AccountTransInfoDo accountTransInfoDo = modelMapper.map(accountTransInfo, AccountTransInfoDo.class);
        if (!StringUtils.isBlank(accountTransInfo.getExtJson())) {
            accountTransInfoDo.setExtJson(JSONObject.parseObject(accountTransInfo.getExtJson(), AccountTransInfoDo.ExtJson.class));
        }
        return accountTransInfoDo;
    }

    private AccountTransInfo map2AccountTransInfo(AccountTransInfoDo accountTransInfoDo) {
        AccountTransInfo accountTransInfo = modelMapper.map(accountTransInfoDo, AccountTransInfo.class);
        if (Objects.nonNull(accountTransInfoDo.getExtJson())) {
            accountTransInfo.setExtJson(JSONObject.toJSONString(accountTransInfoDo.fetchExtend()));
        }
        return accountTransInfo;
    }

    private PageInfo<AccountTransInfoDo> map2AccountTransInfoDoPageInfo(Page<AccountTransInfo> accountTransInfoPage) {
        List<AccountTransInfo> accountTransInfoList = accountTransInfoPage.getResult();
        List<AccountTransInfoDo> accountTransInfoDoList = Lists.newArrayList();
        if (!CollectionUtils.isEmpty(accountTransInfoList)) {
            accountTransInfoDoList = accountTransInfoList.stream()
                    .map(this::map2AccountTransInfoDo)
                    .collect(Collectors.toList());
        }

        PageInfo<AccountTransInfoDo> pageInfo = new PageInfo<>(accountTransInfoDoList);
        int pageNumResp = accountTransInfoPage.getPageNum();
        pageInfo.setPageNum(pageNumResp);
        pageInfo.setPageSize(accountTransInfoPage.getPageSize());
        // 总页数
        int pages = accountTransInfoPage.getPages();
        pageInfo.setPages(pages);
        pageInfo.setTotal(accountTransInfoPage.getTotal());
        pageInfo.setHasNextPage(pageNumResp < pages);

        return pageInfo;
    }
}