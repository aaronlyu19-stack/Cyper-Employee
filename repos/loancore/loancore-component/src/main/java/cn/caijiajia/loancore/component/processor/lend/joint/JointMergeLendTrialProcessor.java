package cn.caijiajia.loancore.component.processor.lend.joint;

import cn.caijiajia.loancore.common.bean.JointSubLoanTrial;
import cn.caijiajia.loancore.common.resp.JointSubTermTrial;
import cn.caijiajia.loancore.common.resp.TermTrial;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.manager.LoanCheckManager;
import cn.caijiajia.loancore.component.mapper.LendMapper;
import cn.caijiajia.loancore.component.processor.lend.BaseLendProcessor;
import cn.caijiajia.loancore.component.processor.lend.context.JointLendTrialContext;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/5/9 4:34 PM
 */
@Component
public class JointMergeLendTrialProcessor  extends BaseLendProcessor<JointLendTrialContext> {

    @Autowired
    private LoanCheckManager checkManager;
    @Override
    protected ExecuteStatus doProcess(JointLendTrialContext jointContext) {
        List<TermTrial> termList = mergeJointLoanTerm(jointContext.getSubLoanTrials());
        jointContext.setMainTermList(termList);
        checkManager.checkJointTrialTermList(termList,jointContext.getSubLoanTrials());
        return ExecuteStatus.CONTINUE;
    }

    private List<TermTrial> mergeJointLoanTerm(List<JointSubLoanTrial> subLoanTrials) {
        Map<Integer, TermTrial> termMap = Maps.newHashMap();
        for (JointSubLoanTrial subLoanTrial : subLoanTrials) {
            List<JointSubTermTrial> jointSubTermTrials = subLoanTrial.getJointSubTermTrials();
            for (JointSubTermTrial subTermTrial : jointSubTermTrials) {
                if (termMap.containsKey(subTermTrial.getTermNo())) {
                    TermTrial termTrial = termMap.get(subTermTrial.getTermNo());
                    mergeSubTermTrialAmt(termTrial, subTermTrial);
                } else {
                    TermTrial termTrial = LendMapper.INSTANCE.covertTermTrial(subTermTrial);
                    termMap.put(subTermTrial.getTermNo(), termTrial);
                }
            }
        }
        return new ArrayList<>(termMap.values());
    }

    private void mergeSubTermTrialAmt(TermTrial termTrial, JointSubTermTrial subTermTrial) {
        termTrial.setOriginalTotalAmount(IntegerUtil.sum(termTrial.getOriginalTotalAmount(), subTermTrial.getOriginalTotalAmount()));
        termTrial.setOriginalPrincipal(IntegerUtil.sum(termTrial.getOriginalPrincipal(), subTermTrial.getOriginalPrincipal()));
        termTrial.setOriginalInterest(IntegerUtil.sum(termTrial.getOriginalInterest(), subTermTrial.getOriginalInterest()));
        termTrial.setOriginalGuaranteeFee(IntegerUtil.sum(termTrial.getOriginalGuaranteeFee(), subTermTrial.getOriginalGuaranteeFee()));
        termTrial.setTotalAmount(IntegerUtil.sum(termTrial.getTotalAmount(), subTermTrial.getTotalAmount()));
        termTrial.setPrincipal(IntegerUtil.sum(termTrial.getPrincipal(), subTermTrial.getPrincipal()));
        termTrial.setInterest(IntegerUtil.sum(termTrial.getInterest(), subTermTrial.getInterest()));
        termTrial.setGuaranteeFee(IntegerUtil.sum(termTrial.getGuaranteeFee(), subTermTrial.getGuaranteeFee()));
        termTrial.setCouponInterest(IntegerUtil.sum(termTrial.getCouponInterest(), subTermTrial.getCouponInterest()));
        termTrial.setCouponGuaranteeFee(IntegerUtil.sum(termTrial.getCouponGuaranteeFee(), subTermTrial.getCouponGuaranteeFee()));
        termTrial.setAdjustPrincipal(IntegerUtil.sum(termTrial.getAdjustPrincipal(), subTermTrial.getAdjustPrincipal()));
        termTrial.setAdjustInterest(IntegerUtil.sum(termTrial.getAdjustInterest(), subTermTrial.getAdjustInterest()));
        termTrial.setAdjustGuaranteeFee(IntegerUtil.sum(termTrial.getAdjustGuaranteeFee(), subTermTrial.getAdjustGuaranteeFee()));
    }
}
