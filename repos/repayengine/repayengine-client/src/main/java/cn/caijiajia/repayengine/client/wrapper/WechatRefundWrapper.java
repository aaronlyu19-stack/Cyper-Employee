package cn.caijiajia.repayengine.client.wrapper;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WechatRefundWrapper {

    private String originBizSerial;

    private String bizSerial;

    private String reason;

    private String amount;

    /**
     * 退款交易明细: List<TransDetailBo>
     */
    private String transDetail;
}
