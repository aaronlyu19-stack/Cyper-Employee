package cn.caijiajia.channelcore.openapi.entity.xykd;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 小赢快贷响应类
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/13
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Response implements Serializable,cn.caijiajia.channelcore.facade.Response {
    private static final long serialVersionUID = 392484157838948606L;

    /**
     * 时间戳
     */
    @Builder.Default
    private Long timestamp = System.currentTimeMillis() / 1000;
    /**
     * 响应体
     */
    private Content content;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Content implements Serializable {
        private static final long serialVersionUID = 5382688603907485240L;
        /**
         * 错误码
         */
        private Integer errCode;
        /**
         * 错误信息
         */
        private String errStr;
        /**
         * 返回数据
         */
        private Object data;
    }
}
