package cn.caijiajia.payment.common.resp;

/**
 * @author GengZhuozhuo
 * @date 2020-02-09
 */
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class QueryChannelContractStatusResp implements ILogExtend {

    private List<ChannelSignContractStatus> channelSignContractStatusList;

    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @Data
    public static class ChannelSignContractStatus {

        /**
         * 渠道code
         */
        private String channel;

        /**
         * 验证状态 true:已签约，false：未签约
         */
        private boolean status;

    }

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> logExtendParams = Maps.newHashMap();

        int channelSignContractStatusListSize = 0;
        StringBuilder sb = new StringBuilder();
        if (!CollectionUtils.isEmpty(channelSignContractStatusList)) {
            channelSignContractStatusListSize = channelSignContractStatusList.size();

            channelSignContractStatusList.forEach(channelStatus -> {
                sb.append(channelStatus.getChannel());
                sb.append("-");
                sb.append(channelStatus.isStatus());
                sb.append(",");
            });

            sb.deleteCharAt(sb.lastIndexOf(","));
        }
        logExtendParams.put("channelSignContractStatusListSize", channelSignContractStatusListSize);
        logExtendParams.put("allChannelStatusMapping", sb.toString());

        return logExtendParams;
    }
}
