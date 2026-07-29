package cn.caijiajia.channelcore.openapi.service.msxj;

import cn.caijiajia.channelcore.config.constants.InterfaceTypeEnum;
import cn.caijiajia.channelcore.config.service.InterfaceService;
import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.InterfaceConfig;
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
import cn.caijiajia.channelcore.enums.RepayModeEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.entity.msxj.MsxjRepayAccountResponse;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.IRepayResultService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

import static cn.caijiajia.channelcore.config.constants.RouteKey.*;
import static cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME;

/**
 * 还款结果
 *
 * @author wuxiaoxing
 * @date 2022/11/6 17:11
 */
@Slf4j
@Service
public class MsxjRepayResultServiceImpl implements IRepayResultService {

    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private RepayQueryHandlerService repayQueryHandlerService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private ConfigNotifyService configNotifyService;
    @Autowired
    private MsxjRepayAccountService msxjRepayAccountService;
    @Autowired
    private InterfaceService interfaceService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Override
    public String getCreditChannel() {
        return SystemConstant.MSXJ_ROUTENAME;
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

            // 若还款状态为成功或失败，则发送还款结果通知
            if (RepayOrderStatusEnum.REPAY_SUCCESS.name().equals(repayOrder.getStatus()) ||
                    RepayOrderStatusEnum.REPAY_FAIL.name().equals(repayOrder.getStatus())) {
                // 获取渠道配置信息
                ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(repayOrder.getChannel());
                // 发送还款通知
                repayNotify(repayOrder, channelConfig);
            }
        }
    }


    /**
     * 处理还款通知的函数。
     *
     * @param repayOrder    包含还款订单信息的对象，包括还款序列号、用户ID等。
     * @param channelConfig 包含渠道配置信息的对象，用于获取还款通知配置和渠道基础配置。
     */
    private void repayNotify(RepayOrder repayOrder, ChannelConfig channelConfig) {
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
        // 获取还款结果通知的配置
        String repayResultNotify = channelConfig.getRepayConfig().getRepayResultNotify();
        // 获取渠道别名
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        InterfaceConfig interfaceConfig = interfaceService.loadInterfaceConfig(repayOrder.getChannel(), InterfaceTypeEnum.HTTP_OUT.name(), REPAY_RESULT_NOTIFY);
        String notify = configNotifyService.convertInner2Outer(interfaceConfig,repayOrder.getChannel(),JSON.toJSONString(repayQueryResponse));

        JSONObject jsonObject = JSON.parseObject(notify);

        // 构建查询还款计划的请求对象
        RepayPlanReq repayPlanReq = RepayPlanReq.builder()
                .orderNo(repayQueryResponse.getOrderNo())
                .build();

        // 调用还款计划服务，获取还款计划信息
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlanV2(repayPlanReq);

        if(StageOrderStatus.PAY_OFF.name().equals(orderInfoResp.getLendStatus())){
            JSONPath.set(jsonObject, "$.data.loanClearFlag", 1);
        }else{
            JSONPath.set(jsonObject, "$.data.loanClearFlag", 0);
        }
        UserApply userApply = userApplyWrapMapper.getUserApplyPass(repayOrder.getUid(), repayOrder.getChannel());
        JSONPath.set(jsonObject, "$.data.applyNo", userApply.getSerial());

        // 发起还款结果的通知
       configNotifyService.egressPost(repayOrder.getChannel(), egressAlias, REPAY_RESULT_NOTIFY, repayResultNotify,
               jsonObject.toJSONString(), Maps.newHashMap(), null, false);

        if (repayQueryResponse.getSuccessAmount() > 0) {
            String repayType = "002";
            if (RepayModeEnum.PAYOFF.name().equals(repayOrder.getRepayType())) {
                repayType = "003";
            }
            String cardNo = null;
            if (StringUtils.isNotBlank(repayOrder.getExtInfo())) {
                List<String> cardNos = (List<String>) JSONPath.read(repayOrder.getExtInfo(),"$..cardNo");
                if(CollectionUtils.isNotEmpty(cardNos)){
                    cardNo = cardNos.get(0);
                }
            }

            MsxjRepayAccountResponse repayAccountResponse = msxjRepayAccountService.repayAccount(repayQueryResponse, repayType, cardNo, "001");
            // 发起还款入账通知
            configNotifyService.egressPost(repayOrder.getChannel(), egressAlias, REPAY_ACCOUNT_NOTIFY, repayResultNotify,
                    JSON.toJSONString(repayAccountResponse), Maps.newHashMap(), null, true);
        }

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
