package cn.caijiajia.channelcore.service.localized;

import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class UserApplyLogLocalService extends BaseLocalService<UserApplyLogWrapMapper, UserApplyLog> {

    @Transactional(propagation = Propagation.NOT_SUPPORTED, transactionManager = "transactionManager")
    public void insertApplyCreditLog(String uid, String lawid, String channel, CreditApplyRequest applyRequest, ApplyResp applyResp, SubmitStatusEnum statusEnum) {
        UserApplyLog userApplyLog = new UserApplyLog();
        userApplyLog.setSerial(applyRequest.getApplyNo());
        userApplyLog.setCuid(applyRequest.getCuid());
        userApplyLog.setUid(uid);
        userApplyLog.setChannel(channel);
        userApplyLog.setLawId(lawid);
        userApplyLog.setApplyInfo(JSONObject.toJSONString(applyRequest));
        userApplyLog.setStatus(statusEnum.name());
        userApplyLog.setMessage(statusEnum.getDesc());
        userApplyLog.setExtInfo(JSONObject.toJSONString(applyResp));
        Date cur = new Date();
        userApplyLog.setCreatedAt(cur);
        userApplyLog.setUpdatedAt(cur);
        insertSelective(userApplyLog);
    }



}