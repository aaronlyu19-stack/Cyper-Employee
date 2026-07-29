package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.contract.common.resp.ContractCreatedQueryResp;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.mapper.ContractSignLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * esign回灌service
 *
 * @Author wangjingyuan
 * @Date 2019-06-26 14:09
 * @Version 1.0
 **/
@Service
public class ContractSignLogService {

    @Autowired
    private ContractSignLogMapper contractSignLogMapper;

    @Autowired
    private CreditInfoService creditInfoService;

    private static List rechargeStatuslist = Lists.newArrayList("0", "1");

    /**
     * 根据合同号查询回灌消息记录
     *
     * @param orderNo
     * @return
     */
    public List<ContractSignLog> selectByStageOrderNo(String orderNo) {
        ContractSignLogExample example = new ContractSignLogExample();
        example.createCriteria().andStageOrderNoEqualTo(orderNo);
        return contractSignLogMapper.selectByExample(example);
    }

    /**
     * 批量插入
     *
     * @param esignMsgs
     */
    //TODO:如果list的size很大的话，建议改用真正的batchInsert
    @Transactional(rollbackFor = Exception.class)
    public void batchInsert(List<EsignMsg> esignMsgs) {
        for (EsignMsg eSignMsg : esignMsgs) {
            //入库
            ContractSignLog contractSignLog = new ContractSignLog();
            contractSignLog.setStageOrderNo(eSignMsg.getBizSerial());
            contractSignLog.setContractType(eSignMsg.getTemplateCode());
            contractSignLog.setContractStatus(ESignStateEnum.INIT.name());
            contractSignLog.setConrtactSignSuccessTime(new Date());
            contractSignLog.setFund(DbKeyThreadlocalStore.getBankThreadLocal());
            contractSignLogMapper.insertSelective(contractSignLog);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void batchInsertContractSignLog(List<ContractSignLog> contractSignLogs) {
        for (ContractSignLog contractSignLog : contractSignLogs) {
            //入库
            contractSignLogMapper.insertSelective(contractSignLog);
        }
    }

    /**
     * 批量修改
     *
     * @param contractSignLogList
     */
    public void batchUpdate(List<ContractSignLog> contractSignLogList) {
        if (CollectionUtils.isNotEmpty(contractSignLogList)) {
            List<Long> ids = Lists.transform(contractSignLogList, ContractSignLog::getId);
            ContractSignLogExample contractSignLogExample = new ContractSignLogExample();
            contractSignLogExample.createCriteria().andIdIn(ids);
            ContractSignLog updateContractLog = new ContractSignLog();
            updateContractLog.setUpdatedAt(new Date());
            contractSignLogMapper.updateByExampleSelective(updateContractLog, contractSignLogExample);
        }
    }

    public ContractSignLog queryContractSignByOrderNOAndTemCode(String orderNo, String templateCode) {
        ContractSignLogExample cslExample = createExampleByOrderNOAndTemCode(orderNo, templateCode);
        List<ContractSignLog> csLogs = contractSignLogMapper.selectByExample(cslExample);
        if (CollectionUtils.isNotEmpty(csLogs)) {
            return csLogs.get(0);
        }
        return null;
    }

    private ContractSignLogExample createExampleByOrderNOAndTemCode(String orderNo, String templateCode) {
        ContractSignLogExample cslExample = new ContractSignLogExample();
        cslExample.createCriteria().andContractTypeEqualTo(templateCode).andStageOrderNoEqualTo(orderNo);
        return cslExample;
    }

    public void insertSelectiveByContractSignLog(String orderNo, String templateCode, String bank) {
        ContractSignLog newLog = new ContractSignLog();
        newLog.setStageOrderNo(orderNo);
        newLog.setContractType(templateCode);
        newLog.setContractStatus(ESignStateEnum.INIT.name());
        newLog.setConrtactSignSuccessTime(new Date());
        newLog.setFund(bank);
        contractSignLogMapper.insertSelective(newLog);
    }

    public void insertContractSignLogInContractQuery(ContractCreatedQueryResp.ContractInfo contractInfo,String bank,String uid){
        CreditInfo creditInfo = creditInfoService.queryCreditInfoByUid(uid);
        //授信失败后【CREDIT_BANK_AF】生成的协议不需要回灌
        if(creditInfo != null && creditInfo.getCreditStatus().equals(CreditStatusEnum.DENIED.name())){
            return ;
        }
        if(StringUtils.isNotBlank(contractInfo.getShuheFileName()) &&
                (contractInfo.getContractRechargeType().isNeedRecharge() || rechargeStatuslist.contains(contractInfo.getRechargeStatus()))){
            List<ContractSignLog> csLogs = this.selectByStageOrderNoAndTemplateCode(contractInfo.getBizSerial(), contractInfo.getTemplateCode());
            if (csLogs == null || csLogs.size() == 0) {
                ContractSignLog contractLog = new ContractSignLog();
                contractLog.setStageOrderNo(contractInfo.getBizSerial());
                contractLog.setContractType(contractInfo.getTemplateCode());
                contractLog.setContractStatus(ESignStateEnum.INIT.name());
                contractLog.setConrtactSignSuccessTime(new Date());
                contractLog.setContractPath(contractInfo.getShuheFileName());
                contractLog.setFund(bank);
                this.insertSelective(contractLog);
            }
        }
    }

    public List<ContractSignLog> queryInitLogsBeforeTime(Date date) {
        ContractSignLogExample example = new ContractSignLogExample();
        example.createCriteria().andContractStatusEqualTo(ESignStateEnum.INIT.name()).andCreatedAtLessThan(date);
        example.setOrderByClause("created_at");
        return contractSignLogMapper.selectByExample(example);
    }

    public List<ContractSignLog> selectByStageOrderNoAndTemplateCodes(String stageOrderNo, List<String> templateCodes) {
        ContractSignLogExample example = new ContractSignLogExample();
        example.createCriteria().andStageOrderNoEqualTo(stageOrderNo).andContractTypeIn(templateCodes);
        return contractSignLogMapper.selectByExample(example);
    }

    public List<ContractSignLog> selectByStageOrderNoAndTemplateCode(String stageOrderNo, String templateCode) {
        ContractSignLogExample example = new ContractSignLogExample();
        example.createCriteria().andStageOrderNoEqualTo(stageOrderNo).andContractTypeEqualTo(templateCode);
        return contractSignLogMapper.selectByExample(example);
    }

    public List<ContractSignLog> selectByContractStatus(String contractStatus) {
        ContractSignLogExample example = new ContractSignLogExample();
        example.createCriteria().andContractStatusEqualTo(contractStatus);
        return contractSignLogMapper.selectByExample(example);
    }

    public void insertSelective(ContractSignLog contractLog) {
        if (contractLog.getFund() == null) {
            contractLog.setFund(DbKeyThreadlocalStore.getBankThreadLocal());
        }
        contractSignLogMapper.insertSelective(contractLog);
    }

    public void updateByPrimaryKeySelective(ContractSignLog contractLog) {
        contractSignLogMapper.updateByPrimaryKeySelective(contractLog);
    }

    public void updateSignLogByOrderNoAndType(ContractSignLog contractSignLog, String stageOrderNo, String templateCode) {
        ContractSignLogExample contractSignLogExample = new ContractSignLogExample();
        contractSignLogExample.createCriteria().andStageOrderNoEqualTo(stageOrderNo).andContractTypeEqualTo(templateCode);
        contractSignLogMapper.updateByExampleSelective(contractSignLog, contractSignLogExample);
    }

    public void updateSignLogByOrderNo(String orderNo,ContractSignLog contractSignLog) {
        ContractSignLogExample contractSignLogExample = new ContractSignLogExample();
        contractSignLogExample.createCriteria().andStageOrderNoEqualTo(orderNo).andContractStatusEqualTo(ESignStateEnum.INIT.name());
        contractSignLogMapper.updateByExample(contractSignLog,contractSignLogExample);
    }

    public void updateContractSignLogByOrderNo(String orderNo,String templateCode,ContractSignLog contractSignLog) {
        ContractSignLogExample contractSignLogExample = new ContractSignLogExample();
        contractSignLogExample.createCriteria().andStageOrderNoEqualTo(orderNo).andContractTypeEqualTo(templateCode);
        contractSignLogMapper.updateByExampleSelective(contractSignLog,contractSignLogExample);
    }

    public void updateContractSignLogByUid(String uid,String templateCode,ContractSignLog contractSignLog) {
        ContractSignLogExample contractSignLogExample = new ContractSignLogExample();
        contractSignLogExample.createCriteria().andStageOrderNoEqualTo(uid).andContractTypeEqualTo(templateCode);
        contractSignLogMapper.updateByExampleSelective(contractSignLog,contractSignLogExample);
    }

    public void updateSignLogByOrderListAndType(List<String> stageOrders, String contractType, ContractSignLog contractSignLog) {
        ContractSignLogExample contractSignLogExample = new ContractSignLogExample();
        contractSignLogExample.createCriteria().andStageOrderNoIn(stageOrders).andContractTypeEqualTo(contractType);
        contractSignLogMapper.updateByExampleSelective(contractSignLog,contractSignLogExample);
    }

    public List<ContractSignLog> queryContractSignLogByStatus(String orderNo, String contractStatus) {
        ContractSignLogExample contractSignLogExample = new ContractSignLogExample();
        contractSignLogExample.createCriteria().andStageOrderNoEqualTo(orderNo).andContractStatusEqualTo(contractStatus);
        return contractSignLogMapper.selectByExample(contractSignLogExample);
    }

    public ContractSignLog queryContractSignLogByStatusAndType(String orderNo, String contractStatus, String contractType) {
        ContractSignLogExample contractSignLogExample = new ContractSignLogExample();
        contractSignLogExample.createCriteria().andStageOrderNoEqualTo(orderNo)
                .andContractStatusEqualTo(contractStatus).andContractTypeEqualTo(contractType);
        List<ContractSignLog> contractSignLogs = contractSignLogMapper.selectByExample(contractSignLogExample);
        return CollectionUtils.isEmpty(contractSignLogs) ? null : contractSignLogs.get(0);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteContractSignLogAfterLendFail(String orderNo,String contractType,String fund){
        ContractSignLogExample contractSignLogExample = new ContractSignLogExample();
        contractSignLogExample.createCriteria().andStageOrderNoEqualTo(orderNo)
                .andContractTypeEqualTo(contractType)
                .andContractStatusEqualTo(ESignStateEnum.INIT.name())
                .andFundEqualTo(fund);
        contractSignLogMapper.deleteByExample(contractSignLogExample);
    }

    /**
     * 联合贷凭证生成后，需要回灌，记录一下
     * @param snapshotResp
     * @param bank
     * @param uid
     */
    public void insertContractSignLogInCertContractQuery(ContractCreatedRespV2.SnapshotResp snapshotResp, String bank, String uid){
        if(StringUtils.isNotBlank(snapshotResp.getShuheFileName()) &&
                (snapshotResp.getContractRechargeType().isNeedRecharge())) {
            List<ContractSignLog> csLogs = this.selectByStageOrderNoAndTemplateCode(snapshotResp.getBizSerial(), snapshotResp.getTemplateCode());
            if (csLogs == null || csLogs.size() == 0) {
                ContractSignLog contractLog = new ContractSignLog();
                contractLog.setStageOrderNo(snapshotResp.getBizSerial());
                contractLog.setContractType(snapshotResp.getTemplateCode());
                contractLog.setContractStatus(ESignStateEnum.INIT.name());
                contractLog.setConrtactSignSuccessTime(new Date());
                contractLog.setContractPath(snapshotResp.getShuheFileName());
                contractLog.setFund(bank);
                this.insertSelective(contractLog);
            }
        }
    }
}
