package cn.caijiajia.accountingoperation.repository.adjust;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.req.accountadjust.customer.QueryWorkOrderInfoReq;
import cn.caijiajia.accountingoperation.common.req.accountadjust.customer.SelectWorkOrderListReq;
import cn.caijiajia.accountingoperation.domain.AccountAdjustHandleInfo;
import cn.caijiajia.accountingoperation.domain.AccountAdjustHandleInfoExample;
import cn.caijiajia.accountingoperation.mapper.AccountAdjustHandleInfoMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @description: 调账经办表操作repository
 * @author: xiajiyun
 * @createDate: 2022-11-07 7:19 下午
 */
@Service
@Slf4j
public class AccountAdjustHandleInfoRepository {

    @Autowired
    private AccountAdjustHandleInfoMapper accountAdjustHandleInfoMapper;


    /**
     * 保存
     */
    @Transactional(transactionManager = "transactionManager0")
    public void save(AccountAdjustHandleInfo accountAdjustHandleInfo){
        accountAdjustHandleInfoMapper.insertSelective(accountAdjustHandleInfo);
    }

    /**
     * 查询经办当月工单信息
     * @param startDate
     * @param endDate
     */
    public List<AccountAdjustHandleInfo> queryHandledAdjustInfo(Long handledId, Date startDate, Date endDate){
        if(handledId == null){
            return new ArrayList<>();
        }
        AccountAdjustHandleInfoExample example = new AccountAdjustHandleInfoExample();
        example.createCriteria().andHandleIdEqualTo(handledId)
                .andCreatedAtGreaterThanOrEqualTo(startDate)
                .andCreatedAtLessThanOrEqualTo(endDate);
        return accountAdjustHandleInfoMapper.selectByExample(example);
    }

    /**
     * 查询经办信息
     * @param workOrderNo
     * @return
     */
    public List<AccountAdjustHandleInfo> getHandledAdjustInfo(String workOrderNo){
        AccountAdjustHandleInfoExample example = new AccountAdjustHandleInfoExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        return accountAdjustHandleInfoMapper.selectByExample(example);
    }

    /**
     * 经办工单减免信息查询
     */
    public List<AccountAdjustHandleInfo> queryWorkOrderInfo(Long handledId, List<String> workOrderNos){
        AccountAdjustHandleInfoExample example = new AccountAdjustHandleInfoExample();
        AccountAdjustHandleInfoExample.Criteria criteria = example.createCriteria();
        criteria.andHandleIdEqualTo(handledId);
        if(CollectionUtils.isNotEmpty(workOrderNos)){
            criteria.andWorkOrderNoIn(workOrderNos);
        }
        return accountAdjustHandleInfoMapper.selectByExample(example);
    }

    /**
     * 经办工单减免信息查询
     */
    public List<AccountAdjustHandleInfo> queryWorkOrderInfo(QueryWorkOrderInfoReq queryWorkOrderInfoReq){
        AccountAdjustHandleInfoExample example = new AccountAdjustHandleInfoExample();
        AccountAdjustHandleInfoExample.Criteria criteria = example.createCriteria();
        criteria.andHandleIdIn(queryWorkOrderInfoReq.getHandledIdList());
        if(StringUtils.isNotBlank(queryWorkOrderInfoReq.getUid())){
            criteria.andUidEqualTo(queryWorkOrderInfoReq.getUid());
        }
        if(Objects.nonNull(queryWorkOrderInfoReq.getAdjustExceed())){
            criteria.andAdjustExceedEqualTo(queryWorkOrderInfoReq.getAdjustExceed().getValue());
        }
        if(StringUtils.isNotBlank(queryWorkOrderInfoReq.getAdjustType())){
            criteria.andAdjustTypeEqualTo(queryWorkOrderInfoReq.getAdjustType());
        }
        if(StringUtils.isNotBlank(queryWorkOrderInfoReq.getTaskNo())){
            criteria.andTaskNoEqualTo(queryWorkOrderInfoReq.getTaskNo());
        }
        if(Objects.nonNull(queryWorkOrderInfoReq.getMinAdjustAmount())){
            criteria.andCurrentAdjustAmountGreaterThanOrEqualTo(queryWorkOrderInfoReq.getMinAdjustAmount());
        }
        if(Objects.nonNull(queryWorkOrderInfoReq.getMaxAdjustAmount())){
            criteria.andCurrentAdjustAmountLessThanOrEqualTo(queryWorkOrderInfoReq.getMaxAdjustAmount());
        }
        if(Objects.nonNull(queryWorkOrderInfoReq.getStatus())){
            criteria.andStatusEqualTo(queryWorkOrderInfoReq.getStatus().getBizName());
        }
        if(Objects.nonNull(queryWorkOrderInfoReq.getStartDate())){
            criteria.andCreatedAtGreaterThanOrEqualTo(queryWorkOrderInfoReq.getStartDate());
        }
        if(Objects.nonNull(queryWorkOrderInfoReq.getEndDate())){
            criteria.andCreatedAtLessThanOrEqualTo(queryWorkOrderInfoReq.getEndDate());
        }
        return accountAdjustHandleInfoMapper.selectByExample(example);
    }


    public List<AccountAdjustHandleInfo> selectWorkOrderList(SelectWorkOrderListReq selectWorkOrderListReq){
        AccountAdjustHandleInfoExample example = new AccountAdjustHandleInfoExample();
        AccountAdjustHandleInfoExample.Criteria criteria = example.createCriteria();
        criteria.andUidEqualTo(selectWorkOrderListReq.getUid());
        criteria.andCreatedAtBetween(selectWorkOrderListReq.getStartDate(), selectWorkOrderListReq.getEndDate());
        return accountAdjustHandleInfoMapper.selectByExample(example);
    }


    /**
     * 更新调账成功金额和状态
     */
    @Transactional(transactionManager = "transactionManager0")
    public void updateAdjustAmountStatus(String workOrderNo,
                                         String oldStatus, WorkOrderStatusEnum updateWorkOrderStatusEnum,
                                         int successAdjustAmount){
        AccountAdjustHandleInfoExample example = new AccountAdjustHandleInfoExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo).andStatusEqualTo(oldStatus);

        AccountAdjustHandleInfo record = new AccountAdjustHandleInfo();
        record.setSuccessAdjustAmount(successAdjustAmount);
        record.setStatus(updateWorkOrderStatusEnum.getBizName());
        accountAdjustHandleInfoMapper.updateByExampleSelective(record, example);
    }


    public AccountAdjustHandleInfo buildAccountAdjustHandleInfo(String taskNo, WorkOrderStatusEnum workOrderStatusEnum){
        AccountAdjustHandleInfo accountAdjustHandleInfo = new AccountAdjustHandleInfo();
        accountAdjustHandleInfo.setStatus(workOrderStatusEnum.getBizName());
        if(StringUtils.isNotBlank(taskNo)){
            accountAdjustHandleInfo.setTaskNo(taskNo);
        }
        return accountAdjustHandleInfo;
    }


    @Transactional(transactionManager = "transactionManager0")
    public void update(AccountAdjustHandleInfo accountAdjustHandleInfo, String workOrderNo) {
        AccountAdjustHandleInfoExample example = new AccountAdjustHandleInfoExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        accountAdjustHandleInfoMapper.updateByExampleSelective(accountAdjustHandleInfo, example);
    }

    /**
     * gengxingongdanzhuangtai
     * @param workOrderNo
     * @param workOrderLockEnum
     */

    @Transactional(transactionManager = "transactionManager0")
    public void updateRecord(String workOrderNo, WorkOrderStatusEnum workOrderLockEnum) {
        AccountAdjustHandleInfoExample example = new AccountAdjustHandleInfoExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        AccountAdjustHandleInfo record = new AccountAdjustHandleInfo();
        if (!Objects.isNull(workOrderLockEnum)) {
            record.setStatus(workOrderLockEnum.getBizName());
        }
        accountAdjustHandleInfoMapper.updateByExampleSelective(record, example);
    }
}
