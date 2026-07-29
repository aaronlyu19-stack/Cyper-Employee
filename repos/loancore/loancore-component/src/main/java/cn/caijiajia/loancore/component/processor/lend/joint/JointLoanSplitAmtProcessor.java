package cn.caijiajia.loancore.component.processor.lend.joint;

import cn.caijiajia.loancore.common.bean.JointSubLoanTrial;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.processor.lend.BaseLendProcessor;
import cn.caijiajia.loancore.component.processor.lend.context.JointLendTrialContext;
import cn.caijiajia.loancore.component.service.LendUtilService;
import cn.caijiajia.loancore.config.parameter.bean.JointLoanAssetConfig;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc:联合贷金额拆分
 *
 * @author 1+7
 * @date 2025/5/9 2:10 PM
 */
@Component
public class JointLoanSplitAmtProcessor extends BaseLendProcessor<JointLendTrialContext> {
    @Override
    protected ExecuteStatus doProcess(JointLendTrialContext jointContext) {
        LoanBO loanBO = jointContext.getLoan();
        LendConfig lendConfig = jointContext.getLendConfig();
        // 配置校验
        checkConfig(lendConfig);
        // 拆分各出资方信息
        List<JointSubLoanTrial> trials = splitJointSubLoans(lendConfig, loanBO);
        jointContext.setSubLoanTrials(trials);
        return ExecuteStatus.CONTINUE;
    }

    private static List<JointSubLoanTrial> splitJointSubLoans(LendConfig lendConfig, LoanBO loanBO) {
        // 拆分各出资方金额
        Map<String, Integer> jointLoanAssetMap = LendUtilService.splitJointAmt(lendConfig.getJointLoanConfig()
                .getJointLoanAssetConfigList(), loanBO.getWithdrawAmt());
        return lendConfig.getJointLoanConfig().getJointLoanAssetConfigList().stream()
                .map(config -> JointSubLoanTrial.builder()
                        .contributionRatio(config.getContributionRatio())
                        .subAssetId(config.getJointLoanAsset())
                        .principal(jointLoanAssetMap.get(config.getJointLoanAsset()))
                        .backUp(config.isBackUp())
                        .build()).collect(Collectors.toList());
    }

    private static void checkConfig(LendConfig lendConfig) {
        ExceptionUtils.checkArgumentWithExtraMsg(lendConfig.getJointLoanConfig() != null &&
                        lendConfig.getJointLoanConfig().isJointLoan() &&
                        CollectionUtils.isNotEmpty(lendConfig.getJointLoanConfig().getJointLoanAssetConfigList()),
                ErrorResponseEnum.LEND_JOINT_LOAN_CONFIG_ERROR);
        BigDecimal bigDecimal = BigDecimal.ZERO;
        for (JointLoanAssetConfig config : lendConfig.getJointLoanConfig().getJointLoanAssetConfigList()) {
            bigDecimal = bigDecimal.add(config.getContributionRatio());
        }
        ExceptionUtils.checkArgument(bigDecimal.compareTo(BigDecimal.ONE) == 0, ErrorResponseEnum.LEND_JOINT_LOAN_CONFIG_ERROR);
    }
}
