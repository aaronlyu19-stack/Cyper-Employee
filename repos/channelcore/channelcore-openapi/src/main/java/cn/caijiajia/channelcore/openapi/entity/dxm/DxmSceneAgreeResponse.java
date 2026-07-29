package cn.caijiajia.channelcore.openapi.entity.dxm;

import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/9/6 14:58
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxmSceneAgreeResponse implements Serializable {
    private static final long serialVersionUID = 4059494898531454533L;
    /**
     * 协议列表对应资方数
     */
    private Integer funderNum;
    /**
     *协议列表
     */
    private List<ProtocolInfo> protocolList;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProtocolInfo implements Serializable {

        private static final long serialVersionUID = -2234399260485337713L;
        /**
         * 协议类型
         */
        private String protocolType;

        /**
         * 协议 id
         */
        private String protocolId;

        /**
         * 协议名称
         */
        private String protocolName;

        /**
         * 是否强制阅读 0-非强制 1-强制
         */
        private Integer isForceRead;

        private Integer order;

    }
}
