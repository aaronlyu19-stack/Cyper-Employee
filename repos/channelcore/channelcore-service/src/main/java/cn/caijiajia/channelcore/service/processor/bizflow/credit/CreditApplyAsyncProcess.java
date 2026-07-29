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
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.service.defaults.IUserApplyService;
import cn.caijiajia.channelcore.service.localized.UserApplyLogLocalService;
import cn.caijiajia.channelcore.service.processor.bizflow.ChannelCoreBizflowProcess;
import cn.caijiajia.channelcore.service.processor.pipeline.ApplyAsyncSubmitPipeline;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSONObject;
import com.xiaoleilu.hutool.util.StrUtil;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.JOIN_SYMBOL;

@Component
public class CreditApplyAsyncProcess extends ChannelCoreBizflowProcess {
	@Autowired
	private UserInfoWrapMapper userInfoWrapMapper;
	@Autowired
	private UserApplyWrapMapper userApplyWrapMapper;
	@Autowired
	private UserApplyLogWrapMapper userApplyLogWrapMapper;
	@Autowired
	private UserApplyLogLocalService userApplyLogLocalService;
	@Autowired
	private DistributedPipelineServiceImpl distributedPipelineService;
	@Autowired
	private ApplyAsyncSubmitPipeline applyAsyncSubmitPipeline;
	@Autowired
    private Configs configs;
    @Autowired
    private IUserApplyService userApplyService;
	
	@Override
	public boolean doProcessing(ProcessContext<BizContext> processContext, BizContext request) {
        Map<String,Object> facts = processContext.getFacts();
        String channel = (String)facts.get("channel");
        String lawId = (String)facts.get("lawId");
        String uid = (String) facts.get("uid");
        boolean diversionFlag=facts.get("diversionFlag")==null?false:(Boolean) facts.get("diversionFlag");
        if(configs.getApiAssetLightWhiteList().contains(channel)
                ||configs.getApiAssetLightWhiteList().contains(facts.get("md5"))){
            diversionFlag=true;
        }
        CreditApplyRequest applyRequest = request.getCreditApplyRequest();
        String applyNo = applyRequest.getApplyNo();
        Map<String, Object> extendData=applyRequest.getExtendData()==null?new HashMap<>():applyRequest.getExtendData();
        extendData.put("diversionFlag",diversionFlag);
        applyRequest.setExtendData(extendData);
        if( StringUtils.isBlank(uid) || StringUtils.isBlank(applyNo) ){
        	log.warn(" 警告,授信申请参数要求不为空  uid:{} , applyNo:{}",uid , applyNo);
            throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR);
        }
        UserInfo user = userInfoWrapMapper.queryByUidAndChannel(uid,channel);
        if( null == user ){
            log.warn(" 警告,授信用户在渠道:{}不存在 uid:{}",channel,uid);
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(user).map(UserInfo::getUid).orElse(""));
        UserApply uaSerial = userApplyWrapMapper.getUserApplyBySerial(applyNo,channel);
        JSONObject channelParams=applyRequest.getChannelParams()==null?new JSONObject():applyRequest.getChannelParams();
        if( null != uaSerial ){
            log.warn(" 警告,授信用户在渠道:{}已存在流水号:{}",channel,applyNo);
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_EXIST);
        }
        UserApply uaUid = userApplyWrapMapper.getUserApply(uid,channel);
        if(null != uaUid){
            log.warn(" 警告,授信用户在渠道:{}存在授信uid:{}",channel,uid);
            final boolean assetAccountExpired = userApplyService.checkUserApplyAssetAccountExpired(uaUid);
            if (assetAccountExpired) {
                channelParams.put(CommonConsts.API_APPEN_AUDIT_APPLY_IS_REPEAT_RISK_MARK,true);
            }
            final boolean supportDenied = userApplyService.checkUserApplyDenied(uaUid);
            if (assetAccountExpired || supportDenied) {
                log.warn("授信用户在渠道授信已过期或支持失败重复授信:{}存在授信uid:{}", channel, uid);
            } else {
                throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_EXIST);
            }
        }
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
        channelParams.put("api_append_access_outs",facts.get("accessOutPutData"));
        applyRequest.setChannelParams(channelParams);
        applyRequest.setUid(user.getUid());
        userApplyLogLocalService.insertApplyCreditLog(uid,lawId,channel,applyRequest,applyResp,submitStatusEnum);
        //插入 pipeline 任务: pipeline-->1、各个渠道的进件差异化耗时操作，如ocr 2、调用ac+归因
        JSONObject  pipelineFacts = new JSONObject();
				    pipelineFacts.put("channel",channel);
				    pipelineFacts.put("uid",uid);
				    pipelineFacts.put("lawId",lawId);
				    pipelineFacts.put("applyNo",applyNo);
				    /*pipelineFacts.put("creditApplyRequest",applyRequest);*/
        String uuid = UUID.fastUUID().toString();
        log.info("用户uid:{}授信异步处理bizSerial:{}",uid,uuid);
        distributedPipelineService.pushPipeline(StrUtil.format("{}{}{}", channel,JOIN_SYMBOL,uid),
        		uuid,null, pipelineFacts, applyAsyncSubmitPipeline);
        return true;
	}

	@Override
	public String getName() {
		return "creditApplyAsyncProcess";
	}
	
	@Override
	public ChannelBusinessErrorEnum defaultResponseResult() {
		return ChannelBusinessErrorEnum.SUBMIT_FAIL;
	}

}
