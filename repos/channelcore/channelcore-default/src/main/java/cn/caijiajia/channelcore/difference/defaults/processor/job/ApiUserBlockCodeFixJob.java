package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.mqdto.BlockCodeRabbitMqRequest;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.difference.BaseRestFulService;
import cn.caijiajia.channelcore.service.difference.RestFulServiceContext;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;
import cn.caijiajia.channelcore.service.difference.lend.IBlockCodeService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * <pre>
 * api用户管制码补偿任务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/4/12
 */
@Slf4j
@JobInfo(jobName = "apiUserBlockCodeFixJob")
public class ApiUserBlockCodeFixJob extends JobExecutor {

    @Resource
    private IUserService userService;
    @Autowired
    private RestFulServiceContext restFulServiceContext;
    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(String externalData) {
        log.info("apiUserBlockCodeFixJob executing...externalData:{}", externalData);
        final List<String> uids = JSON.parseObject(externalData).getJSONArray("uids").toJavaList(String.class);
        final String operateType = JSON.parseObject(externalData).getString("operateType");
        final Map<String, List<String>> fixBizSerialConfig = configs.getFixBizSerialConfig();
        if (fixBizSerialConfig.containsKey("fixBlockCodeUid")) {
            uids.addAll(fixBizSerialConfig.get("fixBlockCodeUid"));
        }
        for (String uid : uids) {
            notifyBlockCode(operateType, uid);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void notifyBlockCode(String operateType, String uid) {
        try {
            List<UserInfo> userInfoList = userService.queryListByUid(uid);
            userInfoList.forEach(e -> {
                String channel = e.getChannel();
                final BaseRestFulService baseRestFulService = restFulServiceContext.fetchRestFulService(channel, RestFulServices.BLOCK_CODE.getServiceId());
                if (baseRestFulService != null) {
                    IBlockCodeService blockCodeService = (IBlockCodeService) baseRestFulService;
                    BlockCodeRabbitMqRequest request = new BlockCodeRabbitMqRequest();
                    request.setUid(uid);
                    request.setOperateType(operateType);
                    blockCodeService.blockCodeNotify(request);
                }
            });
        } catch (Exception e) {
            log.warn("notifyBlockCode error", e);
        }
    }
}
