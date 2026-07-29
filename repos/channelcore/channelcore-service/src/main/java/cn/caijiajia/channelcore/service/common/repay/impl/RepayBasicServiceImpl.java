package cn.caijiajia.channelcore.service.common.repay.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.RepayOrderMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/*
 * 提供基础的还款相关的查询方法
 * */
@Service
public class RepayBasicServiceImpl implements IRepayBasicService {

    @Resource
    private RepayOrderWrapMapper repayOrderWrapMapper;

    @Autowired
    private RepayOrderMapper repayOrderMapper;

    /*
     * 根据渠道交易号和channel查询还款订单
     * */
    @Override
    public RepayOrder queryBySerialAndChannel(String serial, String channel) {
        return repayOrderWrapMapper.queryBySerialAndChannel(serial, channel);
    }

    @Override
    public RepayOrder queryByInnerSerial(String innerSerial) {
        return repayOrderWrapMapper.queryByInnerSerial(innerSerial);
    }

    @Override
    public List<RepayOrder> fundOrderByChannelAndOrderNoAndRepaySuc(String channel, String orderNo) {
        return repayOrderWrapMapper.fundOrderByChannelAndOrderNoAndRepaySuc(channel, orderNo);
    }

    /*
     * 保存还款提交记录
     * */
    @Override
    public void saveRepayOrder(RepayOrder repayOrder) {
        repayOrderWrapMapper.insertSelective(repayOrder);
    }

//    @Override
//    public int updateInnerSerialAndStatusBySerialAndChannel(String serial, String channel, String innerSerial) {
//        return repayOrderWrapMapper.updateInnerSerialAndStatusBySerialAndChannel(serial, channel, innerSerial);
//    }

    @Override
    public int updateInnerSerialBySerialAndChannelAndOrderNo(String serial, String channel, String orderNo, String innerSerial) {
        return repayOrderWrapMapper.updateInnerSerialBySerialAndChannel(serial, channel, orderNo, innerSerial);
    }

//    @Override
//    public int updateStatusAndMessageBySerialAndChannel(String serial, String channel, String status, String message) {
//        return repayOrderWrapMapper.updateStatusAndMessageBySerialAndChannel(serial, channel, status, StringUtils.substring(message, 0, 255));
//    }

    @Override
    public int updateStatusAndMessageBySerialAndChannelAndOrderNo(String serial, String channel, String orderNo, String status, String message) {
        return repayOrderWrapMapper.updateStatusAndMessageBySerialAndChannelAndOrderNo(serial, channel,orderNo, status, StringUtils.substring(message, 0, 255));
    }

    @Override
    public int updateStatusAndMessageByInnerSerial(String innerSerial, String status, String message) {
        return repayOrderWrapMapper.updateStatusAndMessageByInnerSerial(innerSerial, status, StringUtils.substring(message, 0, 255));
    }

    @Override
    public int updateResultInfoByInnerSerial(String innerSerial, String resultInfo) {
        return repayOrderWrapMapper.updateResultInfoByInnerSerial(innerSerial, resultInfo);
    }

    @Override
    public List<RepayOrder> queryRepayOrdersByOrderNos(List<String> orderNos) {
        return repayOrderMapper.queryRepayOrdersByOrderNos(orderNos);
    }

    @Override
    public List<RepayOrder> queryRepayOrders(String channel, String status, Date startTime, Date endTime, Long startId, Integer limits) {
        return repayOrderMapper.queryRepayOrders(channel, status, startTime, endTime, startId, limits);
    }

    @Override
    public void saveOrUpdateRepayOrder(RepayOrder repayOrder) {
        if (Objects.nonNull(repayOrder.getId())) {
            repayOrderMapper.updateByPrimaryKey(repayOrder);
        } else {
            repayOrderWrapMapper.insertSelective(repayOrder);
        }
    }

    @Override
    public List<RepayOrder> queryListBySerialAndChannel(String serial, String channel) {
        return repayOrderWrapMapper.queryListBySerialAndChannel(serial, channel);
    }

    @Override
    public RepayOrder queryBySerialAndChannelAndOrderNo(String serial, String channel, String orderNo) {
        return repayOrderWrapMapper.queryBySerialAndChannelAndOrderNo(serial, channel, orderNo);
    }

    @Override
    public void logRepaySubmitError(RepaySubmitRequest request, LendOrder lendOrder, List<Integer> stages, String repayType, String message) {
        final String serial = request.getRepaymentId();
        final String channel = lendOrder.getChannel();
        final String orderNo = lendOrder.getOrderNo();
        RepayOrder repayOrder = Optional.ofNullable(this.queryBySerialAndChannelAndOrderNo(serial, channel, orderNo)).orElse(new RepayOrder());
        repayOrder.setSerial(serial);
        repayOrder.setChannel(channel);
        repayOrder.setCuid(request.getUserId());
        repayOrder.setUid(lendOrder.getUid());
        repayOrder.setOrderNo(orderNo);
        repayOrder.setStages(JSON.toJSONString(stages));
        repayOrder.setRepayType(repayType);
        repayOrder.setStatus(RepayOrderStatusEnum.SUBMIT_FAIL.name());
        repayOrder.setMessage(StringUtils.substring(message, 0, 255));
        repayOrder.setRepayFrom(request.getRepayFrom() != null ? request.getRepayFrom().name() : RepayWay.MANUAL_REPAY.name());
        repayOrder.setExtInfo(request.getExtInfo());
        this.saveOrUpdateRepayOrder(repayOrder);
    }
}


