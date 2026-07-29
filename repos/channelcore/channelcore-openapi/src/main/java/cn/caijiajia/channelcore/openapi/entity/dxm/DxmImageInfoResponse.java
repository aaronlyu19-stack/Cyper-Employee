package cn.caijiajia.channelcore.openapi.entity.dxm;

import lombok.*;

import java.io.Serializable;

/**
 * @author wuxiaoxing
 * @date 2023/7/28 16:07
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxmImageInfoResponse implements Serializable {
    private static final long serialVersionUID = -417105831754888597L;

    /**
     * 影像文件 base64 转码后数据
     */
    private String imageData;

    /**
     * 图片类型，默认为 JPEG
     */
    private String imageType;
}
