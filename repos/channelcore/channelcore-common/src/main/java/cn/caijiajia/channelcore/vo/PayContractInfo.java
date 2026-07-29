package cn.caijiajia.channelcore.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * @Author: Xia Yu
 * @Description: 协议渠道信息
 * @Date:Create: in 2025/5/29 19:09
 */
@Setter
@Getter
public class PayContractInfo {
    /**
     * 协议号
     *
     */
    private String contractNo;
    /**
     * 支付渠道
     *
     */
    private String payChannel;
}
