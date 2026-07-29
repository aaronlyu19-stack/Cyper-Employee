package cn.caijiajia.fundcore.configuration;

import cn.caijiajia.fundcore.enums.FunctionGraySwitchKeyEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * configs service服务类
 * @author 黄士民
 * @date 2025/12/20 10:00
 */
@Service
public class ConfigsService {

    @Autowired
    private Configs configs;

    private static final String USE_BIZ_SERIAL_AS_APPLY_NO = "useBizSerialAsApplyNo";

    /**
     * 是否使用LoanCore的还款计划
     * @param bank 银行
     * @param assetId 资产id
     * @return 是否使用LoanCore的还款计划
     */
    public boolean useLoanCorePlan(String bank, String assetId) {
        Map<String, List<String>> bankAssetidList = configs.getBankAssetidList();
        List<String> loanCoreRepayPlanBanks = bankAssetidList.getOrDefault(FunctionGraySwitchKeyEnum.LOAN_CORE_REPAY_PLAN.getFunName(), new ArrayList<>());
        if (loanCoreRepayPlanBanks.contains(bank)) {
            return true;
        }
        if (StringUtils.isNotBlank(assetId) && loanCoreRepayPlanBanks.contains(assetId)) {
            return true;
        }
        return false;
    }

    /**
     * 获取还款计划源
     * @param bank 银行
     * @param assetId 资产id
     * @return 还款计划源
     */
    public String getRepayPlanSource(String bank, String assetId) {
        Map<String, String> repaySyncConfig = configs.getRepaySyncConfig();
        String source = repaySyncConfig.get(bank);
        if (StringUtils.isBlank(source) && StringUtils.isNotBlank(assetId)) {
            source = repaySyncConfig.get(assetId);
        }
        return source;
    }

    /**
     * 是否使用业务流水号作为申请单号
     * @param bank 银行
     * @param assetId 资产id
     * @return 是否使用业务流水号作为申请单号
     */
    public boolean useBizSerialAsApplyNo(String bank, String assetId) {
        Map<String, List<String>> bankAssetidList = configs.getBankAssetidList();
        List<String> useBizSerialAsApplyNoBanks = bankAssetidList.getOrDefault(USE_BIZ_SERIAL_AS_APPLY_NO, new ArrayList<>());
        if (useBizSerialAsApplyNoBanks.contains(bank)) {
            return true;
        }
        if (StringUtils.isNotBlank(assetId) && useBizSerialAsApplyNoBanks.contains(assetId)) {
            return true;
        }
        return false;
    }

    /**
     * 是否小贷无担保资金包
     * @param assetId 资产id
     * @return 是否小贷无担保资金包
     */
    public boolean xdLoanUnsecuredAsset(String assetId) {
        Map<String, List<String>> bankAssetidList = configs.getBankAssetidList();
        List<String> xdLoanUnsecuredAsset = bankAssetidList.get(BankEnum.FOCUS_LOAN_XD.name());
        return xdLoanUnsecuredAsset.contains(assetId);
    }

    /**
     * 是否需要通过http上传信用合同
     *
     * @param bank
     * @return
     */
    public boolean needUploadCreditContractByHttp(String bank) {
        List<String> needUploadContractByHttp = configs.getBankAssetidList().getOrDefault("needUploadCreditContractByHttp", Collections.emptyList());
        return needUploadContractByHttp.contains(bank);
    }

    /**
     * 判断该资方代偿还款是否走代偿推送交易码
     *
     * @param bankCode 资方编码
     * @return true-走代偿推送, false-走原有逻辑
     */
    public boolean isCompensatoryApplyBank(String bankCode) {
        List<String> isCompensatoryApplyBank = configs.getBankAssetidList().getOrDefault("compensatoryApplyBank", Collections.emptyList());
        return isCompensatoryApplyBank.contains(bankCode);
    }
}
