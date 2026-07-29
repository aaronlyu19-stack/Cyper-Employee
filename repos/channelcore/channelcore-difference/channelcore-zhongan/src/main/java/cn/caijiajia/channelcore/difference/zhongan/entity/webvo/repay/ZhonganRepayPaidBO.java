package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganRepayPaidBO {
    private static final long serialVersionUID = 1253228126009563628L;

    //已还本金
    private int principal;

    //已还利息
    private int fee;

    //已还服务费
    private int warryFee;

    //已还罚息
    private int interest;

}
