package cn.caijiajia.accountingoperation.repository;


import cn.caijiajia.accountingoperation.domain.OfflineRepayChargeRelation;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayChargeRelationMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import cn.sunline.common.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 功能描述：挂账流水映射表
 *
 * @author xiayu
 * @date 2024/8/12 17:31
 */
@Repository
public class OfflineRepayChargeRelationRepository extends BaseRepository<OfflineRepayChargeRelation, OfflineRepayChargeRelationMapper> {

    /**
     * 根据工作单号查询所有挂账流水
     * @param offlineWorkOrderNo 工作单号
     * @return list
     */
    public List<OfflineRepayChargeRelation> findAllByWorkOrder(String offlineWorkOrderNo, String status) {
        Condition<OfflineRepayChargeRelation> condition = new Condition<>(OfflineRepayChargeRelation.class);
        condition.and().andEqual(OfflineRepayChargeRelation::getWorkOrderNo, offlineWorkOrderNo);
        if (StringUtils.isNotBlank(status)) {
            condition.and().andEqual(OfflineRepayChargeRelation::getStatus, status);
        }
        return findAllByCondition(condition);
    }

    /**
     * 根据扣款流水号查询一条挂账流水关系
     * @param deductNo 扣款号
     * @return OfflineRepayChargeRelation
     */
    public OfflineRepayChargeRelation findOneByDeductNo(String deductNo) {
        Condition<OfflineRepayChargeRelation> condition = new Condition<>(OfflineRepayChargeRelation.class);
        condition.and().andEqual(OfflineRepayChargeRelation::getDeductNo, deductNo);
        return findOne(condition);
    }

    /**
     * 根据扣款流水号查询挂账流水关系
     *
     * @param deductNos 扣款号
     * @return OfflineRepayChargeRelation
     */
    public List<OfflineRepayChargeRelation> findAllByDeductNo(List<String> deductNos) {
        Condition<OfflineRepayChargeRelation> condition = new Condition<>(OfflineRepayChargeRelation.class);
        condition.and().andIn(OfflineRepayChargeRelation::getDeductNo, deductNos);
        return findAllByCondition(condition);
    }

    /**
     * 根据工作单号和扣款流水号更新挂账流水关系
     * @param workerNo 工单号
     * @param deductBillNo 扣款流水号
     * @param offlineRepayChargeRelation 挂账流水关系
     */

    public void updateRelationInfo(String workerNo, String deductBillNo, OfflineRepayChargeRelation offlineRepayChargeRelation) {
        Condition<OfflineRepayChargeRelation> condition = new Condition<>(OfflineRepayChargeRelation.class);
        if (StringUtils.isBlank(workerNo)) {
            condition.and().andEqual(OfflineRepayChargeRelation::getWorkOrderNo, workerNo);
        }
        if (StringUtils.isNotBlank(deductBillNo)) {
            condition.and().andEqual(OfflineRepayChargeRelation::getDeductNo, deductBillNo);
        }
        update(offlineRepayChargeRelation, condition);
    }
}
