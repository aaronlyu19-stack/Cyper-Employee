package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.contract.common.req.create.CommonContractCreatedV2Req;
import cn.caijiajia.contract.common.req.create.LendBankContractCreatedV2Req;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.ContractParam;
import cn.caijiajia.fundcore.domain.ContractParamExample;
import cn.caijiajia.fundcore.mapper.ContractParamMapper;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class ContractParamService {

    @Autowired
    private ContractParamMapper contractParamMapper;

    /**
     * 记录contract_param
     * @param lendTransBo
     * @param bankContractCreatedReq
     */
    @Transactional(rollbackFor = Exception.class)
    public void insertContractParam(LendTransBo lendTransBo, BankContractCreatedReq bankContractCreatedReq){
        String scenePeriod = StringUtils.join(bankContractCreatedReq.getScenePeriods(),",");
        ContractParam contractParam = queryContractParam(lendTransBo.getStageOrderNo(),scenePeriod,lendTransBo.getBank());
        if(contractParam == null){
            ContractParam contractParamNew = new ContractParam();
            contractParamNew.setStageOrderNo(lendTransBo.getStageOrderNo());
            contractParamNew.setScenePeriod(scenePeriod);
            contractParamNew.setContractName(StringUtils.join(lendTransBo.getContractNames(),","));
            contractParamNew.setContractParam(JSON.toJSONString(bankContractCreatedReq));
            contractParamNew.setFund(lendTransBo.getBank());
            contractParamNew.setAssetId(lendTransBo.getAssetId());
            contractParamNew.setUid(lendTransBo.getUid());
            contractParamNew.setBizSerial(lendTransBo.getBizSerial());
            contractParamNew.setCreatedAt(new Date());
            contractParamNew.setUpdatedAt(new Date());
            insertSelective(contractParamNew);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void insertContractParam(LendTransBo lendTransBo, LendBankContractCreatedV2Req lendBankContractCreatedV2Req){
        String scenePeriod = lendBankContractCreatedV2Req.getScenePeriod();
        ContractParam contractParam = queryContractParam(lendTransBo.getStageOrderNo(),scenePeriod,lendTransBo.getBank());
        if(contractParam == null){
            ContractParam contractParamNew = new ContractParam();
            contractParamNew.setStageOrderNo(lendTransBo.getStageOrderNo());
            contractParamNew.setScenePeriod(scenePeriod);
            contractParamNew.setContractName(StringUtils.join(lendTransBo.getContractNames(),","));
            contractParamNew.setContractParam(JSON.toJSONString(lendBankContractCreatedV2Req));
            contractParamNew.setFund(lendTransBo.getBank());
            contractParamNew.setAssetId(lendTransBo.getAssetId());
            contractParamNew.setUid(lendTransBo.getUid());
            contractParamNew.setBizSerial(lendTransBo.getBizSerial());
            contractParamNew.setCreatedAt(new Date());
            contractParamNew.setUpdatedAt(new Date());
            insertSelective(contractParamNew);
        }
    }

    public ContractParam queryContractParam(String stageOrderNo,String scenePeriod,String fund){
        ContractParamExample contractParamExample = new ContractParamExample();
        contractParamExample.createCriteria().andStageOrderNoEqualTo(stageOrderNo)
                .andScenePeriodEqualTo(scenePeriod).andFundEqualTo(fund);
        List<ContractParam> contractParams = contractParamMapper.selectByExample(contractParamExample);
        if(CollectionUtils.isNotEmpty(contractParams)){
            return contractParams.get(0);
        }
        return null;
    }

    public List<ContractParam> queryContractParam(String stageOrderNo,String fund){
        ContractParamExample contractParamExample = new ContractParamExample();
        contractParamExample.createCriteria().andStageOrderNoEqualTo(stageOrderNo).andFundEqualTo(fund);
        List<ContractParam> contractParams = contractParamMapper.selectByExample(contractParamExample);
        if(CollectionUtils.isNotEmpty(contractParams)){
            return contractParams;
        }
        return null;
    }

    public List<ContractParam> queryContractParamByStageOrderNos(List<String> stageOrderNos){
        ContractParamExample contractParamExample = new ContractParamExample();
        contractParamExample.createCriteria().andStageOrderNoIn(stageOrderNos);
        List<ContractParam> contractParams = contractParamMapper.selectByExample(contractParamExample);
        if(CollectionUtils.isNotEmpty(contractParams)){
            return contractParams;
        }
        return null;
    }

    /**
     * 通用V2接口，记录contract_param
     * @param lendTransBo
     * @param commonContractCreatedV2Req
     */
    @Transactional(rollbackFor = Exception.class)
    public void insertContractParam(LendTransBo lendTransBo, CommonContractCreatedV2Req commonContractCreatedV2Req){
        String scenePeriod = commonContractCreatedV2Req.getScenePeriod();
        ContractParam contractParam = queryContractParam(lendTransBo.getStageOrderNo(),scenePeriod,lendTransBo.getBank());
        if(contractParam == null){
            ContractParam contractParamNew = new ContractParam();
            contractParamNew.setStageOrderNo(lendTransBo.getStageOrderNo());
            contractParamNew.setScenePeriod(scenePeriod);
            contractParamNew.setContractName(StringUtils.join(lendTransBo.getContractNames(),","));
            contractParamNew.setContractParam(JSON.toJSONString(commonContractCreatedV2Req));
            contractParamNew.setFund(lendTransBo.getBank());
            contractParamNew.setAssetId(lendTransBo.getAssetId());
            contractParamNew.setUid(lendTransBo.getUid());
            contractParamNew.setBizSerial(lendTransBo.getBizSerial());
            contractParamNew.setCreatedAt(new Date());
            contractParamNew.setUpdatedAt(new Date());
            insertSelective(contractParamNew);
        }
    }

    public void insertSelective(ContractParam contractParam){
        contractParamMapper.insertSelective(contractParam);
    }
}