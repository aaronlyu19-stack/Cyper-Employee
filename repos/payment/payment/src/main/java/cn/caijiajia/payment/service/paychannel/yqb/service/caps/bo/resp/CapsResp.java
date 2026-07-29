package cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.resp;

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
public class CapsResp {
    /**
     * 正文json格式，用AES算法加密
     */
    private String content;
    /**
     * 返回正文散列，正文(明文)的摘要，用于检验Content完整性，不用于签名认证（身份的签名认证需要放在Content内对应字段）
     */
    private String token;
    /**
     * 散列算法，可选 SHA-1、SHA-256默认采用SHA-1
     */
    private String hashFunc;
    /**
     * 服务码
     */
    private String serviceCode;
    /**
     * 平安付CAPS系统返回码，仅是通讯返回码，非业务返回码，000000 仅代表通讯成功，详见5.9应答码说明和6全局应答码说明
     */
    private String code;
    /**
     * 状态描述，CAPS响应信息，详见6全局应答码说明
     */
    private String memo;
}
