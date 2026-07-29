package cn.caijiajia.channelcore.openapi.convert.hello;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.config.vo.ConfigRespVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.openapi.constant.hello.HelloRepayType;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.Objects;
import java.util.function.Function;

/**
 * HELLO 还款试算
 */
@Service
public class HelloRepayTrialConvertServiceImpl implements IConvertService {

    @Autowired
    private ConfigsUtil configsUtil;
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private IRepayPlanService repayPlanService;

    @Override
    public String scene() {
        return RouteKey.REPAY_TRIAL;
    }

    /**
     * 将接收到的请求对象转换为RepayTrialRequest请求对象
     * 主要用于处理还款预览请求，根据不同的还款类型设置相应的期数
     *
     * @param req 原始请求对象，包含还款类型和期数等信息
     * @param requestBody 用于构建RepayTrialRequest的辅助对象，包含还款预览所需的配置信息
     * @return 返回填充了相应还款期数的RepayTrialRequest对象
     */
    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        // 将requestBody转换为具体的RepayTrialRequest对象
        RepayTrialRequest repayTrialRequest = (RepayTrialRequest) requestBody;

        // 根据第三方订单号查询我方系统的贷款订单信息
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(repayTrialRequest.getThirdOrderNo(), SystemConstant.HELLO_ROUTENAME);
        if(Objects.isNull(lendOrder) || !LendOrderStatusEnum.isLendSuc(lendOrder.getLoanStatus())){
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST);
        }

        // 构建查询还款计划的请求对象
        RepayPlanReq repayPlanReq = RepayPlanReq.builder()
                .orderNo(lendOrder.getOrderNo())
                .build();

        // 调用还款计划服务，获取还款计划信息
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlanV2(repayPlanReq);

        // 从原始请求对象中提取还款类型
        String repayType = JSONPath.read(req.toString(), "$.data.repayType", String.class);
        // 获取渠道配置信息，包含还款配置
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.HELLO_ROUTENAME);
        RepayConfig repayConfig = channelConfig.getRepayConfig();
        // 根据还款类型设置相应的还款期数
        if(HelloRepayType.PAY_OFF.getCode().equals(repayType)){
            if(StageOrderStatus.PAY_OFF.name().equals(orderInfoResp.getLendStatus())){
                throw new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN);
            }
            // 校验是否支持提前结清
            PreconditionUtil.checkArgument(0 == repayConfig.getCanPrepay(), () -> new ServiceException(ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT));
            // 设置全部期数
            repayTrialRequest.setPeriodNos("all");
        } else {
            String periods = JSONPath.read(req.toString(), "$.data.periods", String.class);
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(periods), () -> new ParamCheckException("periods必传"));
            String[] split = periods.split(",");
            PreconditionUtil.checkArgument(split.length > 0, () -> new ParamCheckException("periods必传"));
            Integer maxStage = Arrays.stream(split).map(Integer::valueOf).max(Comparator.comparing(Function.identity())).get();
            Integer minStage = Arrays.stream(split).map(Integer::valueOf).min(Comparator.comparing(Function.identity())).get();
            OrderPlanResp maxPlanResp = orderInfoResp.getPlans().stream().filter(orderPlanResp -> Objects.equals(orderPlanResp.getStageNo(), maxStage)).findFirst().orElse(null);
            PreconditionUtil.checkArgument(Objects.nonNull(maxPlanResp), () -> new ParamCheckException("periods非法"));

            if(StagePlanStatus.PAY_OFF.name().equals(maxPlanResp.getLendStatus())){
                throw new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN);
            }else {
                OrderPlanResp minPlanResp = orderInfoResp.getPlans().stream().filter(orderPlanResp -> Objects.equals(orderPlanResp.getStageNo(), minStage)).findFirst().orElse(null);
                PreconditionUtil.checkArgument(Objects.nonNull(minPlanResp), () -> new ParamCheckException("periods非法"));
                if(StagePlanStatus.PAY_OFF.name().equals(minPlanResp.getLendStatus())){
                    throw new ServiceException(ChannelBusinessErrorEnum.REPAY_LIST_ERROR.getCode(),"存在已结清订单");
                }
            }

            if(maxPlanResp.getRepaymentDate().after(new Date())){
                // 校验是否支持提前还款
                PreconditionUtil.checkArgument(BooleanUtils.isTrue(repayConfig.getEarlyRepay()), () -> new ServiceException(ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT));
            }
            // 设置具体的还款期数
            repayTrialRequest.setPeriodNos(periods);
        }
        // 返回填充了还款期数的RepayTrialRequest对象
        return repayTrialRequest;
    }

    /**
     * 将响应数据转换为DTO（数据传输对象）
     * 此方法旨在将后端服务的响应数据转换为适合前端服务消费的DTO
     * 在当前实现中，它简单地返回传入的响应数据，不做任何转换
     *
     * @param responseBody 响应体对象，包含本次响应的相关信息
     * @param resp 原始响应数据，需要被转换为DTO
     * @param request 请求对象，包含本次请求的相关信息
     * @return 返回经过转换的DTO，当前实现中直接返回原始响应数据
     */
    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        return resp;
    }

    /**
     * 将响应对象转换为DTO V2版本格式
     * 此方法旨在将从API响应返回的对象直接转换为DTO（数据传输对象）的V2版本格式
     * 它作为系统中数据传输对象转换逻辑的一个简单实现，主要用于不需要复杂转换逻辑的情况
     *
     * @param configRespVo 配置响应对象，此参数在当前方法中未使用，可能用于未来扩展或特定场景的转换
     * @param resp 响应对象，该对象将直接被作为转换结果返回，未进行任何转换处理
     * @param request 请求对象，表示当前的HTTP请求，此参数在当前方法中未使用，可能用于未来扩展或特定场景的转换
     * @return 返回直接从API响应来的对象，作为DTO V2版本格式
     */
    @Override
    public Object convertToDtoV2(ConfigRespVo configRespVo, Object resp, Request request) {
        return resp;
    }

    @Override
    public String channel() {
        return SystemConstant.HELLO_ROUTENAME;
    }
}
