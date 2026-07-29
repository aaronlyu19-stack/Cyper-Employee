package cn.caijiajia.channelcore.difference.vivo.processor.job;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.channelcore.difference.vivo.config.VivoFilePushPropertiesConfig;
import cn.caijiajia.channelcore.difference.vivo.service.VivoFilePushDataReadService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * <strong>VIVO-文件对账上送任务</strong>
 * </br> * ① 下载解析文件入库
 * </br> * ② pipeline异步推送
 * @author xyq
 */
@JobInfo
public class VivoFilePushJob extends JobExecutor {
	protected Logger logger = LoggerFactory.getLogger(this.getClass());
	@Autowired
	private VivoFilePushPropertiesConfig vivoFilePushPropertiesConfig;
	@Autowired
	private VivoFilePushDataReadService filePushDataReadService;
    @Resource(name = "threadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
	@Autowired
	private Configs configs;
    
	@Override
	public JobResult execute(String externalData) {
		JSONObject exterArgument = null ;
		if (StringUtils.isNotBlank(externalData)) {
			logger.info(">>>Job 参数:{}",externalData);
			exterArgument = JSONObject.parseObject(externalData);
		} ;
		String bucktName = vivoFilePushPropertiesConfig
				.getBucketName(configs.getChannelOssFileConfig()) ;
		List<VivoFilePushPropertiesConfig.VivoFilePushObj> yzfFileList = vivoFilePushPropertiesConfig
				.getVivoFilePushList();
		logger.info(">>>文件解析处理开始...buckName:{}",bucktName);
		CountDownLatch latch = new CountDownLatch (
				yzfFileList.size());
		List<Future<Boolean>> threadCall = new ArrayList<>();
		String batchNo = (exterArgument!=null && StringUtils.isNotBlank(exterArgument.getString("batchNo")))?
				exterArgument.getString("batchNo"):DateFormatUtils.format(new Date(), "yyyyMMdd");
		for (VivoFilePushPropertiesConfig.VivoFilePushObj yzfFilePushObj : yzfFileList) {
			logger.info(">>>异步处理任务 {},{},{}",yzfFilePushObj.getFileType(),
					yzfFilePushObj.getFilepath(configs.getChannelOssFileConfig()),yzfFilePushObj.getFileName(configs.getChannelOssFileConfig()));
			Future<Boolean> future = threadPoolTaskExecutor
					                       .submit(new Callable<Boolean>() {
				@Override
				public Boolean call() throws Exception {
					String fileType = yzfFilePushObj.getFileType(),
							fileName = yzfFilePushObj.getFileName(configs.getChannelOssFileConfig()),
							filepath = yzfFilePushObj.getFilepath(configs.getChannelOssFileConfig()),
							fileOssBuketName = bucktName;
					try {
						///// 大数据要求  上下文需要添加 Account ‘bigdata’
						if (fileOssBuketName.contains("bigdata") ) {
							AliyunVaultContext.setAccount("bigdata");
						} ;
						filePushDataReadService.readFileDataPersistence(batchNo,fileOssBuketName, fileName, fileType, filepath);
					} catch (Exception e) {
						logger.warn("文件解析异常,fileType:"+fileType+",fileName:"+fileName
								, e);
						return false;
					} finally {
					    latch.countDown();
						if (fileOssBuketName.contains("bigdata") ) {
							AliyunVaultContext.removeAccount();
						} ;
					}
					return true;
				} ;
			}) ;
			threadCall.add(future);
		} ;
		
		try {
			latch.await(10,TimeUnit.SECONDS);
		} catch (Exception e) {
			logger.warn(">>>处理任务超时!批量取消任务 " , e);
		    for(Future<Boolean> turure:threadCall) {
		    	turure.cancel(true);
		    } ;
		} ;
		return new JobResult(JobCodeMessages.SUCCESS_CODE
        		, JobCodeMessages.SUCCESS_MESSAGE);
	}
}
