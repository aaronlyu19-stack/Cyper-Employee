package cn.caijiajia.channelcore.difference.yqg.service.card;

import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgConstants;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.entity.card.YqgQueryBankResponse;
import cn.caijiajia.channelcore.difference.yqg.entity.card.YqgQueryBankResponse.BankCard;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryBankResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


/**
 * <pre>
 * 洋钱罐查询可用银行
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class YqgQueryBankConvertServiceImpl implements IConvertService {

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String scene() {
        return YqgMethods.QUERY_BANK.getRouteKey();
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        QueryBankResponse queryBankResponse = (QueryBankResponse) responseBody;
        final List<String> supportBankList;
        final JSONObject channelParam = configsUtil.getChannelParam(SystemConstant.YQG_ROUTENAME);
        if (channelParam.containsKey(YqgConstants.SUPPORT_BANK_LIST)) {
            supportBankList = channelParam.getJSONArray(YqgConstants.SUPPORT_BANK_LIST).toJavaList(String.class);
        } else {
            supportBankList = Lists.newArrayList();
        }

        YqgQueryBankResponse yqgQueryBankResponse = new YqgQueryBankResponse();
        if (CollectionUtils.isNotEmpty(queryBankResponse.getBankList())) {
            List<BankCard> bankList = Lists.newArrayList();
            final List<BankCard> bankCardList = queryBankResponse.getBankList()
                    .stream().filter(bank -> supportBankList.contains(bank.getBankNo()))
                    .map(bankResponse -> BankCard.builder()
                            .bankCode(bankResponse.getBankNo())
                            .bankName(bankResponse.getBankName())
                            .build())
                    .collect(Collectors.toList());
            bankList.addAll(bankCardList);
            yqgQueryBankResponse.setDepositBankCardList(bankList);
        }
        return yqgQueryBankResponse;
    }

    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
    }
}
