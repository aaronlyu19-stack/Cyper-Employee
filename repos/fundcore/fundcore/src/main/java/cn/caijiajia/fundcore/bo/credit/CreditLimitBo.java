package cn.caijiajia.fundcore.bo.credit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author MJC
 * @create 2021/8/23
 * @desc 授信额度 相关属性
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditLimitBo {

    /**
     * 授信额度
     */
    private BigDecimal creditLimit;

    /**
     * 授信可用额度
     */
    private BigDecimal creditAvailableLimit;

    /**
     * 授信到期日
     */
    private String creditEndDate;

}
