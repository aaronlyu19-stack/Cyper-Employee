package cn.caijiajia.loancore.loancorebatch.context;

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
 * 代偿上下文
 *
 * @author zfl
 * @date 2024/9/29 16:30
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CompensateContext {

    private String uid;

    private String billNo;

    /**
     * 记账日
     */
    private LocalDate bizDate;

    /**
     * 借据
     */
    private LoanDO loanDO;

    /**
     * 分期
     */
    private List<TermDO> termDOList;

    /**
     * 订单序列对象
     */
    private LedgerSeqDO ledgerSeqDO;

    /**
     * 子借据
     */
    private List<SubLoanDO> subLoanDos;

    /**
     * 子期供
     */
    private Map<String, List<SubTermDO>> subTemMap;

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
}
