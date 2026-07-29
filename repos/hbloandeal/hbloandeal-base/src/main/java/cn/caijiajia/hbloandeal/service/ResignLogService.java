package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.cardengine.common.constant.SignCardResultCode;
import cn.caijiajia.hbloandeal.common.enums.BaseResutStatusEnums;
import cn.caijiajia.hbloandeal.common.req.ResignLocationInfoInsertReq;
import cn.caijiajia.hbloandeal.domain.ResignLog;
import cn.caijiajia.hbloandeal.domain.ResignLogExample;
import cn.caijiajia.hbloandeal.mapper.ResignLogMapper;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * resign_log 表对应的操作
 *
 * @author hh～～
 * @date 2022/6/30 2:59 PM
 */
@Service
public class ResignLogService {

    @Autowired
    private ResignLogMapper resignLogMapper;


    /**
     * 查询dayNum 天内签约数据信息
     *
     * @param dayNum
     * @param uid
     * @return
     */
    public List<ResignLog> getResignLogListByTime(Integer dayNum, String uid) {
        if (Objects.isNull(dayNum) || 0 == dayNum) {
            return null;
        }
        ResignLogExample resignLogExample = new ResignLogExample();
        resignLogExample.createCriteria()
                .andUidEqualTo(uid)
                .andSignStatusEqualTo(BaseResutStatusEnums.SUCCESS.name())
                .andUpdatedAtBetween( DateUtil.minusDay(new Date(), dayNum),new Date());
        return resignLogMapper.selectByExample(resignLogExample);
    }

    /**
     * 重签约落入签约记录
     *
     * @param reSignScene
     * @param reSignType
     * @param seqNo
     */
    public void insertResignInfoByScene(String reSignScene, String reSignType, String seqNo, String uid) {
        ResignLog resignLog = new ResignLog();
        resignLog.setUid(uid);
        resignLog.setSignScene(reSignScene);
        resignLog.setSignType(reSignType);
        resignLog.setSignStatus(BaseResutStatusEnums.INIT.name());
        resignLog.setSeqNo(seqNo);
        resignLog.setCreatedAt(new Date());
        resignLog.setUpdatedAt(new Date());
        resignLogMapper.insertSelective(resignLog);
    }

    /**
     * 根据seqNo 查询重签约记录
     *
     * @param seqNo
     * @return
     */
    public ResignLog selectResignLogBySeqNo(String seqNo) {
        ResignLogExample resignLogExample = new ResignLogExample();
        resignLogExample.createCriteria().andSeqNoEqualTo(seqNo);
        List<ResignLog> resignLogs = resignLogMapper.selectByExample(resignLogExample);
        if (CollectionUtils.isNotEmpty(resignLogs)) {
            return resignLogs.get(0);
        } else {
            return null;
        }

    }

    /**
     * 根据动码验证状态更新重签约记录
     *
     * @param seqNo
     * @param transStatus
     */
    public void updateResignLogByVerifyStatus(String seqNo, String transStatus) {
        try {
            if (StringUtils.isBlank(seqNo) || StringUtils.isBlank(transStatus)) {
                return;
            }
            ResignLogExample example = new ResignLogExample();
            example.createCriteria().andSeqNoEqualTo(seqNo);
            List<ResignLog> resignLogs = resignLogMapper.selectByExample(example);
            if (CollectionUtils.isEmpty(resignLogs)) {
                return;
            } else {
                ResignLog resignLog = resignLogs.get(0);
                resignLog.setSignStatus(transStatus);
                resignLog.setUpdatedAt(new Date());
                resignLogMapper.updateByPrimaryKeySelective(resignLog);
            }
        } catch (Exception e) {

        }
    }
}
