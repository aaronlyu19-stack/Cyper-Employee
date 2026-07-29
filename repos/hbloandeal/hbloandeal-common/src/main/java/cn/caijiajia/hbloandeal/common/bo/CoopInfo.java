package cn.caijiajia.hbloandeal.common.bo;

import lombok.*;

import java.math.BigDecimal;

/**
 * @author shehong
 * @date 2020-03-11
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CoopInfo {
    //出资方名称
    private String coopName;
    //出资方编码
    private String coopCode;
    //出资方金额
    private BigDecimal coopTotalAmt;
    //是否为信保模式(Y/N)
    private String isCredit;
    //出资比例
    private String coopScale;
}
