package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.common.enums.SettleIssueStatusEnums;
import cn.caijiajia.hbloandeal.common.req.CertIssueSubmitReq;
import cn.caijiajia.hbloandeal.common.resp.SettleOrderdResp;
import cn.caijiajia.hbloandeal.domain.SettleCertInfo;
import cn.caijiajia.hbloandeal.domain.SettleCertInfoExample;
import cn.caijiajia.hbloandeal.mapper.SettleCertInfoMapper;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.service
 * @BelongsProject: hbloandeal
 * @Description：settle_cert_info 表相关操作
 * @date 6/27/23 3:57 PM
 * @Version 1.0
 */
@Service
public class SettleCertInfoService {

    @Autowired
    private SettleCertInfoMapper settleCertInfoMapper;

    /**
     * 初始化settle_cert_info 信息
     *
     * @param bizSerial
     * @param certIssueSubmitReq
     */
    public void initSettleCertInfo(String bizSerial, CertIssueSubmitReq certIssueSubmitReq) {
        List<SettleOrderdResp.OrderInfo> orderNoList = certIssueSubmitReq.getOrderNoList();
        SettleCertInfo settleCertInfo = new SettleCertInfo();
        settleCertInfo.setUid(certIssueSubmitReq.getUid());
        settleCertInfo.setBizSerial(bizSerial);
        orderNoList.forEach(orderInfo -> {
                    settleCertInfo.setIssueStatus(SettleIssueStatusEnums.INIT.name());
                    settleCertInfo.setOrderNo(orderInfo.getOrderNo());
                    settleCertInfo.setLendAmt(MoneyUtil.yuanStr2FenInteger(orderInfo.getOrderAmount()));
                    settleCertInfo.setLentDate(DateUtil.convert2Str(orderInfo.getLendDate(), DateUtil.DATE_FORMAT_WITH_NYRSFM));
                    settleCertInfo.setSettleDate(DateUtil.convert2Str(orderInfo.getSettledDate(), DateUtil.DATE_FORMAT_WITH_NYRSFM));
                    settleCertInfoMapper.insertSelective(settleCertInfo);
                }
        );
    }


    /**
     * 查询开具信息by bizSerial
     *
     * @param bizSerial
     * @return
     */
    public List<SettleCertInfo> queryIssueInfosByBizSerial(String bizSerial) {
        SettleCertInfoExample settleCertInfoExample = new SettleCertInfoExample();
        settleCertInfoExample.createCriteria().andBizSerialEqualTo(bizSerial);
        return settleCertInfoMapper.selectByExample(settleCertInfoExample);
    }

    /**
     * 查询开具信息by bizSerial +issueStatus
     *
     * @param bizSerial
     * @return
     */
    public List<SettleCertInfo> queryIssueInfos(String bizSerial, List<String> issueStatus) {
        SettleCertInfoExample settleCertInfoExample = new SettleCertInfoExample();
        settleCertInfoExample.createCriteria().andBizSerialEqualTo(bizSerial).andIssueStatusIn(issueStatus);
        return settleCertInfoMapper.selectByExample(settleCertInfoExample);
    }
}
