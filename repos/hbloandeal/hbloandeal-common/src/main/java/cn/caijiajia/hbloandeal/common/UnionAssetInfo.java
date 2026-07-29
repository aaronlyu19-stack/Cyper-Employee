package cn.caijiajia.hbloandeal.common;

import cn.caijiajia.hbloandeal.common.bo.CoopInfo;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author shehong
 * @date 2020-03-11
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UnionAssetInfo {

    private String transSerial;

    private List<CoopInfo> coopInfo;

    private String merchSerial;

    //保险方名称
    private String insuName;

    private String bindCardNo;

    private String result;

    private String stageOrderStatus;
    //每期保费
    private BigDecimal insuFee;

    //每期保险利率
    private BigDecimal insuFeeRate;

    //放款产品
    private String lendFundCode;

    //保险区间
    private Integer insuTerm;
    //保险金额
    private BigDecimal insureAmt;

}

