package cn.caijiajia.accountingoperation.repository;


import cn.caijiajia.accountingoperation.domain.ChargeUpInfoUpdateWorkOrder;
import cn.caijiajia.accountingoperation.mapper.ChargeUpInfoUpdateWorkOrderMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

/**
 * 功能描述：绑卡仓储
 *
 * @author xiayu
 * @date 2024/8/12 17:31
 */
@Repository
public class ChargeUpdateRepo extends BaseRepository<ChargeUpInfoUpdateWorkOrder, ChargeUpInfoUpdateWorkOrderMapper> {

    public ChargeUpInfoUpdateWorkOrder findOneByWorkOrderNo(String workOrderNo) {
        Condition<ChargeUpInfoUpdateWorkOrder> condition = new Condition<>(ChargeUpInfoUpdateWorkOrder.class);
        condition.and().andEqual(ChargeUpInfoUpdateWorkOrder::getWorkOrderNo, workOrderNo);
        return findOne(condition);
    }

    public void updateStatus(String workOrderNo, String status, String message) {
        Condition<ChargeUpInfoUpdateWorkOrder> condition = new Condition<>(ChargeUpInfoUpdateWorkOrder.class);
        condition.and().andEqual(ChargeUpInfoUpdateWorkOrder::getWorkOrderNo, workOrderNo);
        ChargeUpInfoUpdateWorkOrder chargeUpInfoUpdateWorkOrder = new ChargeUpInfoUpdateWorkOrder();
        chargeUpInfoUpdateWorkOrder.setStatus(status);
        chargeUpInfoUpdateWorkOrder.setRejectReason(message);
        update(chargeUpInfoUpdateWorkOrder, condition);

    }

    public void updateChargeUpUpdateWorkOrderInfo(String workOrderNo, ChargeUpInfoUpdateWorkOrder chargeUpInfoUpdateWorkOrder) {
        Condition<ChargeUpInfoUpdateWorkOrder> condition = new Condition<>(ChargeUpInfoUpdateWorkOrder.class);
        condition.and().andEqual(ChargeUpInfoUpdateWorkOrder::getWorkOrderNo, workOrderNo);
        update(chargeUpInfoUpdateWorkOrder, condition);
    }
}
