package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.openapi.entity.xykd.SigningCardData;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Optional;


/**
 * <pre>
 * 小赢卡贷绑卡
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service("xykdSignCardConvertServiceImpl")
public class SignCardConvertServiceImpl extends BaseConvertService implements IConvertService {

    @Resource
    private BindCardWrapMapper bindCardWrapMapper;

    @Override
    public String scene() {
        return RouteKey.SIGNING_CARD;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        SigningCardRequest signingCardRequest = (SigningCardRequest) request;
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
            throw new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_SIGN_ERR);
        }
        final String requestNo = signingCardRequest.getRequestNo();
        final String userId = signingCardRequest.getUserId();
        final BindCard bindCard = bindCardWrapMapper.getCardBySerial(ParameterThreadLocal.getRequestChannel(), userId, requestNo);
        final SigningCardData signingCardData = SigningCardData.builder()
                .bankCardId(Optional.ofNullable(bindCard).map(BindCard::getCardId).orElse(null))
                .build();
        return super.success(signingCardData);
    }


    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }
}
