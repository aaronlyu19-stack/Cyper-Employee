package cn.caijiajia.channelcore.difference.jingdong.processor.job;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.caijiajia.channelcore.difference.jingdong.service.PublicKeyRefreshJdService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;

@JobInfo
public class SyncPublicKeyJob extends JobExecutor {
	protected Logger logger = LoggerFactory.getLogger(this.getClass());
	@Autowired
	private PublicKeyRefreshJdService publicKeyRefreshJdService;
	
	@Override
	public JobResult execute(String externalData) {
		publicKeyRefreshJdService.refreshPulicKey();
		return new JobResult(JobCodeMessages.SUCCESS_CODE
        		, JobCodeMessages.SUCCESS_MESSAGE);
	}
}
