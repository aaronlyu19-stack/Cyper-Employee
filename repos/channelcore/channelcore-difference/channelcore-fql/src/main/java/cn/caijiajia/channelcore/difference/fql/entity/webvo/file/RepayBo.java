package cn.caijiajia.channelcore.difference.fql.entity.webvo.file;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayBo {

    //内部借款订单号
    private String orderNo;

    //内部还款流水号
    private String innerRepaySerial;

    //还款时间
    private String repayTime;

    //订单还款总金额
    private Integer orderAmount;

    // 还款明细
    private List<StageInfo> stageInfoList;

    //还款类型
    private String repayType;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StageInfo {

        //分期数
        private String installmentNo;

        //分期金额
        private Integer amount;
    }

}
