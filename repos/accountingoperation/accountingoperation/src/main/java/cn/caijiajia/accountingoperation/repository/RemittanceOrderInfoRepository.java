package cn.caijiajia.accountingoperation.repository;

import cn.caijiajia.accountingoperation.bo.remittance.RemittanceDealWithBo;
import cn.caijiajia.accountingoperation.bo.remittance.RemittanceOrderInfo;
import cn.caijiajia.accountingoperation.bo.remittance.RemittanceWorkOrder;
import cn.caijiajia.accountingoperation.common.req.remittance.QueryWorkOrderReq;
import cn.caijiajia.accountingoperation.constant.RemittanceOrderStatusEnum;
import cn.caijiajia.accountingoperation.domain.TRemittanceOrderInfo;
import cn.caijiajia.accountingoperation.domain.TRemittanceOrderInfoExample;
import cn.caijiajia.accountingoperation.mapper.TRemittanceOrderInfoMapper;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * date 2019/8/21
 * time 下午8:02
 *
 * @author lilongsheng
 */
@Repository
public class RemittanceOrderInfoRepository {
    @Autowired
    private TRemittanceOrderInfoMapper remittanceOrderInfoMapper;

    public void insertRecord(List<RemittanceOrderInfo> remittanceOrderInfos) {

        remittanceOrderInfoMapper.batchInsert(remittanceOrderInfos);
    }

    public List<RemittanceOrderInfo> selectRecordByReq(QueryWorkOrderReq queryWorkOrderReq, List<RemittanceWorkOrder> remittanceWorkOrders) {
        if (CollectionUtils.isEmpty(remittanceWorkOrders)) {
            return Collections.emptyList();
        }
        TRemittanceOrderInfoExample example = new TRemittanceOrderInfoExample();
        TRemittanceOrderInfoExample.Criteria criteria = example.createCriteria();
        buildSelectCriteria(criteria, queryWorkOrderReq, remittanceWorkOrders);
        List<TRemittanceOrderInfo> tRemittanceOrderInfos = remittanceOrderInfoMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(tRemittanceOrderInfos)) {
            return Collections.emptyList();
        }
        return transToRemittanceOrderInfo(tRemittanceOrderInfos);
    }

    private List<RemittanceOrderInfo> transToRemittanceOrderInfo(List<TRemittanceOrderInfo> tRemittanceOrderInfos) {
        List<RemittanceOrderInfo> remittanceOrderInfos = Lists.newArrayList();
        tRemittanceOrderInfos.forEach(v -> {
            RemittanceOrderInfo info = new RemittanceOrderInfo();
            BeanUtils.copyProperties(v, info);
            remittanceOrderInfos.add(info);
        });
        return remittanceOrderInfos;
    }

    private void buildSelectCriteria(TRemittanceOrderInfoExample.Criteria criteria, QueryWorkOrderReq queryWorkOrderReq,
            List<RemittanceWorkOrder> remittanceWorkOrders) {
        if (StringUtils.isNotBlank(queryWorkOrderReq.getContractNo())) {
            criteria.andContractNoEqualTo(queryWorkOrderReq.getContractNo());
        }

        if (StringUtils.isNotBlank(queryWorkOrderReq.getDockingOrderNo())) {
            criteria.andDockingOrderNoEqualTo(queryWorkOrderReq.getDockingOrderNo());
        }

        if (StringUtils.isNotBlank(queryWorkOrderReq.getStageOrderNo())) {
            criteria.andStageOrderNoEqualTo(queryWorkOrderReq.getStageOrderNo());
        }

        if (CollectionUtils.isNotEmpty(remittanceWorkOrders)) {
            List<String> taskNoList = remittanceWorkOrders.stream()
                    .map(RemittanceWorkOrder::getTaskNo).collect(Collectors.toList());
            criteria.andTaskNoIn(taskNoList);
        }

    }

    public List<RemittanceOrderInfo> selectRecordByTaskNos(List<String> taskNos) {
        TRemittanceOrderInfoExample example = new TRemittanceOrderInfoExample();
        example.createCriteria().andTaskNoIn(taskNos);
        List<TRemittanceOrderInfo> tRemittanceOrderInfos = remittanceOrderInfoMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(tRemittanceOrderInfos)) {
            return Collections.emptyList();
        }
        return transToRemittanceOrderInfo(tRemittanceOrderInfos);
    }

    public void updateRecordByRemittanceDealWithBo(RemittanceDealWithBo remittanceDealWithBo, RemittanceOrderStatusEnum remittanceOrderStatusEnum) {
        TRemittanceOrderInfoExample example = new TRemittanceOrderInfoExample();
        example.createCriteria().andTaskNoEqualTo(remittanceDealWithBo.getTaskNo());
        TRemittanceOrderInfo newRecord = new TRemittanceOrderInfo();
        newRecord.setStatus(remittanceOrderStatusEnum.getBizName());
        remittanceOrderInfoMapper.updateByExampleSelective(newRecord, example);
    }

    public void fialRecord(String orderNo, String failMessage, String taskNo, RemittanceOrderStatusEnum remittanceOrderStatusEnum) {
        TRemittanceOrderInfoExample example = new TRemittanceOrderInfoExample();
        example.createCriteria().andStageOrderNoEqualTo(orderNo).andTaskNoEqualTo(taskNo);
        TRemittanceOrderInfo newRecord = new TRemittanceOrderInfo();
        newRecord.setStatus(remittanceOrderStatusEnum.getBizName());
        newRecord.setMessage(failMessage);
        remittanceOrderInfoMapper.updateByExampleSelective(newRecord, example);
    }

    public List<TRemittanceOrderInfo> selectRecordByOrderAndStatus(String orderNo, List<RemittanceOrderStatusEnum> remittanceOrderStatusEnums) {
        List<String> status = remittanceOrderStatusEnums.stream().map(RemittanceOrderStatusEnum::name).collect(Collectors.toList());
        TRemittanceOrderInfoExample example = new TRemittanceOrderInfoExample();
        example.createCriteria().andStageOrderNoEqualTo(orderNo).andStatusIn(status);
        return remittanceOrderInfoMapper.selectByExampleWithBLOBs(example);
    }
}
