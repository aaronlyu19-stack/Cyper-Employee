package cn.caijiajia.channelcore.repository.settlerule;

import cn.caijiajia.channelcore.repository.entity.RepayOrder;
import cn.caijiajia.channelcore.repository.mapper.BusRepayOrderMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.http.util.Args;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 功能描述：还款记录操作类
 */
@Repository
public class RepayOrderRepo extends BaseRepository<RepayOrder, BusRepayOrderMapper> {

    public List<RepayOrder> listByChannelSerial(String channel, String serial) {
        Args.notBlank(channel, "channel");
        Args.notBlank(serial, "serial");

        Condition<RepayOrder> condition = new Condition<>(RepayOrder.class);
        condition.and()
                .andEqual(RepayOrder::getChannel, channel)
                .andEqual(RepayOrder::getSerial, serial);

        return findAllByCondition(condition);
    }

    public RepayOrder getByUkChannelOrderNoSerial(String channel, String orderNo, String serial) {
        Args.notBlank(channel, "channel");
        Args.notBlank(orderNo, "orderNo");
        Args.notBlank(serial, "serial");

        Condition<RepayOrder> condition = new Condition<>(RepayOrder.class);
        condition.and()
                .andEqual(RepayOrder::getChannel, channel)
                .andEqual(RepayOrder::getOrderNo, orderNo)
                .andEqual(RepayOrder::getSerial, serial);

        return findOne(condition);
    }

    public int updateByChannelOrderNoListSerial(String serial, List<String> orderNoList, String channel, String sourceStatus, RepayOrder record) {
        Args.notBlank(channel, "channel");
        Args.notEmpty(orderNoList, "orderNoList");
        Args.notBlank(serial, "serial");

        Condition<RepayOrder> condition = new Condition<>(RepayOrder.class);
        condition.and()
                .andEqual(RepayOrder::getChannel, channel)
                .andIn(RepayOrder::getOrderNo, orderNoList)
                .andEqual(RepayOrder::getSerial, serial)
                .andEqual(RepayOrder::getStatus, sourceStatus);

        return update(record, condition);
    }
}
