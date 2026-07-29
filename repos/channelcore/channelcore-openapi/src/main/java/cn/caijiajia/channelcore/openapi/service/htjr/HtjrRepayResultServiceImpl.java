package cn.caijiajia.channelcore.openapi.service.htjr;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrRepayQueryRequest;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrRepayQueryResponse;
import cn.caijiajia.channelcore.openapi.handle.htjr.HtjrRepayQueryHandler;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.IRepayResultService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.config.constants.RouteKey.REPAY_RESULT_NOTIFY;

/**
 * 还款结果
 *
 * @author wuxiaoxing
 * @date 2022/11/6 17:11
 */
@Slf4j
@Service
public class HtjrRepayResultServiceImpl implements IRepayResultService {

    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;

    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private ConfigNotifyService configNotifyService;

    @Autowired
    private DistributedLock distributedLock;
    @Resource
    private IRepayBasicService repayBasicService;

    @Autowired
    private HtjrRepayQueryHandler htjrRepayQueryHandler;

    private static final List<String> FINAL_REPAY_ORDER_STATUS = Lists.newArrayList(RepayOrderStatusEnum.REPAY_SUCCESS.name(),
            RepayOrderStatusEnum.REPAY_FAIL.name(),RepayOrderStatusEnum.SUBMIT_FAIL.name());

    @Override
    public String getCreditChannel() {
        return SystemConstant.HTJR_ROUTENAME;
    }

    /**
     * 还款结果通知函数。
     * 该方法用于在还款完成后，根据还款订单的信息，更新贷款状态，并向相关方发送还款结果通知。
     *
     * @param repayOrder 还款订单对象，包含订单号、还款状态等信息。
     */
    @Override
    public void repayResultNotify(RepayOrder repayOrder) {
        String key = "CC:HTJR:repayResultNotify:" + repayOrder.getSerial() + repayOrder.getChannel();
        try {
            distributedLock.lock(key);

            //根据订单号获取还款计划信息
            OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(repayOrder.getOrderNo()).build());
            //根据订单号获取还款计划信息
            if (Objects.nonNull(orderInfoResp)) {
                // 根据订单号和渠道查询贷款订单信息
                LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), repayOrder.getChannel());
                // 若贷款订单不存在，则抛出业务异常
                if (lendOrder == null) {
                    throw new BizException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                            ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
                }

                //结清更新为结清状态
                if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())
                        && !LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
                    lendBasicService.payOffByOrderNo(repayOrder.getOrderNo(), repayOrder.getUpdatedAt());
                }

                List<RepayOrder> repayOrderList = repayBasicService.queryListBySerialAndChannel(repayOrder.getSerial(), repayOrder.getChannel());

                repayResultNotify(repayOrderList);
            }

        }catch (Exception e) {
            log.error("处理发生错误:repayResultNotify:" + key, e);
            throw e;
        } finally {
            distributedLock.unlock(key);
        }


    }


    private void repayResultNotify(List<RepayOrder> repayOrderList) {
        List<RepayOrder> noFinal = repayOrderList.stream().filter(e -> !FINAL_REPAY_ORDER_STATUS.contains(e.getStatus())).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(noFinal)){
            return;
        }

        HtjrRepayQueryRequest htjrRepayQueryRequest = new HtjrRepayQueryRequest();
        htjrRepayQueryRequest.setTransNo(repayOrderList.get(0).getSerial());
        htjrRepayQueryRequest.setUserId(repayOrderList.get(0).getCuid());
        HtjrRepayQueryResponse htjrRepayQueryResponse = htjrRepayQueryHandler.handle(htjrRepayQueryRequest);
        // 获取渠道配置信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.HTJR_ROUTENAME);
        // 获取还款结果通知的配置
        String repayResultNotify = channelConfig.getRepayConfig().getRepayResultNotify();
        // 获取渠道别名
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        // 发起还款结果的通知
        configNotifyService.egressPost(SystemConstant.HTJR_ROUTENAME, egressAlias, REPAY_RESULT_NOTIFY, repayResultNotify,
                JSON.toJSONString(htjrRepayQueryResponse), Maps.newHashMap(), null, true);
    }

    /**
     * 获取并处理
     *
     * @param params
     */
    @Override
    public void getAndDealLendResult(ResultHandleJobParams params) {
    }

}
