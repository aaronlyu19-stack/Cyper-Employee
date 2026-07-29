package cn.caijiajia.loancore.dal.dao.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author zfl
 * @date 2025/4/10 15:52
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LoanReportDo extends BaseDO{
    /**
     * 主借据编号
     */
    private String billNo;
    /**
     * 客户唯一标识
     */
    private String uid;
}
