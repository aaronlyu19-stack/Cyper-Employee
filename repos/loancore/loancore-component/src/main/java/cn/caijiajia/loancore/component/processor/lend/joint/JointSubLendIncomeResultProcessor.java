package cn.caijiajia.loancore.component.processor.lend.joint;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.processor.lend.BaseLendProcessor;
import cn.caijiajia.loancore.component.processor.lend.context.LendIncomeContext;
import cn.caijiajia.loancore.component.service.LendUtilService;
import cn.caijiajia.loancore.config.parameter.bean.JointLoanAssetConfig;
import cn.caijiajia.loancore.config.parameter.bean.JointLoanConfig;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.SubLoanDO;
import cn.caijiajia.loancore.dal.dao.mapper.LoanMapper;
import cn.caijiajia.loancore.dal.dao.mapper.TermMapper;
import cn.caijiajia.loancore.repository.dto.LoanSaveDTO;
import cn.caijiajia.loancore.repository.dto.SubLoanSaveDTO;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/5/14 10:24 AM
 */
@Component
public class JointSubLendIncomeResultProcessor extends BaseLendProcessor<LendIncomeContext> {
    @Autowired
    private LendUtilService lendUtilService;

    @Override
    protected ExecuteStatus doProcess(LendIncomeContext context) {
        SubLoanSaveDTO subloanSaveDTO = transferSubIncomeObj(context);
        context.setSubloanSaveDTO(subloanSaveDTO);
        return ExecuteStatus.CONTINUE;
    }

    private SubLoanSaveDTO transferSubIncomeObj(LendIncomeContext context) {
        // 入账相关对象封装
        LoanSaveDTO loanSaveDTO = lendUtilService.transferIncomeObj(context, context.getNextLedgerSeq());
        SubLoanDO subLoan = transferSubLoan(loanSaveDTO.getLoan(), context.getLendConfig());
        return new SubLoanSaveDTO()
                .setExBizOrderId(loanSaveDTO.getExBizOrderId())
                .setSubLoan(subLoan)
                .setNextLedgerSeq(context.getNextLedgerSeq())
                .setSubLoanLog(LoanMapper.INSTANCE.convertSubLoanLogDO(CollectionUtils.isEmpty(loanSaveDTO.getLoanLog()) ? null : loanSaveDTO.getLoanLog().get(0)))
                .setSubTermList(TermMapper.INSTANCE.convertSubTermDOList(loanSaveDTO.getTermList()))
                .setSubTermLogList(TermMapper.INSTANCE.convertSubTermLogDOList(loanSaveDTO.getTermLogList()))
                .setAccountingCodeList(
                        loanSaveDTO.getAccountingCodeList().stream()
                                .peek(code -> code.setLoanType(LoanTypeEnum.JOINT_LOAN_SUB.name())).collect(Collectors.toList())
                );
    }

    private static SubLoanDO transferSubLoan(LoanDO loan, LendConfig lendConfig) {
        JointLoanConfig jointLoanConfig = lendConfig.getJointLoanConfig();
        JointLoanAssetConfig jointLoanAssetConfig = jointLoanConfig.getJointLoanAssetConfigList().stream()
                .filter(config -> config.getJointLoanAsset().equals(loan.getAssetId()))
                .findFirst().orElseThrow(() -> new RuntimeException("无联合贷资产配置"));
        SubLoanDO subLoan = LoanMapper.INSTANCE.convertSubLoanDO(loan);
        subLoan.setContributionRatio(jointLoanAssetConfig.getContributionRatio());
        subLoan.setBackUp(jointLoanAssetConfig.isBackUp() ? Indicator.Y : Indicator.N);
        return subLoan;
    }
}
