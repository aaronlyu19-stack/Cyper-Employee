package cn.caijiajia.channelcore.service.bo.card;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xun.wang
 * @description CardSigningInBo
 * @date 2020/7/17 10:51 上午
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardSigningInBo {

    private String userId;
    private String requestNo;

    private String cardNo;
    private String seqNo;
    private String verifyCode;

    private String channel;
    /**
     * 外部订单号
     */
    private String  thirdOrderNo;
    /**
     * 还款流水号
     */
    private String  repaySerial;

    private String loanLifeToken;
}
