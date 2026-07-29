package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganRepayBO {
    private static final long serialVersionUID = 1253228126009563628L;

    //内部借款订单号
    private String orderNo;

    //内部还款流水号
    private String innerRepaySerial;

    //还款时间
    private String repayTime;

    //订单还款总金额
    private BigDecimal orderAmount;


    //已还本金
    private BigDecimal orderPrincipal;

    //已还利息
    private BigDecimal orderFee;

    //已还服务费
    private BigDecimal orderWarryFee;

    //已还罚息
    private BigDecimal orderInterest;

    // 还款明细
    private List<String> stageInfoList;

}
