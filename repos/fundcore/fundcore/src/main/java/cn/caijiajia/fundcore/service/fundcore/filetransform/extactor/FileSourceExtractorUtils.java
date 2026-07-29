package cn.caijiajia.fundcore.service.fundcore.filetransform.extactor;

import cn.caijiajia.framework.exceptions.CjjClientException;

public class FileSourceExtractorUtils {
    public static void parseS3Format(String source,DefaultS3FileSourceExtractor extractor){
        source=source.replaceAll("//","");
        int start=source.indexOf("/");
        if(start==-1){
            throw new CjjClientException(1001,"s3格式不正确 数据内容="+source);
        }
        String bucket=source.substring(0,start);
        String path=source.substring(start+1,source.length());
        extractor.setBucket(bucket);
        extractor.setPath(path);
    }
}
