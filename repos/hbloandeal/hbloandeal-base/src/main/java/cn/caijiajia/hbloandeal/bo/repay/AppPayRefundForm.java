package cn.caijiajia.hbloandeal.bo.repay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AppPayRefundForm {

    private String originBizSerial;

    private String bizSerial;

    private String reason;

    private String amount;

    /**
     * 退款交易明细: List<TransDetailBo>
     */
    private String transDetail;
}
