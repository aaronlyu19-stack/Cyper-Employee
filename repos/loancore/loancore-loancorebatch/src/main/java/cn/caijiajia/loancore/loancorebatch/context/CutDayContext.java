package cn.caijiajia.loancore.loancorebatch.context;

import cn.caijiajia.loancore.component.bo.cutday.CutDayConfig;
import cn.caijiajia.loancore.dal.dao.domain.*;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 日切上下文
 *
 * @author zfl
 * @date 2024/9/29 16:30
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CutDayContext {

    /**
     * 机构
     */
    private String org;

    private Boolean isPayOff;

    private String uid;

    private Long id;

    /**
     * 记账日
     */
    private LocalDate bizDate;

    /**
     * 借据
     */
    private LoanDO loanDO;
    /**
     * 借据扩展信息
     */
    private LoanExtDO loanExtDO;

    /**
     * 分期
     */
    private List<TermDO> termDOList;

    /**
     * 订单序列对象
     */
    private Map<String, LedgerSeqDO> currentLedgerSeqMap;

    /**
     * 日切相关配置
     */
    private CutDayConfig cutDayConfig;

    /**
     * 账务码配置
     */
    private Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap;

    /**
     * 账务码
     */
    private List<LoanCodeDO> loanCodeDOS;

    /**
     * 借据变更记录
     */
    private List<LoanLogDO> loanLogDOs;

    /**
     * 分期变更记录
     */
    private List<TermLogDO> termLogDOS;

    /**
     * 分期扩展表
     */
    private List<TermExtLogDO> termExtLogDOList;

    /**
     * 子借据
     */
    private List<LoanDO> subLoanDos;

    /**
     * 子借据扩展表
     */
    private Map<String,LoanExtDO> subLoanExtDos;


    /**
     * 子期供
     */
    private Map<String, List<TermDO>> subTemMap;

    /**
     * 子借据变更记录
     */
    private List<SubLoanLogDO> subLoanLogDOS;

    /**
     * 子分期变更记录
     */
    private List<SubTermLogDO> subTermLogDOS;

    private List<TermExtDO> termExtDOList;

    /**
     * 添加账务码
     *
     * @param loanCodeDOS 账务码
     */
    public void addLoanCodeDOList(List<LoanCodeDO> loanCodeDOS) {
        if (CollectionUtils.isEmpty(loanCodeDOS)) {
            return;
        }
        if (CollectionUtils.isEmpty(this.loanCodeDOS)) {
            this.loanCodeDOS = loanCodeDOS;
        } else {
            this.loanCodeDOS.addAll(loanCodeDOS);
        }
    }

    /**
     * 添加借据变更记录
     *
     * @param loanLogDOs 借据变更记录
     */
    public void addLoanLogDOList(List<LoanLogDO> loanLogDOs) {
        if (CollectionUtils.isEmpty(loanLogDOs)) {
            return;
        }
        if (CollectionUtils.isEmpty(this.loanLogDOs)) {
            this.loanLogDOs = loanLogDOs;
        } else {
            this.loanLogDOs.addAll(loanLogDOs);
        }
    }

    /**
     * 添加借据变更记录
     *
     * @param loanLogDO 借据变更记录
     */
    public void addLoanLogDO(LoanLogDO loanLogDO) {
        if (Objects.isNull(loanLogDO)) {
            return;
        }
        if (CollectionUtils.isEmpty(this.loanLogDOs)) {
            this.loanLogDOs = Lists.newArrayList();
        }
        this.loanLogDOs.add(loanLogDO);
    }

    /**
     * 添加分期变更记录
     * @param termLogDOS 分期变更记录
     */
    public void addTermLogDOList(List<TermLogDO> termLogDOS) {
        if (CollectionUtils.isEmpty(termLogDOS)) {
            return;
        }
        if (CollectionUtils.isEmpty(this.termLogDOS)) {
            this.termLogDOS = termLogDOS;
        } else {
            this.termLogDOS.addAll(termLogDOS);
        }
    }

    /**
     * 添加子借据变更记录
     *
     * @param subLoanLogDOS 子借据变更记录
     */
    public void addSubLoanLogDOList(List<SubLoanLogDO> subLoanLogDOS) {
        if (CollectionUtils.isEmpty(subLoanLogDOS)) {
            return;
        }
        if (CollectionUtils.isEmpty(this.subLoanLogDOS)) {
            this.subLoanLogDOS = subLoanLogDOS;
        } else {
            this.subLoanLogDOS.addAll(subLoanLogDOS);
        }
    }

    /**
     * 添加子分期变更记录
     * @param subTermLogDOS 子分期变更记录
     */
    public void addSubTermLogDOList(List<SubTermLogDO> subTermLogDOS) {
        if (CollectionUtils.isEmpty(subTermLogDOS)) {
            return;
        }
        if (CollectionUtils.isEmpty(this.subTermLogDOS)) {
            this.subTermLogDOS = subTermLogDOS;
        } else {
            this.subTermLogDOS.addAll(subTermLogDOS);
        }
    }


    /**
     * 是否结清
     * @return 是否结清
     */
    public boolean isPayOff(){
        return Objects.nonNull(this.isPayOff) && this.isPayOff;
    }
}
