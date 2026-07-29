package cn.caijiajia.channelcore.difference.tckj.conver.card;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjQueryBankRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjQueryBankResponse;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjQueryBankResponse.Bank;
import cn.caijiajia.channelcore.difference.tckj.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryBankRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryBankResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;

import java.util.List;


/**
 * <pre>
 * 撞库请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "queryBank")
public class TckjQueryBankConvertor extends TckjGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        TckjQueryBankRequest tckjQueryBankRequest = JSON.parseObject(requestBody, TckjQueryBankRequest.class);
        ValidateUtil.validate(tckjQueryBankRequest);
        return QueryBankRequest.builder()
                .userId(tckjQueryBankRequest.getOpenId())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof QueryBankResponse, () -> new ParamConvertException("QueryBankResponse Illegal"));
        QueryBankResponse defaultResponseBody = (QueryBankResponse) obj;

        TckjQueryBankResponse queryBankResponse = new TckjQueryBankResponse();
        if (CollectionUtils.isNotEmpty(defaultResponseBody.getBankList())) {
            List<Bank> bankList = Lists.newArrayList();
            defaultResponseBody.getBankList().forEach(bankResponse -> {
                bankList.add(Bank.builder()
                        .bankCode(bankResponse.getBankNo())
                        .bankName(bankResponse.getBankName())
                        .build());
            });
            queryBankResponse.setBankList(bankList);
        }
        return queryBankResponse;
    }
}
