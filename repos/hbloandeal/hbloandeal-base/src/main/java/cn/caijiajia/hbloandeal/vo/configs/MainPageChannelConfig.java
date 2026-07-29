package cn.caijiajia.hbloandeal.vo.configs;

import lombok.*;

import java.util.Map;

/**
 * @author shehong
 * @date 2019/2/19
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MainPageChannelConfig {

    private Map<String, MainPageChannel> channelMap;

    @Setter
    @Getter
    public static class MainPageChannel {

        /** 渠道图片路径 */
        private String imageUrl;

        /** 点击图片跳转链接 */
        private String url;
    }
}
