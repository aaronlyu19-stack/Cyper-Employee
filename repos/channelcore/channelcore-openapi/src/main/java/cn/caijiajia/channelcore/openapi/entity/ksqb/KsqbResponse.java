package cn.caijiajia.channelcore.openapi.entity.ksqb;

import cn.caijiajia.channelcore.facade.Response;
import lombok.*;

import java.io.Serializable;

/**
 * 快手响应
 * @author wuxiaoxing
 * @date 2023/7/28 15:38
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KsqbResponse implements Serializable, Response {

    private static final long serialVersionUID = 4528162285482526700L;
    /**
     * 对称加密密钥
     */
    private String key;

    /**
     * 对称加密后的业务数据
     */
    private Object data;

    /**
     * 签名
     */
    private String sign;

}
