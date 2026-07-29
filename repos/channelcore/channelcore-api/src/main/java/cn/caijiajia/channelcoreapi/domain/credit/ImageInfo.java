package cn.caijiajia.channelcoreapi.domain.credit;

import cn.caijiajia.channelcoreapi.constants.imagedata.ImageType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <pre>
 * 影像信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ImageInfo implements Serializable {

    private static final long serialVersionUID = -8094137359649235534L;
    /**
     * 文件桶
     */
    private String bucketName;
    /**
     * 文件名-全路径
     */
    private String fileName;
    /**
     * 文件标签
     */
    private ImageType tag;
    /**
     * 文件供应商
     */
    private String supplier;

}
