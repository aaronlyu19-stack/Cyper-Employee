package cn.caijiajia.channelcore.difference.fql.entity.webvo.contract;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 10:13
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlSignResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 4938000564926492294L;
    private Integer signState;

    /**
     * 协议列表
     */
   private List<Item> protocolUrlList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Item {

        /**
         * 协议名称
         */
        private String protocolName;

        /**
         * 协议url地址
         */
        private String protocolUrl;

    }

}
