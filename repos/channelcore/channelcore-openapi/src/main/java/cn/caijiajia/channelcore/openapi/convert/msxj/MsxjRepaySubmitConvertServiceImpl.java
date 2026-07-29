package cn.caijiajia.channelcore.openapi.convert.msxj;

import cn.caijiajia.channelcore.config.constants.RouteKey;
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
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.entity.msxj.MsxjRepaySubmitResponse;
import cn.caijiajia.channelcore.openapi.entity.msxj.MsxjResponse;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 快手还款提交转换
 * @author wuxiaoxing
 * @date 2023/6/14 14:58
 */
@Service
public class MsxjRepaySubmitConvertServiceImpl implements IConvertService {

    @Override
    public String channel() {
        return SystemConstant.MSXJ_ROUTENAME;
    }

    @Override
    public String scene() {
        return RouteKey.REPAY_SUBMIT;
    }

    @Resource
    private ILendBasicService lendBasicService;

    @Autowired
    private ConfigsUtil configsUtil;

    @Autowired
    private IRepayPlanService repayPlanService;

    /**
     * 将给定的对象转换为请求对象。
     * 此方法重写了父类方法，以实现特定的转换逻辑。
     *
     * @param req 入参对象，该方法中未使用，保留以符合接口约定。
     * @param requestBody 一个包含请求数据的对象，将被直接转换为请求。
     * @return 返回RestFulRequestBody对象，即转换后的请求对象。
     */
    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        RepaySubmitRequest repaySubmitRequest = (RepaySubmitRequest) requestBody;
        // 获取渠道配置信息，包含还款配置
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.MSXJ_ROUTENAME);
        RepayConfig repayConfig = channelConfig.getRepayConfig();
        String type = (String) JSONPath.read(req.toString(), "$.data.repayType");
        // 根据第三方订单号查询我方系统的贷款订单信息
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(repaySubmitRequest.getThirdOrderNo(), SystemConstant.MSXJ_ROUTENAME);

        // 构建查询还款计划的请求对象
        RepayPlanReq repayPlanReq = RepayPlanReq.builder()
                .orderNo(lendOrder.getOrderNo())
                .build();

        // 调用还款计划服务，获取还款计划信息
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlanV2(repayPlanReq);
        if("003".equals(type)){
            // 校验是否支持提前结清
            PreconditionUtil.checkArgument(0 == repayConfig.getCanPrepay(), () -> new ServiceException(ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT));
            List<OrderPlanResp> orderPlanResps = orderInfoResp.getPlans().stream().filter(orderPlanResp -> !StagePlanStatus.PAY_OFF.name().equals(orderPlanResp.getLendStatus())).collect(Collectors.toList());
            PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(orderPlanResps), () -> new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN));
            repaySubmitRequest.setPeriodNos("all");
        }else{
            Integer term = Integer.valueOf((String) JSONPath.read(req.toString(), "$.data.term"));
            OrderPlanResp planResp = orderInfoResp.getPlans().stream().filter(orderPlanResp -> Objects.equals(orderPlanResp.getStageNo(), term)).findFirst().orElse(null);
            PreconditionUtil.checkArgument(Objects.nonNull(planResp), () -> new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN));
            if(planResp.getRepaymentDate().after(new Date())){
                // 校验是否支持提前还款
                PreconditionUtil.checkArgument(BooleanUtils.isTrue(repayConfig.getEarlyRepay()), () -> new ServiceException(ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT));
            }
        }
        repaySubmitRequest.setExtInfo(JSON.toJSONString(repaySubmitRequest));
        return repaySubmitRequest;
    }

    /**
     * 将服务层返回的对象转换为DTO（数据传输对象）。
     * 本方法旨在提供一个自定义的转换逻辑，但在当前实现中，直接返回了原始响应对象。
     * 这种直接返回的做法适用于响应对象已经是预期DTO格式的情况，或者不需要额外的转换逻辑。
     *
     * @param responseBody 表示控制器返回的响应体，可能包含一些通用的响应信息。
     * @param resp 服务层返回的对象，需要转换为DTO以适应前端需求。
     * @param request 当前的请求对象，可能在转换过程中需要某些请求信息。
     * @return 转换后的DTO对象，直接返回原始响应对象。
     */
    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        return resp;
    }


    /**
     * 根据配置响应对象和响应数据，转换为DTO V2版本。
     * 此方法旨在处理特定的配置响应对象和响应数据的转换，以适应DTO的版本更新。
     * 在当前实现中，直接返回响应数据对象，表示无需转换或特定版本的DTO为空。
     *
     * @param configRespVo 配置响应对象，包含配置相关的响应信息。
     * @param resp 原始响应数据对象，需要根据配置转换为DTO V2版本。
     * @param request 请求对象，可能包含与转换相关的上下文信息（当前未使用）。
     * @return 转换后的DTO V2版本对象，如果不需要转换，则直接返回原始响应数据对象。
     */
    @Override
    public Object convertToDtoV2(ConfigRespVo configRespVo, Object resp, Request request) {
        return resp;
    }

    /**
     * 异常处理转换方法，用于将服务异常转换为对应的响应对象。
     * 此方法主要用于处理服务层抛出的特定异常，并根据异常类型生成特定的响应对象。
     *
     * @param configRespVo 包含异常信息和请求信息的响应体对象。
     * @param request 原始请求对象。
     * @return 根据异常类型生成的特定响应对象，如果异常不匹配则返回null。
     */
    @Override
    public Response exceptionConvertV2(ConfigRespVo configRespVo, Request request) {
        // 判断错误码是否为特定值
        if (ChannelBusinessErrorEnum.BIND_CARD_NEED_SIGN.getCode().equals(configRespVo.getExceptionResp().getCode())) {
            // 当错误码匹配时，构建并返回特定格式的响应对象
            return MsxjResponse.builder()
                    .data(MsxjRepaySubmitResponse.builder()
                            .result("1")
                            .sendMsg("Y")
                            .build())
                    .requestId((String) JSONPath.read(configRespVo.getReq().toString(),"$.requestId"))
                    .code("0")
                    .message("成功")
                    .build();
        }
        // 如果异常类型不匹配，返回null
        return null;
    }

}
