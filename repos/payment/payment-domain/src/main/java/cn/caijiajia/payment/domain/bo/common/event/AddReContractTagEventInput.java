package cn.caijiajia.payment.domain.bo.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 协议签约记录重新签约打标
 * 用于解决用户解约导致扣款失败的问题
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddReContractTagEventInput {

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
     * 哪个渠道
     */
    private String thirdPartyChannel;

    /**
     * event 执行时间，延迟多长
     */
    private Integer nextHandleTimeDelayTime;

    /**
     * event id
     */
    private String eventNo;

}
