package cn.caijiajia.payment.common.req;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class AppPayRefundReq {

    private String bizCode;

    @NotBlank
    private String originBizSerial;

    @NotBlank
    private String bizSerial;

    private String reason;

    @NotBlank
    private String amount;

    /**
     * 退款交易明细: List<TransDetailBo>
     */
    private String transDetail;

    private String transactionChannelSource;

}
