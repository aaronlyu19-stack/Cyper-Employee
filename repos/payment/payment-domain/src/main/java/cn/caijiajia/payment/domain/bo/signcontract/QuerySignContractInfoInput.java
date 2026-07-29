package cn.caijiajia.payment.domain.bo.signcontract;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QuerySignContractInfoInput {

    private String uid;

    private String cardNo;

    private String cardId;

    private TransResultStatus transResultStatusEnum;

    private String shareFund;

    /**
     * 渠道编码
     */
    private String thirdPartyChannel;

}
