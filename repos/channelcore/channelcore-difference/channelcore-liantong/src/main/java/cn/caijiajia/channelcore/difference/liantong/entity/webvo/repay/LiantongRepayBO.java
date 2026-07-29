package cn.caijiajia.channelcore.difference.liantong.entity.webvo.repay;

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
public class LiantongRepayBO {
    private static final long serialVersionUID = 1253228126009563628L;

    //内部借款订单号
    private String orderNo;

    //内部还款流水号
    private String innerRepaySerial;

    //还款时间
    private String repayTime;

    //订单还款总金额
    private BigDecimal orderAmount;

    // 还款明细
    private List<StageInfo> stageInfoList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StageInfo{

        //分期数
        private String installmentNo;

        //分期金额
        private BigDecimal amount;

    }

}
