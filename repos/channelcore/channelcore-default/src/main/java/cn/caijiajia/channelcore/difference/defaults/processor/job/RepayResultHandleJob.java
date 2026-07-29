package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.repay.IRepayResultService;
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
public class RepayResultHandleJob extends JobExecutor {

    @Autowired
    private List<IRepayResultService> repayResultServiceList;

    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(String externalData) {
        log.info("RepayResultHandleJob params " + externalData);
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
            IRepayResultService repayResultService = getIRepayResultService(c);
            if (Objects.isNull(repayResultService)) {
                log.warn("RepayResultHandleJob 未获取借款结果实现类 , {}", params);
                throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
            }
            params.setChannel(c);
            repayResultService.getAndDealLendResult(params);
        });

        return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
    }

    private IRepayResultService getIRepayResultService(String channel) {
        for (int i = 0; (repayResultServiceList != null
                && i < repayResultServiceList.size()); i++) {
            if (channel.equals(repayResultServiceList.get(i).getCreditChannel())) {
                return repayResultServiceList.get(i);
            }
        }
        return null;
    }
}
