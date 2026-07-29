package cn.caijiajia.loancore.component.processor.repay.context;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import cn.caijiajia.loancore.component.bo.common.*;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayConfig;
import cn.caijiajia.loancore.component.bo.repay.SubRepayBO;
import cn.caijiajia.loancore.component.processor.FeeFunctionContext;
import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 还款上下文对象基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/29
 */
@Setter
@Getter
@ToString
@Accessors(chain = true)
public class RepayContext extends FeeFunctionContext {

    /**
     * 原始订单信息,按订单分组
     */
    private Map<String, LoanBO> loanMap  = Maps.newHashMap();
    /**
     * 原始分期信息,按订单分组
     */
    private Map<String, List<TermBO>> termMap = Maps.newHashMap();
    /**
     * 当前分期计划列表,by订单分组
     */
    private Map<String, List<TermBO>> currentTermMap = Maps.newHashMap();

    /**
     * 订单标签列表,by订单分组
     */
    private Map<String, LoanTagBo> loanTagBoMap = Maps.newHashMap();

    /**
     * 订单标签列表,by订单分组
     */
    private Map<String, List<TermTagBo>> termTagMap = Maps.newHashMap();

    /**
     * 流程备份分期计划列表,by节点分组
     */
    private Map<String, Map<String, List<TermBO>>> snapshotTermMap = Maps.newHashMap();
    /**
     * 还款配置,by订单分组
     */
    private Map<String, RepayConfig> repayConfigMap = Maps.newHashMap();
    /**
     * 借款配置,by订单分组
     */
    private Map<String, LendConfig> lendConfigMap = Maps.newHashMap();
    /**
     * 订单事件映射配置
     */
    private Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap = Maps.newHashMap();
    /**
     * 还款业务对象
     */
    private RepayBO repayBO;
    /**
     * 还款调账结果
     */
    private List<LoanChangeBO> repayAdjustResult;
    /**
     * 金额分配最终结果，按扣款流水号分组
     */
    private Map<String, List<LoanChangeBO>> repayIncomeResult;
    /**
     * 订单交易流水列表,by OrderId分组
     */
    private Map<String, List<OrderBO>> orderMap = Maps.newHashMap();

    /**
     * 借据按业务类型分组
     */
    private Map<LoanTypeEnum, List<String>> billMapByLoanType;

    /**
     * 子借据还款对象
     */
    private SubRepayBO subRepayBO = new SubRepayBO();

}
