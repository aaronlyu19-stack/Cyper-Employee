package cn.caijiajia.loancore.component.processor.tag.context;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.TagKind;
import cn.caijiajia.loancore.common.type.TagType;
import cn.caijiajia.loancore.component.bo.common.*;
import cn.caijiajia.loancore.component.bo.cutday.CompensateConfig;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayConfig;
import cn.caijiajia.loancore.component.bo.tag.AssetTaggingBo;
import cn.caijiajia.loancore.component.processor.FeeFunctionContext;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 标签处理上下文
 */
@Setter
@Getter
@ToString
@Accessors(chain = true)
public class TagContext extends FeeFunctionContext {

    private String bizSerial;

    /**
     * 标记时间
     */
    private LocalDateTime tagTime;

    private LoanEventEnum loanEvent;

    /**
     * 标记类型
     */
    private TagKind tagKind;

    /**
     * 标记类型
     */
    private TagType tagType;

    /**
     * 打标对象
     */
    private AssetTaggingBo assetTaggingBo;
    /**
     * 原始订单信息
     */
    private LoanBO loan;
    /**
     * 原始分期信息  by TermId 分组
     */
    private Map<String, TermBO> termMap = Maps.newHashMap();
    /**
     * 原始订单标签信息
     */
    private LoanTagBo loanTagBo;
    /**
     * 原始分期标签信息 by TermId 分组
     */
    private Map<String, TermTagBo> termTagMap = Maps.newHashMap();
    /**
     * 当前分期信息  by TermId 分组
     */
    private Map<String, TermBO> currentTermMap = Maps.newHashMap();
    /**
     * 当前订单标签信息
     */
    private LoanTagBo currentLoanTagBo;
    /**
     * 当前分期标签信息 by TermId 分组
     */
    private Map<String, TermTagBo> currentTermTagMap = Maps.newHashMap();

    /**
     * 流程备份分期计划列表,by节点分组
     */
    private Map<String, List<TermBO>> snapshotTermMap = Maps.newHashMap();

    /**
     * 代偿配置
     */
    private CompensateConfig compensateConfig;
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
     * 打标结果
     */
    private LoanChangeBO loanChangeBO;
    /**
     * 订单交易流水列表,by OrderId分组
     */
    private Map<String, List<OrderBO>> orderMap = Maps.newHashMap();
    /**
     * 账务吗列表
     */
    private List<LoanCodeDO> loanCodeDOS = Lists.newArrayList();
    /**
     * 账务码配置
     */
    private Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = Maps.newHashMap();

    /**
     * 设置原始分期信息
     * @param termBOS termBOS
     */
    public void setTermMap(List<TermBO> termBOS){
        if(CollectionUtils.isEmpty(termBOS)){
            return;
        }
        termMap = termBOS.stream().collect(Collectors.toMap(TermBO::getTermId, Function.identity()));
    }

    /**
     * 设置原始分期标签信息
     * @param termBOS termBOS
     */
    public void setTermTagMap(List<TermTagBo> termBOS){
        if(CollectionUtils.isEmpty(termBOS)){
            return;
        }
        termTagMap = termBOS.stream().collect(Collectors.toMap(TermTagBo::getTermId, Function.identity()));
    }

}
