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
public enum ParamConfigChannel {

    /**
     * 洋钱罐
     */
    YQG(SystemConstant.YQG_ROUTENAME, "/api_yqg/*"),
    /**
     * 小赢
     */
    XYKD(SystemConstant.XYKD_ROUTENAME, "/openapi/XYKD/*"),

    /**
     * 度小满
     */
    DXM(SystemConstant.DXM_ROUTENAME, "/openapi/DXM/*"),
    /**
     * 快手
     */
    KSQB(SystemConstant.KSQB_ROUTENAME, "/openapi/KSQB/*"),
    /**
     * 快手P24
     */
    KSJQ(SystemConstant.KSJQ_ROUTENAME, "/openapi/KSJQ/*"),

    /**
     * 马上消金
     */
    MSXJ(SystemConstant.MSXJ_ROUTENAME, "/openapi/MSXJ/*"),

    /**
     * OPPO
     */
    HTJR(SystemConstant.HTJR_ROUTENAME, "/openapi/HTJR/*"),

    /**
     * HELLO
     */
    HELLO(SystemConstant.HELLO_ROUTENAME, "/openapi/HELLO/*"),
    /**
     * 乐享借
     */
    LXJ(SystemConstant.LXJ_ROUTENAME, "/openapi/LXJ/*"),
    /**
     * 你我贷
     */
    NWD(SystemConstant.NWD_ROUTENAME, "/openapi/NWD/*"),
    ;

    private final String channel;
    private final String urlPattern;

    public static String[] getChannelUrlPatterns() {
        return Arrays.stream(ParamConfigChannel.values()).map(ParamConfigChannel::getUrlPattern).distinct().toArray(String[]::new);
    }

    public static boolean contain(String channel) {
        return Arrays.stream(ParamConfigChannel.values())
                .anyMatch(systemChannel -> systemChannel.getChannel().equals(channel));
    }

    public static List<String> allChannels() {
        return Arrays.stream(ParamConfigChannel.values())
                .map(ParamConfigChannel::getChannel)
                .collect(Collectors.toList());
    }
}
