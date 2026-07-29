package cn.caijiajia.payment.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2019/10/23 15:47
 * @Description:
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class FetchPayChannelResp {

    List<PayChannel> payChannels;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PayChannel {

        private String channelCode;

        private String channelName;

        @Builder.Default
        private boolean enabled = true;

        @Builder.Default
        private boolean supportContract = false;

        public PayChannel(String channelCode, String channelName) {
            this(channelCode, channelName, true, false);
        }
    }
}
