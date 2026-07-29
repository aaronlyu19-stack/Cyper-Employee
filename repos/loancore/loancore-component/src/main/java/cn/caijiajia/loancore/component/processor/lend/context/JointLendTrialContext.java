package cn.caijiajia.loancore.component.processor.lend.context;

import cn.caijiajia.loancore.common.bean.JointSubLoanTrial;
import cn.caijiajia.loancore.common.resp.LendTrialResp;
import cn.caijiajia.loancore.common.resp.TermTrial;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * <pre>
 * 联合贷产品放款试算上下文对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/29
 */
@Setter
@Getter
@ToString
@Accessors(chain = true)
public class JointLendTrialContext extends LendContext {
    /**
     * 借款请求对象
     */
    private LoanBO loan;
    /**
     * 借款账务车间配置
     */
    private LendConfig lendConfig;

    /**
     * 联合贷借据拆分
     */
    private List<JointSubLoanTrial> subLoanTrials;

    /**
     * 联合贷主借据计划
     */
    private List<TermTrial> mainTermList;


    /**
     * 结果对象
     */
    private LendTrialResp result;
}
