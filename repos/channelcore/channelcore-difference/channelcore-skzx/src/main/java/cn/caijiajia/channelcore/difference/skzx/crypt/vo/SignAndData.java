package cn.caijiajia.channelcore.difference.skzx.crypt.vo;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignAndData {
    /**
     * 签名
     */
    private String sign;
    /**
     * 经过加密/压缩处理的(如果启用加密/压缩的话)业务报文
     */
    private String data;

    /**
     * 经过RSA加密的des key
     */
    private String encKey;

}