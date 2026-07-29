package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.facade.Request;
import lombok.*;

import java.io.Serializable;

/**
 * @author wuxiaoxing
 * @date 2023/7/28 15:32
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxmRequest implements Serializable, Request {
    private static final long serialVersionUID = 7840356803027489335L;

    /**
     * 请求数据
     */
    private RequestData data;

    /**
     * 请求
     */
    private String bizType;

    @Builder.Default
    private String alg = "0";

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RequestData implements Serializable {
        private static final long serialVersionUID = -1715925562984986820L;
        /**
         * 流水号
         */
        private String reqSn;
        /**
         * 时间戳
         */
        private String timestamp;
        /**
         * 业务数据
         */
        private Object bizMsg;
    }

}
