package cn.caijiajia.payment.domain.bo.account;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.common.enums.CurrencyEnum;
import cn.caijiajia.payment.common.enums.LoanTypeEnum;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryAccountDataInput {

    /**
     * 当前页
     */
    private int currentPage = 1;

    /**
     * 每页数据量
     */
    private int pageSize = 1000;

    /**
     * 账号
     */
    private String accountNo;

    /**
     * 账号类型
     */
    private AccountTypeV2Enum accountType;

    /**
     * 币种
     */
    private CurrencyEnum currency = CurrencyEnum.CNY;

    /**
     * 账户开户行编码
     */
    private String bankType;

    /**
     * 起始日期
     */
    private Date startTime;

    /**
     * 结束日期
     */
    private Date endTime;

    /**
     * 借贷类型
     */
    private LoanTypeEnum loanType;

    /**
     * 单据编号
     */
    private String itemNo;

}
