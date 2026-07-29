package cn.caijiajia.payment.domain.bo.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 历史成功签约记录失效
 * 用于解决同卡同渠道无用SUCCESS协议签约记录积压问题
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HisSuccessSignContractInvalidEventInput {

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
