package cn.caijiajia.channelcore.difference.tcfq.conver.card;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.tcfq.conver.TcfqGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.card.TcfqQueryBankRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.card.TcfqQueryBankResponse;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.card.TcfqQueryBankResponse.Bank;
import cn.caijiajia.channelcore.difference.tcfq.exception.ParamConvertException;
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
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "queryBank")
public class TcfqQueryBankConvertor extends TcfqGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        TcfqQueryBankRequest tcfqQueryBankRequest = JSON.parseObject(requestBody, TcfqQueryBankRequest.class);
        ValidateUtil.validate(tcfqQueryBankRequest);
        return QueryBankRequest.builder()
                .userId(tcfqQueryBankRequest.getUserId())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof QueryBankResponse, () -> new ParamConvertException("QueryBankResponse Illegal"));
        QueryBankResponse defaultResponseBody = (QueryBankResponse) obj;

        List<Bank> bankList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(defaultResponseBody.getBankList())) {
            defaultResponseBody.getBankList().forEach(bankResponse -> {
                bankList.add(Bank.builder()
                        .bankNo(bankResponse.getBankNo())
                        .bankName(bankResponse.getBankName())
                        .build());
            });
        }
        return TcfqQueryBankResponse.tcfqQueryBankResponseBuilder()
                .result(RespChannelCoreCode.STATUS_S.getCode())
                .bankList(bankList).build();
    }
}
