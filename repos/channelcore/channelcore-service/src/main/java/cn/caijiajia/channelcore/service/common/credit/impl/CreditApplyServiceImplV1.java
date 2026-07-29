package cn.caijiajia.channelcore.service.common.credit.impl;

import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyLogMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.constants.FlowNodeConstants;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.common.track.action.TrackActionUploadService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.AccessInputItem;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.service.defaults.IUserApplyService;
import cn.caijiajia.channelcore.utils.flowNode.FlowNodeUtils;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.xiaoleilu.hutool.util.StrUtil;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Service
public class CreditApplyServiceImplV1 extends CreditApplyServiceImpl {
	protected final Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private UserInfoWrapMapper userInfoWrapMapper;
	@Autowired
	private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private ApplyCenterFeignClient applyCenterFeignClient;
    @Autowired
    private ICreditResultService creditResultService;
    @Autowired
    private TrackActionUploadService trackActionUpload;
    @Autowired
	private CreditApplyServiceImplV1 creditApplyServiceImplV1;
    @Autowired
	private UserApplyLogMapper userApplyLogMapper;
	@Autowired
	private IUserApplyService userApplyService;

	/** 融担前置渠道通配符 **/
    public static final String ROUTENAME_CODE_PREFIX = "RD_";

	/**
	 * 授信申请
	 * @param uid uid
	 * @param lawId lawId
	 * @param channel channel
	 * @param applyRequest applyRequest
	 * @return ApplyResp
	 */
	@Override
	@FlowNode(nodeId = FlowNodeConstants.CREDIT_APPLY, contextSourceType = ContextSourceType.METHOD_PARAM)
	public ApplyResp creditApply(String uid, String lawId, String channel, CreditApplyRequest applyRequest) {
		String applyNo=applyRequest.getApplyNo();
		FlowNodeUtils.addChannelAndCtxNo(channel,applyNo);
		if(StringUtils.isBlank(uid)||StringUtils.isBlank(applyNo)){
            throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR);
        }
        UserInfo user = userInfoWrapMapper.queryByUidAndChannel(uid,channel);
        if(null==user){
        	logger.info("用户uid:{}在渠道:{}不存在..",uid,channel);
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST);
        }
        UserApply userApply1 = userApplyWrapMapper.getUserApplyBySerial(applyNo,channel);
        if(null!=userApply1){
        	logger.info("用户serial:{}在渠道:{}存在授信..",applyNo,channel);
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_EXIST);
        }
        UserApply userApply = userApplyWrapMapper.getUserApply(uid,channel);
        if(null!=userApply){
        	logger.info("用户uid:{}在渠道:{}存在授信..",uid,channel);
			final boolean assetAccountExpired = userApplyService.checkUserApplyAssetAccountExpired(userApply);
			final boolean supportDenied = userApplyService.checkUserApplyDenied(userApply);
			if (assetAccountExpired || supportDenied) {
				logger.warn("授信用户在渠道授信已过期或支持失败重复授信:{}存在授信uid:{}", channel, uid);
			} else {
				throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_EXIST.getCode());
			}
        }
        ApplyResp applyResp = null ;
        try {
            applyResp = creditApplyServiceImplV1.riskCreditApplySumbit(applyRequest,uid,lawId,channel);
            //提交风控成功后上报ocr，人脸识别，银行卡信息和基本信息，申完行为
            trackActionUpload.applyCompleteUpload(uid,lawId,applyRequest);
        } catch (ServiceException se){
        	SubmitStatusEnum errorb = SubmitStatusEnum.SUBMIT_FAIL;
        	                 errorb.setDesc(se.getErrorMessage());
            throw se;
        } catch (TerminationException se){
        	ApplyResp resp = (ApplyResp)se.getResponse();
        	SubmitStatusEnum errorb = SubmitStatusEnum.SUBMIT_FAIL;
        	                 errorb.setDesc(resp.getReturnMessage());
            throw se;
        } catch (Exception e) {
        	logger.warn("channelcore授信申请异常: {}", JSON.toJSONString(applyRequest) , e);
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "授信提交异常！");
        } 
        return applyResp;
	}
	
	/**
	 * <strong>进件授信申请提交方法</strong>
	 * ① 提交ac系统异常会再次发起提交
	 * ② 当ac返回E_C_3错误码会抛 终止异常结束‘TerminationException’ 会有返回描述
	 * ③ 事务管理方法 ，ua记录表会回滚此记录
	 * @param applyRequest 授信申请请求对象
	 * @param uid 用户uid
	 * @param lawId 案件id
	 * @param channel 渠道
	 * @return 当提交是成功的才会返回‘ApplyResp’对象
	 */
	@Transactional(transactionManager = "transactionManager")
	public ApplyResp riskCreditApplySumbit (CreditApplyRequest applyRequest, String uid, String lawId, String channel) {
		ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
		CreditConfig creditConfig = channelConfig.getCreditConfig();
		String applyTemplate = creditConfig.getCreditTemplate();
		ParameterThreadLocal.setRequestChannel(channel);
        if( StringUtils.isBlank(applyTemplate) ){
        	logger.error("授信申请,渠道:{} 授信模板未配置..",channel);
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR);
        }
        String applyChannel = creditConfig.getApplyChannel();
        if(StringUtils.isBlank(applyChannel)){
        	logger.error("授信申请,渠道:{}申请渠道未配置..",channel);
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR);
        }
        // diversionFlag true：代表api导流  false：普通api进件
		boolean diversionFlag=false;
		CreditApplyRequest applyInfoBO=JSONObject.parseObject(JSONObject.toJSONString(applyRequest),CreditApplyRequest.class);
        if(applyInfoBO.getExtendData()!=null){
			diversionFlag=applyInfoBO.getExtendData().get("diversionFlag")==null?false:(Boolean)applyInfoBO.getExtendData().get("diversionFlag");
			applyInfoBO.getExtendData().remove("originRequest");
		}
        JSONObject  body = new JSONObject();
				    body.put("uid",uid);
				    body.put("lawId",lawId);
				    body.put("applyInfoBO",applyInfoBO);
				    body.put("applyChannel",applyChannel);
				    body.put("applyTemplate",applyTemplate);
				    body.put("async",false);
				    body.put("decisionInfo",null);
				    body.put("apiChannel",channel);
					body.put("diversionFlag",diversionFlag);

		// 扩展信息(直接透传给风险)
		Map<String,Object> extendInfo=new HashMap<>();
		// 渠道参数透传给风控
		final JSONObject channelParams = applyRequest.getChannelParams();
		if (channelParams != null) {
			extendInfo.put(AccessInputItem.API_APPEND_AUDIT_BRYC_PID, channelParams.get(AccessInputItem.API_APPEND_AUDIT_BRYC_PID));
			extendInfo.put(AccessInputItem.API_APPEN_AUDIT_YQG_USERCLASS_MARK, channelParams.get(AccessInputItem.API_APPEN_AUDIT_YQG_USERCLASS_MARK));
			extendInfo.put(AccessInputItem.API_APPEN_AUDIT_NWD_CUST_TYPE, channelParams.get(AccessInputItem.API_APPEN_AUDIT_NWD_CUST_TYPE));
			extendInfo.put(AccessInputItem.API_APPEN_AUDIT_NWD_CUST_RISK_LEVEL, channelParams.get(AccessInputItem.API_APPEN_AUDIT_NWD_CUST_RISK_LEVEL));
		}
		//融担透传参数:RD_开头的将融担透传的变量放到扩展信息中
        if( (StringUtils.isNotEmpty(channel) && channel.startsWith(ROUTENAME_CODE_PREFIX))
                && applyRequest.getExtendData() != null){
           extendInfo.putAll(applyRequest.getExtendData());
        }
		// 撞库出参透传给风险
		final boolean accessOutToApplySubmit = configsUtil.commonInGray(CommonGraySwitch.ACCESS_OUT_TO_APPLY_SUBMIT, channel, uid);
		if (accessOutToApplySubmit && channelParams != null && channelParams.containsKey(CommonConsts.RISK_ACCESS_OUTS)) {
			final JSONObject riskAccessOuts = channelParams.getJSONObject(CommonConsts.RISK_ACCESS_OUTS);
			if (riskAccessOuts != null && riskAccessOuts.containsKey(CommonConsts.RISK_IF_SWAP_IN)) {
				extendInfo.put(CommonConsts.RISK_IF_SWAP_IN, riskAccessOuts.get(CommonConsts.RISK_IF_SWAP_IN));
			}
		}
		body.put("extendInfo",extendInfo);

		boolean isNewContract = creditConfig.isNewContract();
        if (isNewContract) body.put("appName","api");
        logger.info( "授信提交信息:{}" , body.toJSONString() );
        ApplyResp applyResp = null ;
        creditResultService.insertApplyCredit(applyRequest.getCuid(),uid,lawId,channel
        		,applyRequest.getApplyNo(),diversionFlag? ApiBusinessTypeEnum.API_LIGHT.name():ApiBusinessTypeEnum.API_ASSET.name());
        try {
        	applyResp = applyCenterFeignClient.channelApply(body);
		} catch (Exception e) {
			logger.error("调用ac系统#channelApply接口异常",e);
			try {
				applyResp = applyCenterFeignClient.channelApply(body);
			} catch (Exception e2) {
				logger.error("重试 调用ac系统#channelApply接口异常",e2);
				throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(),
						ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg() , e2);
			}
		}
        if (!applyResp.isSuccess()) {
        	String errorStr = JSON.toJSONString(applyResp) ;
        	////// E_C_3 基础信息异常 终止
        	if ("E_C_3".equals(applyResp.getErrorCode())) {
        		logger.error("提交ac进件基础校验不通过:{}",errorStr);
        		ApplyResp resp = new ApplyResp();
        		resp.setErrorCode(applyResp.getErrorCode());resp.setSuccess(false);
        		resp.setReturnMessage("提交进件基础校验不通过");
        		throw new TerminationException(resp);
        	}
        	logger.error("提交ac进件不通过: {}",errorStr);
        	throw new ServiceException(ChannelBusinessErrorEnum.SUBMIT_FAIL.getCode(),
					"提交进件不通过" ,  new RuntimeException(StrUtil.format("提交进件不通过:{}",errorStr)));
        } else
			userApplyLogMapper.upualogStatusAndMsgAndApplyInfoByChannelAndUidAndLawid(uid, channel,
                    SubmitStatusEnum.SUBMIT_SUCCESS.name(),SubmitStatusEnum.SUBMIT_SUCCESS.getDesc(),lawId,JSONObject.toJSONString(applyRequest));
        return applyResp ;
	}
	
}
