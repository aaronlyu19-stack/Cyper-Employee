package cn.caijiajia.channelcore.enums;

import cn.caijiajia.channelcore.constants.SystemConstant;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <strong>渠道系统常量</strong>
 *
 * @author wangtaotao
 */
@Getter
@AllArgsConstructor
public enum SystemChannel {

    /**
     * 58同城渠道常量
     */
    TCKJ(SystemConstant.TCKJ_ROUTENAME, "/api_tckj/*"),
    /**
     * 甜橙分期渠道常量
     */
    TCFQ(SystemConstant.TCFQ_ROUTENAME, "/api_tcfq/*"),
    /**
     * 360数科智信
     */
    SKZX(SystemConstant.SKZX_ROUTENAME, "/api_skzx/*"),
    /**
     * 爱奇艺小芽贷
     */
    AQY(SystemConstant.AQY_ROUTENAME, "/api_aqy/*"),
    /**
     * 分期乐
     */
    FQL(SystemConstant.FQL_ROUTENAME, "/api_fql/*"),
    /**
     * 融担VIVO
     */
    RD_VIVO(SystemConstant.RD_VIVO_ROUTENAME, "/api_zhx_vivo/*"),
    ;

    private final String channel;
    private final String urlPattern;

    public static String[] getChannelUrlPatterns() {
        return Arrays.stream(SystemChannel.values()).map(SystemChannel::getUrlPattern).distinct().toArray(String[]::new);
    }

    public static boolean contain(String channel) {
        return Arrays.stream(SystemChannel.values())
                .anyMatch(systemChannel -> systemChannel.getChannel().equals(channel)) || ParamConfigChannel.contain(channel);
    }

    public static List<String> allChannels() {
        final List<String> channels = Arrays.stream(SystemChannel.values())
                .map(SystemChannel::getChannel)
                .collect(Collectors.toList());
        channels.addAll(ParamConfigChannel.allChannels());
        return channels;
    }
}
