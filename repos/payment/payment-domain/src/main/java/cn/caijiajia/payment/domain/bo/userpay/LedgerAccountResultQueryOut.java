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
public class LedgerAccountResultQueryOut {

    /**
     * 分账结果
     */
    private TransResultStatus ledgerResult;

    private String ledgerResultDesc;

}
