package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.common.constant.TransStatusEnum;
import cn.caijiajia.hbloandeal.common.resp.RepayLogResp;
import cn.caijiajia.hbloandeal.domain.RepayLog;
import cn.caijiajia.hbloandeal.domain.RepayLogExample;
import cn.caijiajia.hbloandeal.mapper.RepayLogMapper;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.loanproduct.common.constant.RepayChannelEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author shehong
 * @date 2019/7/23
 */
@Service
@Slf4j
public class RepayLogService {

    @Resource
    private RepayLogMapper repayLogMapper;

    @Resource
    private ModelMapper modelMapper;

    public RepayLog queryRepayLogBySubmitNo(String submitNo) {
        if (StringUtils.isEmpty(submitNo)) {
            return null;
        }
        RepayLogExample repayLogExample = new RepayLogExample();
        repayLogExample.createCriteria().andSubmitNoEqualTo(submitNo);
        List<RepayLog> repayLogs = repayLogMapper.selectByExample(repayLogExample);
        if (CollectionUtils.isEmpty(repayLogs)) {
            return null;
        }
        return repayLogs.get(0);
    }

    public RepayLog queryByRepayLogId(String repayLogId) {
        if (StringUtils.isEmpty(repayLogId)) {
            return null;
        }
        RepayLogExample repayLogExample = new RepayLogExample();
        repayLogExample.createCriteria().andRepayLogIdEqualTo(repayLogId);
        List<RepayLog> repayLogs = repayLogMapper.selectByExample(repayLogExample);
        if (CollectionUtils.isEmpty(repayLogs)) {
            return null;
        }
        return repayLogs.get(0);
    }

    /**
     * 根据还款请求ID查询还款记录，包括BLOBs数据。
     *
     * @param repayLogId 还款请求的唯一标识符。
     * @return 如果找到匹配的还款记录，则返回该记录；如果未找到或传入的ID为空，则返回null。
     */
    public RepayLog queryByRepayLogIdWithBLOBs(String repayLogId) {
        // 检查传入的还款请求ID是否为空
        if (StringUtils.isEmpty(repayLogId)) {
            return null;
        }
        // 构建查询条件
        RepayLogExample repayLogExample = new RepayLogExample();
        repayLogExample.createCriteria().andRepayLogIdEqualTo(repayLogId);
        // 执行查询
        List<RepayLog> repayLogs = repayLogMapper.selectByExampleWithBLOBs(repayLogExample);
        // 检查查询结果是否为空
        if (CollectionUtils.isEmpty(repayLogs)) {
            return null;
        }
        // 返回查询到的第一个还款记录
        return repayLogs.get(0);
    }

    public RepayLog queryRepayLogByUid(String uid, String repayToken) {
        RepayLogExample repayLogExample = new RepayLogExample();
        repayLogExample.createCriteria().andUidEqualTo(uid).andRepayTokenEqualTo(repayToken);
        List<RepayLog> repayLogs = repayLogMapper.selectByExample(repayLogExample);
        if (CollectionUtils.isEmpty(repayLogs)) {
            return null;
        }
        return repayLogs.get(0);
    }


    public List<RepayLog> queryByParentLogId(String parentLogId) {
        if (StringUtils.isEmpty(parentLogId)) {
            return null;
        }
        RepayLogExample repayLogExample = new RepayLogExample();
        repayLogExample.createCriteria().andParentLogIdEqualTo(parentLogId);
        return repayLogMapper.selectByExampleWithBLOBs(repayLogExample);
    }


    public void updateRepayLogStatus(RepayLog repayLog) {
        if (StringUtils.isEmpty(repayLog.getRepayLogId())) {
            return;
        }
        RepayLog updateRepayLog = new RepayLog();
        updateRepayLog.setRepayLogId(repayLog.getRepayLogId());
        updateRepayLog.setStatus(repayLog.getStatus());
        updateRepayLog.setSuccessAmount(repayLog.getSuccessAmount());
        if (StringUtils.isNotEmpty(repayLog.getFailCause())) {
            updateRepayLog.setFailCause(repayLog.getFailCause());
        }
        if (StringUtils.isNotEmpty(repayLog.getFailedCode())) {
            updateRepayLog.setFailedCode(repayLog.getFailedCode());
        }
        if (StringUtils.isNotEmpty(repayLog.getExtend())) {
            updateRepayLog.setExtend(repayLog.getExtend());
        }
        RepayLogExample updateExample = new RepayLogExample();
        updateExample.createCriteria().andRepayLogIdEqualTo(repayLog.getRepayLogId());
        repayLogMapper.updateByExampleSelective(updateRepayLog, updateExample);
    }

    public void updateByPrimaryKeySelective(RepayLog repayLog) {
        repayLogMapper.updateByPrimaryKeySelective(repayLog);
    }

    /**
     * 插入流水
     *
     * @param repayLog
     */
    public void insertRepayLog(RepayLog repayLog) {
        repayLogMapper.insertSelective(repayLog);
    }

    public RepayLogResp queryRepayLogByRepayLogId(String repayLogId) {
        if (StringUtils.isEmpty(repayLogId)) {
            return null;
        }
        RepayLogExample repayLogExample = new RepayLogExample();
        repayLogExample.createCriteria().andRepayLogIdEqualTo(repayLogId);
        List<RepayLog> repayLogs = repayLogMapper.selectByExample(repayLogExample);
        if (CollectionUtils.isEmpty(repayLogs)) {
            return null;
        }
        RepayLog repayLog = repayLogs.get(0);
        RepayLogResp repayLogResp = new RepayLogResp();
        modelMapper.map(repayLog, repayLogResp);
        return repayLogResp;
    }

    /**
     * 获取结清减免金额
     *
     * @param repayLog
     * @return
     */
    public int getDeductAmount(RepayLog repayLog) {
        int breakAmount = 0;
        if (BooleanUtils.isNotTrue(repayLog.getIsPack())) {
            if (StringUtils.isNotEmpty(repayLog.getExtend())) {
                Map extendMap = JSONObject.parseObject(repayLog.getExtend(), Map.class);
                if (extendMap != null && extendMap.get("repayDeductedAmount") != null && (Integer) extendMap.get("repayDeductedAmount") > 0) {
                    breakAmount = (Integer) extendMap.get("repayDeductedAmount");
                }
            }
        } else {
            List<RepayLog> childTransLogs = queryByParentLogId(repayLog.getRepayLogId());
            if (CollectionUtils.isNotEmpty(childTransLogs)) {
                for (RepayLog log : childTransLogs) {
                    if (StringUtils.isNotEmpty(log.getExtend())) {
                        Map extendMap = JSONObject.parseObject(log.getExtend(), Map.class);
                        if (extendMap != null && extendMap.get("repayDeductedAmount") != null && (Integer) extendMap.get("repayDeductedAmount") > 0) {
                            breakAmount += (Integer) extendMap.get("repayDeductedAmount");
                        }
                    }
                }
            }
        }

        return breakAmount;
    }

    public List<RepayLog> getWeChatUnknownList(String date) {
        if (StringUtils.isEmpty(date)) {
            return null;
        }
        RepayLogExample repayLogExample = new RepayLogExample();
        repayLogExample.createCriteria()
                .andCreatedAtBetween(DateUtil.convert2Date(date, "start"), DateUtil.convert2Date(date, "end"))
                .andStatusEqualTo(TransStatusEnum.REPAYMENT_UNKNOWN.name())
                .andRepayChannelEqualTo(RepayChannelEnum.WECHAT.name())
                .andSubmitNoIsNull();
        List<RepayLog> repayLogs = repayLogMapper.selectByExample(repayLogExample);
        if (CollectionUtils.isEmpty(repayLogs)) {
            return null;
        }
        return repayLogs;
    }

    public List<RepayLog> queryRepayLogListByOrderNo(String uid, List<String> orderNoList) {
        if (CollectionUtils.isEmpty(orderNoList)) {
            return null;
        }
        RepayLogExample repayLogExample = new RepayLogExample();
        repayLogExample.createCriteria().andUidEqualTo(uid).andOrderNoIn(orderNoList).andSubmitNoIsNotNull();
        repayLogExample.setOrderByClause("created_at desc");
        List<RepayLog> repayLogs = repayLogMapper.selectByExample(repayLogExample);
        if (CollectionUtils.isEmpty(repayLogs)) {
            return null;
        }
        return repayLogs;
    }

    public List<RepayLog> queryRepayLogListByRepayToken(String uid, String repayToken) {
        if (StringUtils.isEmpty(repayToken)) {
            return null;
        }
        RepayLogExample repayLogExample = new RepayLogExample();
        repayLogExample.createCriteria().andUidEqualTo(uid).andRepayTokenEqualTo(repayToken);
        repayLogExample.setOrderByClause("created_at desc");
        List<RepayLog> repayLogs = repayLogMapper.selectByExample(repayLogExample);
        if (CollectionUtils.isEmpty(repayLogs)) {
            return null;
        }
        return repayLogs;
    }

    /**
     * 查询今日非失败状态还款记录
     *
     * @param uid
     * @return
     */
    public List<RepayLog> queryRepayLogToday(String uid) {
        try {
            RepayLogExample repayLogExample = new RepayLogExample();
            repayLogExample.createCriteria()
                    .andUidEqualTo(uid)
                    .andCreatedAtGreaterThan(DateUtil.getStartDateTimeOfDay(new Date()).toDate())
                    .andStatusNotEqualTo(TransStatusEnum.PAY_FAILED.name())
                    .andOrderNoIsNotNull();
            repayLogExample.setOrderByClause("created_at desc");
            List<RepayLog> repayLogs = repayLogMapper.selectByExample(repayLogExample);
            if (CollectionUtils.isEmpty(repayLogs)) {
                return null;
            }
            return repayLogs;
        } catch (Exception e) {
            return null;
        }
    }
}
