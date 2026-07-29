package cn.caijiajia.channelcore.components.common.sftp;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.SftpException;
import lombok.Cleanup;
import org.springframework.util.Assert;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.List;

/**
 * sftp会话
 *
 * @author admin
 * @date 17/6/21
 */
public class SftpSession {

    private final com.jcraft.jsch.Session jschSession;

    private volatile ChannelSftp channel;

    /**
     * 构造函数
     *
     * @param jschSession jschSession
     */
    public SftpSession(com.jcraft.jsch.Session jschSession) {
        Assert.notNull(jschSession, "jschSession must not be null");
        this.jschSession = jschSession;

        connect();
    }

    /**
     * 关闭连接
     */
    public void close() {
        if (this.jschSession.isConnected()) {
            this.jschSession.disconnect();
        }
    }

    /**
     * 判断连接是否打开
     *
     * @return boolean
     */
    public boolean isOpen() {
        return this.jschSession.isConnected();
    }

    /**
     * 连接
     */
    public void connect() {
        try {
            if (!this.jschSession.isConnected()) {
                this.jschSession.connect();
                this.channel = (ChannelSftp) this.jschSession.openChannel("sftp");
            }
            if (this.channel != null && !this.channel.isConnected()) {
                this.channel.connect();
            }
        } catch (JSchException e) {
            throw new IllegalStateException("failed to connect", e);
        }
    }

    /**
     * 上传文件
     *
     * @param inputStream inputStream
     * @param folder      folder
     * @param fileName    fileName
     */
    public void upload(InputStream inputStream, String folder, String fileName) {
        try {
            mkdirs(folder);
            channel.put(inputStream, fileName);
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
    }

    /**
     * 上传文件
     *
     * @param filePath filePath
     * @param folder   folder
     * @param fileName fileName
     */
    public void upload(String filePath, String folder, String fileName) {

        try {
            mkdirs(folder);
            @Cleanup InputStream inputStream = new FileInputStream(filePath);
            channel.put(inputStream, fileName);
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
    }

    /**
     * 下载文件
     *
     * @param filePath filePath
     * @return InputStream
     */
    public InputStream get(String filePath) {
        try {
            return channel.get(filePath);
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
    }

    /**
     * 创建文件夹
     *
     * @param path path
     * @throws Exception e
     */
    private void mkdirs(String path) throws Exception {
        String[] folders = path.split("/");
        channel.cd("/");

        for (String folder : folders) {
            if (folder.length() > 0 && !folder.contains(".")) {
                try {
                    channel.cd(folder);
                } catch (SftpException e) {
                    channel.mkdir(folder);
                    channel.cd(folder);
                }
            }
        }
    }

    /**
     * 获取文件列表
     *
     * @param fileFolder fileFolder
     * @return List
     */
    public List<ChannelSftp.LsEntry> getFiles(String fileFolder) {
        try {
            return channel.ls(fileFolder);
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
    }
}
