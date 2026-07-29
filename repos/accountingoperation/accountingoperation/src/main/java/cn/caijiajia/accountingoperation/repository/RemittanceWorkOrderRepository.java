package cn.caijiajia.accountingoperation.repository;

import cn.caijiajia.accountingoperation.bo.remittance.RemittanceDealWithBo;
import cn.caijiajia.accountingoperation.bo.remittance.RemittanceWorkOrder;
import cn.caijiajia.accountingoperation.common.bo.RemittanceOrderBo;
import cn.caijiajia.accountingoperation.common.bo.RemittanceTaskInfoBo;
import cn.caijiajia.accountingoperation.common.req.remittance.QueryWorkOrderReq;
import cn.caijiajia.accountingoperation.domain.TRemittanceWorkOrder;
import cn.caijiajia.accountingoperation.domain.TRemittanceWorkOrderExample;
import cn.caijiajia.accountingoperation.mapper.TRemittanceWorkOrderMapper;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * date 2019/8/21
 * time 下午8:02
 *
 * @author lilongsheng
 */
@Repository
public class RemittanceWorkOrderRepository {
    @Autowired
    private TRemittanceWorkOrderMapper remittanceWorkOrderMapper;

    public void insertRecord(RemittanceWorkOrder remittanceWorkOrder) {
        TRemittanceWorkOrder record = new TRemittanceWorkOrder();
        BeanUtils.copyProperties(remittanceWorkOrder, record);
        remittanceWorkOrderMapper.insertSelective(record);
    }

    public List<RemittanceWorkOrder> selectRecordByTaskNo(List<String> taskNos) {
        TRemittanceWorkOrderExample example = new TRemittanceWorkOrderExample();
        example.createCriteria().andTaskNoIn(taskNos);
        List<TRemittanceWorkOrder> tRemittanceWorkOrders = remittanceWorkOrderMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(tRemittanceWorkOrders)) {
            return Collections.emptyList();
        }
        return transToRemittanceWorkOrder(tRemittanceWorkOrders);
    }

    public List<RemittanceWorkOrder> transToRemittanceWorkOrder(List<TRemittanceWorkOrder> tRemittanceWorkOrders) {

        List<RemittanceWorkOrder> remittanceWorkOrders = Lists.newArrayList();
        tRemittanceWorkOrders.forEach(v -> {
            RemittanceWorkOrder remittanceWorkOrder = new RemittanceWorkOrder();
            BeanUtils.copyProperties(v, remittanceWorkOrder);
            remittanceWorkOrders.add(remittanceWorkOrder);
        });
        return remittanceWorkOrders;
    }

    public void updateRecordByRemittanceDealWithBo(RemittanceDealWithBo remittanceDealWithBo) {
        TRemittanceWorkOrder record = new TRemittanceWorkOrder();
        TRemittanceWorkOrderExample example = new TRemittanceWorkOrderExample();
        TRemittanceWorkOrderExample.Criteria criteria = example.createCriteria();
        buildRecord(record, remittanceDealWithBo);
        buildCriteria(criteria, remittanceDealWithBo);
        remittanceWorkOrderMapper.updateByExampleSelective(record, example);
    }

    private void buildRecord(TRemittanceWorkOrder record, RemittanceDealWithBo bo) {
        if (StringUtils.isNotBlank(bo.getApprover())) {
            record.setApprover(bo.getApprover());

        }
        if (!Objects.isNull(bo.getAuditorDate())) {
            record.setAuditorDate(bo.getAuditorDate());

        }

        if (StringUtils.isNotBlank(bo.getTargetStatus().name())) {
            record.setTaskStatus(bo.getTargetStatus().name());

        }

        if (StringUtils.isNotBlank(bo.getRejectReason())) {
            record.setRejectReason(bo.getRejectReason());

        }

        if (StringUtils.isNotBlank(bo.getMessage())) {
            record.setMessage(bo.getMessage());

        }

        if (StringUtils.isNotBlank(bo.getExtend())) {
            record.setExtend(bo.getExtend());

        }
    }

    private void buildCriteria(TRemittanceWorkOrderExample.Criteria criteria, RemittanceDealWithBo remittanceDealWithBo) {
        if (StringUtils.isNotBlank(remittanceDealWithBo.getTaskNo())) {
            criteria.andTaskNoEqualTo(remittanceDealWithBo.getTaskNo());
        }
        if (!Objects.isNull(remittanceDealWithBo.getSourceStatus())) {
            criteria.andTaskStatusEqualTo(remittanceDealWithBo.getSourceStatus().name());
        }
    }

    public Integer selectCountByReq(QueryWorkOrderReq queryWorkOrderReq){
        TRemittanceWorkOrderExample example = new TRemittanceWorkOrderExample();
        TRemittanceWorkOrderExample.Criteria criteria = example.createCriteria();
        buildQueryCriteria(criteria, queryWorkOrderReq);
        return remittanceWorkOrderMapper.countByExample(example);
    }

    public List<RemittanceWorkOrder> selectRecordByReq(QueryWorkOrderReq queryWorkOrderReq) {
        TRemittanceWorkOrderExample example = new TRemittanceWorkOrderExample();
        TRemittanceWorkOrderExample.Criteria criteria = example.createCriteria();
        buildQueryCriteria(criteria, queryWorkOrderReq);
        if (Boolean.FALSE.equals(queryWorkOrderReq.getFlag())) {
            PageHelper.startPage(queryWorkOrderReq.getCurrentPage(), queryWorkOrderReq.getPageSize());
        }

        List<TRemittanceWorkOrder> tRemittanceWorkOrders = remittanceWorkOrderMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(tRemittanceWorkOrders)) {
            return Collections.emptyList();
        }
        return transToRemittanceWorkOrder(tRemittanceWorkOrders);
    }

    private void buildQueryCriteria(TRemittanceWorkOrderExample.Criteria criteria, QueryWorkOrderReq queryWorkOrderReq) {
        if (StringUtils.isNotBlank(queryWorkOrderReq.getTaskNo())) {
            criteria.andTaskNoEqualTo(queryWorkOrderReq.getTaskNo());
        }

        if (StringUtils.isNotBlank(queryWorkOrderReq.getBank())) {
            criteria.andBankEqualTo(queryWorkOrderReq.getBank());
        }

        if (StringUtils.isNotBlank(queryWorkOrderReq.getTaskStatus())) {
            criteria.andTaskStatusEqualTo(queryWorkOrderReq.getTaskStatus());
        }

        Date operatorDate = queryWorkOrderReq.getOperatorDate();
        if (!Objects.isNull(operatorDate)) {
            Date endDate = DateUtils.addDays(operatorDate, 1);
            criteria.andOperatorDateGreaterThanOrEqualTo(operatorDate);
            criteria.andOperatorDateLessThan(endDate);
        }

        Date auditorDate = queryWorkOrderReq.getAuditorDate();
        if (!Objects.isNull(auditorDate)) {
            Date endDate = DateUtils.addDays(auditorDate, 1);
            criteria.andAuditorDateGreaterThan(auditorDate);
            criteria.andAuditorDateLessThan(endDate);
        }

        if (StringUtils.isNotBlank(queryWorkOrderReq.getOperator())) {
            criteria.andOperatorEqualTo(queryWorkOrderReq.getOperator());
        }

        if (StringUtils.isNotBlank(queryWorkOrderReq.getApprover())) {
            criteria.andApproverEqualTo(queryWorkOrderReq.getApprover());
        }
    }
}
