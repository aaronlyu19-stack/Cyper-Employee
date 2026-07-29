package cn.caijiajia.accountingoperation.bizflow.manualdeduct;

import cn.caijiajia.accountingoperation.domain.ManualDeductDataRecord;
import cn.caijiajia.accountingoperation.domain.ManualDeductDataRecordExample;
import cn.caijiajia.accountingoperation.domain.ManualDeductionFlow;
import cn.caijiajia.accountingoperation.domain.ManualDeductionFlowExample;
import cn.caijiajia.accountingoperation.mapper.ManualDeductDataRecordMapper;
import cn.caijiajia.accountingoperation.mapper.ManualDeductionFlowMapper;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @program: accountingoperation-parent
 * @description: ManualDeductDataRecord 表操作
 * @author: moruihai
 * @create: 2021-08-07 20:39
 **/

@Component
public class ManualDeductDataRecordManage {

    @Autowired
    private ManualDeductDataRecordMapper manualDeductDataRecordMapper;

    @Autowired
    private ManualDeductionFlowMapper manualDeductionFlowMapper;

    public int saveManualDeductDataRecord(ManualDeductDataRecord record){
        return manualDeductDataRecordMapper.insertSelective(record);
    }

    public ManualDeductDataRecord queryManualDeductDataRecordByDeductExecNo(String deductExecNo){
        ManualDeductDataRecordExample example = new ManualDeductDataRecordExample();
        example.createCriteria().andDeductExecNoEqualTo(deductExecNo);
        List<ManualDeductDataRecord> manualDeductDataRecords =  manualDeductDataRecordMapper.selectByExample(example);
        if(CollectionUtils.isNotEmpty(manualDeductDataRecords)){
            return manualDeductDataRecords.get(0);
        }
        return new ManualDeductDataRecord();
    }

    public List<ManualDeductDataRecord>  queryManualDeductDataRecordByDeductNo(String deductNo, String bizserial){
        ManualDeductDataRecordExample example = new ManualDeductDataRecordExample();
        example.createCriteria().andDeductNoEqualTo(deductNo).andBizserialEqualTo(bizserial);
        return manualDeductDataRecordMapper.selectByExample(example);

    }


    public ManualDeductDataRecord queryManualDeductDataRecord(String deductNo, String uid, String stmtNoInfo){
        ManualDeductDataRecordExample example = new ManualDeductDataRecordExample();
        ManualDeductDataRecordExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotBlank(deductNo)){
            criteria.andDeductNoEqualTo(deductNo);
        }
        if (StringUtils.isNotBlank(uid)){
            criteria.andUidEqualTo(uid);
        }
        if (StringUtils.isNotBlank(stmtNoInfo)){
            criteria.andStmtInfoEqualTo(stmtNoInfo);
        }
        List<ManualDeductDataRecord> manualDeductDataRecords =  manualDeductDataRecordMapper.selectByExample(example);
        if(CollectionUtils.isNotEmpty(manualDeductDataRecords)){
            return manualDeductDataRecords.get(0);
        }
        return null;
    }

    public List<ManualDeductDataRecord> queryManualDeductDataRecords(String uid, String entrance, String tradeType, Date beginDate, Date endDate){
        ManualDeductDataRecordExample example = new ManualDeductDataRecordExample();
        ManualDeductDataRecordExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotBlank(uid)){
            criteria.andUidEqualTo(uid);
        }
        if (StringUtils.isNotBlank(entrance)){
            criteria.andEntranceEqualTo(entrance);
        }
        if (StringUtils.isNotBlank(tradeType)){
            criteria.andTradeTypeEqualTo(tradeType);
        }
        if (Objects.nonNull(beginDate)){
            criteria.andCreatedAtGreaterThanOrEqualTo(beginDate);
        }
        if (Objects.nonNull(endDate)){
            criteria.andCreatedAtLessThanOrEqualTo(endDate);
        }
        return manualDeductDataRecordMapper.selectByExample(example);
    }

    public List<ManualDeductDataRecord> queryManualDeductDataRecords(String deductNo, String handleStatus){
        ManualDeductDataRecordExample example = new ManualDeductDataRecordExample();
        example.createCriteria().andDeductNoEqualTo(deductNo).andHandleStatusEqualTo(handleStatus);
        return manualDeductDataRecordMapper.selectByExample(example);
    }

    public int updateManualDeductDataRecordById(ManualDeductDataRecord record){
        ManualDeductDataRecordExample example = new ManualDeductDataRecordExample();
        example.createCriteria().andIdEqualTo(record.getId());
        return manualDeductDataRecordMapper.updateByExampleSelective(record, example);
    }

    public int updateManualDeductDataRecord(ManualDeductDataRecord record){
        ManualDeductDataRecordExample example = new ManualDeductDataRecordExample();
        example.createCriteria().andDeductNoEqualTo(record.getDeductNo()).andUidEqualTo(record.getUid()).andStmtInfoEqualTo(record.getStmtInfo());
        return manualDeductDataRecordMapper.updateByExampleSelective(record, example);
    }

    public void updateById(ManualDeductDataRecord record){
        manualDeductDataRecordMapper.updateByPrimaryKeySelective(record);
    }

    /**
     * 根据order_no 和 deduct_exec_no 更新
     * @param manualDeductionFlows
     */
    public void updateByOrderNoAndDeductExecNo(List<ManualDeductionFlow> manualDeductionFlows){
        manualDeductionFlowMapper.batchUpdateStatus(manualDeductionFlows);
    }

    public List<ManualDeductDataRecord> queryManualDeductDataRecordByDeductExecNoList(List<String> deductExecNos){
        ManualDeductDataRecordExample example = new ManualDeductDataRecordExample();
        example.createCriteria().andDeductExecNoIn(deductExecNos);
        List<ManualDeductDataRecord> manualDeductDataRecords =  manualDeductDataRecordMapper.selectByExample(example);
        return manualDeductDataRecords;
    }

    public List<ManualDeductionFlow> queryManualDeductDataFlowByDeductExecNoList(List<String> deductExecNos){
        ManualDeductionFlowExample example = new ManualDeductionFlowExample();
        example.createCriteria().andDeductExecNoIn(deductExecNos);
        List<ManualDeductionFlow> manualDeductionFlows =  manualDeductionFlowMapper.selectByExample(example);
        return manualDeductionFlows;
    }

}
