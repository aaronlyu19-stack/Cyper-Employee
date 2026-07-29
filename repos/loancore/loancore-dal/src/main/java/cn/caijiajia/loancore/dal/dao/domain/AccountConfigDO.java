package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * <pre>
 * 信贷账户配置表对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/2
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class AccountConfigDO extends BaseDO {

    private String accountId;
    private String accountName;
    private Integer loanPrincipalLimit;
    private BigDecimal loanIntRateUpperLimit;
    private BigDecimal loanIntRateLowerLimit;
    private Integer loanYearLimit;
    private Integer loanTermLimit;
}
