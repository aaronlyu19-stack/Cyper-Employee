package cn.caijiajia.channelcore.difference.defaults.handle.repay;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderLabelWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderLabel;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.SettleAdvanceRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendLabelEnum;
import cn.caijiajia.channelcore.enums.LendLabelStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayCheckService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.repayfront.common.resp.RepaymentCheckResp;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 提前结清处理
 */
@RestFulHandler(name = "settleAdvance", describe = "【接口】提前结清处理")
public class SettleAdvanceHandlerService extends AbsRestFulHandlerService<SettleAdvanceRequest, DefaultResponseBody> {

    @Autowired
    private ILendBasicService lendBasicService;

    @Autowired
    private IRepayPlanService repayPlanService;

    @Autowired
    private IRepayCheckService repayCheckService;

    @Autowired
    private ConfigsUtil configsUtil;

    @Autowired
    private LendOrderLabelWrapMapper lendOrderLabelWrapMapper;

    /**
     * 校验预结算请求参数
     * <p>
     * 确保预结算请求的数据合法性与业务合规性，以防止无效或有害的数据进入系统
     *
     * @param settleAdvanceRequest 预结算请求对象，包含需要校验的参数
     * @throws BizException 如果参数校验失败，则抛出业务异常，说明参数不合法或业务处理出现错误
     */
    @Override
    public void verifyParameter(SettleAdvanceRequest settleAdvanceRequest) throws BizException {
    }

    /**
     * 处理提前结清请求
     * <p>
     * 此方法用于处理来自渠道的提前结清请求它首先验证贷款订单的存在性，
     * 然后检查该订单是否允许提前还款如果订单不存在或不允许提前还款，
     * 则抛出服务异常如果订单允许提前还款，则进行还款检查，
     * 并根据检查结果更新贷款订单标签最后返回处理结果
     *
     * @param settleAdvanceRequest 提前结清请求对象，包含序列号和渠道信息
     * @return DefaultResponseBody 处理结果，包括成功或失败信息
     * @throws ServiceException 当订单不存在或提前还款不被支持时抛出的服务异常
     */
    @Override
    public DefaultResponseBody handle(SettleAdvanceRequest settleAdvanceRequest) throws ServiceException {
        // 根据序列号和渠道查询贷款订单
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(settleAdvanceRequest.getSerial(), settleAdvanceRequest.getChannel());
        // 如果订单不存在，抛出服务异常
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }

        //检验传参cuid与订单cuid是否一致
        if(StringUtils.isNotBlank(settleAdvanceRequest.getCuid()) && !StringUtils.equals(settleAdvanceRequest.getCuid(),lendOrder.getCuid())){
            throw new ServiceException(ChannelBusinessErrorEnum.NOT_USER_ORDER.getCode(),
                    ChannelBusinessErrorEnum.NOT_USER_ORDER.getMsg());
        }

        //是否支持提前结清打标
        Boolean supportPreRepayLabel = configsUtil.fetchChannelConfigGray(lendOrder.getChannel()).getRepayConfig().getSupportPreRepayLabel();
        if (BooleanUtils.isNotTrue(supportPreRepayLabel)) {
            return DefaultResponseBody.failure(ChannelBusinessErrorEnum.REPAY_NOT_NOT_SUPPORT_SETTLE_ADVANCE);
        }

        // 构建还款计划请求对象
        RepayPlanReq repayPlanReq = RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).channel(lendOrder.getChannel()).build();
        // 调用还款计划服务获取订单信息响应
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlanV2(repayPlanReq);
        // 进行还款检查
        RepaymentCheckResp repaymentCheckResp = repayCheck(orderInfoResp,lendOrder.getChannel());
        // 如果还款检查失败或无响应，返回失败响应
        if (Objects.isNull(repaymentCheckResp) || BooleanUtils.isNotTrue(repaymentCheckResp.isResult())) {
            return DefaultResponseBody.failure(ChannelBusinessErrorEnum.REPAY_NOT_NOT_SUPPORT_SETTLE_ADVANCE);
        }

        // 更新或插入贷款订单标签
        insertOrUpdateLendOrderLabel(lendOrder);

        // 返回成功响应
        return DefaultResponseBody.success();
    }

    /**
     * 执行还款检查
     * <p>
     * 此方法用于根据借贷订单信息，调用还款计划服务获取还款计划，并进行还款检查
     * 它首先构建一个还款计划请求对象，然后用它来获取订单信息响应如果订单信息不存在，
     * 则抛出服务异常接着，它过滤出未还清的阶段，然后调用还款检查服务进行还款检查
     *
     * @param orderInfoResp 借贷订单
     * @return RepaymentCheckResp 还款检查响应对象，包含还款检查结果
     * @throws ServiceException 当订单不存在时抛出的服务异常
     */
    public RepaymentCheckResp repayCheck(OrderInfoResp orderInfoResp, String channel) {

        // 检查订单信息是否存在，如果不存在则抛出服务异常
        if (Objects.isNull(orderInfoResp)) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        // 过滤出未还清的阶段，并收集到列表中
        List<Integer> stages = orderInfoResp.getPlans().stream()
                .filter(plan -> !StagePlanStatus.PAY_OFF.name().equals(plan.getLendStatus()))
                .map(OrderPlanResp::getStageNo)
                .collect(Collectors.toList());

        // 无未结清分期则不调用repayfront，默认返回支持提前结清
        if(CollectionUtils.isEmpty(stages)){
            return RepaymentCheckResp.builder().result(true).build();
        }

        // 调用还款检查服务进行还款检查，并返回检查结果
        return repayCheckService.doRepayCheck(channel, orderInfoResp.getOrderNo(), stages, orderInfoResp);
    }

    /**
     * 插入或更新借贷订单标签
     * 当标签不存在时插入新标签，否则更新标签状态
     *
     * @param lendOrder 借贷订单对象，包含标签关联的订单信息
     */
    private void insertOrUpdateLendOrderLabel(LendOrder lendOrder) {
        // 查询是否存在特定标签的借贷订单标签记录
        LendOrderLabel lendOrderLabel = lendOrderLabelWrapMapper.queryBySerialAndChannelAndLabel(lendOrder.getSerial(), lendOrder.getChannel(), LendLabelEnum.SETTLE_ADVANCE.name());
        if (Objects.isNull(lendOrderLabel)) {
            // 如果标签记录不存在，则创建并插入新的标签记录
            lendOrderLabel = new LendOrderLabel();
            lendOrderLabel.setSerial(lendOrder.getSerial());
            lendOrderLabel.setChannel(lendOrder.getChannel());
            lendOrderLabel.setCuid(lendOrder.getCuid());
            lendOrderLabel.setUid(lendOrder.getUid());
            lendOrderLabel.setOrderNo(lendOrder.getOrderNo());
            lendOrderLabel.setLabel(LendLabelEnum.SETTLE_ADVANCE.name());
            lendOrderLabel.setStatus(LendLabelStatusEnum.EFFECTIVE.name());
            lendOrderLabel.setMsg(LendLabelEnum.SETTLE_ADVANCE.getDesc());
            lendOrderLabelWrapMapper.insertSelective(lendOrderLabel);
        } else {
            // 如果标签记录已存在，则更新标签状态为有效和描述信息
            lendOrderLabelWrapMapper.updateStatusById(lendOrderLabel.getId(), LendLabelStatusEnum.EFFECTIVE.name(), LendLabelEnum.SETTLE_ADVANCE.getDesc());
        }
    }

    /**
     * 将请求对象转换为业务对象
     * 此方法旨在根据请求内容构建一个业务对象，以便后续处理
     * 当前实现尚未完成，需要根据具体业务需求进行实现
     *
     * @param request 请求对象，包含客户端请求的所有数据
     * @return 返回转换后的业务对象，当前实现返回null
     */
    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    /**
     * 将给定的对象转换为DTO（数据传输对象）形式的响应
     * 此方法旨在为转换操作提供一个清晰的接口，具体的转换逻辑取决于实现类
     *
     * @param o 待转换的对象，可以是任何类型的对象，具体类型由实现类决定
     * @return 返回一个包含转换后DTO的Response对象，如果没有转换或转换失败，则返回null
     */
    @Override
    public Response convertToDto(Object o) {
        return null;
    }
}
