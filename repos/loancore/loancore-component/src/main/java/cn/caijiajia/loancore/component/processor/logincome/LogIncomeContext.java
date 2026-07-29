package cn.caijiajia.loancore.component.processor.logincome;

import cn.caijiajia.loancore.common.dto.LoanLogDTO;
import cn.caijiajia.loancore.common.dto.TermExtLogDTO;
import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.processor.FeeFunctionContext;
import cn.caijiajia.loancore.dal.dao.domain.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * 数禾账务Log入账上下文
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
public class LogIncomeContext extends FeeFunctionContext {

    /**
     * 数禾借据号
     */
    private String shBillNo;

    /**
     * 借据号
     */
    private String billNo;

    /**
     * 变更流水号
     */
    private String adjustId;

    /**
     * 外部用户uid
     */
    private String shUid;

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 借据变更流水
     */
    private LoanLogDTO loanLog;

    /**
     * 分期变更流水
     */
    private List<TermLogDTO> termLog;

    /**
     * 分期扩展信息变更流水
     */
    private List<TermExtLogDTO> termExtLog;

    /**
     * 账务码事件映射配置
     */
    private Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap;

    /**
     * 账务码配置列表
     */
    private Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap;

    /**
     * 账务事件
     */
    private LoanEventEnum loanEventEnum;

    /**
     * 借款业务对象
     */
    private LoanBO loanBO;

    /**
     * 变更明细
     */
    private LoanChangeBO loanChangeBO;

    /**
     * 账务码
     */
    private List<LoanCodeDO> loanCodeDOS;

    /**
     * 借据配置
     */
    private LendConfig lendConfig;

    /**
     * 当前借据对象
     */
    private LoanDO preLoanDO;

    /**
     * 当前借据对象
     */
    private LoanExtDO loanExtDO;

    /**
     * 当前分期对象列表
     */
    private List<TermDO> preTermDOList;

    /**
     * 当前分期扩展对象列表
     */
    private List<TermExtDO> preTermExtDOList;

    /**
     * 当前账务流水对象
     */
    private LedgerSeqDO preLedgerSeqDO;

    /**
     * 当前分期计划对象列表
     */
    List<TermBO> termBoList;

    /**
     * 借据变更记录
     */
    private List<LoanLogDO> loanLogDOs;

    /**
     * 分期变更记录
     */
    private List<TermLogDO> termLogDOs;

    /**
     * 分期扩展表
     */
    private List<TermExtLogDO> termExtLogDOList;

    /**
     * extraInfo
     */
    private String extraInfo;

    /**
     * 各分期还款场景映射（key: termId, value: RepaySceneEnum）
     */
    private Map<String, RepaySceneEnum> repaySceneMap;

    /**
     * 打标前借据标签
     */
    private LoanTagDO preLoanTagDO;

    /**
     * 打标前分期标签列表
     */
    private List<TermTagDO> preTermTagDOList;
}

