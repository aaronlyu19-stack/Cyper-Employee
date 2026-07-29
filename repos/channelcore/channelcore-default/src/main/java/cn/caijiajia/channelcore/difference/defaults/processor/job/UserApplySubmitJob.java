package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.utils.flowNode.FlowNodeUtils;
import cn.caijiajia.channelcore.constants.FlowNodeConstants;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;


/**
 * <pre>
 * 加载授信提交中的记录发起授信
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/4/23
 */
@Slf4j
@JobInfo(jobName = "userApplySubmitJob")
public class UserApplySubmitJob extends BaseJob<UserApplyLog> {

    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Autowired
    private FlowTraceProxyUtil proxyUtil;


    @Override
    protected List<UserApplyLog> queryNeedHandleData(Integer shardingTotal, Integer shardingItem, int limit) {
        return userApplyLogWrapMapper.getUserSubmitingApplyLog(SystemChannel.allChannels(), shardingTotal, shardingItem, limit);
    }

    @Override
    protected String distributedLockKey(UserApplyLog bo) {
        return "CC:UA:applySubmit:" + bo.getId();
    }

    @Override
    protected void process(UserApplyLog bo) {
        String channel = bo.getChannel();
        String applyNo = bo.getSerial();
        proxyUtil.getBean(this.getClass()).callBackBizFlow(applyNo, channel, bo);
    }

    /**
     * 标记申请单开始
     *
     * @param bizNo   bizNo
     * @param channel channel
     */
    @FlowNode(nodeId = FlowNodeConstants.CREDIT_ASYNC_HANDLE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void callBackBizFlow(@FlowNodeBizData(type = ContextBizDataType.NO)String bizNo, String channel, UserApplyLog bo) {
        FlowNodeUtils.addChannelInfoTraceContext(channel);
        Map<String, Object> facts = Maps.newHashMap();
        facts.put(BizFact.CREDIT_SUBMIT.getCode(), Indicator.Y.name());
        bizFlowExeService.callBackBizFlow(bo.getLawId(), facts);
    }
}
