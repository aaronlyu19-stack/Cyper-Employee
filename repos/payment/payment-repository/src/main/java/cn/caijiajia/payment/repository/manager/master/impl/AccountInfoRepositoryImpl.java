package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.domain.dto.account.AccountInfoPageableDo;
import cn.caijiajia.payment.repository.dto.AccountInfo;
import cn.caijiajia.payment.repository.dto.AccountInfoExample;
import cn.caijiajia.payment.repository.manager.master.IAccountInfoRepository;
import cn.caijiajia.payment.repository.master.AccountInfoMapper;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class AccountInfoRepositoryImpl implements IAccountInfoRepository {

    @Autowired
    private AccountInfoMapper accountInfoMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public int insertSelective(AccountInfoDo accountInfoDo) {
        Args.notNull(accountInfoDo, "accountInfoDo");
        Args.notBlank(accountInfoDo.getAccountNo(), "accountInfoDo.getAccountNo");
        Args.notBlank(accountInfoDo.getBankType(), "accountInfoDo.getBankType");
        Args.notNull(accountInfoDo.getAccountType(), "accountInfoDo.getAccountType");

        AccountInfo accountInfo = mapToAccountInfo(accountInfoDo);
        accountInfo.setId(null);

        return accountInfoMapper.insertSelective(accountInfo);
    }

    @Override
    public int updateByPrimaryKeySelective(AccountInfoDo accountInfoDo) {
        Args.notNull(accountInfoDo, "accountInfoDo");
        Args.notNull(accountInfoDo.getId(), "accountInfoDo.getId");
        accountInfoDo.setAccountNo(null);
        accountInfoDo.setBankType(null);
        accountInfoDo.setAccountType(null);

        AccountInfo accountInfo = mapToAccountInfo(accountInfoDo);

        return accountInfoMapper.updateByPrimaryKeySelective(accountInfo);
    }

    @Override
    public AccountInfoDo getByUKAccountTypeNo(AccountTypeV2Enum accountType, String bankType, String accountNo) {
        Args.notNull(accountType, "accountType");
        Args.notBlank(bankType, "bankType");
        Args.notBlank(accountNo, "accountNo");

        AccountInfoExample example = new AccountInfoExample();
        example.createCriteria()
                .andAccountTypeEqualTo(accountType.getCode())
                .andBankTypeEqualTo(bankType)
                .andAccountNoEqualTo(accountNo);

        List<AccountInfo> accountInfoList = accountInfoMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(accountInfoList)) {
            return null;
        }

        AccountInfo accountInfoDb = accountInfoList.get(0);
        return mapToAccountInfoDo(accountInfoDb);
    }

    /**
     * 银行卡信息
     *
     * @param accountType
     * @param bankCardNo
     * @return
     */
    public List<AccountInfoDo> listByAccountBankType(AccountTypeV2Enum accountType, List<String> bankTypeList, String bankCardNo) {
        Args.notNull(accountType, "accountType");

        AccountInfoExample example = new AccountInfoExample();
        AccountInfoExample.Criteria criteria = example.createCriteria()
                .andAccountTypeEqualTo(accountType.getCode());

        if (!CollectionUtils.isEmpty(bankTypeList)) {
            criteria.andBankTypeIn(bankTypeList);
        }

        if (!StringUtils.isBlank(bankCardNo)) {
            criteria.andAccountNoEqualTo(bankCardNo);
        }

        List<AccountInfo> accountInfoList = accountInfoMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(accountInfoList)) {
            return null;
        }

        return accountInfoList.stream()
                .map(item -> mapToAccountInfoDo(item))
                .collect(Collectors.toList());
    }

    @Override
    public AccountInfoDo getByUKAccountId(String accountId) {
        Args.notBlank(accountId, "accountId");

        AccountInfoExample example = new AccountInfoExample();
        example.createCriteria()
                .andAccountIdEqualTo(accountId);

        List<AccountInfo> accountInfoList = accountInfoMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(accountInfoList)) {
            return null;
        }

        AccountInfo accountInfoDb = accountInfoList.get(0);
        return mapToAccountInfoDo(accountInfoDb);
    }

    /**
     * 分页查询账户信息
     *
     * @param queryParam 查询条件
     * @return 账户信息分页结果
     */
    @Override
    public PageInfo<AccountInfoDo> listAccountInfoPage(AccountInfoPageableDo queryParam) {
        AccountTypeV2Enum accountType = queryParam.getAccountType();
        String accountStatus = queryParam.getAccountStatus();

        Args.notNull(accountType, "accountType");
        Args.notNull(accountStatus, "accountStatus");

        int pageNum = Optional.ofNullable(queryParam.getPageNum()).orElse(1);
        int pageSize = Optional.ofNullable(queryParam.getPageSize()).orElse(1000);
        String sort = Optional.ofNullable(queryParam.getSort()).orElse("created_at");
        String order = Optional.ofNullable(queryParam.getOrder()).orElse("desc");

        AccountInfoExample example = new AccountInfoExample();
        example.setOrderByClause(sort + " " + order);
        AccountInfoExample.Criteria criteria = example.createCriteria()
                .andAccountTypeEqualTo(accountType.getCode())
                .andAccountStatusEqualTo(accountStatus);
        Optional.ofNullable(queryParam.getAccountNo()).ifPresent(criteria::andAccountNoEqualTo);
        Optional.ofNullable(queryParam.getAccountId()).ifPresent(criteria::andAccountIdEqualTo);

        Page<AccountInfo> accountInfoPage = PageHelper.startPage(pageNum, pageSize);
        accountInfoMapper.selectByExample(example);

        return map2AccountInfoDoPageInfo(accountInfoPage);
    }

    @Override
    public List<AccountInfoDo> listAccountInfo(AccountTypeV2Enum accountType, String accountNo) {
        AccountInfoExample example = new AccountInfoExample();
        example.createCriteria()
                .andAccountTypeEqualTo(accountType.getCode())
                .andAccountNoEqualTo(accountNo);

        List<AccountInfo> accountInfoList = accountInfoMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(accountInfoList)) {
            return Collections.emptyList();
        }

        return accountInfoList.parallelStream().map(this::mapToAccountInfoDo).collect(Collectors.toList());
    }

    private PageInfo<AccountInfoDo> map2AccountInfoDoPageInfo(Page<AccountInfo> accountInfoPage) {
        List<AccountInfo> accountInfoList = accountInfoPage.getResult();
        List<AccountInfoDo> accountInfoDoList = Lists.newArrayList();
        if (!CollectionUtils.isEmpty(accountInfoList)) {
            accountInfoDoList = accountInfoList.stream()
                    .map(this::mapToAccountInfoDo)
                    .collect(Collectors.toList());
        }

        PageInfo<AccountInfoDo> pageInfo = new PageInfo<>(accountInfoDoList);
        int pageNumResp = accountInfoPage.getPageNum();
        pageInfo.setPageNum(pageNumResp);
        pageInfo.setPageSize(accountInfoPage.getPageSize());
        // 总页数
        int pages = accountInfoPage.getPages();
        pageInfo.setPages(pages);
        pageInfo.setTotal(accountInfoPage.getTotal());
        pageInfo.setHasNextPage(pageNumResp < pages);

        return pageInfo;
    }

    public AccountInfoDo mapToAccountInfoDo(AccountInfo accountInfo) {
        AccountInfoDo accountInfoDo = modelMapper.map(accountInfo, AccountInfoDo.class);
        if (!StringUtils.isBlank(accountInfo.getExtJson())) {
            accountInfoDo.setExtJson(JSONObject.parseObject(accountInfo.getExtJson(), AccountInfoDo.ExtJson.class));
        }
        return accountInfoDo;
    }

    public AccountInfo mapToAccountInfo(AccountInfoDo accountInfoDo) {
        AccountInfo accountInfo = modelMapper.map(accountInfoDo, AccountInfo.class);

        if (!Objects.isNull(accountInfoDo.getExtJson())) {
            accountInfo.setExtJson(JSONObject.toJSONString(accountInfoDo.getExtJson()));
        }

        return accountInfo;
    }

}
