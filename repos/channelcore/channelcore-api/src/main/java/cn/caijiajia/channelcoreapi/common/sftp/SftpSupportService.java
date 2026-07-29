package cn.caijiajia.channelcoreapi.common.sftp;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.util.FilePathUtil;
import com.jcraft.jsch.*;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Vector;

/**
 * @author xiayu
 */
public class SftpSupportService implements FtpSupport {
    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private static final String SFTP = "sftp";
    private Session session;
    private ChannelSftp channelSftp;

    @Override
    public void connect(String host, int port, String username, String password) throws RuntimeException {
        log.info("connet begin！");
        try {
            session = new JSch().getSession(username, host, port);
            log.info("new session:{}", session);
            // 设置第一次登陆的时候提示，可选值：(ask | yes | no)
            session.setConfig("StrictHostKeyChecking", "no");
            session.setPassword(password);
            log.info("即将链接session：{} host:{} port:{}", session, host, port);
            session.connect();
            log.info("session:{}", session);
            // 打开SFTP通道
            channelSftp = (ChannelSftp) session.openChannel(SFTP);
            // 建立SFTP通道的连接
            channelSftp.connect();
            session.setServerAliveInterval(1000 * 60);
        } catch (JSchException e) {
            throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), "JSchException : sftp 连接失败", e);
        } catch (Exception e) {
            throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), "Exception : sftp 连接失败", e);
        }
    }


    //根据私钥连接sftp
    @Override
    public void connectUsePrivateKey(String host, int port, String username, String privateKeyFile) throws RuntimeException {
        log.info("connet begin！");
        try {
            JSch jsch = new JSch();

            jsch.addIdentity(privateKeyFile);
            session = jsch.getSession(username, host, port);
            log.info("new session:{}", session);
            // 设置第一次登陆的时候提示，可选值：(ask | yes | no)
            session.setConfig("StrictHostKeyChecking", "no");
            log.info("即将链接session：{} host:{} port:{}", session, host, port);
            session.connect();
            log.info("session:{}", session);
            // 打开SFTP通道
            channelSftp = (ChannelSftp) session.openChannel(SFTP);
            // 建立SFTP通道的连接
            channelSftp.connect();
            session.setServerAliveInterval(1000 * 60);
        } catch (JSchException e) {
            throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), "JSchException : sftp 连接失败", e);

        } catch (Exception e) {
            throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), "Exception : sftp 连接失败", e);

        }
    }

    @Override
    public void connectUsePrivateKeyV1(String host, int port, String username, String privateKeyFile) throws RuntimeException {
        log.info("connet begin！");
        try {
            JSch jsch = new JSch();
            jsch.addIdentity(privateKeyFile, loadPrivateKeyFile(privateKeyFile), null, null);
            session = jsch.getSession(username, host, port);
            log.info("new session:{}", session);
            // 设置第一次登陆的时候提示，可选值：(ask | yes | no)
            session.setConfig("StrictHostKeyChecking", "no");
            log.info("即将链接session：{} host:{} port:{}", session, host, port);
            session.connect();
            log.info("session:{}", session);
            // 打开SFTP通道
            channelSftp = (ChannelSftp) session.openChannel(SFTP);
            // 建立SFTP通道的连接
            channelSftp.connect();
            session.setServerAliveInterval(1000 * 60);
        } catch (JSchException e) {
            throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), "JSchException : sftp 连接失败", e);
        } catch (Exception e) {
            throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), "hException : sftp 连接失败", e);

        }
    }

    private byte[] loadPrivateKeyFile(String privateKeyFile) throws IOException {
        return IOUtils.toByteArray(this.getClass().getClassLoader().getResourceAsStream(privateKeyFile));
    }

    @Override
    public void disconnect() {

        if (channelSftp != null) {
            channelSftp.disconnect();
        }

        if (session != null) {
            session.disconnect();
        }

    }

    @Override
    public void remove(String filepath) throws RuntimeException {
        filepath = FilePathUtil.standard(filepath);
        try {
            channelSftp.rm(filepath);
        } catch (SftpException e) {
            throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), "sftp 文件删除失败", e);

        }
    }

    @Override
    public void move(String oldPath, String newPath) throws RuntimeException {
        oldPath = FilePathUtil.standard(oldPath);
        newPath = FilePathUtil.standard(newPath);
        mkdirs(FilePathUtil.cutLastPathNode(newPath));
        try {
            channelSftp.rename(oldPath, newPath);
        } catch (SftpException e) {
            throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), "sftp 文件移动失败", e);

        }
    }

    @Override
    public void mkdirs(String dirs) throws RuntimeException {
        dirs = FilePathUtil.standard(dirs);
        try {
            channelSftp.cd(dirs);
            channelSftp.cd(channelSftp.getHome());
        } catch (SftpException e) {
            try {
                channelSftp.mkdir(dirs);
            } catch (SftpException e1) {
                String parentFolder = FilePathUtil.cutLastPathNode(dirs);
                if (StringUtils.isBlank(parentFolder)) {
                    throw new RuntimeException("sftp 创建文件夹失败", e1);
                }
                mkdirs(parentFolder);
                mkdirs(dirs);
            }

        }
    }

    @Override
    public void put(InputStream src, String dst) throws RuntimeException {
        try {
            channelSftp.put(src, dst);
        } catch (SftpException e) {
            throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), "sftp 文件上传失败", e);
        }
    }

    @Override
    public InputStream get(String dst) throws RuntimeException {
        try {
            log.info("ftp下载文件路径：{}", dst);
            return channelSftp.get(dst);
        } catch (SftpException e) {
            throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), "sftp 文件下载失败", e);
        }
    }

    @Override
    public void mkdirsFiles(String path) throws RuntimeException {
        String[] dirs = path.split("/");
        String tempPath = "";
        for (String dir : dirs) {
            if (StringUtils.isBlank(dir)) {
                continue;
            }
            tempPath += "/" + dir;
            mkdirs(tempPath);
        }
    }

    /**
     * 从SFTP服务器下载整个文件夹到本地
     *
     * @param sourceFir SFTP服务器上的源文件夹路径
     * @param localDir  本地目标文件夹路径
     * @throws IOException 当文件操作失败时抛出
     */
    @Override
    public void downloadFolder(String sourceFir, String localDir) throws IOException, SftpException {
        Vector<ChannelSftp.LsEntry> files = channelSftp.ls(sourceFir);
        for (ChannelSftp.LsEntry entry : files) {
            if (entry.getFilename().equals(".") || entry.getFilename().equals("..")) {
                continue;
            }
            String remoteFilePath = sourceFir + "/" + entry.getFilename();
            String localFilePath = localDir + "/" + entry.getFilename();

            if (entry.getAttrs().isDir()) {
                new File(localFilePath).mkdirs();
                downloadFolder(sourceFir, localDir);
            } else {
                InputStream inputStream = null;
                FileOutputStream fileOutputStream = null;
                try {
                    inputStream = get(remoteFilePath);
                    fileOutputStream = new FileOutputStream(localFilePath);
                    IOUtils.copy(inputStream,fileOutputStream);
                } finally {
                    IOUtils.close(inputStream);
                    IOUtils.close(fileOutputStream);
                }
            }
        }
    }


}
