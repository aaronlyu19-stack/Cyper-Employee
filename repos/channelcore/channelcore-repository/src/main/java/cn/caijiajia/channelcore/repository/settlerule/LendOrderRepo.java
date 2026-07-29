package cn.caijiajia.channelcore.repository.settlerule;

import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.mapper.BusLendOrderMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * 功能描述：授信记录操作类
 *
 * @author xiayu
 * @date 2024/8/12 17:31
 */
@Repository
public class LendOrderRepo extends BaseRepository<LendOrder, BusLendOrderMapper> {

    /**
     * 根据用户uid查询用户信息
     * @param uid 小贷用户uid
     * @return 用户信息
     */
    public LendOrder findOneByUid(String uid){
        Condition<LendOrder> condition = new Condition<>(LendOrder.class);
        condition.and().andEqual(LendOrder::getUid, uid);
        return findOne(condition);
    }

    public LendOrder findOneByOrderNo(String serial, String channel) {
        Condition<LendOrder> condition = new Condition<>(LendOrder.class);
        condition.and().andEqual(LendOrder::getSerial, serial).andEqual(LendOrder::getChannel, channel);
        return findOne(condition);
    }

    /**
     * 根据
     *
     * @param uid uid
     * @param handlingStatus 处理中的状态
     * @return List<LendOrder>
     */

    public List<LendOrder> findProcessingOrderListByUid(String uid, List<String> handlingStatus) {
        Condition<LendOrder> condition = new Condition<>(LendOrder.class);
        if (StringUtils.isNotBlank(uid)) {
            condition.and().andEqual(LendOrder::getUid, uid);
        }
        if (!CollectionUtils.isEmpty(handlingStatus)) {
            condition.and().andIn(LendOrder::getLoanStatus, handlingStatus);
        }
        return findAllByCondition(condition);
    }

    /**
     * 根据
     *
     * @param serial         serial
     * @param handlingStatus 处理中的状态
     * @return List<LendOrder>
     */

    public LendOrder findProcessingOrderListBySerial(String serial, List<String> handlingStatus) {
        Condition<LendOrder> condition = new Condition<>(LendOrder.class);
        if (StringUtils.isNotBlank(serial)) {
            condition.and().andEqual(LendOrder::getSerial, serial);
        }
        if (!CollectionUtils.isEmpty(handlingStatus)) {
            condition.and().andIn(LendOrder::getLoanStatus, handlingStatus);
        }
        return findOne(condition);

    }

    /**
     * 根据流水号更新订单状态
     * @param lendSerial 流水号
     * @param channel channel
     * @param sourceStatus 源状态
     * @param lendOrder 订单信息
     */
    public void updateByLendSerial(String lendSerial, String channel, String sourceStatus, LendOrder lendOrder) {
        Condition<LendOrder> condition = new Condition<>(LendOrder.class);
        if (StringUtils.isNotBlank(channel)) {
            condition.and().andEqual(LendOrder::getChannel, channel);
        }
        if (StringUtils.isNotBlank(lendSerial)) {
            condition.and().andEqual(LendOrder::getSerial, lendSerial);
        }
        if (StringUtils.isNotBlank(sourceStatus)) {
            condition.and().andEqual(LendOrder::getLoanStatus, sourceStatus);
        }
        update(lendOrder, condition);
    }

    public LendOrder findOneByOrderNoAndOrderNo(String lendSerial, String channel, String uid, String orderNo) {
        Condition<LendOrder> condition = new Condition<>(LendOrder.class);
        if (StringUtils.isNotBlank(channel)) {
            condition.and().andEqual(LendOrder::getChannel, channel);
        }
        if (StringUtils.isNotBlank(lendSerial)) {
            condition.and().andEqual(LendOrder::getSerial, lendSerial);
        }
        if (StringUtils.isNotBlank(uid)) {
            condition.and().andEqual(LendOrder::getUid, uid);
        }
        if (StringUtils.isNotBlank(orderNo)) {
            condition.and().andEqual(LendOrder::getOrderNo, orderNo);
        }
        return findOne(condition);
    }

    /**
     * 查询订单信息，根据业务主键
     *
     * @param apiChannel  api 渠道
     * @param orderNoList 订单号
     * @return
     */
    public List<LendOrder> listChannelOrderNoList(String apiChannel, List<String> orderNoList) {
        Args.notBlank(apiChannel, "apiChannel");
        Args.notEmpty(orderNoList, "orderNoList");

        Condition<LendOrder> condition = new Condition<>(LendOrder.class);
        condition.and()
                .andEqual(LendOrder::getChannel, apiChannel)
                .andIn(LendOrder::getOrderNo, orderNoList);

        return findAllByCondition(condition);
    }

    /**
     * 根据用户uid查询用户订单记录列表
     *
     * @param channel 渠道
     * @param uid     小贷用户uid
     * @return 订单列表
     */
    public List<LendOrder> findAllByUid(String channel, String uid) {
        Condition<LendOrder> condition = new Condition<>(LendOrder.class);
        condition.and()
                .andEqual(LendOrder::getUid, uid)
                .andEqual(LendOrder::getChannel, channel)
        ;
        return findAllByCondition(condition);
    }

    /**
     * 根据用户订单号查询用户订单记录列表
     *
     * @param channel 渠道
     * @param orderNo 订单号
     * @return 订单列表
     */
    public LendOrder findOneByChannelAndOrderNo(String channel, String orderNo) {
        Condition<LendOrder> condition = new Condition<>(LendOrder.class);
        condition.and()
                .andEqual(LendOrder::getOrderNo, orderNo)
                .andEqual(LendOrder::getChannel, channel)
        ;
        final List<LendOrder> lendOrderList = findAllByCondition(condition);
        return CollectionUtils.isEmpty(lendOrderList) ? null : lendOrderList.get(0);
    }

    /**
     * 根据用户订单号查询用户订单记录列表
     *
     * @param channel 渠道
     * @param channelOrderNo 渠道订单号
     * @return 订单列表
     */
    public LendOrder findOneByChannelAndChannelOrderNo(String channel, String channelOrderNo) {
        Condition<LendOrder> condition = new Condition<>(LendOrder.class);
        condition.and()
                .andEqual(LendOrder::getChannelOrderNo, channelOrderNo)
                .andEqual(LendOrder::getChannel, channel)
        ;
        final List<LendOrder> lendOrderList = findAllByConditionHints(condition, new Hints<LendOrder>().limit(1));
        return CollectionUtils.isEmpty(lendOrderList) ? null : lendOrderList.get(0);
    }
}
