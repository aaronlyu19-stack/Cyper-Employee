package cn.caijiajia.accountingoperation.bizflow.manualdeduct;

import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductBatchBO;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.ManualDeductBatch;
import cn.caijiajia.accountingoperation.domain.ManualDeductBatchExample;
import cn.caijiajia.accountingoperation.mapper.ManualDeductBatchMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @program: accountingoperation-parent
 * @description: ManualDeductBatch 操作类
 * @author: moruihai
 * @create: 2021-08-13 11:28
 **/
@Component
public class ManualDeductBatchManage {
    @Autowired
    private ManualDeductBatchMapper manualDeductBatchMapper;

    @Autowired
    private Configs configs;

    public void batchSave(List<ManualDeductBatch> manualDeductBatches){
        manualDeductBatchMapper.batchInsert(manualDeductBatches);
    }

    public List<ManualDeductBatch> queryHandleDatas(ManualDeductBatchBO manualDeductBatchBO){
        return manualDeductBatchMapper.queryHandleDatas(manualDeductBatchBO);
    }

    public void batchUpdate(List<ManualDeductBatch> manualDeductBatches){
        manualDeductBatchMapper.batchUpdateStatus(manualDeductBatches);
    }

    /**
     * 获取批次订单信息
     * @param bachNo 批次号
     * @param orderNo 订单号
     * @return
     */
    public List<ManualDeductBatch> selectByBachNoOrderNo(String bachNo, String orderNo){
        ManualDeductBatchExample example = new ManualDeductBatchExample();
        example.createCriteria().andBatchNoEqualTo(bachNo).andOrderNoEqualTo(orderNo);
        return manualDeductBatchMapper.selectByExample(example);
    }

    public ManualDeductBatch queryBachNoById(Long batchId){
        return manualDeductBatchMapper.selectByPrimaryKey(batchId);
    }
}
