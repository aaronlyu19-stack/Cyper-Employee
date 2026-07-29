package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.facade.Response;
import lombok.*;

import java.io.Serializable;

/**
 * @author wuxiaoxing
 * @date 2023/7/28 15:38
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxmResponse implements Serializable, Response {
    private static final long serialVersionUID = -7582676464473518023L;

    /**
     * 度小满分配的机构码
     */
    private String icode;
    /**
     * 对称加密密钥
     */
    private String key;
    /**
     * 对称加密 IV
     */
    private String salt;

    /**
     * 对称加密后的业务数据
     */
    private ResponseData data;

    /**
     * 签名
     */
    private String sign;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResponseData implements Serializable {

        private static final long serialVersionUID = -3247412036506711649L;

        /**
         * 0 表示处理成功，非 0 表
         * 示处理异常
         */
        private String  respCode;

        /**
         * 异常提示信息，成功为
         * “success
         */
        private String respMsg;

        /**
         * 毫秒时间戳
         */
        private String timestamp;

        /**
         * respCode 为成功时必返
         * 回
         */
        private Object bizMsg;

    }
}
