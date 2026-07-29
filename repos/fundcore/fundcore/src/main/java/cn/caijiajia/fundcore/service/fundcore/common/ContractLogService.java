package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.ContractLogExample;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.mapper.ContractLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @Author wangjingyuan
 * @Date 2019-06-21 11:55
 * @Version 1.0
 **/
@Slf4j
@Service
public class ContractLogService {

    @Autowired
    private ContractLogMapper contractLogMapper;

    /**
     * 批量插入
     *
     * @param esignMsgs
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchInsert(List<EsignMsg> esignMsgs) {
        for (EsignMsg eSignMsg : esignMsgs) {
            // 合同信息入库
            ContractLog contractLog = new ContractLog();
            contractLog.setContractSerial(eSignMsg.getBizSerial());
            contractLog.setContractName(eSignMsg.getTemplateCode());
            contractLog.setState(ESignStateEnum.INIT.name());
            contractLog.setFund(DbKeyThreadlocalStore.getBankThreadLocal());
            contractLog.setCreatedAt(new Date());
            contractLogMapper.insert(contractLog);
        }
    }

    public ContractLog queryContractLog(String orderNo, String contractType) {
        ContractLogExample contractLogExample = new ContractLogExample();
        contractLogExample.createCriteria().andContractNameEqualTo(contractType).andContractSerialEqualTo(orderNo);
        List<ContractLog> contractLogs = contractLogMapper.selectByExample(contractLogExample);
        if (CollectionUtils.isNotEmpty(contractLogs)) {
            return contractLogs.get(0);
        }
        return null;
    }

    public List<ContractLog> queryContractLogs(String orderNo, List<String> contractTypes) {

        ContractLogExample contractLogExample = new ContractLogExample();
        contractLogExample.createCriteria()
                .andContractNameIn(contractTypes)
                .andContractSerialEqualTo(orderNo);
        List<ContractLog> contractLogs = contractLogMapper.selectByExample(contractLogExample);

        return contractLogs;
    }
    /**
     * 根据订单号查询合同记录
     *
     * @param orderNo
     * @return
     */
    public List<ContractLog> queryContractLogByOrderNoAndFund(String orderNo,String bank,List<String> contractTypes) {
        ContractLogExample contractLogExample = new ContractLogExample();
        contractLogExample.createCriteria().andContractSerialEqualTo(orderNo).andFundEqualTo(bank).andContractNameIn(contractTypes);
        return contractLogMapper.selectByExample(contractLogExample);
    }
    /**
     * 根据订单号查询合同记录
     *
     * @param orderNo
     * @return
     */
    public List<ContractLog> queryContractLogByOrderNo(String orderNo) {
        ContractLogExample contractLogExample = new ContractLogExample();
        contractLogExample.createCriteria().andContractSerialEqualTo(orderNo);
        return contractLogMapper.selectByExample(contractLogExample);
    }

    public void updateContractLog(List<ContractLog> contractLogList) {
        if (CollectionUtils.isNotEmpty(contractLogList)) {
            List<Integer> ids = Lists.transform(contractLogList, ContractLog::getId);
            ContractLogExample contractLogExample = new ContractLogExample();
            contractLogExample.createCriteria().andIdIn(ids);
            ContractLog updateContractLog = new ContractLog();
            updateContractLog.setUpdatedAt(new Date());
            contractLogMapper.updateByExampleSelective(updateContractLog, contractLogExample);
        }
    }

    public void insertContractLog(LendTransBo lendTransBo, String contractType) {
        ContractLog contractLog = queryContractLog(lendTransBo.getLendForm().getStageOrderNo(), contractType);
        if (contractLog == null) {
            ContractLog newContractLog = new ContractLog();
            newContractLog.setContractSerial(lendTransBo.getLendForm().getStageOrderNo());
            newContractLog.setContractName(contractType);
            newContractLog.setState(ESignStateEnum.INIT.name());
            newContractLog.setFund(lendTransBo.getBank());
            insertSelective(newContractLog);
        }
    }

    public void updateSuccessContractLog(String stageOrderNo, String contractName, JSONObject dataJson, String bucketName) {
        Optional.ofNullable(queryContractLog(stageOrderNo, contractName)).ifPresent(contractLog -> {
            ContractLog updateContractLog = new ContractLog();
            updateContractLog.setId(contractLog.getId());
            updateContractLog.setState(ESignStateEnum.SUCCESS.name());
            updateContractLog.setS3Bucket(bucketName);
            JSONObject contractJson = (JSONObject) dataJson.get(contractName);
            updateContractLog.setS3Path((String) contractJson.get("s3Path"));
            contractLogMapper.updateByPrimaryKeySelective(updateContractLog);
        });
    }
    public void updateSuccessContractLogByEsignInterface(String stageOrderNo, String contractName, String s3Patch, String bucketName) {
        Optional.ofNullable(queryContractLog(stageOrderNo, contractName)).ifPresent(contractLog -> {
            ContractLog updateContractLog = new ContractLog();
            updateContractLog.setId(contractLog.getId());
            updateContractLog.setState(ESignStateEnum.SUCCESS.name());
            updateContractLog.setS3Bucket(bucketName);
            updateContractLog.setS3Path(s3Patch);
            contractLogMapper.updateByPrimaryKeySelective(updateContractLog);
        });
    }
    public List<ContractLog> selectByOrderNo(String orderNo) {
        ContractLogExample contractLogExample = new ContractLogExample();
        contractLogExample.createCriteria().andContractSerialEqualTo(orderNo);
        return contractLogMapper.selectByExample(contractLogExample);
    }
    public List<ContractLog> getRechargeContractByOrderNo(String orderNo) {
        ContractLogExample contractLogExample = new ContractLogExample();
        contractLogExample.createCriteria().andContractSerialEqualTo(orderNo).andStateEqualTo(ESignStateEnum.SUCCESS.name());
        return contractLogMapper.selectByExample(contractLogExample);
    }
    /**
     * 查询指定合同模板的合同信息
     *
     * @param orderNo
     * @param templateCodes
     * @return
     */
    public List<ContractLog> selectByOrderNoAndTemplateCodes(String orderNo, List<String> templateCodes) {
        ContractLogExample contractLogExample = new ContractLogExample();
        contractLogExample.createCriteria().andContractSerialEqualTo(orderNo).andContractNameIn(templateCodes);
        return contractLogMapper.selectByExample(contractLogExample);
    }

    public void deleteContractLogById(Integer id) {
        contractLogMapper.deleteByPrimaryKey(id);
    }

    public void updateLogBySerialAndName(ContractLog log, String contractSerial, String contractName) {
        ContractLogExample contractLogExample = new ContractLogExample();
        contractLogExample.createCriteria().andContractSerialEqualTo(contractSerial).andContractNameEqualTo(contractName);
        contractLogMapper.updateByExampleSelective(log, contractLogExample);
    }

    public void deleteLogByNameListAndSerial(List<String> tmplCodes, String contractSerial) {
        ContractLogExample clExample = new ContractLogExample();
        clExample.createCriteria()
                .andContractNameIn(tmplCodes)
                .andContractSerialEqualTo(contractSerial);
        // contractsignlog记录删除
        contractLogMapper.deleteByExample(clExample);
    }

    public void insertSelective(ContractLog contractLog) {
        contractLogMapper.insertSelective(contractLog);
    }

    public ContractLog queryContractLogByState(String contractSerial, String templateCode, String state) {
        ContractLogExample clExample = new ContractLogExample();
        clExample.createCriteria().andContractSerialEqualTo(contractSerial)
                .andContractNameEqualTo(templateCode).andStateEqualTo(state);
        List<ContractLog> contractLogs = contractLogMapper.selectByExample(clExample);
        return CollectionUtils.isNotEmpty(contractLogs) ? contractLogs.get(0) : null;
    }

    public List<ContractLog> querySuccessContractLog(List<String> contractNames,Integer startId,Date createdAt,Integer begin, Integer limit) {
        ContractLogExample clExample = new ContractLogExample();
        ContractLogExample.Criteria criteria = clExample.createCriteria()
                .andContractNameIn(contractNames)
                .andStateEqualTo(StatusEnum.SUCCESS.name());
        if(createdAt != null) {
            criteria.andCreatedAtGreaterThanOrEqualTo(createdAt);
        }
        if(startId != null) {
            criteria.andIdGreaterThan(startId);
        }
        clExample.setOrderByClause("id asc limit " + begin + "," + limit);
        List<ContractLog> contractLogs = contractLogMapper.selectByExample(clExample);
        return contractLogs;
    }

    public Integer countSuccessContractLog(List<String> contractNames,Integer startId,Date createdAt) {
        ContractLogExample clExample = new ContractLogExample();
        ContractLogExample.Criteria criteria = clExample.createCriteria()
                .andContractNameIn(contractNames)
                .andStateEqualTo(StatusEnum.SUCCESS.name());
        if(createdAt != null) {
            criteria.andCreatedAtGreaterThanOrEqualTo(createdAt);
        }
        if(startId != null) {
            criteria.andIdGreaterThan(startId);
        }
        return contractLogMapper.countByExample(clExample);
    }

    public void updateLogBySerialListAndName(List<String> contractSerial, String contractName, ContractLog contractLog) {
        ContractLogExample contractLogExample = new ContractLogExample();
        contractLogExample.createCriteria().andContractNameEqualTo(contractName).andContractSerialIn(contractSerial);
        contractLogMapper.updateByExampleSelective(contractLog, contractLogExample);
    }
}
