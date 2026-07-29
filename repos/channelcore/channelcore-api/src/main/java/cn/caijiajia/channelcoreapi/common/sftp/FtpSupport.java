package cn.caijiajia.channelcoreapi.common.sftp;


import cn.hutool.extra.ftp.FtpException;
import com.jcraft.jsch.SftpException;

import java.io.IOException;
import java.io.InputStream;

/**
 * max 2019/3/6
 */
public interface FtpSupport {

    /**
     * 连接
     * @param host
     * @param port
     * @param username
     * @param password
     * @return
     * @throws FtpException
     */
    void connect(String host, int port, String username, String password) throws RuntimeException;
/*
* 根据私钥连接sftp
* */
    void connectUsePrivateKey(String host, int port, String username, String privateKeyFile) throws RuntimeException;

    void connectUsePrivateKeyV1(String host, int port, String username, String privateKeyFile) throws RuntimeException;

    /**
     * 断开
     */
    void disconnect();

    /**
     * 删除文件
     * @param filepath
     * @return
     * @throws FtpException 如果删除的文件不存在,或者 filepath 为文件夹 , 则抛异常
     */
    void remove(String filepath) throws RuntimeException;

    /**
     * 移动 / 重命名
     * @param oldPath
     * @param newPath
     * @return
     * @throws FtpException
     */
    void move(String oldPath, String newPath) throws RuntimeException;

    /**
     * 新建文件夹,如果已经存在,则不新建
     * @param dirs
     * @throws FtpException
     */
    void mkdirs(String dirs) throws RuntimeException;

    /**
     * 上传文件
     * @param src
     * @param dst
     * @throws FtpException
     */
    void put(InputStream src, String dst) throws RuntimeException;

    /**
     * 下载文件
     *
     * @param dst
     * @throws FtpException
     */
    InputStream get(String dst) throws RuntimeException;


    /**
     * 创建目录
     * @param dirs
     * @throws RuntimeException
     */
    void mkdirsFiles(String dirs) throws RuntimeException;

    /**
     * 从SFTP服务器下载整个文件夹到本地
     *
     * @param sourceFir SFTP服务器上的源文件夹路径
     * @param localDir  本地目标文件夹路径
     * @throws SftpException 当SFTP操作失败时抛出
     * @throws IOException 当文件操作失败时抛出
     */
    void downloadFolder(String sourceFir,String localDir) throws SftpException, IOException, SftpException;
}
