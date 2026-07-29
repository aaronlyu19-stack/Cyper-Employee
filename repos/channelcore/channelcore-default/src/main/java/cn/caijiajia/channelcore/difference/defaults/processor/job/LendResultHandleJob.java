package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.lend.ILendResultService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 17:06
 */
@Slf4j
@JobInfo
public class LendResultHandleJob extends JobExecutor {

    @Autowired
    private List<ILendResultService> lendResultServiceList;

    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(String externalData) {
        log.info("LendResultHandleJob params " + externalData);
        ResultHandleJobParams params = JSON.parseObject(externalData, ResultHandleJobParams.class);
        List<String> channels = SystemChannel.allChannels();
        final String channel = params.getChannel();
        if (StringUtils.isNotBlank(channel) && !channels.contains(channel)) {
            channels.add(channel);
        }
        List<String> resultHandleV2 = configs.getParamsConfigReform().getResultHandleV2();
        if(CollectionUtils.isNotEmpty(resultHandleV2)){
            for (String reformChannel : resultHandleV2) {
                channels.remove(reformChannel);
            }
        }
        channels.forEach(c -> {
            ILendResultService lendResultService = getILendResultService(c);
            if(Objects.isNull(lendResultService)){
                log.warn(" LendResultHandleJob 未获取借款结果实现类，{} ", externalData);
                throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
            }
            params.setChannel(c);
            lendResultService.getAndDealLendResult(params);
        });

        return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
    }


    private ILendResultService getILendResultService(String channel){
        for (int i = 0; (lendResultServiceList != null
                && i < lendResultServiceList.size()); i++) {
            if (channel.equals(lendResultServiceList.get(i).getCreditChannel())) {
                return lendResultServiceList.get(i);
            }
        }
        return null;
    }
}
