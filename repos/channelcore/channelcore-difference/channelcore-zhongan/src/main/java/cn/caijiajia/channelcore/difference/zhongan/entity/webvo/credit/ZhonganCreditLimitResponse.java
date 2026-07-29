package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganCreditLimitResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 3686440736796686738L;

    /**授信额度 */
    private BigDecimal creditAmount;

    /**已使用额度 */
    private BigDecimal usedAmount;

    /**已冻结额度 */
    private BigDecimal frozenAmount;

    /**可用额度 */
    private BigDecimal availableAmount;

    /**起借金额 */
    private BigDecimal startLoanAmount;

    /**生效日期 */
    private String effectiveDate;

    /**失效日期 */
    private String expireDate;

    /**状态
     *0-失败
     * 1-有效
     *
     * */
    private Integer status;

    /**最大可借期数 */
    private Integer maxLoanPeriods;

    /**支持的借款期数 */
    private List<Integer> supportPeriods;

}
