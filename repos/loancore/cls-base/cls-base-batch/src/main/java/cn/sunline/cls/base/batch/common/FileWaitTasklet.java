package cn.sunline.cls.base.batch.common;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.core.io.Resource;


/** 
 * 轮询等待文件
 * 
 * @author Lisy
 * @version 1.0 
 */
public class FileWaitTasklet implements Tasklet{
	Logger logger = LoggerFactory.getLogger(this.getClass());
	//轮询等待间距，秒
	protected Integer cycleTime = 10;
	//等待文件列表，注入
	protected List<Resource> waitFiles;
	
	@Override
	public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
		logger.debug("等待文件数量[{}]",waitFiles.size());
		//每次都检查所有文件，以保证完整性
		for(Resource waitFile : waitFiles){
			String fileName = waitFile.getFilename();
			if(waitFile.exists()){
				logger.debug("文件[{}]已存在",fileName);
			}else{
				logger.debug("文件[{}]不存在，轮询等待[{}]秒",fileName,cycleTime);
				Thread.sleep(cycleTime * 1000);
				return RepeatStatus.CONTINUABLE;
			}
		}
		logger.debug("全部文件已存在!");
		return RepeatStatus.FINISHED;
	}

	public void setCycleTime(Integer cycleTime) {
		this.cycleTime = cycleTime;
	}

	public void setWaitFiles(List<Resource> waitFiles) {
		this.waitFiles = waitFiles;
	}

}
