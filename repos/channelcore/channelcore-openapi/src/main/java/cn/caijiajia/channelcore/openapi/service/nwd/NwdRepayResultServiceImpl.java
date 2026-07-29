package cn.caijiajia.channelcore.openapi.service.nwd;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepayQueryHandlerService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdRepaySource;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdRepayType;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdRepayQueryResponse;
import cn.caijiajia.channelcore.openapi.service.lxj.RepayPlanNotifyService;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.IRepayResultService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

import static cn.caijiajia.channelcore.config.constants.RouteKey.REPAY_RESULT_NOTIFY;
import static cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME;

/**
 * 还款结果
 *
 */
@Slf4j
@Service
public class NwdRepayResultServiceImpl implements IRepayResultService {

    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private RepayQueryHandlerService repayQueryHandlerService;
    @Autowired
    private ConfigNotifyService configNotifyService;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private ConfigsUtil configsUtil;

    @Autowired
    private RepayPlanNotifyService repayPlanNotifyService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.NWD_ROUTENAME;
    }

    /**
     * 还款结果通知函数。
     * 该方法用于在还款完成后，根据还款订单的信息，更新贷款状态，并向相关方发送还款结果通知。
     *
     * @param repayOrder 还款订单对象，包含订单号、还款状态等信息。
     */
    @Override
    public void repayResultNotify(RepayOrder repayOrder) {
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
            // 发送还款通知
            repayNotify(repayOrder);

        }
    }


    /**
     * 处理还款通知的函数。
     *
     * @param repayOrder 包含还款订单信息的对象，包括还款序列号、用户ID等。
     */
    private void repayNotify(RepayOrder repayOrder) {
        // 获取渠道配置信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(repayOrder.getChannel());
        // 初始化HTTP请求上下文
        HttpReqContextLocal.creation();
        // 刷新请求参数
        HttpReqContextLocal.get().refreshArgument(HANDLER_REQUESTROUTENAME, repayOrder.getChannel());
        // 处理还款查询请求
        RepayQueryResponse repayQueryResponse = repayQueryHandlerService.handle(RepayQueryRequest.builder()
                .repaymentId(repayOrder.getSerial())
                .userId(repayOrder.getCuid())
                .build());
        repayQueryResponse.setInnerSerial(repayQueryResponse.getRepaymentId());

        if (Objects.nonNull(repayQueryResponse.getSuccessAmount()) && repayQueryResponse.getSuccessAmount() > 0) {
            repayQueryResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        }

        NwdRepayQueryResponse nwdRepayQueryResponse = new NwdRepayQueryResponse();
        BeanUtils.copyProperties(repayQueryResponse,nwdRepayQueryResponse);
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(repayOrder.getCuid(),repayOrder.getChannel());
        nwdRepayQueryResponse.setApplyNo(userApply.getSerial());

        Integer repayType = NwdRepayType.getNwdRepayType(repayOrder.getRepayType());
        if(repayQueryResponse.getInterest() != null && repayQueryResponse.getInterest() > 0){
            repayType = NwdRepayType.OVERDUE.getCode();
        }
        if(!RepayOrderStatusEnum.REPAY_SUCCESS.name().equals(repayQueryResponse.getStatus()) && Objects.isNull(repayQueryResponse.getAmount())){
            nwdRepayQueryResponse.setAmount(0);
        }
        nwdRepayQueryResponse.setRepayType(repayType);
        nwdRepayQueryResponse.setPaySource(NwdRepaySource.API.getCode());


        // 获取还款结果通知的配置
        String repayResultNotify = channelConfig.getRepayConfig().getRepayResultNotify();
        // 获取渠道别名
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();
        // 发起还款结果的通知
        configNotifyService.egressPost(repayOrder.getChannel(), egressAlias, REPAY_RESULT_NOTIFY, repayResultNotify,
                JSON.toJSONString(nwdRepayQueryResponse), Maps.newHashMap(), null, true);

        // 发送还款计划通知
        repayPlanNotifyService.repayPlanNotify(repayOrder.getOrderNo(), channelConfig);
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
