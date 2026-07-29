package cn.caijiajia.channelcore.service.bo.file;

import com.google.common.collect.Lists;
import lombok.Getter;
import lombok.Setter;

import java.util.List;


/**
 * <pre>
 * 文件推送配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/30
 */
@Getter
@Setter
public class FilePushConfig {

    /**
     * 渠道
     */
    private String channel;
    /**
     * 文件下载所在oss桶名
     */
    private String ossBuketName;
    /**
     * 文件下载账户
     */
    private String ossAccount;
    /**
     * 文件配置
     */
    private List<FileTypeConfig> fileConfigs = Lists.newArrayList();


    @Getter
    @Setter
    public static class FileTypeConfig {
        /**
         * 文件类型
         */
        private String fileType;
        /**
         * 文件名
         */
        private String filName;
        /**
         * oss文件下载地址
         */
        private String ossFilePath;
        /**
         * oss文件字段配置
         */
        private String[] ossFieldList;
        /**
         * oss文件下载目录
         */
        private String ossFileTemPath;
        /**
         * oss文件下载文件前缀
         */
        private String ossFileToDirectoryPrefix;
        /**
         * oss文件分隔符
         */
        private String ossFileDelimiter;
        /**
         * 文件下载所在oss桶名
         */
        private String ossBuketName;
        /**
         * 文件下载账户
         */
        private String ossAccount;
        /**
         * ftp地址
         */
        private String ftpServiceIp;
        /**
         * ftp端口
         */
        private Integer ftpServicePort;
        /**
         * ftp用户名
         */
        private String ftpUser;
        /**
         * ftp密码
         */
        private String ftpPws;
        /**
         * ftp上传目录
         */
        private String ftpToDirectory;
        /**
         * ftp上传文件前缀
         */
        private String ftpToDirectoryFilePrefix;
        /**
         * ftp文件分隔符
         */
        private String ftpFileDelimiter;
        /**
         * ftp文件头
         */
        private String ftpFileHeader;
        /**
         * ftp秘钥文件
         */
        private String ftpPrivateKeyFile;
        /**
         * ftp文件日期是否当天
         */
        private String ftpFileDateToDay;
    }

}
