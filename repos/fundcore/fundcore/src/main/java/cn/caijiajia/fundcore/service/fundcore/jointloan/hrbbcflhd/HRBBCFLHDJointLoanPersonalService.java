package cn.caijiajia.fundcore.service.fundcore.jointloan.hrbbcflhd;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.jointloan.SubLoanRepayTrialBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.jointloan.IJointLoanTradePersonalService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Hrbbcflhd联合贷款个性化流程
 *
 * @author huchen
 * @date 2025/09/11
 */
@Component
@Slf4j
public class HRBBCFLHDJointLoanPersonalService implements IJointLoanTradePersonalService {
    @Override
    public void doJointLoanLendAfter(ProcessContext processContext) {
    }

    /**
     * 哈银联合贷联贷还款成功后 组装一个repayTrialResp
     *
     * @param processContext 进程上下文
     */
    @Override
    public void doJointLoanRepaySuccessAfter(ProcessContext processContext) {
        RepayTransBo repayTransBo = (RepayTransBo) processContext.getRequestParam();
        RepayResult repayResult = repayTransBo.getRepayResult();
        RepayTrialResp repayTrialResp = buildRepayTrialResp(repayResult, repayTransBo.getRepayTrialResp(), repayTransBo);
        repayTransBo.setRepayTrialResp(repayTrialResp);
    }

    /**
     * 构建子试算结果
     * @param repayResult   资方联合贷还款查询返回
     * @param repayTrialResp  资方联合贷还款查询返回
     * @param repayTransBo  还款交易信息
     * @return 子试算结果
     */
    private RepayTrialResp buildRepayTrialResp(RepayResult repayResult, RepayTrialResp repayTrialResp, RepayTransBo repayTransBo) {
        List<SubLoanRepayTrialBo> jointLoanSubLoanRepayTrialList = getJointLoanSubLoanRepayTrialList(repayResult);
        BigDecimal trialAmount = jointLoanSubLoanRepayTrialList.stream().map(SubLoanRepayTrialBo::getTrialAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        if (repayTrialResp != null) {
            repayTrialResp.setJointLoanSubLoanRepayTrialList(jointLoanSubLoanRepayTrialList);
            //  TrialAmount为空时，设置
            if (repayTrialResp.getTrialAmount() == null) {
                repayTrialResp.setTrialAmount(trialAmount);
            }
            return repayTrialResp;
        }
        // 使用子试算结果汇总
        repayTrialResp = RepayTrialResp.builder()
                .status(StatusEnum.SUCCESS)
                .loanNo(repayTransBo.getLoanNo())
                .trialAmount(trialAmount)
                .jointLoanSubLoanRepayTrialList(jointLoanSubLoanRepayTrialList).build();
        return repayTrialResp;
    }

    @Override
    public String getBank() {
        return BankEnum.HRBBCFLHD.name();
    }

    /**
     * 获取资方联合贷还款查询返回的分账信息，组装成子试算结果
     * @param repayResult 资方联合贷还款查询返回
     * @return 子试算结果
     */
    private List<SubLoanRepayTrialBo> getJointLoanSubLoanRepayTrialList(RepayResult repayResult) {
        List<SubLoanRepayTrialBo> jointLoanSubLoanRepayTrialList = new ArrayList<>();
        List<RepayResult.SplitInfo> fundJointLoanSplitInfos = repayResult.getFundJointLoanSplitInfos();
        for (RepayResult.SplitInfo fundJointLoanSplitInfo : fundJointLoanSplitInfos) {
            SubLoanRepayTrialBo subLoanRepayTrialBo = SubLoanRepayTrialBo.builder()
                    .subFund(fundJointLoanSplitInfo.getSubFund())
                    .subAssetId(fundJointLoanSplitInfo.getSubAssetId())
                    .subLoanReceiptNo(fundJointLoanSplitInfo.getSubLoanNo())
                    .trialAmount(BigDecimal.valueOf(fundJointLoanSplitInfo.getSplitAmount())).build();
            jointLoanSubLoanRepayTrialList.add(subLoanRepayTrialBo);
        }
        return jointLoanSubLoanRepayTrialList;
    }
}
