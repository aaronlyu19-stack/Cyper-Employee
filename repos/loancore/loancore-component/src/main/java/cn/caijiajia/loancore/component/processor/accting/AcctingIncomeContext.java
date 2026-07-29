package cn.caijiajia.loancore.component.processor.accting;

import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.cutday.CutDayResult;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.processor.FeeFunctionContext;
import cn.caijiajia.loancore.dal.dao.domain.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 计提上下文
* @description: AcctingIncomeContext
* @author: zfl
* @create: 2026-01-03 10:39
**/
@Getter
@Setter
public class AcctingIncomeContext extends FeeFunctionContext {


    @ApiModelProperty("记账日")
    private String bizSerial;

    @ApiModelProperty("使用天数")
    private int usedDays;

    @ApiModelProperty("计提金额")
    private int changeAcctingAmt;

    @ApiModelProperty("计提调整金额")
    private Integer adjustUnAcctingAmt;

    @ApiModelProperty("当期")
    private TermDO thisTerm;
    @ApiModelProperty("当期扩展信息")
    private TermExtDO thisTermExt;

    @ApiModelProperty("借据")
    @NotNull
    private LoanDO loanDO;

    @ApiModelProperty("借据变更信息")
    @NotNull
    private LoanChangeBO loanChangeBO;

    @ApiModelProperty("分期")
    @NotBlank
    private List<TermDO> termDOList;

    @ApiModelProperty("分期扩展表")
    private List<TermExtDO> termExtDOList;

    @ApiModelProperty("订单序列对象")
    private Map<String, LedgerSeqDO> currentLedgerSeqMap;

    @ApiModelProperty("借据扩展信息")
    private LoanExtDO loanExtDO;

    @ApiModelProperty("账务码配置")
    private Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap;

    @ApiModelProperty("事件账务码映射")
    private LoanEventMappingConfig loanEventMappingConfig;

    @ApiModelProperty("日切响应值")
    private CutDayResult cutDayResult;

    /**
     * 账务码
     */
    @ApiModelProperty("账务码")
    private List<LoanCodeDO> loanCodeDOS;
  
}
