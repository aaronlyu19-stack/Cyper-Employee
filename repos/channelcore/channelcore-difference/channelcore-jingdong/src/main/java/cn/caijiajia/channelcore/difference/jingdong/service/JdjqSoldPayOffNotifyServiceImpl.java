package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.difference.jingdong.processor.rabbitmq.JingdongRepayengineResultRabbitMqHandler;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.bo.logmonitor.SoldPayOffNotifyLogMonitorBo;
import cn.caijiajia.channelcore.service.common.logmonitor.LogMonitorService;
import cn.caijiajia.channelcore.service.common.repay.ISoldPayOffNotifyService;
import cn.caijiajia.channelcore.service.common.repay.impl.SoldPayOffService;
import cn.caijiajia.channelcore.service.consts.LogMonitorKey;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

import static cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant.RouteName_Code;

/**
 * 出让结清通知
 *
 * @author wangtaotao
 * @date 2023/6/19
 */
@Slf4j
@Service
public class JdjqSoldPayOffNotifyServiceImpl implements ISoldPayOffNotifyService {

    @Autowired
    private JingdongRepayengineResultRabbitMqHandler handler;

    @Autowired
    private SoldPayOffService soldPayOffService;

    @Autowired
    private LogMonitorService logMonitorService;


    /**
     * 渠道
     *
     * @return String 返回渠道信息，即RouteName_Code常量的值
     */
    @Override
    public String getChannel() {
        return RouteName_Code;
    }

    /**
     * 出让结清通知
     *
     * @param orderInfoResp 订单信息响应对象，包含订单的详细信息
     * @param lendOrder     借款订单对象，表示借款相关的订单信息
     */
    @Override
    public void soldPayOffNotify(OrderInfoResp orderInfoResp, LendOrder lendOrder) {

        //构建还款申请结果消息
        RepayApplyResultMsg repayApplyResultMsg = soldPayOffService.soldPayOffRepayApplyResultMsg(orderInfoResp);

        // 通知处理结果，包括订单信息、还款结果和借款订单信息
        JingdongResponseBody notifOut = handler.notifyResult(orderInfoResp, lendOrder, repayApplyResultMsg);
        if (notifOut.getBizInfo() == null || !RespJingdongSysCode.SUCCESS.getCode().equals(notifOut.getBizInfo().getBizCode())) {
            SoldPayOffNotifyLogMonitorBo soldPayOffNotifyLogMonitorBo = new SoldPayOffNotifyLogMonitorBo();
            soldPayOffNotifyLogMonitorBo.setBizKey(LogMonitorKey.SOLD_PAY_OFF_NOTIFY_ERROR.getKey());
            soldPayOffNotifyLogMonitorBo.setOrderNo(lendOrder.getOrderNo());
            soldPayOffNotifyLogMonitorBo.setDesc(Objects.nonNull(notifOut.getBizInfo()) ? notifOut.getBizInfo().getBizMsg() : null);
            logMonitorService.logMonitor(soldPayOffNotifyLogMonitorBo);
        }
    }
}
