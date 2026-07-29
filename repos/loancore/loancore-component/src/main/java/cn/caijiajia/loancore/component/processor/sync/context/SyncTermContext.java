package cn.caijiajia.loancore.component.processor.sync.context;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.common.TermTagBo;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.bo.sync.SyncTermBO;
import cn.caijiajia.loancore.component.processor.FeeFunctionContext;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

/**
 *
 */
@Setter
@Getter
@ToString
@Accessors(chain = true)
public class SyncTermContext extends FeeFunctionContext {
    /**
     * 订单事件映射配置
     */
    private Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap = Maps.newHashMap();
    /**
     * 账务码配置
     */
    private Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap;
    /**
     * 同步信息
     */
    private SyncTermBO syncTermBO;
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
     * 调整变化结果
     */
    private List<LoanChangeBO> adjustChangeList;
    /**
     * 账务码列表
     */
    private List<LoanCodeDO> loanCodeDOList;

    /**
     * 订单标签列表,by订单分组
     */
    private Map<String, List<TermTagBo>> termTagMap = Maps.newHashMap();


}
