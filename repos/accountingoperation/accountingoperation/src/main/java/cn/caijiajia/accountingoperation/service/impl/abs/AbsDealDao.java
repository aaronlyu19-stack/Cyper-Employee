package cn.caijiajia.accountingoperation.service.impl.abs;

import cn.caijiajia.accountingoperation.domain.AbsDataRecord;
import cn.caijiajia.accountingoperation.domain.DataLoadLog;
import cn.caijiajia.accountingoperation.mapper.AbsDataRecordMapper;
import cn.caijiajia.accountingoperation.mapper.DataLoadLogMapper;
import cn.caijiajia.tradecommon.tradeutil.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2020/02/25 17:06
 */
@Service
@Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
public class AbsDealDao {
    @Autowired
    private AbsDataRecordMapper absDataRecordMapper;

    @Autowired
    private DataLoadLogMapper dataLoadLogMapper;

    public void saveDataAndLog(List<AbsDataRecord> list, DataLoadLog dataLoadLog) {
        Args.notEmpty(list, "AbsDataRecordList");
        absDataRecordMapper.batchInsert(list);
        dataLoadLogMapper.insertSelective(dataLoadLog);
    }

    public void saveAndUpdateDataLog(String dealDate, String bizType, String beforeStatus,String afterStatus,DataLoadLog dataLoadLog){
        //更新状态成功
        updateABSRecordStatus(dealDate, bizType, beforeStatus, afterStatus);
        dataLoadLogMapper.insertSelective(dataLoadLog);

    }
    private void updateABSRecordStatus(String dealDate, String bizType, String beforeStatus,String afterStatus){
        absDataRecordMapper.batchUpdate(dealDate,  bizType, beforeStatus, afterStatus);

    }
}
