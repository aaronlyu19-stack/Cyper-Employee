package cn.caijiajia.lendengine.verify;

import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.verify.bo.VerifyResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 借款确认校验Service
 *
 * @author 付晓飞
 * @date 2023/6/1 2:11 下午
 */
@Service
public class LendApplyVerifyService {

    /**
     * 定义参见：
     * {@link cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum}
     */
    private final String accountCheckSource = "reduceAccountCheck";
    private final String planCheckSource = "reducePlanCheck";
    @Autowired
    private AccountVerify accountVerify;
    @Autowired
    private CustomerStrategyVerify customerStrategyVerify;

    /**
     * 降额通过校验
     */
    public VerifyResult reduceLendVerify(LendApplyCommitContext context) {
        // 1. 校验是否有降额标识
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyBo.LoanAudit loanAudit = lendApplyBo.fetchLoanAudit();
        boolean b = BizTypeTagCode.hasReduceAble(input.getBizTypeTag());
        if (!b) {
            return VerifyResult.fail("「降额通过」降额标识不存在");
        }
        // 2. 借款金额校验(目标金额 < 原借款金额
        Integer targetLendAmount = loanAudit.getLendAmountAfterReduce();
        Integer lendAmount = BizFlowFieldGetter.applyPrincipal(context.getInput(), context.getLendApplyBo());
        if (targetLendAmount == null) {
            return VerifyResult.fail("「降额通过」降额后的借款金额不存在");
        }
        // 3. 调用Accounts系统进行账号校验
        VerifyResult verifyResult = accountVerify.reduceLendAccountVerify(input.getUid(), lendApplyBo.getAccount().getAccountType(),
                lendApplyBo.getParentBizSerial(), targetLendAmount, lendAmount);
        if (!verifyResult.isPass()) {
            loanAudit.setRejectSource(accountCheckSource);
            return VerifyResult.fail("「降额通过」" + verifyResult.getReason());
        }
        // 4. 调用借款方案校验(金额上下限)
        verifyResult = customerStrategyVerify.lendAmountVerify(context, targetLendAmount);
        if (!verifyResult.isPass()) {
            loanAudit.setRejectSource(planCheckSource);
            return VerifyResult.fail("「降额通过」" + verifyResult.getReason());
        }
        return verifyResult;
    }

}
