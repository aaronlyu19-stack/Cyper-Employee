package cn.caijiajia.channelcore.difference.aqy.conver.card;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.aqy.conver.AqyGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.card.AqyQueryBankRequest;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.card.AqyQueryBankResponse;
import cn.caijiajia.channelcore.difference.aqy.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryBankRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryBankResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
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
 * 查询银行参数转换
 * </pre>
 */
@HttpHandlerConvertor(routeName = SystemConstant.AQY_ROUTENAME, routeKey = "queryBank")
public class AqyQueryBankConvertor extends AqyGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        AqyQueryBankRequest aqyQueryBankRequest = JSON.parseObject(requestBody, AqyQueryBankRequest.class);
        ValidateUtil.validate(aqyQueryBankRequest);
        return QueryBankRequest.builder()
                .userId(aqyQueryBankRequest.getUserId())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof QueryBankResponse, () -> new ParamConvertException("QueryBankResponse Illegal"));
        QueryBankResponse defaultResponseBody = (QueryBankResponse) obj;

        List<AqyQueryBankResponse.Bank> bankList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(defaultResponseBody.getBankList())) {
            defaultResponseBody.getBankList().forEach(bankResponse -> {
                bankList.add(AqyQueryBankResponse.Bank.builder()
                        .bankNo(bankResponse.getBankNo())
                        .bankName(bankResponse.getBankName())
                        .build());
            });
        }
        return AqyQueryBankResponse.aqyQueryBankResponseBuilder()
                .result(RespChannelCoreCode.STATUS_S.getCode())
                .bankList(bankList).build();
    }
}
