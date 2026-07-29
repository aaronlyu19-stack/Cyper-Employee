package cn.sunline.cls.base.batch.common;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Properties;

import cn.sunline.batch.ftp.FTPClientOperations;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jcraft.jsch.Channel;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.SftpATTRS;
import com.jcraft.jsch.SftpException;

/**
 * SftpClientTemplate
 *
 * @author mengfs
 * @date 2017/7/10
 */
public class SftpClientTemplate implements FTPClientOperations {
	
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	
	private String host;
	private String username;
	private String passwd;
	private Integer port = 22;
	private ChannelSftp sftp;
	
	public String getHost() {
		return host;
	}
	
	public void setHost(String host) {
		this.host = host;
	}
	
	public String getUsername() {
		return username;
	}
	
	public void setUsername(String username) {
		this.username = username;
	}
	
	public String getPasswd() {
		return passwd;
	}
	
	public void setPasswd(String passwd) {
		this.passwd = passwd;
	}
	
	public Integer getPort() {
		return port;
	}
	
	public void setPort(Integer port) {
		this.port = port;
	}
	
	public SftpClientTemplate(){}
	
	public SftpClientTemplate(String host,String username,String passwd,Integer port ){
		this.host=host;
		this.username= username;
		this.passwd = passwd;
		this.port = port;
	}
	
	@Override
	public Boolean upload(String localPathFile, String remotePath) throws IOException {
		try {
			this.connect();
			this.uploadFile(remotePath, localPathFile);
		} catch (Exception e) {
			logger.error("上传文件失败", e);
			return false;
		} finally {
			try {
				if(sftp!=null){
					sftp.disconnect();
				}
			} catch (Exception e) {
				logger.error("连接关闭失败", e);
			}
		}
		return true;
	}
	
	@Override
	public Boolean uploadFiles(String s, String s1, List<String> list) throws IOException {
		return null;
	}
	
	@Override
	public Boolean uploadFiles(String s, String s1) throws IOException {
		return null;
	}
	
	@Override
	public Boolean download(String s, String s1) throws IOException {
		return null;
	}
	
	@Override
	public Boolean downloadFiles(String s, String s1, List<String> list) throws IOException {
		return null;
	}
	
	@Override
	public Boolean downloadFiles(String s, String s1) throws IOException {
		return null;
	}
	
	@Override
	public List<String> listFiles(String s) throws IOException {
		return null;
	}
	/**
	 * sftp connect server
	 *
	 * @throws Exception
	 */
	private void connect() throws Exception {
		JSch jsch = new JSch();
		Session sshSession = jsch.getSession(this.username, this.host, this.port);
		logger.trace(this.getClass() + " Session created.");
		sshSession.setPassword(passwd);
		Properties sshConfig = new Properties();
		sshConfig.put("StrictHostKeyChecking", "no");
		sshSession.setConfig(sshConfig);
		sshSession.connect(20000);
		logger.trace(this.getClass() + " Session connected.");
		
		logger.trace(this.getClass() + " Opening Channel.");
		Channel channel = sshSession.openChannel("sftp");
		channel.connect();
		this.sftp = (ChannelSftp) channel;
		logger.debug(this.getClass() + " Connected to " + this.host + ".");
	}
	
	/**
	 * uploadFile
	 * @param directory remotePath
	 * @param uploadFile localFile
	 * @throws Exception
	 */
	private void uploadFile(String directory, String uploadFile) throws Exception {
		try{
			createDir(directory, sftp);
		}catch(Exception sException){
			throw new RuntimeException("创建路径失败：" + directory);
		}
		File file = new File(uploadFile);
		this.sftp.put(new FileInputStream(file), file.getName());
		logger.debug("upload file to "+ directory + File.separator + file.getName());
	}
	
	/**
	 * Disconnect with server
	 *
	 * @throws Exception
	 */
	@SuppressWarnings("unused")
	private void disconnect() throws Exception {
		if(this.sftp != null){
			if(this.sftp.isConnected()){
				this.sftp.disconnect();
			}else if(this.sftp.isClosed()){
				logger.debug(this.getClass() + " sftp is closed already");
			}
		}
	}
	
	/**
	 * 创建一个文件目录
	 */
	public void createDir(String createpath, ChannelSftp sftp) {
		try {
			if (isDirExist(createpath)) {
				this.sftp.cd(createpath);
			}else{
				String pathArry[] = createpath.split("/");
				StringBuffer filePath = new StringBuffer("");
				for (String path : pathArry) {
					if (path.equals("")) {
						continue;
					}
					filePath.append(path + "/");
					if (isDirExist(path.toString())) {
						sftp.cd(path.toString());
					} else {
						// 建立目录
						sftp.mkdir(path.toString());
						// 进入并设置为当前目录
						sftp.cd(path.toString());
					}
				}
			}
			//this.sftp.cd(createpath);
		} catch (SftpException e) {
			System.out.println(e);
			throw new RuntimeException("创建路径错误：" + createpath+";"+e.getMessage());
		}
	}
	
	/**
	 * 判断目录是否存在
	 */
	public boolean isDirExist(String directory) {
		boolean isDirExistFlag = false;
		try {
			SftpATTRS sftpATTRS = sftp.lstat(directory);
			isDirExistFlag = true;
			return sftpATTRS.isDir();
		} catch (Exception e) {
			if (e.getMessage().toLowerCase().equals("no such file")) {
				isDirExistFlag = false;
			}
		}
		return isDirExistFlag;
	}
}

