package cn.caijiajia.channelcore.difference.eleme.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.eleme.constants.ElemeSystemConstant;
import cn.caijiajia.channelcore.difference.eleme.entity.mqdto.ElemeCreditApplyNotifyBo;
import cn.caijiajia.channelcore.difference.eleme.entity.mqdto.ElemeNotifOutDTO;
import cn.caijiajia.channelcore.difference.eleme.enums.RespElemeSysCode;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.H5CreditApplyRequest;
import cn.caijiajia.channelcore.entity.mqdto.UploadTdActionData;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.common.track.action.TrackActionUploadService;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 饿了么用户授信提交消息
 */
@Slf4j
@RabbitMqHandler(routeName = ElemeSystemConstant.ROUTENAME_CODE, routeKey = "channelcore.queue.h5api.applySubmit", describe = "【消息】饿了么用户授信提交消息")
public class ElemeApplySubmitRabbitMqHandler extends AbsRabbitmqHandlerService<H5CreditApplyRequest, RabbitMqProcessResponse> {
    @Resource
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Resource
    private TrackActionUploadService trackActionUpload;
    @Resource
    private ICreditResultService creditResultService;
    @Resource
    private CommonService commonService;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private UserInfoWrapMapper userInfoWrapMapper;

    @Override
    public void verifyParameter(H5CreditApplyRequest request) throws BizException {

    }

    @Override
    public RabbitMqProcessResponse handle(H5CreditApplyRequest request) throws ServiceException {
        logger.info("饿了么接收用户授信提交消息:{}", JSONObject.toJSON(request));
        String channel = HttpReqContextLocal.getChannel();
        //保存授信日志和授信记录表
        saveApplyInfo(request);

        UserInfo userInfo = userInfoWrapMapper.queryByUidAndChannel(request.getUid(), channel);
        ElemeCreditApplyNotifyBo notifyBo = ElemeCreditApplyNotifyBo.builder().build();
        notifyBo.setUserId(userInfo.getCuid());
        notifyBo.setCreditNo(request.getLawId());
        //通知第三方
        ElemeNotifOutDTO notifOut = commonService.egressPost(channel, "creditApplyNotify", notifyBo, ElemeNotifOutDTO.class);
        if (notifOut == null || !RespElemeSysCode.SUCCESS.getCode().equals(notifOut.getCode())) {
            throw new ServiceException(new RuntimeException(notifOut.getMessasge()));
        }
        return convertToDto(null);
    }

    //    @Transactional(rollbackFor = Exception.class)
    void saveApplyInfo(H5CreditApplyRequest request) {
        String uid = request.getUid();
        String channel = HttpReqContextLocal.getChannel();
        UserInfo userInfo = userInfoWrapMapper.queryByUidAndChannel(request.getUid(), channel);
        //保存授信日志记录 bus_user_apply_log
        UserApplyLog ualog = userApplyLogWrapMapper.getUserApplyLogByLawId(request.getLawId());
        if (ualog == null) {
            insertApplyCreditLog(request, userInfo);
        }

        //保存授信记录
        UserApply ua = userApplyWrapMapper.getUserApply(userInfo.getUid(), request.getApplyChannel());
        if (ua == null) {
            creditResultService.insertApplyCredit(userInfo.getCuid(), request.getUid(), request.getLawId(), channel, request.getLawId(),null);
            //提交风控成功后上报ocr，人脸识别，银行卡信息和基本信息，申完行为
            String mobile = request.getApplyInfoBO().getUserBaseInfoBO().getMobile();
            trackActionUpload.uploadAction(uid, mobile, UploadTdActionData.Type.IDENTITY_AUTH_COUNTS);
            trackActionUpload.uploadAction(uid, mobile, UploadTdActionData.Type.AFR_COUNTS);
            trackActionUpload.uploadAction(uid, mobile, UploadTdActionData.Type.PEOPLE_INFO_COUNTS);
            trackActionUpload.uploadAction(uid, mobile, UploadTdActionData.Type.AUTO_AUDIT_COUNTS);
            trackActionUpload.uploadApplyComplete(uid, request.getLawId(), request.getApplyInfoBO().getUserBaseInfoBO().getName());
        }

    }

    private void insertApplyCreditLog(H5CreditApplyRequest request, UserInfo userInfo) {


        UserApplyLog userApplyLog = new UserApplyLog();
        userApplyLog.setSerial(request.getLawId());
        userApplyLog.setCuid(userInfo.getCuid());
        userApplyLog.setUid(request.getUid());
        userApplyLog.setChannel(userInfo.getChannel());
        userApplyLog.setLawId(request.getLawId());
        userApplyLog.setApplyInfo(JSONObject.toJSONString(request));
        userApplyLog.setStatus(SubmitStatusEnum.SUBMIT_SUCCESS.name());
        userApplyLog.setMessage(SubmitStatusEnum.SUBMIT_SUCCESS.getDesc());
        userApplyLog.setExtInfo(null);
        Date cur = new Date();
        userApplyLog.setCreatedAt(cur);
        userApplyLog.setUpdatedAt(cur);
        userApplyLogWrapMapper.insertSelective(userApplyLog);
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }


}
