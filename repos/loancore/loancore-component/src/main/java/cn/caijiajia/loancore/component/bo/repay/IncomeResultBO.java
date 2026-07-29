package cn.caijiajia.loancore.component.bo.repay;

import lombok.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/9/26 3:10 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IncomeResultBO {

    /**
     * 入账后剩余金额
     */
    private int leftRepayAmt;

    /**
     * 分期各成分入账结果
     */
    private List<TermIncomeResultBO> termIncomeResultBOS;

    public Map<String, List<TermIncomeResultBO>> getIncomeResultMap() {
        return termIncomeResultBOS.stream().collect(Collectors.groupingBy(TermIncomeResultBO::getBillNo));
    }

    /**
     * 总入账金额
     */
    public int getIncomeRepayAmt() {
        return termIncomeResultBOS.stream().mapToInt(e-> e.getIncomeMap().values().stream().mapToInt(e1 -> e1).sum()).sum();
    }
}
