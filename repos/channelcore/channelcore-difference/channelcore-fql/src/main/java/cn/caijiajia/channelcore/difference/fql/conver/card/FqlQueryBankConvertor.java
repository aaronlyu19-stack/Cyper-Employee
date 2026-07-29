package cn.caijiajia.channelcore.difference.fql.conver.card;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.fql.constants.card.FqlBankAbbrEnum;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlQueryBankRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlQueryBankResponse;
import cn.caijiajia.channelcore.difference.fql.exception.ParamConvertException;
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
import java.util.Optional;


/**
 * <pre>
 * 查询银行参数转换
 * </pre>
 */
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "queryBank")
public class FqlQueryBankConvertor extends FqlGroovyHttpConvertor {


    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        FqlQueryBankRequest fqlQueryBankRequest = JSON.parseObject(requestBody, FqlQueryBankRequest.class);
        ValidateUtil.validate(fqlQueryBankRequest);
        return QueryBankRequest.builder()
                .userId(fqlQueryBankRequest.getOpenId())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof QueryBankResponse, () -> new ParamConvertException("QueryBankResponse Illegal"));
        QueryBankResponse defaultResponseBody = (QueryBankResponse) obj;

        List<FqlQueryBankResponse.Bank> bankList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(defaultResponseBody.getBankList())) {
            defaultResponseBody.getBankList().forEach(bankResponse -> {
                String abbr = Optional.ofNullable(FqlBankAbbrEnum.resolve(bankResponse.getBankName()))
                        .map(FqlBankAbbrEnum::getAbbr).orElse(null);
                bankList.add(FqlQueryBankResponse.Bank.builder()
                        .abbr(abbr)
                        .bankName(bankResponse.getBankName())
                        .build());
            });
        }
        return FqlQueryBankResponse.builder().bankList(bankList).build();
    }
}
