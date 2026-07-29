package cn.caijiajia.channelcore.components.domain.filegw;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 子文件传输参数
 *
 * @author liuchenglong
 * @date 2025-04-27 09:53
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class SubFileTransferBO {

    /**
     * 源文件全路径
     */
    String srcFileId;

    /**
     * 源文件拓展类型
     */
    String srcFileExt;

    /**
     * 资源类型，可空。 如果是 IMAGE_DATA 则从通过接口从imageData获取
     */
    String resourceType;


    /**
     * resourceType 为 IMAGE_DATA 时可空。
     * OSS/S3 桶名称，目前多文件传输只支持内部S3文件
     */
    String s3Bucket;

    /**
     * 目标文件名称
     */
    String dstFileName;
}
