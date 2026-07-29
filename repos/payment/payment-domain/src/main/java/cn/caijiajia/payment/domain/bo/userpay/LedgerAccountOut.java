package cn.caijiajia.payment.domain.bo.userpay;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LedgerAccountOut {

    /**
     * 分账结果
     */
    private TransResultStatus ledgerResult;

    /**
     * 分账结果描述
     */
    private String ledgerResultDesc;

    /**
     * 代收交易trans_serial
     */
    private String userPayTransSerial;

    /**
     * 分账流水号
     */
    private String ledgerMerchSerial;

}
