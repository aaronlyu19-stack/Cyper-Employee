package cn.caijiajia.channelcore.components.integration.file;

import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.utilities.ftp.FtpSupport;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import cn.caijiajia.channelcore.utils.Checker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.*;

/**
 * @author xiayu
 */
@Slf4j
@Service
public class SftpFileService {
    /**
     * 下载文件
     *
     * @param serviceIp   IP
     * @param servicePort 端口
     * @param user        user
     * @param password    password
     * @param path        路径
     * @param ftpSupport
     * @return
     * @throws IOException
     */
    public InputStream downThirdFile(String serviceIp, int servicePort, String user, String password, String path, FtpSupport ftpSupport){
        ////// SFTP 连接 ..
        try {
            ftpSupport.connect(serviceIp, servicePort, user, password);
            log.info("打开sftp成功！");
            return ftpSupport.get(path);
        } catch (RuntimeException e) {
            log.error("打开sftp异常", e);
            Checker.throwSeverException(ChannelBusinessErrorEnum.UNKONW_PHOTO, "sftp获取文件异常，path：" + path);
        }
     return null;
    }
}
