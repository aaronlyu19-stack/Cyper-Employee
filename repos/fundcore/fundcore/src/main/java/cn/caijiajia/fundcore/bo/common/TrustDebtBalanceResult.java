package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrustDebtBalanceResult implements IBaseResult {

    /**
     * 是否查询成功
     */
    private StatusEnum status;
    /**
     * 返回码
     */
    private String retCode;

    /**
     * 返回描述
     */
    private String retMsg;

    /**
     * 债转余额，单位：分
     */
    private BigDecimal debtBalance;

}
