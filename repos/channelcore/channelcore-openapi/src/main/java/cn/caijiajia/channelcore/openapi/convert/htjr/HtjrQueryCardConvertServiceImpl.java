package cn.caijiajia.channelcore.openapi.convert.htjr;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.config.vo.ConfigRespVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrCardStatus;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrQueryCardResponse;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * OPPO查询已绑卡
 * @author wuxiaoxing
 * @date 2023/6/14 14:58
 */
@Service
public class HtjrQueryCardConvertServiceImpl implements IConvertService {


    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;

    @Override
    public String channel() {
        return SystemConstant.HTJR_ROUTENAME;
    }

    @Override
    public String scene() {
        return RouteKey.QUERY_CARD;
    }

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
        QueryCardRequest queryCardRequest = (QueryCardRequest) requestBody;
        queryCardRequest.setDistinct(Boolean.FALSE);
        return queryCardRequest;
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
        QueryCardResponse queryCardResponse = (QueryCardResponse) responseBody;

        List<HtjrQueryCardResponse> htjrQueryCardResponseList = Lists.newArrayList();
        if(CollectionUtils.isNotEmpty(queryCardResponse.getBankCardList())){
            //按卡号分组
            Map<String, List<QueryCardResponse.CardResponse>> cardMap = queryCardResponse.getBankCardList().stream()
                    .collect(Collectors.groupingBy(QueryCardResponse.CardResponse::getCardNo));
            List<String> cardNoList = new ArrayList<>(cardMap.keySet());
            Map<String, BindCard> latestBindCardMap = getLatestBindCardMap(queryCardResponse.getUserId(), cardNoList);
            //取更新时间最大绑卡记录
            cardMap.forEach((cardNo,cardList)->{
                QueryCardResponse.CardResponse cardResponse = cardList.stream()
                        .max(Comparator.comparing(QueryCardResponse.CardResponse::getUpdatedAt))
                        .get();
                HtjrQueryCardResponse htjrQueryCardResponse = new HtjrQueryCardResponse()
                        .setBankCardId(getBindCardSerial(latestBindCardMap, cardResponse))
                        .setBankCardNo(cardResponse.getCardNo())
                        .setBankName(cardResponse.getBankName())
                        .setAbbreviation(cardResponse.getBankNo())
                        .setStatus(HtjrCardStatus.NORMAL.name());
                htjrQueryCardResponseList.add(htjrQueryCardResponse);
            });
        }
        JSONPath.set(resp, "$.data", htjrQueryCardResponseList);
        return resp;
    }

    /**
     * 根据用户ID和银行卡号列表获取最新的绑卡记录。
     *
     * @param userId     用户ID
     * @param cardNoList 银行卡号列表
     * @return 最新绑卡记录的映射关系，键为银行卡号，值为最新的绑卡记录。
     */
    private Map<String, BindCard> getLatestBindCardMap(String userId, List<String> cardNoList) {
        if (CollectionUtils.isEmpty(cardNoList)) {
            return Collections.emptyMap();
        }
        List<BindCard> bindCardList = bindCardWrapMapper.queryListByCuidAndChannelAndCardNos(
                userId,
                SystemConstant.HTJR_ROUTENAME,
                cardNoList
        );
        return bindCardList.stream()
                .filter(bindCard -> StringUtils.isNotBlank(bindCard.getBankCardNo()))
                .collect(Collectors.groupingBy(BindCard::getBankCardNo))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .max(Comparator.comparing(BindCard::getId))
                                .orElse(new BindCard())
                ));
    }

    private String getBindCardSerial(Map<String, BindCard> latestBindCardMap,
                                     QueryCardResponse.CardResponse cardResponse) {
        String serial = cardResponse.getSerial();
        if (!configsUtil.getChannelCoreSwitch(SystemConstant.HTJR_ROUTENAME, SwitchEnum.BIND_CARD_USE_LATEST_SERIAL)) {
            return serial;
        }
        String cardNo = cardResponse.getCardNo();
        // 绑卡使用最新流水号
        String latestSerial = Optional.ofNullable(latestBindCardMap).map(map -> map.get(cardNo)).map(BindCard::getSerial).orElse(null);
        return StringUtils.isNotBlank(latestSerial) ? latestSerial : serial;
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
        return null;
    }

    /**
     * 异常处理转换方法，用于将服务异常转换为对应的响应对象。
     * 此方法主要用于处理服务层抛出的特定异常，并根据异常类型生成特定的响应对象。
     *
     * @param throwable 包含异常信息和请求信息的响应体对象。
     * @param request 原始请求对象。
     * @return 根据异常类型生成的特定响应对象，如果异常不匹配则返回null。
     */
    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        return null;
    }
}
