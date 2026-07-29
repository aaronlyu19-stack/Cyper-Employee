package cn.caijiajia.fundcore.bo.common;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.io.InputStream;

/**
 * 上传文件内容
 *
 * @Author wangjingyuan
 * @Date 2019-04-26 16:33
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
public class UploadFileInfo {

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 上传文件名
     */
    private String remoteName;

    /**
     * 输入流
     */
    private InputStream inputStream;
}
