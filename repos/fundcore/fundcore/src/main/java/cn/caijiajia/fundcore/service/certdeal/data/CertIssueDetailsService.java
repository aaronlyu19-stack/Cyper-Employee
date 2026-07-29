package cn.caijiajia.fundcore.service.certdeal.data;

import cn.caijiajia.bankgateway.common.bo.cert.IssueDetailsReq;
import cn.caijiajia.bankgateway.common.bo.cert.IssueInfoInsertReq;
import cn.caijiajia.fundcore.enums.CertIssueStatusEnum;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.CertIssueDetails;
import cn.caijiajia.fundcore.domain.CertIssueDetailsExample;
import cn.caijiajia.fundcore.mapper.CertIssueDetailsMapper;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.sunline.common.StringUtils;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundcore.service.certdeal.data
 * @BelongsProject: fundcore
 * @Description：cert_issue_details 表相关处理
 * @date 4/25/23 11:09 AM
 * @Version 1.0
 */
@Service
public class CertIssueDetailsService {

    @Autowired
    private CertIssueDetailsMapper certIssueDetailsMapper;

    public List<CertIssueDetails> queryCertIssueDetails(String batcnNo, String bankCode) {
        CertIssueDetailsExample certDataInfoExample = new CertIssueDetailsExample();
        certDataInfoExample.createCriteria().andBankCodeEqualTo(bankCode).andBatchNoEqualTo(batcnNo);
        return certIssueDetailsMapper.selectByExample(certDataInfoExample);
    }

    /**
     * 查询凭证开具详情信息
     *
     * @param issueDetailsReq
     * @return
     */
    public List<CertIssueDetails> queryCertIssueDetails(IssueDetailsReq issueDetailsReq) {
        CertIssueDetailsExample certDataInfoExample = new CertIssueDetailsExample();
        CertIssueDetailsExample.Criteria criteria = certDataInfoExample.createCriteria();
        criteria.andBankCodeEqualTo(issueDetailsReq.getBankCode());
        if (StringUtils.isNotBlank(issueDetailsReq.getHandleStatus())) {
            criteria.andIssueStatusEqualTo(issueDetailsReq.getHandleStatus());
        }
        if (StringUtils.isNotBlank(issueDetailsReq.getUid())) {
            criteria.andUidLike("%" + issueDetailsReq.getUid() + "%");
        }
        if (StringUtils.isNotBlank(issueDetailsReq.getOrderNo())) {
            criteria.andOrderNoLike("%" + issueDetailsReq.getOrderNo() + "%");
        }
        if (StringUtils.isNotBlank(issueDetailsReq.getBatchNo())) {
            criteria.andBatchNoLike("%" + issueDetailsReq.getBatchNo() + "%");
        }
        if (StringUtils.isNotBlank(issueDetailsReq.getCertType())) {
            criteria.andCertTypeEqualTo(issueDetailsReq.getCertType());
        }
        certDataInfoExample.setOrderByClause("order_no asc");
        PageHelper.startPage(issueDetailsReq.getPageId(), issueDetailsReq.getPageSize());
        return certIssueDetailsMapper.selectByExample(certDataInfoExample);
    }

    /**
     * 正常情况下只有一条，代偿会有多条
     *
     * @param issueInfoInsertReq
     * @return
     */
    public List<CertIssueDetails> queryCertDataInfoByOrderNo(IssueInfoInsertReq issueInfoInsertReq) {
        CertIssueDetailsExample certIssueDetailsExample = new CertIssueDetailsExample();
        certIssueDetailsExample.createCriteria()
                .andOrderNoEqualTo(issueInfoInsertReq.getOrderNo())
                .andBatchNoEqualTo(issueInfoInsertReq.getBatchNo())
                .andCertTypeEqualTo(issueInfoInsertReq.getCertType());
        return certIssueDetailsMapper.selectByExample(certIssueDetailsExample);
    }

    /**
     * 初始化凭证拉取数据
     *
     * @param issueInfoInsertReq
     */
    public void initCertIssueInfo(IssueInfoInsertReq issueInfoInsertReq) {
        CertIssueDetails certDataInfo = new CertIssueDetails();
        certDataInfo.setCertType(issueInfoInsertReq.getCertType());
        certDataInfo.setBankCode(issueInfoInsertReq.getBankCode());
        certDataInfo.setBankName(BankEnum.valueOf(issueInfoInsertReq.getBankCode()).getBankName());
        certDataInfo.setBatchNo(issueInfoInsertReq.getBatchNo());
        certDataInfo.setIssueStatus(CertIssueStatusEnum.INIT.name());
        certDataInfo.setOrderNo(issueInfoInsertReq.getOrderNo());
        certDataInfo.setUid(issueInfoInsertReq.getUid());
        certDataInfo.setCreatedAt(new Date());
        certDataInfo.setUpdatedAt(new Date());
        certIssueDetailsMapper.insertSelective(certDataInfo);
    }

    /**
     * 初始化凭证拉取数据(更新)
     *
     * @param issueInfoInsertReq
     * @param certIssueDetailsList
     */
    public void updateCertIssueInfo(IssueInfoInsertReq issueInfoInsertReq, List<CertIssueDetails> certIssueDetailsList) {
        certIssueDetailsList.forEach(certIssueDetails -> {
            certIssueDetails.setBatchNo(issueInfoInsertReq.getBatchNo());
            certIssueDetails.setIssueStatus(CertIssueStatusEnum.INIT.name());
            certIssueDetails.setOrderNo(issueInfoInsertReq.getOrderNo());
            certIssueDetailsMapper.updateByPrimaryKeySelective(certIssueDetails);
        });
    }

    /**
     * 凭证信息假删除
     *
     * @param certIssueDetails
     */
    public void updateCertIssueInfo(CertIssueDetails certIssueDetails) {
        certIssueDetailsMapper.updateByPrimaryKeySelective(certIssueDetails);
    }

    /**
     * 更新表数据
     *
     * @param certIssueDetails
     */
    public void updateCertIssueInfo(CertIssueDetails certIssueDetails, CertDataInfo certDataInfo, String status) {
        certIssueDetails.setIssueStatus(status);
        certIssueDetails.setIssueTime(DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_HH_MM_SS));
        certIssueDetails.setTargetOssIndex(certDataInfo.getTargetOssIndex());
        certIssueDetails.setUid(certDataInfo.getUid());
        certIssueDetails.setFailDesc(null);
        certIssueDetailsMapper.updateByPrimaryKeySelective(certIssueDetails);
    }


    /**
     * 开具失败-更新表数据
     *
     * @param certIssueDetails
     */
    public void updateCertIssueInfoStatus(CertIssueDetails certIssueDetails, String failDesc, String status) {
        certIssueDetails.setIssueStatus(status);
        certIssueDetails.setFailDesc(failDesc);
        certIssueDetails.setIssueTime(DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_HH_MM_SS));
        certIssueDetails.setUpdatedAt(new Date());
        certIssueDetailsMapper.updateByPrimaryKeySelective(certIssueDetails);
    }


    /**
     * 根据批次好查询开具详情
     *
     * @param batchNo
     * @return
     */
    public List<CertIssueDetails> queryCertIssueDetailsByBatchNo(String batchNo) {
        CertIssueDetailsExample certIssueDetailsExample = new CertIssueDetailsExample();
        certIssueDetailsExample.createCriteria().andBatchNoEqualTo(batchNo);
        return certIssueDetailsMapper.selectByExample(certIssueDetailsExample);
    }

    /**
     * 根据批次号查询开具成功订单
     *
     * @param batchNo
     * @return
     */
    public List<CertIssueDetails> queryCertIssueDetailsByBatchNoAndStatus(String batchNo, String status) {
        CertIssueDetailsExample certIssueDetailsExample = new CertIssueDetailsExample();
        certIssueDetailsExample.createCriteria().andBatchNoEqualTo(batchNo).andIssueStatusEqualTo(status);
        return certIssueDetailsMapper.selectByExample(certIssueDetailsExample);
    }

    /**
     * 根据订单号查询开具详情
     *
     * @param orderNo
     * @param certType
     * @return
     */
    public List<CertIssueDetails> queryCertIssueDetailsOrderNo(String orderNo, String certType, String assetBank) {
        CertIssueDetailsExample certIssueDetailsExample = new CertIssueDetailsExample();
        certIssueDetailsExample.createCriteria()
                .andOrderNoEqualTo(orderNo)
                .andCertTypeEqualTo(certType)
                .andBankCodeEqualTo(assetBank);
        return certIssueDetailsMapper.selectByExample(certIssueDetailsExample);
    }

    /**
     * batchNo + status
     *
     * @param batchNo
     * @return
     */
    public List<CertIssueDetails> queryCertIssueDetailsByBatchNo(String batchNo, List<String> status) {
        CertIssueDetailsExample certIssueDetailsExample = new CertIssueDetailsExample();
        certIssueDetailsExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andIssueStatusIn(status);
        return certIssueDetailsMapper.selectByExample(certIssueDetailsExample);
    }

    public int countIssueDataByBatchNo(String batchNo) {
        CertIssueDetailsExample certDataInfoExample = new CertIssueDetailsExample();
        certDataInfoExample.createCriteria().andBatchNoEqualTo(batchNo);
        return certIssueDetailsMapper.countByExample(certDataInfoExample);
    }

    public void deleteCertDataInfo(CertIssueDetails certIssueDetails) {
        certIssueDetailsMapper.deleteByPrimaryKey(certIssueDetails.getId());
    }

    public void deleteCertIssueDetails(String batchNo) {
        CertIssueDetailsExample certIssueDetailsExample = new CertIssueDetailsExample();
        certIssueDetailsExample.createCriteria().andBatchNoEqualTo(batchNo);
        certIssueDetailsMapper.deleteByExample(certIssueDetailsExample);
    }

    public void insertCertIssueDetails(CertIssueDetails certIssueDetails) {
        certIssueDetailsMapper.insertSelective(certIssueDetails);
    }

    public void updateRetryIssueStatus(String batchNo) {
        CertIssueDetailsExample certIssueDetailsExample = new CertIssueDetailsExample();
        certIssueDetailsExample.createCriteria().andBatchNoEqualTo(batchNo);
        CertIssueDetails certIssueDetails = new CertIssueDetails();
        certIssueDetails.setIssueStatus(CertIssueStatusEnum.INIT.name());
        certIssueDetails.setIssueTime("");
        certIssueDetails.setFailDesc("");
        certIssueDetails.setUpdatedAt(new Date());
        certIssueDetailsMapper.updateByExampleSelective(certIssueDetails, certIssueDetailsExample);
    }


    public void updateRetryIssueStatus(String batchNo, List<String> retryOrders) {
        CertIssueDetailsExample certIssueDetailsExample = new CertIssueDetailsExample();
        certIssueDetailsExample.createCriteria().andBatchNoEqualTo(batchNo).andOrderNoIn(retryOrders);
        CertIssueDetails certIssueDetails = new CertIssueDetails();
        certIssueDetails.setIssueStatus(CertIssueStatusEnum.INIT.name());
        certIssueDetails.setIssueTime("");
        certIssueDetails.setUpdatedAt(new Date());
        certIssueDetailsMapper.updateByExampleSelective(certIssueDetails, certIssueDetailsExample);
    }


    public List<CertIssueDetails> queryCertIssueDetailsAll(IssueDetailsReq issueDetailsReq) {
        CertIssueDetailsExample certDataInfoExample = new CertIssueDetailsExample();
        CertIssueDetailsExample.Criteria criteria = certDataInfoExample.createCriteria();
        criteria.andBankCodeEqualTo(issueDetailsReq.getBankCode());
        if (StringUtils.isNotBlank(issueDetailsReq.getHandleStatus())) {
            criteria.andIssueStatusEqualTo(issueDetailsReq.getHandleStatus());
        }
        if (StringUtils.isNotBlank(issueDetailsReq.getUid())) {
            criteria.andUidLike("%" + issueDetailsReq.getUid() + "%");
        }
        if (StringUtils.isNotBlank(issueDetailsReq.getOrderNo())) {
            criteria.andOrderNoLike("%" + issueDetailsReq.getOrderNo() + "%");
        }
        if (StringUtils.isNotBlank(issueDetailsReq.getBatchNo())) {
            criteria.andBatchNoLike("%" + issueDetailsReq.getBatchNo() + "%");
        }
        if (StringUtils.isNotBlank(issueDetailsReq.getCertType())) {
            criteria.andCertTypeEqualTo(issueDetailsReq.getCertType());
        }
        return certIssueDetailsMapper.selectByExample(certDataInfoExample);
    }
}
