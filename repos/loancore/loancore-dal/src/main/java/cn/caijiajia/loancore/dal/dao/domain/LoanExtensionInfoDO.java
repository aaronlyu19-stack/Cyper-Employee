package cn.caijiajia.loancore.dal.dao.domain;

import lombok.*;

import java.math.BigDecimal;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/3/7 4:11 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoanExtensionInfoDO {
    /**
     * 计提金额精度差值
     */
    private BigDecimal acctingAccuracyAmt;
}
