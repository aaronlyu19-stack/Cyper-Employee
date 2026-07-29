package cn.caijiajia.payment.domain.bo.userpay;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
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
public class LedgerAccountResultQueryInput {

    /**
     * 代收交易流水号
     */
    private String userPayTransSerial;

    /**
     * 本次分账流水号
     */
    private String ledgerMerchSerial;

    private ThirdPartyChannel thirdPartyChannel;

    private ThirdPartyChannel thirdPartyRealChannel;

    /**
     * 主体类型
     */
    private EntityTypeEnum entityTypeEnum;

}
