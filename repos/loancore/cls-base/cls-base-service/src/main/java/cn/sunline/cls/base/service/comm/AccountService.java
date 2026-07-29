package cn.sunline.cls.base.service.comm;

import cn.sunline.cls.base.facility.config.CreateAccountConfig;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.message.LoanCutMsgManager;
import cn.sunline.cls.base.facility.query.AccountInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.api.tfd.proto.CreateAccountReq;
import cn.sunline.cls.infrastructure.server.repos.RAccount;
import cn.sunline.cls.infrastructure.shared.model.Account;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.param.constants.ShuHeCommonConstans;
import cn.sunline.cls.param.def.BillingDate;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.OverDueStage;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zfl
 * @date 2023/5/30 14:54
 */
@Component
public class AccountService {

    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;
    @Autowired
    private LoanInquirer loanInquirer;

    public Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private UnifiedParameterFacility unifiedParameterFacility;
    @Autowired
    private OrderInquirer orderInquirer;
    @Autowired
    private ParamManager paramService;
    @Autowired
    private SystemStatusService statusService;
    @Autowired
    private AccountInquirer accountInquirer;
    @Autowired
    private LoanCutMsgManager loanCutMsgManager;
    @Autowired
    private RAccount rAccount;

    private static final int DEFAULT_STMT_DAY = 1;
    private static final int DEFAULT_PMT_DAY = 5;

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    /**
     * @param req
     * @return
     */
    public Account createAccount(CreateAccountReq req) {

        CreateAccountConfig createAccountConfig = loanCoreAppConfig.getCreateAccountConfig();

        Account account = new Account();
        account.setAccountNo(UUID.randomUUID().toString());
        account.setUid(req.getUid());
        account.setBusinessType(req.getBusinessType());
        account.setOverDueStage(OverDueStage.M0.name());
        account.setHstMaxOverdueStage(OverDueStage.M0.name());
        account.setDefaultTerm(req.getDefaultTerm() == null ? 1 : req.getDefaultTerm());
        // ~ 如果是api账户，额外by渠道开户
        if (ShuHeCommonConstans.BUSINESS_TYPE_API_ASSET.equals(req.getBusinessType())) {
            String channel = req.getChannel();
            if (Objects.isNull(channel)) {
                RespCode.E_001.exception("参数异常，渠道:[channel]不存在");
            }
            Account apiAccount = new Account();
            BeanUtils.copyProperties(account, apiAccount);
            apiAccount.setChannel(channel);
            apiAccount.setChannel(req.getChannel());
            // ~ 初始化阶段重新计算预期状态，历史最大预期状态此处暂不查询hbase,初始化时更新为正确的
            if (createAccountConfig.isAccountInitFlag()) {
                String overDueStage = loanInquirer.getUserOerDueStatusByChanel(req.getUid(), channel);
                if (StringUtils.isNotEmpty(overDueStage)) {
                    apiAccount.setOverDueStage(overDueStage);
                    apiAccount.setHstMaxOverdueStage(overDueStage);
                }
            }
            ProductGroup product = loadProductGroup(req.getProductGroupCd());
            // ~ 更新账单日和还款日
            updateContrStmtDay(apiAccount, product.productGroupType);
            rAccount.save(apiAccount);
            // ~ 如果是API账户查询By到业务类型的账户是否存在，如果存在则不创建
            Account existAccount = accountInquirer.findAccountByBusinessType(req.getUid(), req.getBusinessType());
            if (Objects.nonNull(existAccount)) {
                return apiAccount;
            }
        }
        ProductGroup product = loadProductGroup(req.getProductGroupCd());
        // ~ 更新账单日和还款日
        updateContrStmtDay(account, product.productGroupType);
        // ~ 初始化阶段重新计算预期状态，历史最大预期状态此处暂不查询hbase,初始化时更新为正确的
        if (createAccountConfig.isAccountInitFlag()) {
            String overDueStage = loanInquirer.getOerDueStatusByBusinessType(req.getUid(), req.getBusinessType());
            if (StringUtils.isNotEmpty(overDueStage)) {
                account.setOverDueStage(overDueStage);
                account.setHstMaxOverdueStage(overDueStage);
            }
        }
        rAccount.save(account);
        return account;
    }

    /**
     * 根据产品组代码加载产品组
     *
     * @param productCd
     */
    private ProductGroup loadProductGroup(String productCd) {
        ProductGroup product = unifiedParameterFacility.retrieveParameterObject(productCd, ProductGroup.class);
        if (Objects.isNull(product)) {
            RespCode.E_003.exception("参数异常，产品代码:[" + productCd + "]不存在");
        }
        return product;
    }

    /**
     * 更新账户表中的账单日和还款日
     * 单独抽出来，放款阶段可以更新账单日和还款日
     *
     * @param account
     * @param productGroupType
     */
    private void updateContrStmtDay(Account account, ProductGroupType productGroupType) {
        String uid = account.getUid();

        String firstUid = uid.substring(0, 1);
        if (productGroupType != ProductGroupType.Z) {
            return;
        }
        int stmtDay = DEFAULT_STMT_DAY;
        int pmtDay = DEFAULT_PMT_DAY;
        BillingDate billingDate = paramService.loadBillDate(firstUid);
        if (billingDate != null) {
            stmtDay = billingDate.getBillingDate();
            pmtDay = billingDate.getRepayDate();
            logger.info("根据uid:{}取到的账单日:{},还款日:{}", uid, stmtDay, pmtDay);
        }
        account.setStmtDay(stmtDay);
        account.setPmtDay(pmtDay);
    }

    /**
     * 更新非APi账户逾期状态
     *
     * @param uid
     * @param businessTypes
     * @param clsLoans
     * @return
     */
    public List<Account> updateAccountOverDueStatus(String uid, List<String> businessTypes, List<ClsLoan> clsLoans, boolean sendFlag) {
        CreateAccountConfig createAccountConfig = loanCoreAppConfig.getCreateAccountConfig();
        if (Objects.isNull(createAccountConfig) || !createAccountConfig.isAccountStartFlag()) {
            return Collections.emptyList();
        }
        try {
            if (CollectionUtils.isEmpty(clsLoans)) {
                return Collections.emptyList();
            }
            List<ClsLoan> filterClsLoans = clsLoans;
            if (CollectionUtils.isNotEmpty(businessTypes)) {
                filterClsLoans = clsLoans.stream()
                        .filter(item -> businessTypes.contains(item.getBusinessType())).collect(Collectors.toList());

            }
            if (CollectionUtils.isEmpty(filterClsLoans)) {
                return Collections.emptyList();
            }
            Map<String, List<ClsLoan>> clsMap = filterClsLoans.stream()
                    .collect(Collectors.groupingBy(ClsLoan::getBusinessType));
            List<Account> accounts = clsMap.entrySet().stream()
                    .map(entry -> {
                        String key = entry.getKey();
                        Account account = accountInquirer.findContrByUid(uid, key, "");
                        // ~ 暂未初始化
                        if (Objects.isNull(account)) {
                            return null;
                        }
                        String overDueStage = calculateMaxExceedStatus(entry.getValue());
                        if (StringUtils.isNotEmpty(overDueStage)) {
                            account.setOverDueStage(overDueStage);
                            if (OverDueStage.isGtOrigOverdueStage(account.getHstMaxOverdueStage(), overDueStage)) {
                                account.setHstMaxOverdueStage(overDueStage);
                            }
                        }
                        rAccount.save(account);
                        return account;
                    }).filter(Objects::nonNull)
                    .collect(Collectors.toList());
            // ~ 发送账户变更消息
            if (createAccountConfig.isSendMessageFlag() && sendFlag) {
                loanCutMsgManager.sendCutMsg(uid, accounts);
            }
            return accounts;
        } catch (Exception e) {
            if (createAccountConfig.isAccountValidateFlag()) {
                logger.warn("账户状态更新异常", e);
            } else {
                throw e;
            }
            return Collections.emptyList();
        }
    }

    /**
     * 更新非APi账户逾期状态
     *
     * @param uid
     * @param businessTypes
     * @param clsLoans
     * @return
     */
    public void updateAccountOverDueStatusAndSendMessage(String uid, List<String> businessTypes, List<ClsLoan> clsLoans) {
        updateAccountOverDueStatus(uid, businessTypes, clsLoans, true);
    }

    /**
     * 更新API账户逾期状态
     *
     * @param uid
     * @param clsLoans
     * @return
     */
    public List<Account> updateApiAccountOverDueStatus(String uid, List<ClsLoan> clsLoans, boolean sendFlag) {
        CreateAccountConfig createAccountConfig = loanCoreAppConfig.getCreateAccountConfig();
        if (Objects.isNull(createAccountConfig) || !createAccountConfig.isAccountStartFlag()) {
            return Collections.emptyList();
        }
        if (CollectionUtils.isEmpty(clsLoans)) {
            return Collections.emptyList();
        }
        try {
            List<ClsLoan> filterClsLoans = clsLoans.stream()
                    .filter(item -> ShuHeCommonConstans.BUSINESS_TYPE_API_ASSET.equals(item.getBusinessType()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(filterClsLoans)) {
                return Collections.emptyList();
            }

            Map<String, List<ClsLoan>> clsMap = filterClsLoans.stream()
                    .collect(Collectors.groupingBy(ClsLoan::getChannel));

            List<Account> accounts = clsMap.entrySet().stream()
                    .map(entry -> {
                        String key = entry.getKey();
                        Account account = accountInquirer.findContrByUid(uid, ShuHeCommonConstans.BUSINESS_TYPE_API_ASSET, key);
                        // ~ 暂未初始化先不更新
                        if (Objects.isNull(account)) {
                            return null;
                        }
                        String overDueStage = calculateMaxExceedStatus(entry.getValue());
                        if (StringUtils.isNotEmpty(overDueStage)) {
                            account.setOverDueStage(overDueStage);
                            if (OverDueStage.isGtOrigOverdueStage(account.getHstMaxOverdueStage(), overDueStage)) {
                                account.setHstMaxOverdueStage(overDueStage);
                            }
                        }
                        rAccount.save(account);
                        return account;
                    }).filter(Objects::nonNull)
                    .collect(Collectors.toList());
            // ~ 发送账户变更消息
            if (createAccountConfig.isSendMessageFlag() && sendFlag) {
                loanCutMsgManager.sendApiAssetMsgByAccounts(uid, accounts);
            }
            return accounts;
        } catch (Exception e) {
            if (createAccountConfig.isAccountValidateFlag()) {
                logger.warn("账户状态更新异常", e);
            } else {
                throw e;
            }
        }
        return Collections.emptyList();
    }

    /**
     * 更新API账户逾期状态
     *
     * @param uid
     * @param clsLoans
     * @return
     */
    public void updateApiAccountOverDueStatusAndSendMessage(String uid, List<ClsLoan> clsLoans) {
        updateApiAccountOverDueStatus(uid, clsLoans, true);
    }

    private String calculateMaxExceedStatus(List<ClsLoan> clsLoans) {
        Optional<ClsLoan> optional = clsLoans.stream()
                .filter(item -> StringUtils.isNotEmpty(item.getOverDueStage()))
                .max(Comparator.comparing(ClsLoan::getOverDueStage));
        String maxExceedStatus = "";
        if (optional.isPresent()) {
            maxExceedStatus = optional.get().getOverDueStage();
        }
        return maxExceedStatus;
    }
}
