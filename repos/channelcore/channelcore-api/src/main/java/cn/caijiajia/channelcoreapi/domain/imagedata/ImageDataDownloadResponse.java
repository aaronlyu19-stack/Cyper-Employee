package cn.caijiajia.channelcoreapi.domain.imagedata;

import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import lombok.Getter;
import lombok.Setter;

/**
 * <pre>
 * 影像件下载响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/3
 */
@Getter
@Setter
public class ImageDataDownloadResponse extends BaseChannelGwResult {

    /**
     * 影像件base64
     */
    private String imageBase64;
}
