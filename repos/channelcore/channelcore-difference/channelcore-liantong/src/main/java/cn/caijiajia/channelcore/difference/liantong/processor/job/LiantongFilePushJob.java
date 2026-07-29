package cn.caijiajia.channelcore.difference.liantong.processor.job;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.channelcore.difference.liantong.config.LiantongFilePushPropertiesConfig;
import cn.caijiajia.channelcore.difference.liantong.service.LiantongFilePushDataService;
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
public class LiantongFilePushJob extends JobExecutor {
	protected Logger logger = LoggerFactory.getLogger(this.getClass());
	@Autowired
	private LiantongFilePushPropertiesConfig liantongFilePushPropertiesConfig;
	@Autowired
	private LiantongFilePushDataService liantongFilePushDataService;
    @Resource(name = "threadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
	@Autowired
	private Configs configs;

	@Override
	public JobResult execute(String externalData) {
		JSONObject exterArgument = null ;
		if (StringUtils.isNotBlank(externalData)) {
			logger.info(">>>LiantongFilePushJob Job 参数:{}",externalData);
			exterArgument = JSONObject.parseObject(externalData);
		} ;
		String bucktName = liantongFilePushPropertiesConfig
				.getBucketName(configs.getChannelOssFileConfig()) ;
		List<LiantongFilePushPropertiesConfig.LiantongFilePushObj> liantongFileList = liantongFilePushPropertiesConfig
				.getLiantongFilePushList();
		logger.info(">>>文件解析处理开始...buckName:{}",bucktName);
		CountDownLatch latch = new CountDownLatch (
				liantongFileList.size());
		List<Future<Boolean>> threadCall = new ArrayList<>();
		String batchNo = (exterArgument!=null && StringUtils.isNotBlank(exterArgument.getString("batchNo")))?
				exterArgument.getString("batchNo"):DateFormatUtils.format(new Date(), "yyyyMMdd");
		for (LiantongFilePushPropertiesConfig.LiantongFilePushObj liantongFilePushObj : liantongFileList) {
			logger.info(">>>wyd 异步处理任务 {},{},{}",liantongFilePushObj.getFileType(),
					liantongFilePushObj.getFilepath(configs.getChannelOssFileConfig()),liantongFilePushObj.getFileName(configs.getChannelOssFileConfig()));
			Future<Boolean> future = threadPoolTaskExecutor
					                       .submit(new Callable<Boolean>() {
				@Override
				public Boolean call() throws Exception {
					String fileType = liantongFilePushObj.getFileType(),
							fileName = liantongFilePushObj.getFileName(configs.getChannelOssFileConfig()),
							filepath = liantongFilePushObj.getFilepath(configs.getChannelOssFileConfig()),
							fileOssBuketName = bucktName;
					try {
						///// 大数据要求  上下文需要添加 Account ‘bigdata’
						if (fileOssBuketName.contains("bigdata") ) {
							AliyunVaultContext.setAccount("bigdata");
						}
						liantongFilePushDataService.readFileDataPersistence(batchNo,fileOssBuketName, fileName, fileType, filepath);
					} catch (Exception e) {
						logger.warn("LiantongFilePushJob 文件解析异常,fileType:"+fileType+",fileName:"+fileName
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
			logger.warn(">>>LiantongFilePushJob 处理任务超时!批量取消任务 " , e);
		    for(Future<Boolean> turure:threadCall) {
		    	turure.cancel(true);
		    } ;
		} ;
		return new JobResult(JobCodeMessages.SUCCESS_CODE
        		, JobCodeMessages.SUCCESS_MESSAGE);
	}
}
