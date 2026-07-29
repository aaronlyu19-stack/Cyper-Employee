package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Created by huangshimin on 2021-10-24.
 */
@Slf4j
@Service
public class BaseDbService {

    @Autowired
    private Configs configs;

    @Autowired
    private BankInfoConfigs bankInfoConfigs;

    @Value("${spring.application.name}")
    private String applicationName;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    private final static String COMMON_DB_SWITCH = "commonDbSwitch";
    private static final String FUNDCORE_HEAVY_KEY = "heavy";
    private static final String FUNDCORE_LIGHT_KEY = "lgt";


    public String getBank() {
        return DbKeyThreadlocalStore.getBankThreadLocal();
    }

    /**
     * 判断当前资方是否使用公共库
     * 优先读取数据源路由配置 fundcore_public_db_conf，再兼容读取 commonDbSwitch
     * 任一命中即返回true，防止漏配导致公共库查询缺少资方过滤条件
     */
    public Boolean getCommonSwitch() {
        List<String> allFunds = getAllCommonDBFunds();
        return !CollectionUtils.isEmpty(allFunds) && allFunds.contains(getBank());
    }

    /**
     * 初始化订单表
     *
     * @return
     */
    public Function<StageOrderExample, StageOrderExample.Criteria> initStageOrderExampleCriteria() {
        if (getCommonSwitch()) {
            return stageOrderExample -> stageOrderExample.createCriteria().andFundEqualTo(getBank());
        }
        return StageOrderExample::createCriteria;
    }

    /**
     * 初始化分期表
     *
     * @return
     */
    public Function<StagePlanExample, StagePlanExample.Criteria> initStagePlanExampleCriteria() {
        if (getCommonSwitch()) {
            return stagePlanExample -> stagePlanExample.createCriteria().andFundEqualTo(getBank());
        }
        return StagePlanExample::createCriteria;
    }

    /**
     * 初始化授信表
     *
     * @return
     */
    public Function<CreditInfoExample, CreditInfoExample.Criteria> initCreditInfoExampleCriteria() {
        if (getCommonSwitch()) {
            return creditInfoExample -> creditInfoExample.createCriteria().andChannelEqualTo(getBank());
        }
        return CreditInfoExample::createCriteria;
    }

    /**
     * 初始化授信快照表
     *
     * @return
     */
    public Function<CreditInfoSnapshotExample, CreditInfoSnapshotExample.Criteria> initCreditInfoSnapshotExampleCriteria() {
        return creditInfoExample -> creditInfoExample.createCriteria().andChannelEqualTo(getBank());
    }

    public Function<CreditInfoExample, CreditInfoExample.Criteria> initCreditInfoExampleCriteria(CreditInfoCondition creditInfoCondition) {
        return creditInfoExample -> {
            CreditInfoExample.Criteria criteria = creditInfoExample.createCriteria().andChannelEqualTo(getBank());
            // 额度共享组灰度配置
            if (standardGrayChecker.support(StandardBusinessTypeEnum.CREDIT_INFO.name(), creditInfoCondition.getBank(), creditInfoCondition.getUid(), creditInfoCondition.getAssetId())) {
                String assetIdParam = StringUtils.isBlank(creditInfoCondition.getAssetId()) ? creditInfoCondition.getBank() : creditInfoCondition.getAssetId();
                String shareGroupParam = StringUtils.isBlank(creditInfoCondition.getShareGroup()) ? standardGrayChecker.queryShareGroup(creditInfoCondition.getBank(), assetIdParam) : creditInfoCondition.getShareGroup();
                Optional.ofNullable(shareGroupParam).ifPresent(criteria::andShareGroupEqualTo);
            }
            return criteria;
        };
    }

    public Function<CreditInfoExample, CreditInfoExample.Criteria> initCreditInfoExampleCriteriaByParam(String uid, String bank, String assetId, String shareGroup) {
        return creditInfoExample -> {
            CreditInfoExample.Criteria criteria = creditInfoExample.createCriteria().andChannelEqualTo(getBank());
            // 额度共享组灰度配置
            if (standardGrayChecker.support(StandardBusinessTypeEnum.CREDIT_INFO.name(), bank, uid, assetId)) {
                String assetIdParam = StringUtils.isBlank(assetId) ? bank : assetId;
                String shareGroupParam = StringUtils.isBlank(shareGroup) ? standardGrayChecker.queryShareGroup(bank, assetIdParam) : shareGroup;
                Optional.ofNullable(shareGroupParam).ifPresent(criteria::andShareGroupEqualTo);
            }
            return criteria;
        };
    }

    /**
     * 初始化交易日志记录信息表
     *
     * @return
     */
    public Function<TransLogExample, TransLogExample.Criteria> initTransLogExampleCriteria() {
        if (getCommonSwitch()) {
            return transLogExample -> transLogExample.createCriteria().andBankEqualTo(getBank());
        }
        return TransLogExample::createCriteria;
    }

    /**
     * 初始化人行建模记录表
     *
     * @return
     */
    public Function<CreditPortraitExample, CreditPortraitExample.Criteria> initCreditPortraitExampleCriteria() {
        if (getCommonSwitch()) {
            return creditPortraitExample -> creditPortraitExample.createCriteria().andBankEqualTo(getBank());
        }
        return CreditPortraitExample::createCriteria;
    }

    /**
     * 初始化借款前信息记录表
     *
     * @return
     */
    public Function<PreLendInfoExample, PreLendInfoExample.Criteria> initPreLendInfoExampleCriteria() {
        if (getCommonSwitch()) {
            return preLendInfoExample -> preLendInfoExample.createCriteria().andFundEqualTo(getBank());
        }
        return PreLendInfoExample::createCriteria;
    }

    /**
     * 初始化绑卡记录表
     *
     * @return
     */
    public Function<ValidationLogExample, ValidationLogExample.Criteria> initValidationLogExampleCriteria() {
        if (getCommonSwitch()) {
            return validationLogExample -> validationLogExample.createCriteria().andFundEqualTo(getBank());
        }
        return ValidationLogExample::createCriteria;
    }

    /**
     * 初始化入账信息记录表
     *
     * @return
     */
    public Function<LoanIncomeInfoLogExample, LoanIncomeInfoLogExample.Criteria> initLoanIncomeInfoLogExampleCriteria() {
        if (getCommonSwitch()) {
            return loanIncomeInfoLogExample -> loanIncomeInfoLogExample.createCriteria().andBankEqualTo(getBank());
        }
        return LoanIncomeInfoLogExample::createCriteria;
    }

    /**
     * 初始化还款详情信息记录表
     *
     * @return
     */
    public Function<RepayDetailLogExample, RepayDetailLogExample.Criteria> initRepayDetailLogExampleCriteria() {
        if (getCommonSwitch()) {
            return repayDetailLogExample -> repayDetailLogExample.createCriteria().andFundEqualTo(getBank());
        }
        return RepayDetailLogExample::createCriteria;
    }

    /**
     * 初始化超放订单信息记录表
     *
     * @return
     */
    public Function<UltraOrderFixLogExample, UltraOrderFixLogExample.Criteria> initUltraOrderFixLogExampleCriteria() {
        if (getCommonSwitch()) {
            return ultraOrderFixLogExample -> ultraOrderFixLogExample.createCriteria().andBankEqualTo(getBank());
        }
        return UltraOrderFixLogExample::createCriteria;
    }

    /**
     * 初始化结清证明申请表
     *
     * @return
     */
    public Function<SettleCertExample, SettleCertExample.Criteria> initSettleCertExampleCriteria() {
        if (getCommonSwitch()) {
            return settleCertExample -> settleCertExample.createCriteria().andFundEqualTo(getBank());
        }
        return SettleCertExample::createCriteria;
    }

    /**
     * 初始化操作记录表
     *
     * @return
     */
    public Function<OperationLogExample, OperationLogExample.Criteria> initOperationLogExampleCriteria() {
        if (getCommonSwitch()) {
            return operationLogExample -> operationLogExample.createCriteria().andFundEqualTo(getBank());
        }
        return OperationLogExample::createCriteria;
    }

    /**
     * 初始化提额信息记录表
     *
     * @return
     */
    public Function<PromoteLimitLogExample, PromoteLimitLogExample.Criteria> initPromoteLimitLogExampleCriteria() {
        if (getCommonSwitch()) {
            return promoteLimitLogExample -> promoteLimitLogExample.createCriteria().andBankEqualTo(getBank());
        }
        return PromoteLimitLogExample::createCriteria;
    }

    /**
     * 初始化协议对账信息记录表
     *
     * @return
     */
    public Function<ReconContractDiffInfoExample, ReconContractDiffInfoExample.Criteria> initReconContractDiffInfoExampleCriteria() {
        if (getCommonSwitch()) {
            return reconContractDiffInfoExample -> reconContractDiffInfoExample.createCriteria().andFundEqualTo(getBank());
        }
        return ReconContractDiffInfoExample::createCriteria;
    }

    /**
     * 初始化job批量操作记录表
     *
     * @return
     */
    public Function<BatchJobStatusExample, BatchJobStatusExample.Criteria> initBatchJobStatusExampleCriteria() {
        if (getCommonSwitch()) {
            return batchJobStatusExample -> batchJobStatusExample.createCriteria().andFundEqualTo(getBank());
        }
        return BatchJobStatusExample::createCriteria;
    }

    /**
     * 初始化账户信息变更表
     *
     * @return
     */
    public Function<AccountChangeLogExample, AccountChangeLogExample.Criteria> initAccountChangeLogExampleCriteria() {
        if (getCommonSwitch()) {
            return accountChangeLogExample -> accountChangeLogExample.createCriteria().andFundEqualTo(getBank());
        }
        return AccountChangeLogExample::createCriteria;
    }

    /**
     * 初始化证件有效期记录表
     *
     * @return
     */
    public Function<CertValidLogExample, CertValidLogExample.Criteria> initCertValidLogExampleCriteria() {
//        if (getCommonSwitch()) {
//            return certValidLogExample -> certValidLogExample.createCriteria().andChannelEqualTo(getBank());
//        }
        return CertValidLogExample::createCriteria;
    }

    /**
     * 构造资金扣款记录表查询条件
     * @return 获取公参查询条件
     */
    public Function<FundDeductionRecordExample, FundDeductionRecordExample.Criteria> initFundDeductionRecordExampleCriteria() {
        if (getCommonSwitch()) {
            return fundDeductionRecordExample -> fundDeductionRecordExample.createCriteria().andFundEqualTo(getBank());
        }
        return FundDeductionRecordExample::createCriteria;
    }

    /**
     * 获取所有公共库资方（优先 fundcore_public_db_conf，兼容 commonDbSwitch）
     */
    public List<String> getAllCommonDBFunds() {
        Set<String> commonDBFunds = new HashSet<>();
        Map<String, List<String>> fundcorePublicDBConfig = bankInfoConfigs.getFundcorePublicDBConfig();
        // 优先：数据源路由配置 fundcore_public_db_conf
        List<String> heavyList = fundcorePublicDBConfig.get(FUNDCORE_HEAVY_KEY);
        if (!CollectionUtils.isEmpty(heavyList)) {
            commonDBFunds.addAll(heavyList);
        }
        List<String> lgtList = fundcorePublicDBConfig.get(FUNDCORE_LIGHT_KEY);
        if (!CollectionUtils.isEmpty(lgtList)) {
            commonDBFunds.addAll(lgtList);
        }

        // 兼容：commonDbSwitch
        List<String> switchFunds = configs.getBankAssetidList().get(COMMON_DB_SWITCH);
        if (!CollectionUtils.isEmpty(switchFunds)) {
            commonDBFunds.addAll(switchFunds);
        }

        return commonDBFunds.isEmpty() ? null : new ArrayList<>(commonDBFunds);
    }

    /**
     * 获取当前应用下公共库资方
     *
     * @return
     */
    public List<String> getCurrentApplicationCommonDBBanks() {
        List<String> commonDBFunds = getAllCommonDBFunds();
        if (CollectionUtils.isEmpty(commonDBFunds)) {
            return null;
        }

        // 当前应用下的资方
        List<String> bankLists = bankInfoConfigs.getSupportBankConfig().get(applicationName);
        if (CollectionUtils.isEmpty(bankLists)) {
            return null;
        }

        // 当前应用下的公共库资方
        return bankLists.stream().filter(commonDBFunds::contains).collect(Collectors.toList());
    }

    public boolean isCurrentAppCommonDBFunds() {
        List<String> currentApplicationCommonDBBanks = getCurrentApplicationCommonDBBanks();
        if (CollectionUtils.isEmpty(currentApplicationCommonDBBanks)) {
            return false;
        }
        return currentApplicationCommonDBBanks.stream().anyMatch(bank -> bank.equals(getBank()));
    }

}
