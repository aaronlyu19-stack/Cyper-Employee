package cn.caijiajia.channelcoreapi.service.loan;

import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayPlanQueryResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayQueryResp;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.equity.EquityOrderInfoBO;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayPlanQueryBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQueryResultBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.loan.ILoanDelegator;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.repay.RepayResultService;
import cn.caijiajia.channelcoreapi.service.equity.EquityService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.RespUtil;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款计划查询
 *
 * @author: wuqingwu
 * @create: 2025/02/12 15:43
 */
@Service("apiRepayPlanQueryService")
public class RepayPlanQueryService {


    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private UserService userService;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    protected ChannelConfigService channelConfigService;
    @Autowired
    private RepayResultService repayResultService;

    @Autowired
    private EquityService equityService;

    /**
     * 还款计划查询
     *
     * @param repayPlanQueryBO 还款计划查询请求
     * @return 还款计划列表
     */
    public RepayPlanQueryResp repayPlanQuery(RepayPlanQueryBO repayPlanQueryBO) {
        //查询订单
        List<StageOrderBO> stageOrderBos = stageOrderListQuery(repayPlanQueryBO);
        if (CollectionUtils.isEmpty(stageOrderBos)) {
            return RespUtil.createResp(ResponseEnum.REPAY_PLAN_NOT_EXIST, new RepayPlanQueryResp());
        }
        //响应映射
        List<RepayPlanQueryResp.LoanInfo> loanInfos = RepayMapping.INSTANCE.convertRepayPlanLoanInfoList(stageOrderBos);
        // loanInfos 增强权益信息
        loanInfos.forEach(this::enhanceEquityOrderInfo);
        String channel = repayPlanQueryBO.getChannel();
        RepayConfig repayConfig = channelConfigService.getRepayConfig(channel);
        if (repayConfig != null) {
            loanInfos.forEach(item -> item.setCanPrepay(Indicator.isTrue(repayConfig.getCanPrepay()))
                    .setCanAdvanceRepay(Indicator.isTrue(repayConfig.getSupportRepayAdvance())));
        }
        RepayPlanQueryResp repayPlanQueryResp = new RepayPlanQueryResp().setLoanList(loanInfos);
        String channelRepaySerial = repayPlanQueryBO.getChannelRepaySerial();
        String repayNotifySerial = repayPlanQueryBO.getRepayNotifySerial();
        if (StringUtils.isNotBlank(channelRepaySerial) || StringUtils.isNotBlank(repayNotifySerial)) {
            repayPlanQueryResp.setRepayQueryResp(getRepayQueryResp(channel, channelRepaySerial, repayNotifySerial));
        }
        return RespUtil.createSuccessResp(repayPlanQueryResp);
    }

    private void enhanceEquityOrderInfo(RepayPlanQueryResp.LoanInfo loanInfo) {
        if (StringUtils.isNotBlank(loanInfo.getEquityOrderNo())) {
            EquityOrderInfoBO equityOrderInfoBO = equityService.getEquityOrderInfo(loanInfo.getEquityOrderNo());
            loanInfo.setEquityOrderInfo(equityOrderInfoBO);
        }
    }


    /**
     * 查询订单列表
     *
     * @param repayPlanQueryBO 还款计划查询
     * @return 订单列表
     */
    public List<StageOrderBO> stageOrderListQuery(RepayPlanQueryBO repayPlanQueryBO) {
        //如果外部订单号不为空
        if (StringUtils.isNotBlank(repayPlanQueryBO.getChannelLoanId())) {
            StageOrderBO stageOrderBO = queryByChannelLoanId(repayPlanQueryBO.getChannel(), repayPlanQueryBO.getChannelLoanId());
            return stageOrderBO == null ? null : Lists.newArrayList(stageOrderBO);
        }
        //根据cuid或授信流水号获取数禾uid。
        String uid = userService.getUidOrThrow(repayPlanQueryBO.getChannel(), repayPlanQueryBO.getCuid(), repayPlanQueryBO.getChannelCreditSerial());
        ILoanDelegator loanDelegator = delegatorFactory.getDelegator(ILoanDelegator.class);
        return loanDelegator.getOrdersInfo(uid, null, StringUtils.isNotBlank(repayPlanQueryBO.getOrderStatus()) ?
                Lists.newArrayList(repayPlanQueryBO.getOrderStatus()) : null, Boolean.TRUE);

    }

    /**
     * 根据uid和订单号查询订单明细
     *
     * @param uid     用户标识
     * @param orderNo 订单号
     * @param stages  期次列表，
     * @return 订单对象
     */
    public StageOrderBO stageOrderQuery(String uid, String orderNo, List<Integer> stages) {
        ILoanDelegator loanDelegator = delegatorFactory.getDelegator(ILoanDelegator.class);
        List<StageOrderBO> stageOrderBos = loanDelegator.getOrdersInfo(uid, Lists.newArrayList(orderNo), null, Boolean.TRUE);
        if (CollectionUtils.isEmpty(stageOrderBos)) {
            return null;
        }
        StageOrderBO stageOrderBO = stageOrderBos.get(0);
        if (StringUtils.isBlank(stageOrderBO.getChannelLoanId())) {
            List<String> orderNoList = Lists.newArrayList(orderNo);
            List<LendRecord> lendRecordList = lendRecordService.queryByOrderNos(stageOrderBO.getChannel(), orderNoList);
            lendRecordList.stream().findFirst().ifPresent(item -> stageOrderBO.setChannelLoanId(item.getChannelLoanId()));
        }
        if (CollectionUtils.isEmpty(stages)) {
            return stageOrderBO;
        }
        stageOrderBO.setStagePlanBos(stageOrderBO.getStagePlanBos().stream().filter(item -> stages.contains(item.getStageNo())).collect(Collectors.toList()));
        return stageOrderBO;
    }


    /**
     * 根据渠道订单号查询订单明细
     *
     * @param channel       渠道
     * @param channelLoanId 渠道订单号
     * @return 订单对象
     */
    public StageOrderBO queryByChannelLoanId(String channel, String channelLoanId) {
        //查询数据库，获取数禾订单号及uid信息。
        LendRecord lendRecordBO = lendRecordService.queryByChannelLoanIdAndChannel(channelLoanId, channel);
        if (lendRecordBO == null) {
            return null;
        }
        ILoanDelegator loanDelegator = delegatorFactory.getDelegator(ILoanDelegator.class);
        List<StageOrderBO> stageOrderBos = loanDelegator.getOrdersInfo(lendRecordBO.getUid(), Lists.newArrayList(lendRecordBO.getOrderNo()), null, Boolean.TRUE);
        if (CollectionUtils.isEmpty(stageOrderBos)) {
            return null;
        }
        return stageOrderBos.get(0).setChannelLoanId(channelLoanId)
                .setChannelLendSerial(lendRecordBO.getChannelLendSerial())
                .setLendAmount(lendRecordBO.getAmount())
                .setChannelEquityOrderNo(lendRecordBO.getChannelEquityOrderNo())
                .setEquityOrderNo(lendRecordBO.getEquityOrderNo());
    }

    /**
     * 根据渠道还款流水号查询还款结果
     *
     * @param channel            渠道
     * @param channelRepaySerial 渠道还款流水号
     * @param repayNotifySerial  还款结果通知流水号
     * @return 还款结果
     */
    private RepayQueryResp getRepayQueryResp(String channel, String channelRepaySerial, String repayNotifySerial) {
        RepayQueryResultBO repayQueryResultBO = null;
        if (StringUtils.isNotBlank(channelRepaySerial)) {
            repayQueryResultBO = repayResultService.repayResultQuery(channel, channelRepaySerial);
        }
        if (repayQueryResultBO == null && StringUtils.isNotBlank(repayNotifySerial)) {
            // 渠道流水号查询不到，尝试通过通知流水号查询
            repayQueryResultBO = repayResultService.repayResultQueryByRepayNotifySerial(channel, repayNotifySerial);
        }
        if (repayQueryResultBO == null) {
            return RespUtil.createResp(ResponseEnum.REPAY_RECORD_NOT_EXIST, new RepayQueryResp());
        }
        return RespUtil.createSuccessResp(RepayMapping.INSTANCE.convertRepayQueryResp(repayQueryResultBO, channelRepaySerial));
    }
}
