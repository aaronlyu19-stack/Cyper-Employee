package cn.caijiajia.loancore.component.processor.lend.context;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.processor.FeeFunctionContext;
import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 放款上下文对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/29
 */
@Setter
@Getter
@ToString
@Accessors(chain = true)
public class LendContext extends FeeFunctionContext {

    /**
     * 当前分期计划列表
     */
    private List<TermWihBigDecimalBO> currentTermList;
    /**
     * 流程备份分期计划列表
     */
    private Map<String, List<TermWihBigDecimalBO>> snapshotTermMap = Maps.newHashMap();

    /**
     * 首期是否按日计息
     */
    private boolean firstCalcInterestByDay;

    /**
     * 借款请求对象
     */
    private LoanBO loan;
    /**
     * 借款账务车间配置
     */
    private LendConfig lendConfig;
    /**
     * 借款事件映射配置
     */
    private Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap;

    /**
     * 回灌放款时间
     */
    private LocalDateTime rechargeWithdrawDate;

}
