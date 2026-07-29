package cn.caijiajia.hbloandeal.bo.loan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program: hbloandeal
 * @description: 联合贷 bo
 * @author: chenxinxin
 * @create: 2020-07-09 13:56
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnionLoanReq {
    /**
     * uid
     */
    private String uid;
    /**
     * 借款金额
     */
    private Integer amount;

    /**
     * 期数
     */
    private Integer stage;

    /**
     * 借款流水
     */
    private String loanLifeToken;

    /**
     * 资方
     */
    private String bank;

    /**
     * 借款类型
     */
    private String lendType;

    /**
     * 借款卡id
     */
    private String lendCardId;
}
