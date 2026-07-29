package cn.caijiajia.channelcore.difference.didi.entity.webvo.repay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Classname AmountInfo
 * @Description
 * @Date 2021/12/6 10:41
 * @Created by LZB
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmountInfo {
    private int totalAmount;
    private int principal;
    private int interest;
    private int principalPenalty;
    private int interestPenalty;
    private int insuranceFee;
    private int guaranteeConsultFee;
    private int guaranteeFee;
    private int advanceClearFee;
}
