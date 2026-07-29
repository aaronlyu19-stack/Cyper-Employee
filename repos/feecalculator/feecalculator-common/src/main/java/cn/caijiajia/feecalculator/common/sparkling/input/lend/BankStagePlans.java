/**
  * Copyright 2021 bejson.com 
  */
package cn.caijiajia.feecalculator.common.sparkling.input.lend;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Auto-generated: 2021-05-27 16:13:39
 *
 * @author bejson.com (i@bejson.com)
 * @website http://www.bejson.com/java2pojo/
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BankStagePlans {
    /**
     * 本金
     */
    private Integer principal;

    /**
     * 利息
     */
    private Integer interest;

    /**
     * 保费
     */
    private Integer warrantyFee;

    /**
     * 分期
     */
    private Integer stageNo;

    /**
     * 还款日
     */
    private Date repaymentDate;
}