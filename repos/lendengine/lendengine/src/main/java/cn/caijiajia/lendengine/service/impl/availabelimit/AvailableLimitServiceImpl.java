package cn.caijiajia.lendengine.service.impl.availabelimit;

import cn.caijiajia.accountbalance.common.util.BusinessTypeBindUtil;
import cn.caijiajia.bankgateway.common.dto.CreditInfoDto;
import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.bankgateway.common.req.CreditAccountReq;
import cn.caijiajia.bankgateway.common.resp.CreditAccountResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.lendengine.bo.Account;
import cn.caijiajia.lendengine.bo.UserLimitAccount;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.lendengine.common.bo.LimitComponent;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.common.req.LimitDetailReq;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.MaxLendAmountConfig;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.service.fund.FacadeFundConfigClient;
import cn.caijiajia.lendengine.lendapply.service.loancore.loanproxy.AccountIntegrationAdaptService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountIntegrationGatherReq;
import cn.caijiajia.lendengine.lendapply.util.LeBizUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper.LoanWrapperService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.safetyrpc.client.CreditAccountClient;
import cn.caijiajia.lendengine.service.availablelimit.AvailableLimitInput;
import cn.caijiajia.lendengine.service.availablelimit.AvailableLimitOutput;
import cn.caijiajia.lendengine.service.availablelimit.IAvailableLimitService;
import cn.caijiajia.lendengine.service.availablelimit.LimitDetailOutput;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.lendengine.util.IDUtils;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loanutil.enums.PayBusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.riskaccountengine.common.req.NotifySyncLightAssetsLimitsReq;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.*;

/**
 * @Auther: houjun
 * @Date: 2018/6/3 15:27
 * @Description:
 */
@Service
@Slf4j
public class AvailableLimitServiceImpl implements IAvailableLimitService {

    private static final Integer NEW_ACCOUNT_BALANCE_SWITCH_CLOSE = 0;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;
    @Autowired
    private Configs configs;
    @Autowired
    private LendengineFunctions lendengineFunctions;
    @Autowired
    private SafetyRpc safetyRpc;
    @Autowired
    private LoanWrapperService loanWrapperService;
    @Autowired
    private FacadeFundConfigClient facadeFundConfigClient;
    @Autowired
    private AccountIntegrationAdaptService accountIntegrationAdaptService;
    @Autowired
    private BusinessTypeBindUtil businessTypeBindUtil;

    @Autowired
    private CreditAccountClient creditAccountClient;

    private static Integer heavyLimit(List<Account> accounts, BizTypeCode bizType) {
        if (CollectionUtils.isEmpty(accounts)) {
            return 0;
        }
        for (Account account : accounts) {
            if (StringUtils.equals(bizType.name(), account.getBusinessType())) {
                return account.getAvailableLimit();
            }
        }
        return 0;
    }

    /**
     * customer + TT + TT_CASH
     *
     * @param accounts
     * @param bizType
     * @param customerLimit
     * @return
     */
    private static Integer addUpCustomerAndLightLimit(List<Account> accounts, BizTypeCode bizType, Integer customerLimit) {
        if (CollectionUtils.isEmpty(accounts)) {
            return 0;
        }
        Integer limit = customerLimit;
        for (Account account : accounts) {
            if (!StringUtils.equals(bizType.name(), account.getBusinessType())) {
                limit += account.getAvailableLimit();
            }
        }
        return limit;
    }

    /**
     * 计算轻资产额度
     *
     * @param bizTypeLimit
     * @param account
     */
    private static void calcLightAccountLimit(BizTypeLimit bizTypeLimit, Account account) {
        bizTypeLimit.setLightLimit(LimitComponent.builder()
                .availableLimit(Math.max(account.getAvailableLimit(), 0))
                .limit(Math.max(account.getLimit(), 0))
                .build());
    }

    /**
     * 计算重资产额度
     *
     * @param bizTypeLimit
     * @param availableLimitList
     * @param limitList
     */
    private static void calcHeavyAccountLimit(BizTypeLimit bizTypeLimit, List<Integer> availableLimitList, List<Integer> limitList) {
        bizTypeLimit.setHeavyLimit(LimitComponent.builder()
                .availableLimit(Math.max(Collections.min(availableLimitList), 0))
                .limit(Math.max(Collections.min(limitList), 0))
                .build());
    }

    /**
     * 相比于老方法，该方法必须传入AvailableLimit
     */
    public int calcSpecialAvailableLimitV2(AvailableLimitInput input) {
        if (input.getAssetBank() != null && facadeFundConfigClient.userAccTypeCode(input.getAssetBank()) == UserAccTypeCode.LIGHT_ASSET) {
            CreditAccountResp creditAccountResp = bankGatewayProxyService.getCreditAccountInfo(CreditAccountReq.builder()
                    .assetId(input.getAssetProductId())
                    .bank(input.getAssetBank())
                    .uid(input.getUid())
                    .build());
            // 同步轻资产额度
            syncLightAssertBanks(input.getUid(), input.getAccountType(), input.getAssetBank(), input.getAssetProductId(), creditAccountResp, input.getBizSerial());
            return Math.min(creditAccountResp.getCanLendMaxAmount(), input.getAvailableLimit());
        }

        LeBizUtils.entryDeprecated(log, "calcSpecialAvailableLimitV2", input);
        return input.getAvailableLimit();
    }

    /**
     * 获取用户额度（轻资产）
     *
     * @param params 额度输入项
     * @return
     */
    @Override
    public AvailableLimitOutput getAvailableLimitLight(AvailableLimitInput params) {
        AvailableLimitOutput result = new AvailableLimitOutput();
        CreditInfoDto creditInfoDto = CreditInfoDto.builder()
                .uid(params.getUid())
                .assetId(params.getAssetProductId())
                .channel(params.getAssetBank())
                .build();
        CreditInfoMsg creditInfoMsg = bankGatewayProxyService.queryCreditInfo(creditInfoDto);
        if (ObjectUtils.isEmpty(creditInfoMsg)) {
            result.setAvailableLimit(0);
            result.setAssetAvailableLimit(0);
            return result;
        }
        result.setAssetAvailableLimit(Optional.ofNullable(creditInfoMsg.getCreditAvailableLimit()).orElse(0));
        result.setAvailableLimit(Optional.ofNullable(creditInfoMsg.getCreditLimit()).orElse(0));
        return result;
    }

    /**
     * 获取用户额度（轻资产）
     *
     * @param params 额度输入项
     * @return
     */
    @Override
    public AvailableLimitOutput getAvailableLimitLightByAccount(AvailableLimitInput params) {
        AvailableLimitOutput result = new AvailableLimitOutput();
        UserLimitAccount userLimitAccount = creditAccountClient.accountLimitLight(params.getUid(), params.getAssetProductId());
        if (ObjectUtils.isEmpty(userLimitAccount)) {
            result.setAvailableLimit(0);
            result.setAssetAvailableLimit(0);
            return result;
        }
        result.setAssetAvailableLimit(Optional.ofNullable(userLimitAccount.getAvailableLimit()).orElse(0));
        result.setAvailableLimit(Optional.ofNullable(userLimitAccount.getLimit()).orElse(0));
        return result;
    }

    @Override
    public Boolean hasLightAccount(String uid) {
        List<UserLimitAccount> userLimitAccounts = creditAccountClient.accountLimitLight(uid);
        return CollectionUtils.isNotEmpty(userLimitAccounts);
    }

    @Override
    public AvailableLimitOutput calcAvailableLimit(AvailableLimitInput input) {
        Args.notNull(input.getUid(), "uid");
        Args.notNull(input.getBizType(), "bizType");

        AvailableLimitOutput output = new AvailableLimitOutput();

        if (LendSourceService.isH5(input.getLendSource())) {
            output.setAvailableLimit(getAvailableLimit(input));
            return output;
        }

        List<Account> accounts;
        if (lendengineFunctions.isQueryAccountBizType(input.getBizType().name())) {
            if (configs.getNewAccountBalanceSwitch() == NEW_ACCOUNT_BALANCE_SWITCH_CLOSE) {
                accounts = safetyRpc.getAccounts(input.getUid(), Lists.newArrayList(input.getAccountType()));
            } else {
                if (BizTypeCode.isApiAsset(input.getAccountType())) {
                    UserAccountIntegrationGatherReq req = UserAccountIntegrationGatherReq.builder()
                            .uid(input.getUid())
                            .userAccType(UserAccTypeCode.HEAVY_ASSET)
                            .accountType(input.getAccountType())
                            .bizSerial(IDUtils.genId())
                            .lendSource(input.getLendSource())
                            .productCd(ProductEnum.API_ASSET_SELF.name())
                            .build();
                    accounts = Lists.newArrayList(accountIntegrationAdaptService.fetchRemoteWithoutCache(req));
                } else {
                    accounts = safetyRpc.getAccountBalance(input.getUid(), Lists.newArrayList(input.getAccountType()));
                }
            }
            if (CollectionUtils.isNotEmpty(accounts)) {
                output.setAvailableLimit(Math.max(accounts.get(0).getAvailableLimit(), 0));
                return output;
            }
        }
        // 轻资产
        if (input.getAssetBank() != null && LendUtils.isLightAsset(input.getAssetBank(), configs)) {
            if (input.getAccountType() == null) {
                input.setAccountType(lendengineFunctions.calcActualAccType(input.getUid(), input.getBizType().name(), input.getAssetBank(), input.getAssetProductId()));
            }
            Account account = lendengineFunctions.safeGetActualAccount(input.getUid(), input.getAccountType());
            if (account != null) {
                output.setAvailableLimit(account.getAvailableLimit());
            } else {
                output.setAvailableLimit(0);
            }
            CreditAccountResp creditAccountResp = bankGatewayProxyService.getCreditAccountInfo(CreditAccountReq.builder()
                    .assetId(input.getAssetProductId())
                    .bank(input.getAssetBank())
                    .uid(input.getUid())
                    .build());
            Integer canLendMaxAmount = creditAccountResp.getCanLendMaxAmount();
            output.setAssetAvailableLimit(canLendMaxAmount);
            output.setAvailableLimit(Math.min(canLendMaxAmount, output.getAvailableLimit()));

            // 同步轻资产额度
            syncLightAssertBanks(input.getUid(), input.getAccountType(), input.getAssetBank(), input.getAssetProductId(), creditAccountResp, null);
        } else {
            // 重资产 min(account, customer, customer + TT + TT_CASH)
            CustomerResp customer = loanWrapperService.getCustomerByUid(input.getUid());
            int customerLimit = customer == null ? 0 : customer.getAvailableLimit();
            List<String> accountTypes = new ArrayList<>();
            accountTypes.add(input.getBizType().name());
            accountTypes.add(PayBusinessTypeEnum.TRAFFIC_TRANSFER.name());
            accountTypes.add(PayBusinessTypeEnum.TT_CASH.name());
            if (configs.getNewAccountBalanceSwitch().equals(NEW_ACCOUNT_BALANCE_SWITCH_CLOSE)) {
                accounts = safetyRpc.getAccounts(input.getUid(), accountTypes);
            } else {
                if (BizTypeCode.isApiAsset(input.getAccountType())) {
                    UserAccountIntegrationGatherReq req = UserAccountIntegrationGatherReq.builder()
                            .uid(input.getUid())
                            .userAccType(UserAccTypeCode.HEAVY_ASSET)
                            .accountType(input.getAccountType())
                            .bizSerial(IDUtils.genId())
                            .lendSource(input.getLendSource())
                            .productCd(ProductEnum.API_ASSET_SELF.name())
                            .build();
                    accounts = Lists.newArrayList(accountIntegrationAdaptService.fetchRemoteWithoutCache(req));
                } else {
                    accounts = safetyRpc.getAccountBalance(input.getUid(), accountTypes);
                }
            }
            Integer addUpCustomerAndLightLimit = addUpCustomerAndLightLimit(accounts, input.getBizType(), customerLimit);
            Integer heavyLimit = heavyLimit(accounts, input.getBizType());
            output.setAvailableLimit(Collections.min(Lists.newArrayList(addUpCustomerAndLightLimit, heavyLimit, customerLimit)));
        }

        output.setAvailableLimit(Math.max(LEUtils.nvl(output.getAvailableLimit(), 0), 0));
        return output;
    }

    private int getAvailableLimit(AvailableLimitInput input) {
        List<String> businessTypes = Arrays.asList(cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum.H5_MICROCREDIT.name());
        List<GetLimitResp> limitResps = creditAccountFeignClient.listLimits(input.getUid(), businessTypes, false);
        if (CollectionUtils.isEmpty(limitResps)) {
            return 0;
        }

        Integer availableAcl = limitResps.get(0).getRiskAvailableAcl();
        MaxLendAmountConfig maxLendAmountConfig = configs.getMaxLendAmountConfig();
        if (maxLendAmountConfig != null) {
            return Math.min(maxLendAmountConfig.getMaxLendAmount(input.getBizType() == null ? null : input.getBizType().name()), availableAcl);
        }
        return availableAcl;
    }

    public int calcAvailableLimitForH5ByConfig(String productCd, Integer availableLimit) {
        if (availableLimit == null) {
            availableLimit = 0;
        }
        MaxLendAmountConfig maxLendAmountConfig = configs.getMaxLendAmountConfig();
        if (maxLendAmountConfig == null) {
            return availableLimit;
        }
        Args.notNull(productCd, "productCd");
        return Math.min(maxLendAmountConfig.getMaxLendAmount(productCd), availableLimit);
    }

    /**
     * 计算额度详细信息
     *
     * @param limitDetailReq
     * @return
     */
    @Override
    public LimitDetailOutput calcLimitDetail(LimitDetailReq limitDetailReq) {
        LimitDetailOutput limitDetailOutput = new LimitDetailOutput();

        // 获取客户层额度
        CustomerResp customerResp = loanWrapperService.getCustomerByUid(limitDetailReq.getUid());
        Integer customerLimit = customerResp == null ? 0 : customerResp.getCreditLimit();
        Integer customerAvailableLimit = customerResp == null ? 0 : customerResp.getAvailableLimit();

        // 获取所有账户信息
        List<Account> accountList = safetyRpc.getAccounts(limitDetailReq.getUid(), Lists.newArrayList(
                PayBusinessTypeEnum.BALANCE_TRANSFER.name(),
                PayBusinessTypeEnum.TRAFFIC_TRANSFER.name(),
                PayBusinessTypeEnum.CASH.name(),
                PayBusinessTypeEnum.TT_CASH.name(),
                PayBusinessTypeEnum.CREDIT_TRANSACTION.name(),
                PayBusinessTypeEnum.HUGE_LOAN.name(),
                PayBusinessTypeEnum.ENJOY_PAY.name(),
                PayBusinessTypeEnum.BUSINESS_LOAN.name(),
                PayBusinessTypeEnum.TRIAL_FUND.name())
        );

        // 按账户分类计算额度信息
        Integer addUpCustomerLightLimit = customerLimit;
        Integer addUpCustomerLightAvailableLimit = customerAvailableLimit;

        Integer totalLimit = 0;
        Integer totalAvailableLimit = 0;

        if (CollectionUtils.isNotEmpty(accountList)) {
            Iterator<Account> iterator = accountList.iterator();
            while (iterator.hasNext()) {
                Account account = iterator.next();
                if (PayBusinessTypeEnum.TRAFFIC_TRANSFER.name().equals(account.getBusinessType())) {
                    BizTypeLimit bizTypeLimit = limitDetailOutput.queryBizTypeLimit(BizTypeCode.BALANCE_TRANSFER.name());
                    calcLightAccountLimit(bizTypeLimit, account);
                    addUpCustomerLightLimit += account.getLimit();
                    addUpCustomerLightAvailableLimit += account.getAvailableLimit();
                    LimitDetailOutput.saveEarlierTime(bizTypeLimit, account.getCreatedAt());
                    iterator.remove();
                } else if (PayBusinessTypeEnum.TT_CASH.name().equals(account.getBusinessType())) {
                    BizTypeLimit bizTypeLimit = limitDetailOutput.queryBizTypeLimit(BizTypeCode.CASH.name());
                    calcLightAccountLimit(bizTypeLimit, account);
                    addUpCustomerLightLimit += account.getLimit();
                    addUpCustomerLightAvailableLimit += account.getAvailableLimit();
                    LimitDetailOutput.saveEarlierTime(bizTypeLimit, account.getCreatedAt());
                    iterator.remove();
                }
            }

            totalLimit += addUpCustomerLightLimit;
            totalAvailableLimit += addUpCustomerLightAvailableLimit;

            for (Account account : accountList) {
                BizTypeLimit bizTypeLimit;
                if (BizTypeCode.HUGE_LOAN.name().equals(account.getBusinessType())) {
                    if (BooleanUtils.isFalse(limitDetailReq.getShowHugeLoan())) {
                        continue;
                    }
                    bizTypeLimit = limitDetailOutput.queryBizTypeLimit(BizTypeCode.HUGE_LOAN.name());
                    calcHeavyAccountLimit(bizTypeLimit,
                            Lists.newArrayList(account.getAvailableLimit()),
                            Lists.newArrayList(account.getLimit()));
                    totalLimit += account.getLimit();
                    totalAvailableLimit += account.getAvailableLimit();
                } else if (BizTypeCode.ENJOY_PAY.name().equals(account.getBusinessType())) {
                    bizTypeLimit = limitDetailOutput.queryBizTypeLimit(account.getBusinessType());
                    calcHeavyAccountLimit(bizTypeLimit,
                            Lists.newArrayList(account.getAvailableLimit()),
                            Lists.newArrayList(account.getLimit()));
                    totalLimit += account.getLimit();
                    totalAvailableLimit += account.getAvailableLimit();
                } else {
                    bizTypeLimit = limitDetailOutput.queryBizTypeLimit(account.getBusinessType());
                    calcHeavyAccountLimit(bizTypeLimit,
                            Lists.newArrayList(account.getAvailableLimit(), customerAvailableLimit, addUpCustomerLightAvailableLimit),
                            Lists.newArrayList(account.getLimit(), customerLimit));
                }
                LimitDetailOutput.saveEarlierTime(bizTypeLimit, account.getCreatedAt());
            }
        }

        // 额度加总
        Map<String, BizTypeLimit> bizTypeLimitMap = limitDetailOutput.getBizTypeLimitMap();
        if (MapUtils.isNotEmpty(bizTypeLimitMap)) {
            for (BizTypeLimit bizTypeLimit : bizTypeLimitMap.values()) {
                LimitDetailOutput.calcTotalLimit(bizTypeLimit);
            }
        }
        limitDetailOutput.setTotalLimit(LimitComponent.builder()
                .limit(Math.max(totalLimit, 0))
                .availableLimit(Math.max(totalAvailableLimit, 0))
                .build());
        return limitDetailOutput;
    }

    @Override
    public void syncLightAssertBanks(String uid, String accountType, String assetBank, String assetId, CreditAccountResp creditAccountResp, String bizSerial) {

        if (configs.getSyncLightAssetLimit() == null || configs.getSyncLightAssetLimit() == 0) {
            return;
        }
        creditAccountFeignClient.notifySyncLightAssetsLimits(NotifySyncLightAssetsLimitsReq
                .builder()
                .uid(uid)
                .bank(assetBank)
                .bizSerial(bizSerial)
                .assetId(assetId)
                .isSync(Boolean.TRUE)
                .build());
    }


}
