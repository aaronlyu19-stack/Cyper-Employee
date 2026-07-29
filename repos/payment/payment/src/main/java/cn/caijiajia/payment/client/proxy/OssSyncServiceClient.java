package cn.caijiajia.payment.client.proxy;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.io.InputStream;

/**
 * oss基础方法
 *
 * @Description: OSS服务客户端
 * @Author: caijiajia
 * @Date: 2025/8/21
 */
@Component
public class OssSyncServiceClient {

    @Autowired
    private OssService ossService;

    /**
     * 通过游标获取指定路径下的OSS文件目录
     *
     * @param bucketName 桶名
     * @param folderName 文件夹名
     * @param marker 游标
     * @param delimiter 分隔符
     * @param maxKeys 最大返回数量
     * @return OSS文件目录
     */
    public ObjectListing listObjects(String bucketName, String folderName, String marker, String delimiter, Integer maxKeys) {
        return ossService.listObjects(bucketName, folderName, marker, delimiter, maxKeys);
    }


    /**
     * 通过文件名获取指定的文件资源
     *
     * @param bucketName 桶名
     * @param keyName 文件名
     * @return 输入流
     */
    public InputStream downloadFile(String bucketName, String keyName){
        return ossService.downloadFile(bucketName, keyName);
    }
}
