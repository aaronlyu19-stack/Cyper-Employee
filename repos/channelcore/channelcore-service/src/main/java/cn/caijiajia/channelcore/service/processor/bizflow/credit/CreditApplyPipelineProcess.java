package cn.caijiajia.channelcore.service.processor.bizflow.credit;

import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.DistributedPipelineServiceImpl;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.service.localized.UserApplyLogLocalService;
import cn.caijiajia.channelcore.service.processor.bizflow.ChannelCoreBizflowProcess;
import cn.caijiajia.channelcore.service.processor.pipeline.ApplySubmitPipeline;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSONObject;
import com.xiaoleilu.hutool.util.StrUtil;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.JOIN_SYMBOL;

/**
 * @author xyq
 * @description AccessProcess
 * @date 2021-09-23
 */
@Component
public class CreditApplyPipelineProcess extends ChannelCoreBizflowProcess {

    @Autowired
    private DistributedPipelineServiceImpl distributedPipelineService;
    @Autowired
    private ApplySubmitPipeline applySubmitPipeline;
    @Resource
    private UserApplyLogLocalService userApplyLogLocalService;
    /*@Autowired
    private PipelineTaskInfoWrapMapper pipelineTaskInfoWrapMapper;*/
    @Resource
    private UserInfoWrapMapper userInfoWrapMapper;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;


    @Override
    public boolean doProcessing(ProcessContext<BizContext> processContext, BizContext request) {
        Map<String,Object> facts=processContext.getFacts();
        String channel=(String) facts.get("channel");
        String lawId=(String) facts.get("lawId");
        String uid=(String) facts.get("uid");

        // applyRequest 非终态
        CreditApplyRequest applyRequest=request.getCreditApplyRequest();

        // 重复进件拦截判断 返回对应异常码
        String applyNo=applyRequest.getApplyNo();
        if(StringUtils.isBlank(uid)||StringUtils.isBlank(applyNo)){
            throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR);
        }
        UserInfo user=userInfoWrapMapper.queryByUidAndChannel(uid,channel);
        if(null==user){
            log.info("用户uid:{}在渠道:{}不存在..",uid,channel);
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST);
        }
        UserApply userApply1=userApplyWrapMapper.getUserApplyBySerial(applyNo,channel);
        if(null!=userApply1){
            log.info("用户serial:{}在渠道:{}存在授信..",applyNo,channel);
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_EXIST);
        }
        UserApply userApply=userApplyWrapMapper.getUserApply(uid,channel);
        if(null!=userApply){
            log.info("用户uid:{}在渠道:{}存在授信..",uid,channel);
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_EXIST);
        }
        /*String pipelineBizKey=channel+JOIN_SYMBOL+uid;
        // 同一人进件任务未完成时，不重复提交进件任务
        PipelineTaskInfo pipelineTaskInfo=pipelineTaskInfoWrapMapper.findByBizKeyAndExecStatusExecNotDone(pipelineBizKey);
        if(pipelineTaskInfo!=null){
            log.warn("用户uid:{}在渠道:{}授信处理中..",uid,channel);
            return true;
        }*/
        UserApplyLog ual = userApplyLogWrapMapper.getUserApplyLogByUidLatest(uid, channel);
        if ( null != ual && SubmitStatusEnum.SUBMITING.name().equals(ual.getStatus())) {
        	log.warn("用户uid:{}在渠道:{}授信处理中..",uid,channel);
        	return false ;
        }
        // submitStatusEnum 默认授信提交成功
        SubmitStatusEnum submitStatusEnum = SubmitStatusEnum.SUBMITING;
        // applyResp  尚未提交进件，此时为null
        ApplyResp applyResp = null;
        //保存授信日志记录 bus_user_apply_log
        userApplyLogLocalService.insertApplyCreditLog(uid,lawId,channel,applyRequest,applyResp,submitStatusEnum);
        //插入 pipeline 任务: pipeline-->1、各个渠道的进件差异化耗时操作，如ocr 2、调用ac+归因
        JSONObject pipelineFacts = new JSONObject();
        pipelineFacts.put("channel",channel);
        pipelineFacts.put("uid",uid);
        pipelineFacts.put("lawId",lawId);
        pipelineFacts.put("applyNo",applyNo);
        pipelineFacts.put("creditApplyRequest",applyRequest);
        String uuid=UUID.fastUUID().toString();
        log.info("用户uid:{}授信异步处理bizSerial:{}",uid,uuid);
        distributedPipelineService.pushPipeline(StrUtil.format("{}{}{}", channel,JOIN_SYMBOL,uid),
        		uuid,null, pipelineFacts, applySubmitPipeline);
        return true;
    }

    @Override
    public ChannelBusinessErrorEnum defaultResponseResult() {
        return ChannelBusinessErrorEnum.SUBMIT_FAIL;
    }
    @Override
    public String getName() {
        return "creditApplyPipelineProcess";
    }
}
