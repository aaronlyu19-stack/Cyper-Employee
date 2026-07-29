package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineProcessInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineTaskInfoWrapMapper;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.xiaoleilu.hutool.date.DateUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
/**
 * <strong>任务重试JOB</strong>
 * ** 当前任务会针对两小时前 RUNNING 状态进行重试
 * @author shaowei.duan
 */
@JobInfo
public class PipelineTaskRetryJob extends JobExecutor {
	protected Logger logger = LoggerFactory.getLogger(this.getClass());
	@Autowired
	private PipelineProcessInfoWrapMapper pipelineProcessInfoWrapMapper;
	@Autowired
	private PipelineTaskInfoWrapMapper pipelineTaskInfoWrapMapper;
	
	@Override
	public JobResult execute(String externalData) {
		Date startTime = null ;
		Date endTime = null ;
		if (StringUtils.isNotBlank(externalData)) {
			JSONObject exterArgument = null;
			try {
				exterArgument = JSON.parseObject(externalData);
				String starStr = exterArgument.getString("startTime");
				startTime = DateUtil.parse(starStr);
				String endtr = exterArgument.getString("endTime");
				endTime = DateUtil.parse(endtr);
			} catch (Exception e) {
				startTime = DateUtil.parse(DateUtil.today());
			}
		}
		if (startTime == null) startTime = DateUtils.addDays(DateUtil.parse(DateUtil.now()), -2);
		if (endTime == null) endTime = DateUtils.addHours(DateUtil.parse(DateUtil.now()), -2); // 重试处理完的任务 -2小时
		try {
			pipelineTaskInfoWrapMapper.updateRepairRunState(startTime, endTime);
			pipelineProcessInfoWrapMapper.updateRepairRunState(startTime, endTime);
			pipelineProcessInfoWrapMapper.updateRepairRetryHandled(startTime, endTime);
		} catch (Exception e) {
			logger.warn("刷新状态异常" ,e);
		}
		return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
	}
}
