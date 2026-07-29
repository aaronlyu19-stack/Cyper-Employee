package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.common.enums.SettleIssueStatusEnums;
import cn.caijiajia.hbloandeal.common.req.CertIssueSubmitReq;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.domain.SettleCertIssueLog;
import cn.caijiajia.hbloandeal.domain.SettleCertIssueLogExample;
import cn.caijiajia.hbloandeal.mapper.SettleCertIssueLogMapper;
import cn.caijiajia.hbloandeal.util.DateUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.service
 * @BelongsProject: hbloandeal
 * @Description：settle_cert_issue_log 表相关操作
 * @date 6/27/23 3:57 PM
 * @Version 1.0
 */
@Service
public class SettleCertIssueLogService {

    @Autowired
    private Configs configs;

    @Autowired
    private SettleCertIssueLogMapper settleCertIssueLogMapper;

    /**
     * 查询今日对应凭证类型开具次数
     *
     * @param uid
     * @param settleCertType
     */
    public int queryTodayIssueTimes(String uid, String settleCertType) {
        SettleCertIssueLogExample settleCertIssueLogExample = new SettleCertIssueLogExample();
        Date today = DateUtil.conver2Date(DateUtil.convert2Str(new Date(), DateUtil.DATE_FORMAT_WITH_HYPHEN));
        settleCertIssueLogExample.createCriteria()
                .andUidEqualTo(uid)
                .andSettleCertTypeEqualTo(settleCertType)
                .andCreatedAtBetween(today, DateUtil.plusDay(today, 1));
        return settleCertIssueLogMapper.countByExample(settleCertIssueLogExample);
    }

    /**
     * 初始化落入凭证开具log
     *
     * @param bizSerial
     * @param certIssueSubmitReq
     */
    public void initSettleCertIssueLog(String bizSerial, CertIssueSubmitReq certIssueSubmitReq) {
        // 落入log表
        SettleCertIssueLog certIssueLog = new SettleCertIssueLog();
        certIssueLog.setUid(certIssueSubmitReq.getUid());
        certIssueLog.setBizSerial(bizSerial);
        certIssueLog.setSettleCertType(certIssueSubmitReq.getSettleCertType());
        certIssueLog.setIssueApplyDate(DateUtil.convert2Str(new Date(), DateUtil.NYRSF));
        certIssueLog.setEmail(certIssueSubmitReq.getEmail());
        certIssueLog.setIssueOrganization(configs.getSettleCertPageConfBo().getIssueOrganization());
        certIssueLog.setIssueStatus(SettleIssueStatusEnums.PROCESSING.name());
        certIssueLog.setCreatedAt(new Date());
        certIssueLog.setUpdatedAt(new Date());
        settleCertIssueLogMapper.insertSelective(certIssueLog);
    }

    public List<SettleCertIssueLog> queryIssueLogsByUid(String uid) {
        SettleCertIssueLogExample settleCertIssueLogExample = new SettleCertIssueLogExample();
        settleCertIssueLogExample.createCriteria().andUidEqualTo(uid);
        return settleCertIssueLogMapper.selectByExample(settleCertIssueLogExample);
    }

    /**
     * 根据bizserial查询开具记录
     *
     * @param bizSerial
     * @return
     */
    public String queryIssueLogsByBizSerial(String bizSerial) {
        SettleCertIssueLogExample settleCertIssueLogExample = new SettleCertIssueLogExample();
        settleCertIssueLogExample.createCriteria().andBizSerialEqualTo(bizSerial);
        List<SettleCertIssueLog> settleCertIssueLogList = settleCertIssueLogMapper.selectByExample(settleCertIssueLogExample);
        if (CollectionUtils.isNotEmpty(settleCertIssueLogList)) {
            return settleCertIssueLogList.get(0).getSettleCertType();
        } else {
            return "";
        }
    }

    /**
     * @param status
     * @return
     */
    public List<SettleCertIssueLog> queryIssueLogByStatus(String status) {
        SettleCertIssueLogExample settleCertIssueLogExample = new SettleCertIssueLogExample();
        settleCertIssueLogExample.createCriteria().andIssueStatusEqualTo(status);
        return settleCertIssueLogMapper.selectByExample(settleCertIssueLogExample);
    }
}
