package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.entity.xykd.BindCardData;
import org.springframework.stereotype.Service;


/**
 * <pre>
 * 小赢卡贷绑卡
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service("xykdBindCardConvertServiceImpl")
public class BindCardConvertServiceImpl extends BaseConvertService implements IConvertService {

    @Override
    public String scene() {
        return RouteKey.BIND_CARD;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        BindCardResponse bindCardResponse = (BindCardResponse) responseBody;

        if (RespChannelCoreCode.isSuccess(bindCardResponse.getResult())) {
            BindCardData bindCardData = BindCardData.builder()
                    .bindCardNo(bindCardResponse.getSeqNo())
                    .needAdvance(true)
                    .build();
            return super.success(bindCardData);
        }
        String reasonCode = bindCardResponse.getReasonCode();
        // 系统异常
        if (ChannelBusinessErrorEnum.BIND_CARD_SYSTEM_ERROR.getCode().equals(reasonCode)) {
            throw new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_SYSTEM_ERROR);
        }
        // 验卡失败
        if (ChannelBusinessErrorEnum.CARD_VALID_ERROR.getCode().equals(reasonCode)) {
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_VALID_ERROR);
        }
        throw new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_ERROR);
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            final String errorCode = ex.getErrorCode();
            final String errorMessage = ex.getErrorMessage();
            if (ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode().equals(errorCode)) {
                BindCardData bindCardData = BindCardData.builder()
                        .needAdvance(false)
                        .build();
                return super.success(bindCardData);
            }
            return super.bizError(errorMessage);
        }
        return null;
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }

}
