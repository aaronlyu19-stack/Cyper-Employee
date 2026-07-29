package cn.caijiajia.channelcore.openapi.convert.dxm.card;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmBankCode;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.convert.dxm.DxmBaseConvertService;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmQueryCardResponse;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;


/**
 * <pre>
 * 小赢快贷用户进件
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class DxmQueryCardConvertServiceImpl extends DxmBaseConvertService implements IConvertService {

    @Autowired
    private UserInfoWrapMapper userInfoWrapMapper;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private ICreditQueryService creditQueryService;

    @Override
    public String scene() {
        return RouteKey.QUERY_CARD;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        QueryCardRequest queryCardRequest = (QueryCardRequest) requestBody;
        final String channel = HttpReqContextLocal.getChannel();
        final boolean supportPreLendModel = configsUtil.commonInGray(CommonGraySwitch.SUPPORT_PRE_LEND_MODEL, channel, queryCardRequest.getUserId());
        if (supportPreLendModel) {
            final boolean credit = creditQueryService.isCredit(queryCardRequest.getUserId(), channel);
            if (!credit) {
                queryCardRequest.setQueryCardWithoutUid(Indicator.Y);
            }
        }
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        QueryCardResponse queryCardResponse = (QueryCardResponse) responseBody;

        if (CollectionUtils.isEmpty(queryCardResponse.getBankCardList())) {
            super.success(null);
        }
        List<DxmQueryCardResponse.BankcardInfo> bankcardInfoList = Lists.newArrayList();
        queryCardResponse.getBankCardList().stream()
                .filter(e -> CommonConsts.PAYMENT_BIND_CARD.equals(e.getAssetBank()))
                .collect(Collectors.toList())
                .forEach(e -> {
                    bankcardInfoList.add(DxmQueryCardResponse.BankcardInfo.builder()
                            .bankcard(e.getCardNo())
                            .bankName(e.getBankName())
                            .bankcode(DxmBankCode.codeFromInnerCode(e.getBankNo()))
                            .phone(e.getMobile())
                            .build());
                });

        // 预借款场景,兼容上次使用卡
        String hotBankcard = null;
        UserInfo userInfo = userInfoWrapMapper.queryByCuidAndChannel(queryCardResponse.getUserId(), SystemConstant.DXM_ROUTENAME);
        if (userInfo != null) {
            hotBankcard = userInfo.getDefaultLendCard();
        }
        if (StringUtils.isBlank(hotBankcard)) {
            hotBankcard = queryCardResponse.getBankCardList().stream().filter(it -> it.getIsDefaultCard() == 1).findFirst().map(QueryCardResponse.CardResponse::getCardNo).orElse(null);
        }
        // 兼容如果仍然没渠道默认卡,取更新时间最近的一张卡
        if (StringUtils.isBlank(hotBankcard)) {
            hotBankcard = queryCardResponse.getBankCardList().stream()
                    .filter(it -> it.getUpdatedAt() != null)
                    .max(Comparator.comparing(QueryCardResponse.CardResponse::getUpdatedAt))
                    .map(QueryCardResponse.CardResponse::getCardNo).orElse(null);
        }

        DxmQueryCardResponse dxmQueryCardResponse = DxmQueryCardResponse.builder()
                .hotBankcard(hotBankcard)
                .bankcardList(bankcardInfoList)
                .build();

        return super.success(dxmQueryCardResponse);
    }


    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        String errorMessage = throwable.getMessage();
        DxmResCode resCode = DxmResCode.WRONG_ERROR;
        if (throwable instanceof ParamCheckException) {
            resCode = DxmResCode.ARG_ERROR;
            errorMessage = StringUtils.replace(errorMessage, "必填！", "");
        }
        return super.error(resCode, errorMessage);
    }

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }
}
