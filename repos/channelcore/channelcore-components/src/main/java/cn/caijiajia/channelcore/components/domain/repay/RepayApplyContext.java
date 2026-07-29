package cn.caijiajia.channelcore.components.domain.repay;


import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * <pre>
 * 业务流上下文对象
 * </pre>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayApplyContext {

    /**
     * 还款试算信息
     */
    private RepayTrialBo repayTrialBo;

    /**
     * 还款申请信息
     */
    private RepayApplyBo repayApplyBo;

    /**
     * 还款结果信息
     */
    private RepayResultBo repayResultBo;


    private ChannelConfigBo configBo;

    /**
     * 初始化流程参数
     *
     * @param repayApplyBo
     */
    public void init(RepayApplyBo repayApplyBo) {
        setRepayApplyBo(repayApplyBo);
    }

    /**
     * 填充流程过程中参数-试算信息
     *
     * @param repayTrialBo
     */
    public void fullParamRepayTrialBo(RepayTrialBo repayTrialBo) {
        setRepayTrialBo(repayTrialBo);
    }

    /**
     * 填充流程过程中参数
     *
     * @param repayResultBo-还款结果信息
     */
    public void fullParamRepayResultBo(RepayResultBo repayResultBo) {
        setRepayResultBo(repayResultBo);
    }

}
