package cn.caijiajia.channelcore.enums;


import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <strong>二次绑卡渠道</strong>
 *
 * @author wangtaotao
 */
public enum SecondBindCardChannel {

    /**
     * 拍拍贷
     */
    PPD,
    /**
     * 百融云创
     */
    BRYC;

    public static boolean contain(String channel) {
        return Arrays.stream(SecondBindCardChannel.values())
                .anyMatch(secondBindCardChannel -> secondBindCardChannel.name().equals(channel));
    }
}
