package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.applycenter.common.bo.PersonInfo;
import cn.caijiajia.applycenter.common.constant.SceneSupplymentTypeEnum;
import cn.caijiajia.applycenter.common.req.supplement.SceneSupplymentReq;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
@JobInfo
public class BrycDataRepairJob extends JobExecutor{
	protected Logger logger = LoggerFactory.getLogger(this.getClass());
	@Autowired
	private LendOrderWrapMapper lendOrderWrapMapper;
	@Value("classpath:/bryc_data_repair.txt")
	private Resource resource;
	@Autowired
    private ApplyCenterFeignClient applyCenterFeignClient;
    
	@Override
	public JobResult execute(String externalData) {
		List<String> lines = null ;
		try {
			lines = IOUtils.readLines(resource.getInputStream(),"UTF-8");
		} catch (Exception e) {
			logger.error("获取文件异常",e);
		} 
		if (StringUtils.isNotBlank(externalData)) {
			lines = new ArrayList<>();lines.add(externalData);
		}
		if (lines ==  null || lines.isEmpty()) return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
		for (String string : lines) {
			if (StringUtils.isBlank(string)) continue ;
			String[] splitStr = string.split(",");
			if (splitStr.length < 1) continue ;
			LendOrder lendOrder = lendOrderWrapMapper.queryBySerialAndChannel(splitStr[0],"BRYC");
			if (lendOrder == null) {
				logger.info(" BRYC 借款序列号:{} 不存在,忽略" , splitStr[0]);
				continue ;
			}
			String uid = lendOrder.getUid();
			String marriage = splitStr[1];
			try {
				SceneSupplymentReq sceneSupplymentReq = new SceneSupplymentReq();
				sceneSupplymentReq.setUid(uid);
				sceneSupplymentReq.setChannel("BRYC");
                sceneSupplymentReq.setSupplymentScene("LOAN");
                sceneSupplymentReq.setSupplymentType(SceneSupplymentTypeEnum.PERSONINFO);
                Map<String, Object> userApplyInfo = new HashMap<>();
                //婚姻状况
                userApplyInfo.put("marriage",marriage);
                sceneSupplymentReq.setPersonInfo(
                        PersonInfo.builder()
                                .userApplyInfo(userApplyInfo)
                                .build()
                );
                ParameterThreadLocal.setRequestChannel("BRYC");
				applyCenterFeignClient.sceneSupplyment(sceneSupplymentReq);
			} catch (Exception e) {
				logger.warn("调用applycenter贷中补件接口异常" ,e);
			}
		}
		return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
	}
}
