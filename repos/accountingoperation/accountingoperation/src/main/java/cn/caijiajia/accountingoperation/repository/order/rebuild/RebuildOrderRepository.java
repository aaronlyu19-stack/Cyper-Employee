package cn.caijiajia.accountingoperation.repository.order.rebuild;

import cn.caijiajia.accountingoperation.acl.loan.Account;
import cn.caijiajia.accountingoperation.acl.loan.StageOrder;
import cn.caijiajia.accountingoperation.constant.order.rebuild.BatchRebuildProgressEnum;
import cn.caijiajia.accountingoperation.domain.order.rebuild.BatchRebuildOrder;
import cn.caijiajia.accountingoperation.domain.order.rebuild.BatchRebuildOrderExample;
import cn.caijiajia.accountingoperation.mapper.order.rebuild.BatchRebuildOrderMapper;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author wuyichao
 */
@Repository
public class RebuildOrderRepository {

    @Autowired
    private BatchRebuildOrderMapper batchRebuildOrderMapper;

    public List<BatchRebuildOrder> selectTodoBatchRebuildOrder() {
        BatchRebuildOrderExample batchRebuildOrderExample = new BatchRebuildOrderExample();
        batchRebuildOrderExample.createCriteria()
                .andRebuildProgressEqualTo(BatchRebuildProgressEnum.TODO.toString());
        return batchRebuildOrderMapper.selectByExample(batchRebuildOrderExample);
    }

    public void updateCreationSerialOf(BatchRebuildOrder rebuildOrder, String creationSerial) {
        BatchRebuildOrder updateOrder = new BatchRebuildOrder();
        updateOrder.setId(rebuildOrder.getId());
        updateOrder.setCreationSerial(creationSerial);
        batchRebuildOrderMapper.updateByPrimaryKeySelective(updateOrder);
    }

    public void updateRebuildOrderNo(Integer id, String orderNo){
        BatchRebuildOrder updateOrder = new BatchRebuildOrder();
        updateOrder.setId(id);
        updateOrder.setRebuildOrderNo(orderNo);
        batchRebuildOrderMapper.updateByPrimaryKeySelective(updateOrder);
    }

    public void updateRebuildDone(BatchRebuildOrder rebuildOrder, StageOrder stageOrder) {
        BatchRebuildOrder updateOrder = new BatchRebuildOrder();
        updateOrder.setId(rebuildOrder.getId());
        updateOrder.setRebuildOrderNo(stageOrder.getOrderNo());
        updateOrder.setRebuildProgress(BatchRebuildProgressEnum.DONE.toString());
        batchRebuildOrderMapper.updateByPrimaryKeySelective(updateOrder);
    }

    public void updateRebuildFailed(BatchRebuildOrder rebuildOrder) {
        BatchRebuildOrder updateOrder = new BatchRebuildOrder();
        updateOrder.setId(rebuildOrder.getId());
        updateOrder.setRebuildProgress(BatchRebuildProgressEnum.FAILED.toString());
        batchRebuildOrderMapper.updateByPrimaryKeySelective(updateOrder);
    }


    public void updateAddAccountLimit(BatchRebuildOrder rebuildOrder, String addLimitSerial, int tempLimit, Account account) {
        BatchRebuildOrder updateOrder = new BatchRebuildOrder();
        updateOrder.setId(rebuildOrder.getId());
        updateOrder.setTempLimit(tempLimit);
        updateOrder.setOriginalLimit(account.getLimit());
        updateOrder.setAccountNo(account.getAccountNo());
        updateOrder.setAddLimitSerial(addLimitSerial);
        batchRebuildOrderMapper.updateByPrimaryKeySelective(updateOrder);
    }

    public void updateAddCustomerLimit(BatchRebuildOrder rebuildOrder, String addCustomerLimitSerial, int tempCustomerLimit, CustomerResp customerResp) {
        BatchRebuildOrder updateOrder = new BatchRebuildOrder();
        updateOrder.setId(rebuildOrder.getId());
        updateOrder.setTempCustomerLimit(tempCustomerLimit);
        updateOrder.setCustomerNo(customerResp.getCustomerNo());
        updateOrder.setOriginalCustomerLimit(customerResp.getCreditLimit());
        updateOrder.setAddCustomerLimitSerial(addCustomerLimitSerial);
        batchRebuildOrderMapper.updateByPrimaryKeySelective(updateOrder);
    }

    public BatchRebuildOrder selectBatchRebuildOrderBy(Integer id) {
        return batchRebuildOrderMapper.selectByPrimaryKey(id);
    }

    public void updateDownAccountLimit(Integer id, String downLimitSerial) {
        BatchRebuildOrder updateOrder = new BatchRebuildOrder();
        updateOrder.setId(id);
        updateOrder.setDownLimitSerial(downLimitSerial);
        batchRebuildOrderMapper.updateByPrimaryKeySelective(updateOrder);
    }

    public void updateByOriginalOrderNoList(List<String> originalOrderNoList, String originalStatus, String actualStatus){
        batchRebuildOrderMapper.updateByOriginalOrderNoList( originalOrderNoList,   originalStatus, actualStatus);
    }
}
