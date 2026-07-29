package cn.caijiajia.channelcore.service.common.credit.impl;

import cn.caijiajia.applycenter.common.bo.apply.ApplyInfoBO;
import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyLogMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.integration.http.feign.productbase.ProductBaseFeignClient;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.credit.ICreditApplyService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.common.track.action.TrackActionUploadService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.service.localized.UserApplyLogLocalService;
import cn.caijiajia.channelcore.utilities.convert.ModelConvertUtil;
import cn.caijiajia.loanutil.enums.AuditStatus;
import cn.caijiajia.productbase.common.resp.UserProductInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author xun.wang
 * @description CreditApplyServiceImpl
 * @date 2020/6/2 4:49 下午
 */
@Slf4j
@Service
public class CreditApplyServiceImpl implements ICreditApplyService {

    @Resource
    private UserInfoWrapMapper userInfoWrapMapper;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private UserApplyLogLocalService userApplyLogLocalService;
    @Resource
    private ApplyCenterFeignClient applyCenterFeignClient;
    @Autowired
    private BizFlowStatelessClient bizFlowStatelessClient;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ProductBaseFeignClient productBaseFeignClient;
    @Resource
    private TrackActionUploadService trackActionUpload;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private UserApplyLogMapper userApplyLogMapper;
    @Resource
    private ICreditResultService creditResultService;
    @Autowired
    private BizFlowExeService bizFlowExeService;

    @Override
    public BizflowResp<BizContext> startCreditApplyBizFlow(String channel, Map<String, Object> facts, BizContext requestParam,String bizSerial) {
        JSONObject channelParams=configsUtil.getChannelParam(channel);
        if(null==channelParams){
            log.warn("授信申请渠道:{}不存在..",channel);
            throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR);
        }
        String bizKey=channelParams.getString("creditApplyBizFlowNo");

        return bizFlowExeService.runBizFlowStateless(bizKey,bizSerial,requestParam,facts);
    }

    @Deprecated
    @Override
    public ApplyResp creditApply( String uid,String lawId,String channel, CreditApplyRequest applyRequest){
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
        ApplyResp applyResp=null;
        SubmitStatusEnum submitStatusEnum=SubmitStatusEnum.SUBMIT_SUCCESS;

        try {
            applyResp=riskCreditApply(applyRequest,uid,lawId,channel);
            if (!applyResp.isSuccess()) {
                log.warn(">>>>调用风控进件错误,Resp:{};Req:{}", JSON.toJSONString(applyResp), JSON.toJSON(applyRequest));
                throw new ServiceException(ChannelBusinessErrorEnum.SUBMIT_FAIL.getCode(),"授信提交失败！");
            }

            //提交风控成功后上报ocr，人脸识别，银行卡信息和基本信息，申完行为
            trackActionUpload.applyCompleteUpload(uid,lawId,applyRequest);

            //添加授信记录
            creditResultService.insertApplyCredit(user.getCuid(),uid,lawId,channel,applyNo,null);
        }catch (ServiceException se){
            submitStatusEnum=SubmitStatusEnum.SUBMIT_FAIL;
            log.warn("channelcore授信申请业务异常: {}", se.getMessage());
            throw se;
        }catch (Exception e) {
            log.warn("channelcore授信申请异常: {}", JSON.toJSONString(applyRequest) , e);
            submitStatusEnum=SubmitStatusEnum.SUBMIT_FAIL;
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "授信提交异常！");
        }finally {
            //保存授信日志记录  (有则更新，无则插入)
            this.saveOrUpdateApplyLog(uid,lawId,channel,applyRequest,applyResp,submitStatusEnum);
        }
        return applyResp;
    }

    private ApplyResp riskCreditApply(CreditApplyRequest applyRequest, String uid, String lawId, String channel) {
        JSONObject channelParam=configsUtil.getChannelParam(channel);
        String applyTemplate=channelParam.getString("creditTemplate");
        if(StringUtils.isBlank(applyTemplate)){
            log.error("授信申请,渠道:{} 授信模板未配置..",channel);
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR);
        }
        String applyChannel=channelParam.getString("applyChannel");
        if(StringUtils.isBlank(applyChannel)){
            log.error("授信申请,渠道:{}申请渠道未配置..",channel);
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR);
        }

        JSONObject body=new JSONObject();
        body.put("uid",uid);
        body.put("lawId",lawId);
        body.put("applyInfoBO",applyRequest);
        body.put("applyChannel",applyChannel);
        body.put("applyTemplate",applyTemplate);
        body.put("async",false);
        body.put("decisionInfo",null);
        body.put("apiChannel",channel);

        // 扩展信息(直接透传给风险)
        Map<String,Object> extendInfo=new HashMap<>();
        Object pid=applyRequest.getChannelParams()==null?""
                :applyRequest.getChannelParams().get("api_appen_audit_bryc_pid");
        extendInfo.put("api_appen_audit_bryc_pid",pid);
        Object yqgUserclassMark=applyRequest.getChannelParams()==null?""
                :applyRequest.getChannelParams().get("api_appen_audit_yqg_userclass_mark");
        extendInfo.put("api_appen_audit_yqg_userclass_mark",yqgUserclassMark);
        body.put("extendInfo",extendInfo);

        Boolean isNewContract=channelParam.getBoolean("isNewContract");
        if(null != isNewContract && isNewContract){
            body.put("appName","api");
        }
        log.info("授信提交信息:{}",body.toJSONString());
        return applyCenterFeignClient.channelApply(body);
    }

    private ApplyInfoBO convertToApplyInfoBo( CreditApplyRequest applyRequest){
        ApplyInfoBO applyInfoBO=ModelConvertUtil.cloneBean(applyRequest,ApplyInfoBO.class);
        return applyInfoBO;
    }

    @Override
    public boolean hasApiCredit(String uid) {
        int count=userApplyWrapMapper.countUserApply(uid);
        if(count>0){
            log.info("用户id:{}在导流平台存在授信..",uid);
            return false;
        }
        //查询productbase
        UserProductInfoResp productInfo= productBaseFeignClient.getUserProductInfo(uid);
        if(null==productInfo){
            return true;
        }
        AuditStatus auditStatus=productInfo.getAuditStatus();
        if(null==auditStatus || AuditStatus.CREATED==auditStatus){
            return true;
        }
        return false;
    }

    private void saveOrUpdateApplyLog(String uid, String lawId, String channel, CreditApplyRequest applyRequest,
                                      ApplyResp applyResp, SubmitStatusEnum submitStatusEnum){
        UserApplyLog userApplyLog=userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(applyRequest.getApplyNo(),channel);
        if(userApplyLog==null){
            userApplyLogLocalService.insertApplyCreditLog(uid,lawId,channel,applyRequest,applyResp,submitStatusEnum);
        }else {
            UserApplyLog record=new UserApplyLog();
            record.setId(userApplyLog.getId());
            record.setApplyInfo(JSONObject.toJSONString(applyRequest));
            record.setExtInfo(JSONObject.toJSONString(applyResp));
            record.setStatus(submitStatusEnum.name());
            record.setMessage(submitStatusEnum.getDesc());
            userApplyLog.setUpdatedAt(new Date());
            userApplyLogMapper.updateByPrimaryKeySelective(record);
        }
    }
}
