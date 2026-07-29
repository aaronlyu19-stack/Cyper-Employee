package cn.caijiajia.hbloandeal.bo.legacy;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditAmountInfoVoV2 {

    private Integer availableAmount;

    private Integer totalAmount;

    private List<CreditAmountInfoVo.FunctionInfo> functionInfoList;
    /**
     * 我的额度页 v2
     */
    private List<List<CreditAmountInfoVo.AmountInfo>> amountInfoList;
    /**
     * 额度详情页
     */
    private List<CreditAmountInfoVo.AmountDetail> amountDetailList;

    private String respTip;
}
