package cn.caijiajia.channelcore.repository.settlerule;

import cn.caijiajia.channelcore.repository.JobCommonBo;
import cn.caijiajia.channelcore.repository.entity.LendOrderExt;
import cn.caijiajia.channelcore.repository.mapper.BusLendOrderExtMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.lang3.StringUtils;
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
public class LendOrderExtRepo extends BaseRepository<LendOrderExt, BusLendOrderExtMapper> {

    /**
     * 根据用户uid查询用户信息
     * @param uid 小贷用户uid
     * @return 用户信息
     */
    public LendOrderExt findOneByUid(String uid){
        Condition<LendOrderExt> condition = new Condition<>(LendOrderExt.class);
        condition.and().andEqual(LendOrderExt::getUid, uid);
        return findOne(condition);
    }

    /**
     * 根据
     *
     * @param uid uid
     * @param handlingStatus 处理中的状态
     * @return List<LendOrder>
     */

    public List<LendOrderExt> findProcessingOrderListByUid(String uid, List<String> handlingStatus) {
        Condition<LendOrderExt> condition = new Condition<>(LendOrderExt.class);
        if (StringUtils.isNotBlank(uid)) {
            condition.and().andEqual(LendOrderExt::getUid, uid);
        }
        if (!CollectionUtils.isEmpty(handlingStatus)) {
            condition.and().andIn(LendOrderExt::getStatus, handlingStatus);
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

    public LendOrderExt findProcessingOrderListBySerial(String serial, List<String> handlingStatus) {
        Condition<LendOrderExt> condition = new Condition<>(LendOrderExt.class);
        if (StringUtils.isNotBlank(serial)) {
            condition.and().andEqual(LendOrderExt::getSerial, serial);
        }
        if (!CollectionUtils.isEmpty(handlingStatus)) {
            condition.and().andIn(LendOrderExt::getStatus, handlingStatus);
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
    public void updateByLendSerial(String lendSerial, String channel, String sourceStatus, LendOrderExt lendOrder) {
        Condition<LendOrderExt> condition = new Condition<>(LendOrderExt.class);
        if (StringUtils.isNotBlank(channel)) {
            condition.and().andEqual(LendOrderExt::getChannel, channel);
        }
        if (StringUtils.isNotBlank(lendSerial)) {
            condition.and().andEqual(LendOrderExt::getSerial, lendSerial);
        }
        if (StringUtils.isNotBlank(sourceStatus)) {
            condition.and().andEqual(LendOrderExt::getStatus, sourceStatus);
        }
        update(lendOrder, condition);
    }

    public LendOrderExt findOneByOrderNo(String lendSerial, String channel) {
        Condition<LendOrderExt> condition = new Condition<>(LendOrderExt.class);
        condition.and().andEqual(LendOrderExt::getSerial, lendSerial);
        if (StringUtils.isNotBlank(channel)) {
            condition.and().andEqual(LendOrderExt::getChannel, channel);
        }
        return findOne(condition);
    }


    public void updateByLendSerial(String lendSerial, String channel, String sourceContractStatus, String submitStatus) {
        Condition<LendOrderExt> condition = new Condition<>(LendOrderExt.class);
        if (StringUtils.isNotBlank(channel)) {
            condition.and().andEqual(LendOrderExt::getChannel, channel);
        }
        if (StringUtils.isNotBlank(lendSerial)) {
            condition.and().andEqual(LendOrderExt::getSerial, lendSerial);
        }
        if (StringUtils.isNotBlank(sourceContractStatus)) {
            condition.and().andEqual(LendOrderExt::getContractStatus, sourceContractStatus);
        }

        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setContractStatus(submitStatus);
        update(lendOrderExt, condition);
    }

    /**
     * 查询需要处理的数据
     *
     * @param jobCommonBo    jobCommonBo
     * @param status         status
     * @param contractStatus contractStatus
     * @param tradeModel     tradeModel
     * @param bizSerial
     * @return list
     */
    public List<LendOrderExt> queryHandleData(JobCommonBo jobCommonBo, String status, String contractStatus, String tradeModel, String bizSerial) {
        Condition<LendOrderExt> condition = new Condition<>(LendOrderExt.class);
        if (StringUtils.isNotBlank(bizSerial)) {
            condition.and().andEqual(LendOrderExt::getSerial, bizSerial);
        }
        condition.and().andEqual(LendOrderExt::getStatus, status)
                // .andEqual(LendOrderExt::getContractStatus, contractStatus)
                .andEqual(LendOrderExt::getTradeModel, tradeModel);
        Hints<LendOrderExt> hints = new Hints<LendOrderExt>().limit(jobCommonBo.getLimtCnt());
        hints.addSort("id", Direction.DESC);
        return findAllByConditionHints(condition, hints);
    }

    /**
     * 根据订单号查询订单信息
     * @param orderNo 订单号
     * @return LendOrderExt
     */
    public LendOrderExt findOneByOrderNo(String orderNo) {
        Condition<LendOrderExt> condition = new Condition<>(LendOrderExt.class);
        condition.and().andEqual(LendOrderExt::getOrderNo, orderNo);
        return findOne(condition);
    }

    /**
     * 根据订单号查询订单信息
     *
     * @param channel 渠道
     * @param orderNo 订单号
     * @return LendOrderExt
     */
    public LendOrderExt findOneByChannelAndOrderNo(String channel, String orderNo) {
        Condition<LendOrderExt> condition = new Condition<>(LendOrderExt.class);
        condition.and()
                .andEqual(LendOrderExt::getOrderNo, orderNo)
                .andEqual(LendOrderExt::getChannel, channel)
        ;
        final List<LendOrderExt> orderExtList = findAllByCondition(condition);
        return CollectionUtils.isEmpty(orderExtList) ? null : orderExtList.get(0);
    }
}
