package cn.caijiajia.channelcore.difference.yqg.service.access;

import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgResponseEnum;
import cn.caijiajia.channelcore.difference.yqg.constants.access.AccessRejectReason;
import cn.caijiajia.channelcore.difference.yqg.constants.access.AccessStatus;
import cn.caijiajia.channelcore.difference.yqg.entity.YqgResponse;
import cn.caijiajia.channelcore.difference.yqg.entity.access.YqgAccessResponse;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.service.consts.StrategyRefused;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 洋钱罐用户准入
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class YqgAccessConvertServiceImpl implements IConvertService {

    @Override
    public String scene() {
        return YqgMethods.ACCESS.getRouteKey();
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        // 撞库成功
        if (RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
            return YqgAccessResponse.builder().canLoan(AccessStatus.ALLOW.getCode()).build();
        }
        // 流程异常
        String reasonCode = responseBody.getReasonCode();
        if (ChannelBusinessErrorEnum.ACCESS_ERROR.getCode().equals(reasonCode)) {
            // 系统异常
            return YqgResponse.builder()
                    .code(YqgResponseEnum.SYSTEM_ERROR.getCode())
                    .message(reasonCode)
                    .build();
        }
        // 撞库拒绝
        String reasonMsg = responseBody.getReasonMsg();
        StrategyRefused strategyRefused = StrategyRefused.valueFrom(reasonMsg);
        AccessRejectReason accessRejectReason = AccessRejectReason.valueFrom(strategyRefused.name());
        return YqgAccessResponse.builder().canLoan(AccessStatus.REJECT.getCode()).rejectReason(accessRejectReason.getCode()).build();
    }

    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
    }
}
