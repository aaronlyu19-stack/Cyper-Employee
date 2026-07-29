package cn.caijiajia.channelcoreapi.domain.imagedata;

import cn.caijiajia.channelcoreapi.domain.credit.ImageInfo;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <pre>
 * 影像件对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/14
 */
@Getter
@Setter
@ToString
public class ImageDataBO {

    /**
     * 身份证正面(人像)
     */
    private ImageInfo idCardFront;
    /**
     * 身份证反面(国徽)
     */
    private ImageInfo idCardBack;
    /**
     * 人脸照片
     */
    private ImageInfo facePhoto;
}
