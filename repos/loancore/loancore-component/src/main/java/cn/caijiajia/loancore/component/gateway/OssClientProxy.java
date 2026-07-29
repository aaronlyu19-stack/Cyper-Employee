package cn.caijiajia.loancore.component.gateway;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.ObjectMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * OSS客户端代理类
 *
 * @author wangzhicheng
 **/
@Component
public class OssClientProxy {

    @Autowired
    private OssService ossService;

    /**
     * 检查OSS文件是否存在且有效
     * 通过获取文件元数据判断文件是否存在，且内容长度大于0
     *
     * @param bucketName OSS文件桶名
     * @param filePath OSS文件路径
     * @return true-文件存在且有效，false-文件不存在或为空
     */
    public boolean isOssFileExists(String bucketName, String filePath) {
        ObjectMetadata metadata = ossService.getObjectMetadata(
                bucketName,
                filePath
        );
        return Objects.nonNull(metadata) && metadata.getContentLength() > 0L;
    }
}
