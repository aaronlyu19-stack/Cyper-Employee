package cn.caijiajia.channelcore.service.common.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.service.Repay;

import java.util.Date;
import java.util.List;

public interface IRepayBasicService extends Repay {

    RepayOrder queryBySerialAndChannel(String serial, String channel);

    RepayOrder queryByInnerSerial(String innerSerial);

    List<RepayOrder> fundOrderByChannelAndOrderNoAndRepaySuc(String channel, String orderNo);

    void saveRepayOrder(RepayOrder repayOrder);

//    int updateInnerSerialAndStatusBySerialAndChannel(String serial, String channel, String innerSerial);

    int updateInnerSerialBySerialAndChannelAndOrderNo(String serial, String channel, String orderNo, String innerSerial);

//    int updateStatusAndMessageBySerialAndChannel(String serial, String channel, String status, String message);

    int updateStatusAndMessageBySerialAndChannelAndOrderNo(String serial, String channel, String orderNo, String status, String message);

    int updateStatusAndMessageByInnerSerial(String innerSerial, String status, String message);

    int updateResultInfoByInnerSerial(String innerSerial, String resultInfo);

    List<RepayOrder> queryRepayOrdersByOrderNos(List<String> orderNos);

    List<RepayOrder> queryRepayOrders(String channel, String status, Date startTime, Date endTime, Long startId, Integer limits);

    void saveOrUpdateRepayOrder(RepayOrder repayOrder);

    List<RepayOrder> queryListBySerialAndChannel(String serial, String channel);

    RepayOrder queryBySerialAndChannelAndOrderNo(String serial, String channel, String orderNo);

    /**
     * 记录还款提交失败
     * @param request
     * @param lendOrder
     * @param stages
     * @param repayType
     * @param message
     */
    void logRepaySubmitError(RepaySubmitRequest request, LendOrder lendOrder, List<Integer> stages, String repayType, String message);

}
