package cn.caijiajia.payment.bo.baofoo;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by qmac on 18/4/13.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SignContractNoQueryBo {

    /**
     * 商户号
     */
    private String uid;
    /**
     * 银行卡号
     */
    private String cardNo;
    /**
     * 渠道
     */
    private ThirdPartyChannel thirdPartyChannel;
    /**
     * 状态
     */
    private TransResultStatus status;
}
