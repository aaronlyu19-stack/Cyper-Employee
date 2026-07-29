package cn.caijiajia.channelcore.openapi.service.nwd;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.lend.LendQueryV2HandlerService;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepayPlanHandlerService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdLoanStatus;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdLendQueryResponse;
import cn.caijiajia.channelcore.openapi.service.lxj.RepayPlanNotifyService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendResultService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.config.constants.RouteKey.LEND_RESULT_NOTIFY;

/**
 * 你我贷借款结果处理
 */
@Slf4j
@Service
public class NwdLendResultServiceImpl implements ILendResultService {
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private LendQueryV2HandlerService lendQueryV2HandlerService;
    @Autowired
    private RepayPlanHandlerService repayPlanHandlerService;
    @Autowired
    private ConfigNotifyService configNotifyService;
    @Autowired
    private UserInfoWrapMapper userInfoWrapMapper;
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Autowired
    private RepayPlanNotifyService repayPlanNotifyService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.NWD_ROUTENAME;
    }

    /**
     * 处理借款结果的函数。
     *
     * @param request 借款结果的RabbitMQ请求对象，包含借款的详细信息。
     *
     * 该方法首先会将请求对象转换为JSON字符串并记录日志。
     * 然后调用借呗基础服务处理借款结果，如果处理结果为null，则记录警告日志并返回。
     * 如果处理结果不为null，则调用通知服务通知相关借款信息。
     */
    @Override
    public void dealLendResult(LendResultRabbitMqRequest request) {
        String logJsonStr = JSON.toJSONString(request);
        log.info( SystemConstant.NWD_ROUTENAME + "接收借款结果消息 : {}", logJsonStr);

        //调用公共借款结果处理逻辑
        LendOrder lendOrder = lendBasicService.dealLendResult(request);
        if (lendOrder == null) {
            log.warn("API用户在还呗APP借款或已经处理完毕的放款消息");
            return;
        }
        // 发送通知
        notify(lendOrder);
    }

    /**
     * 放款回调接口。该方法用于处理贷款订单的放款回调操作。当收到放款回调请求时，会首先检查贷款订单的状态，确保其处于创建或处理中状态。
     * 如果订单状态符合条件，则会通过相应的渠道配置，对放款结果进行通知。
     *
     * @param lendOrder 贷款订单对象，包含订单的各种信息如状态、渠道、用户ID等。
     */
    public void notify(LendOrder lendOrder) {
        // 获取渠道配置信息，用于后续的通知
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(lendOrder.getChannel());
        // 检查订单状态是否为创建或处理中，如果不是，则进行放款结果的通知流程
        if (!LendOrderStatusEnum.CREATED.name().equals(lendOrder.getLoanStatus()) &&
                !LendOrderStatusEnum.PROCESSING.name().equals(lendOrder.getLoanStatus())) {
            // 初始化和刷新请求上下文
            HttpReqContextLocal.creation();
            HttpReqContextLocal.get().refreshArgument("serviceDataOrder", lendOrder);

            // 处理并获取放款查询响应
            LendQueryResponse lendQueryResponse = lendQueryV2HandlerService.handle(LendQueryRequest.builder()
                    .thirdOrderNo(lendOrder.getSerial())
                    .userId(lendOrder.getCuid()).build());

            NwdLendQueryResponse nwdLendQueryResponse = new NwdLendQueryResponse();
            BeanUtils.copyProperties(lendQueryResponse,nwdLendQueryResponse);

            if (LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendOrder.getLoanStatus())) {
                nwdLendQueryResponse.setAnnualFeeRate(NumberUtil.multiply(lendQueryResponse.getAnnualFeeRate(),new BigDecimal(100)));
                List<LendOrder> lendOrders = lendOrderWrapMapper.queryLendSuccessOrdersByCuidAndChannel(lendOrder.getCuid(), lendOrder.getChannel());
                Integer loanStatus = NwdLoanStatus.FIRST_LOAN.getCode();
                if(CollectionUtils.isNotEmpty(lendOrders)){
                    List<LendOrder> lendSuccessOrders = lendOrders.stream().filter(e -> !e.getSerial().equals(lendOrder.getSerial())).collect(Collectors.toList());
                    if(CollectionUtils.isNotEmpty(lendSuccessOrders)){
                        loanStatus = NwdLoanStatus.OLD_LOAN.getCode();
                    }
                }
                nwdLendQueryResponse.setCType(String.valueOf(loanStatus));

                UserInfo userInfo = userInfoWrapMapper.queryByCuidAndChannel(lendOrder.getCuid(), lendOrder.getChannel());
                nwdLendQueryResponse.setName(userInfo.getName());

                RepayPlanResponse repayPlanResponse = repayPlanHandlerService.handle(RepayPlanRequest.builder()
                        .thirdOrderNo(lendOrder.getSerial())
                        .userId(lendOrder.getCuid())
                        .build());
                List<NwdLendQueryResponse.NwdPlanResponse> nwdRepayPlans = repayPlanResponse.getRepayPlans().stream().map(plan -> {
                    NwdLendQueryResponse.NwdPlanResponse nwdPlan = NwdLendQueryResponse.NwdPlanResponse.builder().build();
                    BeanUtils.copyProperties(plan, nwdPlan);
                    nwdPlan.setThirdOrderNo(repayPlanResponse.getThirdOrderNo());
                    return nwdPlan;
                }).collect(Collectors.toList());
                nwdLendQueryResponse.setRepayPlans(nwdRepayPlans);
            }
            
            // 提取渠道配置中的放款结果通知信息和别名
            String lendResultNotify = channelConfig.getLendConfig().getLendResultNotify();
            String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

            // 发送放款结果通知
            configNotifyService.egressPost(lendOrder.getChannel(), egressAlias, LEND_RESULT_NOTIFY, lendResultNotify,
                    JSON.toJSONString(nwdLendQueryResponse), Maps.newHashMap(), null, true);

            // 发送还款计划通知
            repayPlanNotifyService.repayPlanNotify(lendOrder.getOrderNo(), channelConfig);
        }
    }

    /**
     * 审核结果通知。
     * 当借书订单状态不为“创建中”或“处理中”时，发送通知。
     *
     * @param serial 借书单序列号，用于查询借书订单。
     * @param channel 借书渠道，用于查询借书订单。
     */
    @Override
    public void lendAuditResultNotify(String serial, String channel) {
        // 根据序列号和渠道查询借书订单。
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(serial, channel);

        // 如果订单状态不是“创建中”或“处理中”，则发送通知。
        if (!LendOrderStatusEnum.CREATED.name().equals(lendOrder.getLoanStatus()) &&
                !LendOrderStatusEnum.PROCESSING.name().equals(lendOrder.getLoanStatus())) {
            notify(lendOrder);
        }
    }


    /**
     * 处理借阅结果的接口方法。
     * <p>
     * 本方法旨在接收并处理借阅相关任务的结果。通过参数获取具体的处理参数，
     * 并根据这些参数执行相应的处理逻辑。由于方法体为空，具体的处理逻辑应在
     * 实现类中完成。该方法的目的是为了提供一个统一的入口，用于后续的扩展和实现。
     *
     * @param params 结果处理任务的参数对象，包含处理所需的所有信息。
     */
    @Override
    public void getAndDealLendResult(ResultHandleJobParams params) {
        // 具体的处理逻辑应在实现类中完成
    }


}
