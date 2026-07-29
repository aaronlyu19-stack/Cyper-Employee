package cn.caijiajia.channelcore.components.common.sftp;


import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import com.jcraft.jsch.ChannelSftp;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.InputStream;
import java.util.List;

/**
 * created by admin
 * @author xiayu
 */
@Service
public class SftpService {

    @Resource
    private ConfigIntegrationService configIntegrationService;

    private CacheSftpSessionFactory cacheSftpSessionFactory;

    /**
     * 初始化sftp连接池
     */
    @PostConstruct
    public void initBean() {
        ChannelConfigBo channelConfigBo = configIntegrationService.getChannelConfigBo(Constants.HB_ROUTENAME);
        cacheSftpSessionFactory = new CacheSftpSessionFactory(channelConfigBo.getUsername(),
                channelConfigBo.getPassword(), channelConfigBo.getHost(), channelConfigBo.getPort(),
                channelConfigBo.getMaxTotal(), channelConfigBo.getMaxIdle(), channelConfigBo.getMinIdle());
    }

    /**
     * 上传文件
     * @param inputStream 待上传文件流
     * @param folder 文件夹
     * @param fileName 文件名
     */
    public void upload(InputStream inputStream, String folder, String fileName) {
        if (cacheSftpSessionFactory == null) {
            initBean();
        }

        SftpSession session = cacheSftpSessionFactory.getSftpSession();
        try {
            session.upload(inputStream, folder, fileName);
        } finally {
            cacheSftpSessionFactory.returnSession(session);
        }
    }

    /**
     * 上传文件
     * @param filePath filePath
     * @param folder folder
     * @param fileName fileName
     */
    public void upload(String filePath, String folder, String fileName) {
        if (cacheSftpSessionFactory == null) {
            initBean();
        }

        SftpSession session = cacheSftpSessionFactory.getSftpSession();
        try {
            session.upload(filePath, folder, fileName);
        } finally {
            cacheSftpSessionFactory.returnSession(session);
        }
    }

    /**
     * 下载文件
     * @param filePath filePath
     * @return InputStream
     */
    public InputStream get(String filePath) {
        if (cacheSftpSessionFactory == null) {
            initBean();
        }

        SftpSession session = cacheSftpSessionFactory.getSftpSession();
        InputStream inputStream = null;
        try {
            inputStream = session.get(filePath);
        } finally {
            cacheSftpSessionFactory.returnSession(session);
        }

        return inputStream;
    }

    /**
     * 获取文件列表
     * @param fileFolder 文件夹
     * @return 文件列表
     */
    public List<ChannelSftp.LsEntry> getFiles(String fileFolder) {
        if (cacheSftpSessionFactory == null) {
            initBean();
        }

        SftpSession session = cacheSftpSessionFactory.getSftpSession();
        List<ChannelSftp.LsEntry> files = null;
        try {
            files = session.getFiles(fileFolder);
        } finally {
            cacheSftpSessionFactory.returnSession(session);
        }

        return files;
    }

}
