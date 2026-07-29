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
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款试算转换
 *
 * @author wuxiaoxing
 * @date 2023/6/14 14:58
 */
@Service
public class MsxjRepayTrialConvertServiceImpl implements IConvertService {
    @Override
    public String channel() {
        return SystemConstant.MSXJ_ROUTENAME;
    }

    @Resource
    private ILendBasicService lendBasicService;

    @Autowired
    private ConfigsUtil configsUtil;

    @Autowired
    private IRepayPlanService repayPlanService;

    @Override
    public String scene() {
        return RouteKey.REPAY_TRIAL;
    }

    /**
     * 将内部请求转换为外部系统请求。
     * 此方法主要用于将我方系统的请求对象转换为调用第三方API所需的请求格式。
     *
     * @param req         内部请求对象，包含业务数据。
     * @param requestBody 请求体，特定于RESTful API的请求数据封装。
     * @return Request             转换后的第三方API请求对象。
     */
    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        // 将请求体转换为特定类型的请求对象
        RepayTrialRequest repayTrialRequest = (RepayTrialRequest) requestBody;

        // 从内部请求中提取业务类型
        String type = (String) JSONPath.read(req.toString(), "$.data.type");

        // 根据第三方订单号查询我方系统的贷款订单信息
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(repayTrialRequest.getThirdOrderNo(), SystemConstant.MSXJ_ROUTENAME);

        // 构建查询还款计划的请求对象
        RepayPlanReq repayPlanReq = RepayPlanReq.builder()
                .orderNo(lendOrder.getOrderNo())
                .build();

        // 调用还款计划服务，获取还款计划信息
        OrderInfoResp repayPlanV2 = repayPlanService.getRepayPlanV2(repayPlanReq);

        // 获取渠道配置信息，包含还款配置
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.MSXJ_ROUTENAME);
        RepayConfig repayConfig = channelConfig.getRepayConfig();

        // 根据业务类型确定还款阶段列表
        List<Integer> stageList = Lists.newArrayList();
        if ("002".equals(type)) {
            // 校验是否支持提前还款
            PreconditionUtil.checkArgument(BooleanUtils.isTrue(repayConfig.getEarlyRepay()), () -> new ServiceException(ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT));

            // 筛选出未还清的还款阶段中的最小阶段号
            int stage = repayPlanV2.getPlans().stream()
                    .filter(planResp -> !StagePlanStatus.PAY_OFF.name().equals(planResp.getLendStatus()))
                    .mapToInt(OrderPlanResp::getStageNo)
                    .min().orElse(0);

            // 如果存在未还清阶段，添加到列表中
            if (stage > 0) {
                stageList.add(stage);
            }

        } else {
            // 校验是否支持提前结清
            PreconditionUtil.checkArgument(0 == repayConfig.getCanPrepay(), () -> new ServiceException(ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT));

            // 筛选出未还清的还款阶段
            stageList = repayPlanV2.getPlans().stream()
                    .filter(planResp -> !StagePlanStatus.PAY_OFF.name().equals(planResp.getLendStatus()))
                    .map(OrderPlanResp::getStageNo).collect(Collectors.toList());
        }

        // 确保存在可还款阶段
        PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(stageList), () -> new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN));

        // 将可还款阶段号列表转换为字符串，用于请求参数
        repayTrialRequest.setPeriodNos("all");

        // 返回转换后的请求对象
        return repayTrialRequest;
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
}
