package cn.caijiajia.accountingoperation.repository;


import cn.caijiajia.accountingoperation.domain.ChargeUpInfoUpdatePending;
import cn.caijiajia.accountingoperation.mapper.ChargeUpInfoUpdatePendingMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 功能描述：绑卡仓储
 *
 * @author xiayu
 * @date 2024/8/12 17:31
 */
@Repository
public class ChargeUpInfoUpdatePendingRepo extends BaseRepository<ChargeUpInfoUpdatePending, ChargeUpInfoUpdatePendingMapper> {

    public List<ChargeUpInfoUpdatePending> findAllByWorkOrderNo(String workOrderNo) {
        Condition<ChargeUpInfoUpdatePending> condition = new Condition<>(ChargeUpInfoUpdatePending.class);
        condition.and().andEqual(ChargeUpInfoUpdatePending::getWorkNo, workOrderNo);
        return findAllByCondition(condition);
    }

    public void updateStatus(String workOrderNo, String bankSerial, String status, String message) {
        Condition<ChargeUpInfoUpdatePending> condition = new Condition<>(ChargeUpInfoUpdatePending.class);
        condition.and().andEqual(ChargeUpInfoUpdatePending::getWorkNo, workOrderNo);
        if (StringUtils.isNotBlank(bankSerial)) {
            condition.and().andEqual(ChargeUpInfoUpdatePending::getBankSerial, bankSerial);
        }
        ChargeUpInfoUpdatePending chargeUpInfoUpdateWorkOrder = new ChargeUpInfoUpdatePending();
        chargeUpInfoUpdateWorkOrder.setStatus(status);
        update(chargeUpInfoUpdateWorkOrder, condition);
    }

    public long findUpdateCount(String bankSerial, String status) {
        Condition<ChargeUpInfoUpdatePending> condition = new Condition<>(ChargeUpInfoUpdatePending.class);
        condition.and().andEqual(ChargeUpInfoUpdatePending::getBankSerial, bankSerial);
        if (StringUtils.isNotBlank(status)) {
            condition.and().andEqual(ChargeUpInfoUpdatePending::getStatus, status);
        }
        return countByCondition(condition);
    }

    public ChargeUpInfoUpdatePending findByWorkOrderNoAndBankSerial(String workOrderNo, String bankSerial, String status) {
        Condition<ChargeUpInfoUpdatePending> condition = new Condition<>(ChargeUpInfoUpdatePending.class);
        condition.and().andEqual(ChargeUpInfoUpdatePending::getBankSerial, bankSerial);
        if (StringUtils.isNotBlank(status)) {
            condition.and().andEqual(ChargeUpInfoUpdatePending::getStatus, status);
        }
        if (StringUtils.isNotBlank(workOrderNo)) {
            condition.and().andEqual(ChargeUpInfoUpdatePending::getWorkNo, workOrderNo);
        }
        return findOne(condition);
    }
}
