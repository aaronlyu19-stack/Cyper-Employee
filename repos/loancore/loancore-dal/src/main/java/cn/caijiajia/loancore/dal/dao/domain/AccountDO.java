package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.AccountStatus;
import cn.caijiajia.loancore.common.type.OverDueStage;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDate;

/**
 * <pre>
 * 信贷账户表对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/2
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class AccountDO extends BaseDO {

    private String uid;
    private String customerNo;
    private String accountId;
    private String accountNo;
    private AccountStatus accountStatus;
    private LocalDate openDate;
    private LocalDate expireDate;
    private LocalDate frozenDate;
    private LocalDate unfrozenDate;
    private LocalDate cancellationDate;
    private OverDueStage overdueStage;
    private OverDueStage hstMaxOverdueStage;
    private Integer overdueDays;
    private Integer hstMaxOverdueDays;
    private Integer stmtDay;
    private Integer pmtDay;
    private Integer defaultTerm;
    private Integer loanPrincipal;
}
