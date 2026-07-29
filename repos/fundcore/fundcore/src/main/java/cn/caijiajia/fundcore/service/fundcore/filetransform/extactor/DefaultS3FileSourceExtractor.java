package cn.caijiajia.fundcore.service.fundcore.filetransform.extactor;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.framework.exceptions.CjjClientException;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import java.io.InputStream;

/**
 * 这个类不要自动注入
 */
public class DefaultS3FileSourceExtractor implements S3FileSourceExtractor {
    @Setter
    private String path;
    @Setter
    private String bucket;
    @Autowired
    @Setter
    private S3Service s3Service;


    @Override
    public InputStream extractor() {
        if(s3Service.doesObjectExist(bucket,path)){
            return s3Service.downloadFile(bucket,path);
        }else {
            throw new CjjClientException(1001,"路径不存在"+bucket+"//"+path);
        }
    }



    @Override
    public DefaultS3FileSourceExtractor setSource(String source) {
        DefaultS3FileSourceExtractor defaultS3FileSourceExtractor = new DefaultS3FileSourceExtractor();
        defaultS3FileSourceExtractor.s3Service=this.s3Service;
        FileSourceExtractorUtils.parseS3Format(source,defaultS3FileSourceExtractor);
        return defaultS3FileSourceExtractor;
    }
}
