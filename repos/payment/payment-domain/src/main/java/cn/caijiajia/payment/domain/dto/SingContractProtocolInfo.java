package cn.caijiajia.payment.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 银联挂载协议信息
 * 目前使用场景：
 * 1.苏宁协议支付
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SingContractProtocolInfo {

    /**
     * 银联协议号
     */
    private String protocolNo;

    /**
     * 场景
     */
    private String protocolScene;
}
