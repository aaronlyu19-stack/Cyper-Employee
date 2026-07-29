package cn.caijiajia.loancore.component.bo.repay;

import cn.caijiajia.loancore.common.type.TermComponentType;
import lombok.*;

import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/9/26 3:06 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TermIncomeResultBO {


    private String billNo;

    private String termId;

    Map<TermComponentType, Integer> incomeMap;

    /**
     *
     * @return 总入账金额
     */
    public int getIncomeRepayAmt() {
        return incomeMap.values().stream().mapToInt(e -> e).sum();
    }



}
