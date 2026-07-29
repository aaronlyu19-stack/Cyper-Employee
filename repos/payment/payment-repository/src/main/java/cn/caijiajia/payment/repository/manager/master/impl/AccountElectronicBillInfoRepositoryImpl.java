package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.enums.LoanTypeEnum;
import cn.caijiajia.payment.domain.dto.account.AccountElectronicBillInfoDo;
import cn.caijiajia.payment.repository.dto.AccountElectronicBillInfo;
import cn.caijiajia.payment.repository.dto.AccountElectronicBillInfoExample;
import cn.caijiajia.payment.repository.manager.master.IAccountElectronicBillInfoRepository;
import cn.caijiajia.payment.repository.master.AccountElectronicBillInfoMapper;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Repository
public class AccountElectronicBillInfoRepositoryImpl implements IAccountElectronicBillInfoRepository {

    private static final String ID_DESC = "id desc";
    private static final String ID_ASC_LIMIT = "id asc limit ";


    @Autowired
    private AccountElectronicBillInfoMapper accountElectronicBillInfoMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public PageInfo<AccountElectronicBillInfoDo> listByAccountIdStartEndDate(String accountId, Date startDate, Date endDate, Integer pageNum, Integer pageSize, String sort, String order, LoanTypeEnum loanTypeEnum) {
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
            sort = "transaction_date, created_at";
        }

        AccountElectronicBillInfoExample example = new AccountElectronicBillInfoExample();
        example.setOrderByClause(sort + " " + order);
        AccountElectronicBillInfoExample.Criteria criteria = example.createCriteria()
                .andAccountIdEqualTo(accountId)
                .andTransactionDateBetween(startDate, endDate);
        if (!Objects.isNull(loanTypeEnum)) {
            criteria.andLoanTypeEqualTo(loanTypeEnum.getCode());
        }

        Page<AccountElectronicBillInfo> accountElectronicBillInfoPage = PageHelper.startPage(pageNum, pageSize);
        accountElectronicBillInfoMapper.selectByExampleWithBLOBs(example);

        return map2AccountElectronicBillInfoDoPageInfo(accountElectronicBillInfoPage);
    }

    @Override
    public AccountElectronicBillInfoDo getAccountIdBankSerialNumber(String accountId, String bankSerialNumber) {
        Args.notBlank(accountId, "accountId");
        Args.notBlank(bankSerialNumber, "bankSerialNumber");

        AccountElectronicBillInfoExample example = new AccountElectronicBillInfoExample();
        example.createCriteria()
                .andAccountIdEqualTo(accountId)
                .andBankSerialNumberEqualTo(bankSerialNumber);

        List<AccountElectronicBillInfo> accountElectronicBillInfoList = accountElectronicBillInfoMapper.selectByExampleWithBLOBs(example);

        if (CollectionUtils.isEmpty(accountElectronicBillInfoList)) {
            return null;
        }

        return map2AccountElectronicBillInfoDo(accountElectronicBillInfoList.get(0));
    }

    @Transactional(rollbackFor = Exception.class, transactionManager = PaymentConstants.TRANSACTION_MANAGER_PAYMENT)
    @Override
    public void insertOrUpdateBatchSelect(List<AccountElectronicBillInfoDo> accountElectronicBillInfoDoList) {
        if (CollectionUtils.isEmpty(accountElectronicBillInfoDoList)) {
            return;
        }

        accountElectronicBillInfoDoList.forEach(accountElectronicBillInfoDo -> {
            try {
                AccountElectronicBillInfo accountElectronicBillInfo = map2AccountElectronicBillInfo(accountElectronicBillInfoDo);

                AccountElectronicBillInfoDo accountElectronicBillInfoDoDB = this.getAccountIdBankSerialNumber(accountElectronicBillInfo.getAccountId(), accountElectronicBillInfo.getBankSerialNumber());

                if (Objects.isNull(accountElectronicBillInfoDoDB)) {
                    accountElectronicBillInfoMapper.insertSelective(accountElectronicBillInfo);
                } else {
                    accountElectronicBillInfo.setId(accountElectronicBillInfoDoDB.getId());
                    accountElectronicBillInfo.setAccountId(null);
                    accountElectronicBillInfo.setBankSerialNumber(null);
                    accountElectronicBillInfo.setUpdatedAt(null);
                    accountElectronicBillInfoMapper.updateByPrimaryKeySelective(accountElectronicBillInfo);
                }
            } catch (Exception e) {
                log.warn("AccountTransInfoRepositoryImpl insertBatchSelect error accountElectronicBillInfoDo={}", accountElectronicBillInfoDo, e);
            }
        });
    }

    @Override
    public List<AccountElectronicBillInfoDo> listUnDownloadedByBillDate(Date startDate, Date endDate, int size) {
        AccountElectronicBillInfoExample example = new AccountElectronicBillInfoExample();
        example.createCriteria()
                .andTransactionDateBetween(startDate, endDate)
                .andExtJsonNotContainsKey("innerFilePath");
        example.setOrderByClause(ID_ASC_LIMIT + size);
        List<AccountElectronicBillInfo> billInfos = accountElectronicBillInfoMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(billInfos)) {
            return Collections.emptyList();
        }

        return billInfos.stream().map(this::map2AccountElectronicBillInfoDo).collect(Collectors.toList());
    }

    @Override
    public List<AccountElectronicBillInfoDo> listByDateAndMinId(Date startDate, Date endDate, long minId, int size) {
        AccountElectronicBillInfoExample example = new AccountElectronicBillInfoExample();
        example.createCriteria()
                .andTransactionDateBetween(startDate, endDate)
                .andIdGreaterThanOrEqualTo(minId);
        example.setOrderByClause(ID_ASC_LIMIT + size);
        List<AccountElectronicBillInfo> billInfos = accountElectronicBillInfoMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(billInfos)) {
            return Collections.emptyList();
        }

        return billInfos.stream().map(this::map2AccountElectronicBillInfoDo).collect(Collectors.toList());
    }

    @Override
    public PageInfo<AccountElectronicBillInfoDo> listByAccountIdStartEndDate(List<String> accountIds,
                                                                             Date startDate,
                                                                             Date endDate,
                                                                             Integer pageNum,
                                                                             Integer pageSize) {
        AccountElectronicBillInfoExample example = new AccountElectronicBillInfoExample();
        example.createCriteria()
                .andAccountIdIn(accountIds)
                .andTransactionDateBetween(startDate, endDate);
        example.setOrderByClause(ID_DESC);
        Page<AccountElectronicBillInfo> accountElectronicBillInfoPage = PageHelper.startPage(pageNum, pageSize);
        accountElectronicBillInfoMapper.selectByExampleWithBLOBs(example);

        return map2AccountElectronicBillInfoDoPageInfo(accountElectronicBillInfoPage);
    }

    @Override
    public PageInfo<AccountElectronicBillInfoDo> listByItemNoStartEndDate(String itemNo,
                                                                          Date startDate,
                                                                          Date endDate,
                                                                          Integer pageNum,
                                                                          Integer pageSize) {
        AccountElectronicBillInfoExample example = new AccountElectronicBillInfoExample();
        example.createCriteria()
                .andPurposeLike("%" + itemNo + "%")
                .andTransactionDateBetween(startDate, endDate);
        example.setOrderByClause(ID_DESC);
        Page<AccountElectronicBillInfo> accountElectronicBillInfoPage = PageHelper.startPage(pageNum, pageSize);
        accountElectronicBillInfoMapper.selectByExampleWithBLOBs(example);

        return map2AccountElectronicBillInfoDoPageInfo(accountElectronicBillInfoPage);
    }

    @Override
    public List<AccountElectronicBillInfoDo> listUnpushByTransDate(Date startDate, Date endDate, int size, String status) {
        AccountElectronicBillInfoExample example = new AccountElectronicBillInfoExample();
        example.createCriteria()
                .andTransactionDateBetween(startDate, endDate)
                .andArchiveStatusEqualTo(status)
                .andExtJsonContainsKey("innerFilePath");
        example.setOrderByClause(ID_ASC_LIMIT + size);
        List<AccountElectronicBillInfo> billInfos = accountElectronicBillInfoMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(billInfos)) {
            return Collections.emptyList();
        }

        return billInfos.stream().map(this::map2AccountElectronicBillInfoDo).collect(Collectors.toList());
    }

    public AccountElectronicBillInfoDo map2AccountElectronicBillInfoDo(AccountElectronicBillInfo accountElectronicBillInfo) {
        AccountElectronicBillInfoDo accountElectronicBillInfoDo = modelMapper.map(accountElectronicBillInfo, AccountElectronicBillInfoDo.class);
        if (!StringUtils.isBlank(accountElectronicBillInfo.getExtJson())) {
            accountElectronicBillInfoDo.setExtJson(JSONObject.parseObject(accountElectronicBillInfo.getExtJson(), AccountElectronicBillInfoDo.ExtJson.class));
        }
        return accountElectronicBillInfoDo;
    }

    public AccountElectronicBillInfo map2AccountElectronicBillInfo(AccountElectronicBillInfoDo accountElectronicBillInfoDo) {
        AccountElectronicBillInfo accountElectronicBillInfo = modelMapper.map(accountElectronicBillInfoDo, AccountElectronicBillInfo.class);
        if (Objects.nonNull(accountElectronicBillInfoDo.getExtJson())) {
            accountElectronicBillInfo.setExtJson(JSONObject.toJSONString(accountElectronicBillInfoDo.fetchExtend()));
        }
        return accountElectronicBillInfo;
    }

    private PageInfo<AccountElectronicBillInfoDo> map2AccountElectronicBillInfoDoPageInfo(Page<AccountElectronicBillInfo> accountElectronicBillInfoPage) {
        List<AccountElectronicBillInfo> accountElectronicBillInfoList = accountElectronicBillInfoPage.getResult();
        List<AccountElectronicBillInfoDo> accountElectronicBillInfoDoList = Lists.newArrayList();
        if (!CollectionUtils.isEmpty(accountElectronicBillInfoList)) {
            accountElectronicBillInfoDoList = accountElectronicBillInfoList.stream()
                    .map(this::map2AccountElectronicBillInfoDo)
                    .collect(Collectors.toList());
        }
        PageInfo<AccountElectronicBillInfoDo> pageInfo = new PageInfo<>(accountElectronicBillInfoDoList);
        int pageNumResp = accountElectronicBillInfoPage.getPageNum();
        pageInfo.setPageNum(pageNumResp);
        pageInfo.setPageSize(accountElectronicBillInfoPage.getPageSize());
        // 总页数
        int pages = accountElectronicBillInfoPage.getPages();
        pageInfo.setPages(pages);
        pageInfo.setTotal(accountElectronicBillInfoPage.getTotal());
        pageInfo.setHasNextPage(pageNumResp < pages);
        return pageInfo;
    }

}