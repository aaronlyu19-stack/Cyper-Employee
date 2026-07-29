package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryBankRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryBankResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdConstants;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdQueryBankResponse;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdQueryBankResponse.Bank;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * <pre>
 * 你我贷用户支持银行查询
 * </pre>
 */
@Service("nwdQueryBankConvertServiceImpl")
public class NwdQueryBankConvertServiceImpl extends NwdBaseConvertService<NwdQueryBankResponse> implements IConvertService {

    @Autowired
    private ConfigsUtil configsUtil;

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public String scene() {
        return RouteKey.QUERY_BANK;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        QueryBankRequest queryBankRequest = (QueryBankRequest)requestBody;

        String orderId = JSONPath.read(req.toString(), NwdConstants.QUERY_BANK_REQUEST_ORDERID,String.class);
        PreconditionUtil.checkArgument(StringUtils.isNotEmpty(orderId), () -> new ParamCheckException("合作方进件ID不能为空"));

        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(orderId, channel);
        PreconditionUtil.checkArgument(Objects.nonNull(ua) && StringUtils.isNotEmpty(ua.getCuid()), () -> new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST));
        queryBankRequest.setUserId(ua.getCuid());

        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        QueryBankResponse queryBankResponse = (QueryBankResponse) responseBody;
        final JSONObject channelParam = configsUtil.getChannelParam(channel());
        final JSONObject bankCodeConvertMap = channelParam.getJSONObject(NwdConstants.CONFIG_BANK_MAP);
        NwdQueryBankResponse nwdQueryBankResponse = new NwdQueryBankResponse();
        if (bankCodeConvertMap == null || bankCodeConvertMap.isEmpty()) {
            return super.success(nwdQueryBankResponse);
        }
        if (CollectionUtils.isNotEmpty(queryBankResponse.getBankList())) {
            List<Bank> bankList = Lists.newArrayList();
            final List<Bank> bankCardList = queryBankResponse.getBankList()
                    .stream().filter(bank -> bankCodeConvertMap.containsKey(bank.getBankNo()))
                    .map(bank -> {
                        final JSONObject bankResponse = bankCodeConvertMap.getJSONObject(bank.getBankNo());
                        return Bank.builder()
                                .code(bankResponse.getInteger(NwdConstants.CONFIG_BANK_CODE))
                                .name(bankResponse.getString(NwdConstants.CONFIG_BANK_NAME))
                                .build();
                    })
                    .collect(Collectors.toList());
            bankList.addAll(bankCardList);
            nwdQueryBankResponse.setBanks(bankList);
        }
        return super.success(nwdQueryBankResponse);
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }
}
