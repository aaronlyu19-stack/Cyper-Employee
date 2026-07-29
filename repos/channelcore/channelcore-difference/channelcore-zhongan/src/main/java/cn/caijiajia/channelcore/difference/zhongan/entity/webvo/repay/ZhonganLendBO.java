package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganLendBO {
    private static final long serialVersionUID = 1253228126009563628L;

    //内部借款订单号
    private String orderNo;

    //总期数
    private Integer stage;

    //借款金额
    private BigDecimal lendAmount;

    private String channel;

    private String batchNo;

}
