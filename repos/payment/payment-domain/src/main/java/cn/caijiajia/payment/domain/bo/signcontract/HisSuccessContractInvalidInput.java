package cn.caijiajia.payment.domain.bo.signcontract;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 历史成功签约记录失效
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HisSuccessContractInvalidInput {

    /**
     * 用户id
     */
    private String uid;

    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 渠道编码
     */
    private String thirdPartyChannel;

    /**
     * 触发本次异步事件的协议签约记录id
     */
    private String currentSignContractOrderNo;

}
