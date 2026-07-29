package cn.sunline.cls.base.batch.common;

import java.io.File;
import java.util.List;

import cn.sunline.batch.ftp.FTPClientOperations;
import cn.sunline.batch.utils.BatchStatusFacility;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;

import cn.sunline.common.KC;

/**
 */
public class FileUploadTasklet implements Tasklet{
	Logger logger = LoggerFactory.getLogger(this.getClass());
	
	private FTPClientOperations ftpClient;
	private Integer cycleTime = 60;//轮询等待间距，秒
	private List<Resource> fileResourceList;
	private String extensionLocalFileName = ".data";
	private String remoteFilePath;
	
	@Value("#{env.batchWorkDir}")
	private String batchWorkDir;
	
	@Autowired
	private BatchStatusFacility batchStatusFacility;

	
	@Override
	public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
		logger.debug("上传文件：开始");
		String fileName = "";
		try {
			String bizDate = KC.date.format(batchStatusFacility.getBatchDate(),"yyyyMMdd");
			String remoteFileFullPath = "";
			if(StringUtils.isNotBlank(remoteFilePath)){
				remoteFileFullPath = remoteFilePath + "/" + bizDate;
			}else{
				remoteFileFullPath = bizDate;
			}

			for(Resource resource : fileResourceList){
				fileName = resource.getFile().getAbsolutePath() + extensionLocalFileName;
				logger.debug("准备上传文件[{}]", fileName);
				if(exists(fileName)){
					logger.debug("开始上传文件[{}]到指定目录[{}]", fileName, remoteFileFullPath);
					boolean b = ftpClient.upload(fileName, remoteFileFullPath);
					if(b){
						logger.debug("上传文件成功");
					}else{
						logger.debug("上传文件[{}]异常, 跳过", fileName);
					}
				}else{
					logger.debug("文件[{}]不存在：跳过", fileName);
				}
			}
			logger.debug("上传文件：完成");
		}catch (Exception e){
			logger.debug("上传文件异常, ["+cycleTime*1000+"]秒后重试", e);
			Thread.sleep(cycleTime*1000);
			return RepeatStatus.CONTINUABLE;
		}
		return RepeatStatus.FINISHED;
	}

	public FTPClientOperations getFtpClient() {
		return ftpClient;
	}
	public void setFtpClient(FTPClientOperations ftpClient) {
		this.ftpClient = ftpClient;
	}
	public List<Resource> getFileResourceList() {
		return fileResourceList;
	}
	public void setFileResourceList(List<Resource> fileResourceList) {
		this.fileResourceList = fileResourceList;
	}
	public String getExtensionLocalFileName() {
		return extensionLocalFileName;
	}
	public void setExtensionLocalFileName(String extensionLocalFileName) {
		this.extensionLocalFileName = extensionLocalFileName;
	}

	public boolean exists(String fileName){
		File file = new File(fileName);
		return file == null ? false : file.exists() ? true:false;
	}

	public Integer getCycleTime() {
		return cycleTime;
	}

	public void setCycleTime(Integer cycleTime) {
		this.cycleTime = cycleTime;
	}

	public String getRemoteFilePath() {
		return remoteFilePath;
	}

	public void setRemoteFilePath(String remoteFilePath) {
		this.remoteFilePath = remoteFilePath;
	}
}
