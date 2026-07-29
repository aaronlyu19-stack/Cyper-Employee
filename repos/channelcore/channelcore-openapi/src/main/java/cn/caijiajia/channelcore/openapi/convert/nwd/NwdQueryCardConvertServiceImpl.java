package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.constants.enums.CardTypeEnum;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


/**
 * <pre>
 * 你我贷绑卡信息查询
 * </pre>
 */
@Service
public class NwdQueryCardConvertServiceImpl implements IConvertService {

    @Autowired
    private ParamHandleService paramHandleService;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public String scene() {
        return RouteKey.QUERY_CARD;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        QueryCardRequest queryCardRequest = (QueryCardRequest) requestBody;
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);

        String applyNo = JSONPath.read(req.toString(),"$.data.orderId",String.class);
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(applyNo,channel);
        PreconditionUtil.checkArgument(userApply != null, () -> new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST));

        queryCardRequest.setUserId(userApply.getCuid());
        queryCardRequest.setBankCardType(CardTypeEnum.DEBIT.name());
        return queryCardRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        QueryCardResponse queryCardResponse = (QueryCardResponse) responseBody;
        List<QueryCardResponse.CardResponse> bankCardList = queryCardResponse.getBankCardList();
        if(CollectionUtils.isNotEmpty(bankCardList)){
            //过滤出payment的绑卡记录返回,payment的绑卡记录有bankCode
            bankCardList = bankCardList.stream().filter(c -> CommonConsts.PAYMENT_BIND_CARD.equals(c.getAssetBank())).collect(Collectors.toList());
            queryCardResponse.setBankCardList(bankCardList);
        }
        // 配置化参数转换
        resp = paramHandleService.responseConvert(queryCardResponse);
        return resp;
    }


    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }
}
