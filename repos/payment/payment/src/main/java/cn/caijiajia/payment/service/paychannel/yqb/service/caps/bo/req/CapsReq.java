package cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CapsReq {
    /**
     * 业务字段的json格式，详见5.5。用AES算法加密详见：8安全机制
     */
    private String content;
    /**
     * 请求正文(content明文)的摘要，用于检验content完整性，不用于业务签名认证（身份的签名认证需要放在content内对应的业务字段）
     */
    private String token;
    /**
     * 散列算法
     */
    private String hashFunc;
    /**
     * 服务码
     */
    private String serviceCode;
    /**
     * 系统ID
     */
    private String systemId;
}
