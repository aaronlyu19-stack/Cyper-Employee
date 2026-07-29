package cn.caijiajia.channelcore.service.consts;

import cn.caijiajia.channelcore.enums.SystemChannel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

/**
 * <pre>
 * 渠道对应扩展表名映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/23
 */
@Getter
@AllArgsConstructor
public enum ChannelExtend {

    /**
     * 甜橙分期
     */
    TCFQ(SystemChannel.TCFQ.getChannel(), "bus_extend_info_tcfq");

    private final String channel;

    private final String tableName;

    public static Optional<ChannelExtend> valueFrom(String channel) {
        return Arrays.stream(ChannelExtend.values())
                .filter(channelExtend -> channelExtend.getChannel().equals(channel))
                .findFirst();
    }

    public static boolean contain(String channel) {
        return Arrays.stream(ChannelExtend.values())
                .anyMatch(channelExtend -> channelExtend.getChannel().equals(channel));
    }
}
