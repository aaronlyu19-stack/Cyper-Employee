package cn.caijiajia.user.consumer;

import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.user.common.constant.*;
import cn.caijiajia.user.common.msg.CleanUserWechatDataMsg;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.dao.ThirdPartyUserGzhProxy;
import cn.caijiajia.user.domain.UserWechatDataDetail;
import cn.caijiajia.user.domain.UserWechatDataDetailExample;
import cn.caijiajia.user.domain.UserWechatDataLog;
import cn.caijiajia.user.mapper.UserWechatDataDetailMapper;
import cn.caijiajia.user.service.CleanWechatDataService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

import static java.util.stream.Collectors.groupingBy;

/**
 * 工单: 清除用户微信数据
 *
 * @author gaolong
 * @date 2020/2/27
 */
@Slf4j
@Component
public class CleanUserWechatDataConsumer {

    @Resource
    private CleanWechatDataService cleanWechatDataService;

    @Resource
    private UserWechatDataDetailMapper userWechatDataDetailMapper;

    @Resource
    private ThirdPartyUserGzhProxy thirdPartyUserGzhProxy;

    @Resource
    private DistributedLock distributedLock;

    @Autowired
    private SwitchConfig switchConfig;

    public void cleanUserWechatData(@Payload String message) {
        if (Objects.equals(switchConfig.getMigrateWechatUnbindToUserauth(), 1)) {
            log.info("已经迁移微信解绑功能到userauth");
            return;
        }

        log.info("user系统接收到cleanUserWechatData消息：{}", message);
        if (StringUtils.isBlank(message)) {
            log.error("清除用户微信数据工单审核消息体为空");
            return;
        }
        CleanUserWechatDataMsg wechatDataMsg = new CleanUserWechatDataMsg();
        try {
            log.info("清除用户微信数据工单审核消息体:{}", message);
            JSONObject jsonObject = JSONObject.parseObject(message);
            String dataMap = jsonObject.getString("dataMap");
            wechatDataMsg.setStatus(jsonObject.getString("status"));
            wechatDataMsg.setOperator(jsonObject.getString("operator"));
            wechatDataMsg.setDataMap(JSON.parseObject(dataMap, CleanUserWechatDataMsg.DataMap.class));
            String batchNo = wechatDataMsg.getDataMap().getBatchNo();
            String operator = wechatDataMsg.getOperator();
            if (ProcessStatusEnum.STATUS_APPROVED.name().equals(wechatDataMsg.getStatus())) {
                UserWechatDataLog userWechatDataLog = cleanWechatDataService.getUserWechatDataLog(batchNo);
                if (UserConstants.CLEAN_WECHAT_TYPE_FILE.equals(wechatDataMsg.getDataMap().getType())) {
                    Set<String> csvFileDetail = cleanWechatDataService.getCsvFileDetail(userWechatDataLog.getUserData());
                    csvFileDetail.forEach(openid -> handleCleanWechatData(wechatDataMsg, openid));
                } else {
                    String userData = userWechatDataLog.getUserData();
                    if (StringUtils.isNotBlank(userData)) {
                        String[] data = userData.split(",");
                        for (int i = 0; i < data.length; i++) {
                            handleCleanWechatData(wechatDataMsg, data[i]);
                        }
                    }
                }
                userWechatDataLog.setReviewer(operator);
                // 根据执行结果, 更新记录表信息
                updateUserWechatLog(userWechatDataLog);
            } else if (ProcessStatusEnum.STATUS_REJECTED.name().equals(wechatDataMsg.getStatus()) ||
                    ProcessStatusEnum.STATUS_EXPIRED.name().equals(wechatDataMsg.getStatus())) {
                // 审核踢退或过期, 更新改批次为已审核不通过
                UserWechatDataLog record = new UserWechatDataLog();
                record.setReviewer(operator);
                record.setAuditStatus(CleanWechatAuditEnum.REFUSED.name());
                cleanWechatDataService.updateCleanWechatLog(batchNo, record);
            }
        } catch (Exception e) {
            log.error("清除用户微信数据工单审核消息,处理失败:{}", e);
        }
    }

    private void handleCleanWechatData(CleanUserWechatDataMsg wechatDataMsg, String uid) {
        if (StringUtils.isBlank(uid)) {
            return;
        }
        UserWechatDataDetail record = new UserWechatDataDetail();
        String key = UserConstants.CLEAN_WECHAT + ":" + wechatDataMsg.getDataMap().getBatchNo() + uid;
        try {
            distributedLock.lock(key);
            // 更新为解绑状态
            int res = thirdPartyUserGzhProxy.delWechatData(uid);
            if (res > 0) {
                record.setBindStatus(CleanWechatBindEnum.UNTIE.name());
                record.setStatus(ExecuteStatusEnum.SUCCESS.name());
            } else {
                record.setBindStatus(CleanWechatBindEnum.DELETE.name());
                record.setStatus(ExecuteStatusEnum.FAILED.name());
            }
            String batchNo = wechatDataMsg.getDataMap().getBatchNo();
            String type = wechatDataMsg.getDataMap().getType();
            Date date = new Date();
            record.setBatchNo(batchNo);
            if (CleanWechatTypeEnum.UID.name().equals(type)) {
                record.setUid(uid);
            } else if (CleanWechatTypeEnum.OPENID.name().equals(type) ||
                    CleanWechatTypeEnum.FILE.name().equals(type)) {
                record.setOpenid(uid);
            }
            record.setCreatedAt(date);
            record.setUpdatedAt(date);
            int count = countUserWechatDataDetail(batchNo, type, uid);
            if (count == 0) {
                userWechatDataDetailMapper.insertSelective(record);
            }
        } catch (Exception e) {
            log.error("更新用户微信数据状态失败:{}", e);
        } finally {
            distributedLock.unlock(key);
        }
    }

    private int countUserWechatDataDetail(String batchNo, String type, String data){
        UserWechatDataDetailExample example = new UserWechatDataDetailExample();
        UserWechatDataDetailExample.Criteria criteria = example.createCriteria().andBatchNoEqualTo(batchNo);
        if (CleanWechatTypeEnum.UID.name().equals(type)) {
            criteria.andUidEqualTo(data);
        } else if (CleanWechatTypeEnum.OPENID.name().equals(type) ||
                CleanWechatTypeEnum.FILE.name().equals(type)) {
            criteria.andOpenidEqualTo(data);
        }
        List<UserWechatDataDetail> wechatDataDetailList = userWechatDataDetailMapper.selectByExample(example);
        return wechatDataDetailList.size();
    }

    /**
     * 根据执行结果, 更新记录表信息
     *
     * @param userWechatDataLog
     */
    private void updateUserWechatLog(UserWechatDataLog userWechatDataLog) {
        String batchNo = userWechatDataLog.getBatchNo();
        List<UserWechatDataDetail> wechatDataDetailList = cleanWechatDataService.getUserWechatDataDetailByBatchNo(batchNo);
        Map<String, List<UserWechatDataDetail>> map = wechatDataDetailList.stream().collect(groupingBy(UserWechatDataDetail::getStatus));
        int successNum = map.get(ExecuteStatusEnum.SUCCESS.name()) != null ? map.get(ExecuteStatusEnum.SUCCESS.name()).size() : 0;
        int failNum = map.get(ExecuteStatusEnum.FAILED.name()) != null ? map.get(ExecuteStatusEnum.FAILED.name()).size() : 0;
        userWechatDataLog.setAuditStatus(CleanWechatAuditEnum.PASSED.name());
        userWechatDataLog.setSuccessNum(successNum);
        userWechatDataLog.setFailNum(failNum);
        cleanWechatDataService.updateCleanWechatLog(batchNo, userWechatDataLog);
    }
}
