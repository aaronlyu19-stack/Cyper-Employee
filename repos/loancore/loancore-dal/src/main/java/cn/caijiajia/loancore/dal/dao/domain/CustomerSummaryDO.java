package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.OverDueStage;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 客户统计表
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/5
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CustomerSummaryDO extends BaseDO {
    private String uid;
    private String customerNo;
    private OverDueStage overdueStage;
    private OverDueStage hstMaxOverdueStage;
    private Integer overdueDays;
    private Integer hstMaxOverdueDays;
    private Integer loanPrincipal;
}
