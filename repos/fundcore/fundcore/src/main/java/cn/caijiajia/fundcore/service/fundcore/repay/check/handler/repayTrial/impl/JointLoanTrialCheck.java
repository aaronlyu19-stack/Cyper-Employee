package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayTrial.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductRepayTrialCheckModule;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.jointloan.SubLoanRepayTrialBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayTrial.IRepayTrialCheck;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.hutool.core.collection.CollectionUtil;
import org.apache.commons.lang.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

import static cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum.FUND_JOINT_LOAN;

/**
 * 联合贷试算检查服务类，用于检查联合贷试算相关数据的正确性
 * 实现了 IRepayTrialCheck 接口，在联合贷还款试算场景下进行数据校验。
 *
 * @author 黄士民
 * @date 2025/6/1 12:53
 */
@Service
public class JointLoanTrialCheck implements IRepayTrialCheck {

    @Autowired
    private JointLoanService jointLoanService;
    /**
     * 执行联合贷还款试算检查逻辑。
     * 主要检查联合贷子借据试算金额是否合法，以及子借据试算金额总和是否等于总借据试算金额。
     *
     * @param repayTransBo                    还款交易业务对象，包含还款相关的基础信息。
     * @param fundDeductRepayTrialCheckModule 资金扣款还款试算检查模块配置对象。
     */
    @Override
    public void repayCheck(RepayTransBo repayTransBo, FundDeductRepayTrialCheckModule fundDeductRepayTrialCheckModule) {
        // 如果不是联合贷业务，直接返回，不进行后续检查
        // 资方联合贷不校验子借据信息
        if (!BooleanUtils.isTrue(repayTransBo.getJointLoan()) || jointLoanService.isOtherJointLoan(repayTransBo.getBank(),
                repayTransBo.getUid(), repayTransBo.getAssetId())) {
            return;
        }

        // 从还款交易业务对象中获取还款试算响应对象
        RepayTrialResp repayTrialResp = repayTransBo.getRepayTrialResp();

        // 获取联合贷子借据试算列表
        List<SubLoanRepayTrialBo> jointLoanSubLoanRepayTrialList = repayTrialResp.getJointLoanSubLoanRepayTrialList();
        // 如果联合贷子借据试算列表为空，抛出服务端异常
        if (CollectionUtil.isEmpty(jointLoanSubLoanRepayTrialList)) {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, "-联合贷试算子借据为空");
        }

        // 初始化子借据试算总金额为 0
        BigDecimal subLoanTrialTotalAmount = BigDecimal.ZERO;
        for (SubLoanRepayTrialBo subLoanRepayTrialBo : jointLoanSubLoanRepayTrialList) {
            // 如果子借据试算金额为空，抛出客户端异常
            if (subLoanRepayTrialBo.getTrialAmount() == null) {
                throw new CjjClientException(ErrorResponse.NOT_SUPPORTED_CODE, "-联合贷试算子借据试算金额为空");
            }
            // 累加子借据试算金额到总金额
            subLoanTrialTotalAmount = subLoanTrialTotalAmount.add(subLoanRepayTrialBo.getTrialAmount());
        }

        // 比较子借据试算总金额与总借据试算金额是否相等
        if (subLoanTrialTotalAmount.compareTo(repayTrialResp.getTrialAmount()) != 0) {
            throw new CjjClientException(ErrorResponse.NOT_SUPPORTED_CODE, "-联合贷试算子借据试算金额不等于总借据试算金额");
        }

    }

    @Override
    public RepayTrialSceneType scene() {
        return RepayTrialSceneType.JOINT_LOAN_TRIAL_AMOUNT;
    }
}