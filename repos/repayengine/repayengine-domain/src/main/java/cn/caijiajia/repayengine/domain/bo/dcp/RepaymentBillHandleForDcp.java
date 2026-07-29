package cn.caijiajia.repayengine.domain.bo.dcp;

import cn.caijiajia.repayengine.common.vo.DeductDetailInfo;
import cn.caijiajia.repayengine.domain.bo.strategy.RepayStrategyOutputBo;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

/**
 * 用于DCP流程处理的RepaymentBill领域对象
 *
 * @author liMingLiang
 * @date 2020/10/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaymentBillHandleForDcp {

    private String repaymentBillNo;
    /**
     * 还款单元数据编号，按照还款模式策略拆分出来的还款单，该编号相同。
     */
    private String repaymentBillBaseNo;
    /**
     * 还款单顺序号，默认0，按照还款模式拆单后递增
     */
    private Integer repaymentBillSeqNo;

    /**
     * feeCalculator 试算结果拆分的原子化可入账信息，not null
     */
    private RepayTrialPlanListComponent repayTrialPlanListComponent;

    /**
     * 若需要合并 RepaymentBill 时，仍然保留未合并时的试算结果，不需要合并扣款时，此项为 null
     */
    private List<RepayTrialPlanListComponent> repayTrialPlanListComponentList;

    /**
     * 还款模式策略执行阶段标识，
     * null - 未执行
     * false - 执行中
     * true - 执行完成
     */
    private Boolean repayStrategyFinished;


    /**
     * 还款模式策略结果，过程中数据，即repayStrategyFinished 为false时才可能会有值
     */
    private List<RepayStrategyOutputBo> strategyRespBoList;

    @Deprecated
    private IncomeTrialHandleBo incomeTrialHandleBo;

    private String incomeNotifyBizSerial;


    /**
     * 线下还款时使用，指定银行流水匹配的扣款信息，AO传入
     */
    private List<DeductDetailInfo> deductDetailInfoList;

    /**
     * 获取未合并时的 RepayTrialPlanListComponentList
     */
    public List<RepayTrialPlanListComponent> fetchUnmergeRepayTrialPlanListComponentList() {
        if (CollectionUtils.isEmpty(repayTrialPlanListComponentList)) {
            return Lists.newArrayList(repayTrialPlanListComponent);
        }
        return repayTrialPlanListComponentList;
    }
}
