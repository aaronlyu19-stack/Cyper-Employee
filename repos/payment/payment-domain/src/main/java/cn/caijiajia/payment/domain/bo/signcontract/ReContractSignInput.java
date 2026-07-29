package cn.caijiajia.payment.domain.bo.signcontract;

import cn.caijiajia.payment.domain.bo.common.decision.input.ReSignContractRouterInput;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

/**
 * 同步签约状态
 *
 * @date 2021-09-29 15:24
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReContractSignInput {

    /**
     * 用户id
     */
    private String uid;

    /**
     * 扣款流水号
     */
    private String userPayBizSerial;

    /**
     * 扣款失败原因
     */
    private String userPayFailMessage;

    /**
     * 协议签约记录id
     */
    private String signContractOrderNo;

    /**
     * 协议号
     */
    private String signContractNo;

    /**
     * 渠道
     */
    private String thirdPartyChannel;

    /**
     * bean copy
     *
     * @return ReSignContractRouterInput
     */
    public ReSignContractRouterInput map2ReSignContractRouterInput() {
        ReSignContractRouterInput reSignContractRouterInput = new ReSignContractRouterInput();
        BeanUtils.copyProperties(this, reSignContractRouterInput);
        return reSignContractRouterInput;
    }
}
