package cn.caijiajia.loancore.component.processor.lend.joint;

import cn.caijiajia.loancore.common.bean.JointSubLoanInfo;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.mapper.LendMapper;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.lend.BaseLendProcessor;
import cn.caijiajia.loancore.component.processor.lend.context.JointLendIncomeContext;
import cn.caijiajia.loancore.component.processor.lend.context.LendIncomeContext;
import cn.caijiajia.loancore.component.service.LendUtilService;
import cn.caijiajia.loancore.config.parameter.bean.JointLoanAssetConfig;
import cn.caijiajia.loancore.dal.dao.domain.LedgerSeqDO;
import cn.caijiajia.loancore.function.enums.processor.lend.JointSubLendIncomeProcessorType;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import cn.caijiajia.loancore.repository.dto.SubLoanSaveDTO;
import com.google.common.collect.Maps;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/5/14 10:24 AM
 */
@Component
public class JointSubLendIncomeProcessor extends BaseLendProcessor<JointLendIncomeContext> {
    @Autowired
    private ProcessorChain processorChain;
    @Autowired
    private LendUtilService lendUtilService;
    @Autowired
    private LedgerManager ledgerManager;

    @Override
    protected ExecuteStatus doProcess(JointLendIncomeContext jointContext) {
        LoanBO loanBO = jointContext.getLoan();
        List<SubLoanSaveDTO> jointSubloanSaveDTOList = loanBO.getJointSubLoanInfoList().stream().map(subLoanInfo -> {
            // 执行联合贷子借据放款入账处理
            LendIncomeContext context = jointLendIncomeProcess(jointContext, subLoanInfo, loanBO);
            return context.getSubloanSaveDTO();
        }).collect(Collectors.toList());
        // 构建主序列号
        LedgerSeqDO ledgerSeq = ledgerManager.getNextLedgerSeq(loanBO.getUid(), loanBO.getBillNo());
        jointContext.setNextLedgerSeq(ledgerSeq);
        jointContext.setJointSubloanSaveDTOList(jointSubloanSaveDTOList);
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 联合贷子借据入账处理
     * @param jointContext 上下文
     * @param subLoanInfo 子借据信息
     * @param loanBO 借据信息
     * @return LendIncomeContext
     */
    private LendIncomeContext jointLendIncomeProcess(JointLendIncomeContext jointContext, JointSubLoanInfo subLoanInfo, LoanBO loanBO) {
        LendConfig lendConfig = jointContext.getLendConfig();
        JointLoanAssetConfig jointLoanAssetConfig = lendConfig.getJointLoanConfig().getJointLoanAssetConfigList().
                stream().filter(config -> config.getJointLoanAsset().equals(subLoanInfo.getSubAssetId())).findFirst().
                orElseThrow(() -> new LoanBizException(ErrorResponseEnum.LEND_JOINT_LOAN_SUB_INFO_ERROR));
        String subBillNo = lendUtilService.generateJointBillNo(jointLoanAssetConfig.getBillNoPreFix());
        LoanBO subLoanBO = LendMapper.INSTANCE.copy(loanBO);
        // 生成子序列号
        LedgerSeqDO ledgerSeq = ledgerManager.getNextLedgerSeq(loanBO.getUid(), subBillNo);
        subLoanBO.setBillNo(subBillNo);
        subLoanBO.setAssetId(subLoanInfo.getSubAssetId());
        subLoanBO.setWithdrawAmt(subLoanInfo.getPrincipal());
        LendIncomeContext context = new LendIncomeContext();
        context.setOrg(jointContext.getOrg());
        context.setBusinessDate(jointContext.getBusinessDate());
        context.setLoan(subLoanBO);
        LendConfig jointSubLoanConfig = new LendConfig();
        BeanUtils.copyProperties(lendConfig, jointSubLoanConfig);
        jointSubLoanConfig.setGuaranteeFeeTangent(jointLoanAssetConfig.getJointLoanFundCostIntRate());
        context.setLendConfig(jointSubLoanConfig);
        context.setNextLedgerSeq(ledgerSeq);
        context.setLoanEventMappingConfigMap(jointContext.getLoanEventMappingConfigMap());
        processorChain.doProcess(context, JointSubLendIncomeProcessorType.getProcessorList());
        return context;
    }

}
