package cn.caijiajia.channelcore.difference.vivo.processor.job;

import cn.caijiajia.channelcore.difference.vivo.config.VivoFilePushPropertiesConfig;
import cn.caijiajia.channelcore.difference.vivo.service.VivoLendFileUploadService;
import cn.caijiajia.channelcore.utils.DateUtil;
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
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * <strong>VIVO-文件对账上送任务</strong>
 * </br> * ① 下载解析文件入库
 * </br> * ② pipeline异步推送
 * @author xyq
 */
@JobInfo
public class VivoLendFilePushJob extends JobExecutor {
	protected Logger logger = LoggerFactory.getLogger(this.getClass());
	@Autowired
	private VivoFilePushPropertiesConfig vivoFilePushPropertiesConfig;
	@Autowired
	private VivoLendFileUploadService vivoLendFileUploadService;
	
    @Resource(name = "threadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    private static final String DATE_FORMAT_PATTERN="yyyyMMdd";

	@Override
	public JobResult execute(String externalData) {
		JSONObject exterArgument = null ;
		if (StringUtils.isNotBlank(externalData)) {
			logger.info(">>>Job 参数:{}",externalData);
			exterArgument = JSONObject.parseObject(externalData);
		} ;
		try {
			String batchNo = (exterArgument!=null && StringUtils.isNotBlank(exterArgument.getString("batchNo")))?
					exterArgument.getString("batchNo"):DateFormatUtils.format(new Date(), DATE_FORMAT_PATTERN);


			String batchNoStart = (exterArgument!=null && StringUtils.isNotBlank(exterArgument.getString("batchNoStart")))?
					exterArgument.getString("batchNoStart"):null;

			String batchNoEnd = (exterArgument!=null && StringUtils.isNotBlank(exterArgument.getString("batchNoEnd")))?
					exterArgument.getString("batchNoEnd"):null;

			if(StringUtils.isNotEmpty(batchNoStart) && StringUtils.isNotEmpty(batchNoEnd)){
				batchNo=batchNoStart;
				int count=0;
				while (DateUtil.compareDate(
						DateUtil.parseDate(DATE_FORMAT_PATTERN,batchNo),
						DateUtil.parseDate(DATE_FORMAT_PATTERN,batchNoEnd))<1){
					if(count>=100){
						// 限制执行次数
						logger.warn("vivo 批次推送签章协议已达100次,终止");
						break;
					}
					vivoLendFileUploadService.lendFileHandle(batchNo);
					// batchNo 日期加 1
					batchNo=DateFormatUtils.format(
							DateUtil.getDateAddN(DateUtil.parseDate(DATE_FORMAT_PATTERN,batchNo),1),DATE_FORMAT_PATTERN);
					count++;
				}
			}else {
				vivoLendFileUploadService.lendFileHandle(batchNo);
			}
		} catch (Exception e) {
			return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE
					, e.getMessage());
		}
		return new JobResult(JobCodeMessages.SUCCESS_CODE
        		, JobCodeMessages.SUCCESS_MESSAGE);
	}

}
