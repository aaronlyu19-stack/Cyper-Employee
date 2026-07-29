package cn.caijiajia.channelcoreapi.domain.imagedata;

import lombok.Getter;
import lombok.Setter;

/**
 * <pre>
 * 影像件下载请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/3
 */
@Getter
@Setter
public class ImageDataDownloadRequest {

    /**
     * 渠道下载url
     */
    private String url;
}
