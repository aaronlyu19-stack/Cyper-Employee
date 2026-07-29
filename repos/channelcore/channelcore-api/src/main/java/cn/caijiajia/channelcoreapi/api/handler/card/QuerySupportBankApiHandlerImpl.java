package cn.caijiajia.channelcoreapi.api.handler.card;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.QuerySupportBankReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.QuerySupportBankResp;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.domain.card.SupportBankBO;
import cn.caijiajia.channelcoreapi.service.card.QueryCardService;
import cn.caijiajia.channelcoreapi.util.RespUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 支持的银行卡列表查询
 *
 * @author 黄士民
 * @date 2025/2/11 17:31
 */
@Component
public class QuerySupportBankApiHandlerImpl implements IApiHandler<QuerySupportBankReq, QuerySupportBankResp> {

    @Autowired
    private QueryCardService queryCardService;


    @Override
    public String method() {
        return Method.BANK_QUERY.getMethod();
    }

    @Override
    public QuerySupportBankResp handle(QuerySupportBankReq querySupportBankReq) {
        // 调用payment获取银行列表，没有资方会默认返回17家银行
        List<SupportBankBO> bankBOList = queryCardService.querySupportBankList(querySupportBankReq.getChannel(), querySupportBankReq.getCuid(), querySupportBankReq.getChannelCreditSerial());
        final QuerySupportBankResp querySupportBankResp = new QuerySupportBankResp()
                .setBankList(bankBOList)
                .setChannel(querySupportBankReq.getChannel())
                .setCuid(querySupportBankReq.getCuid());
        return RespUtil.createSuccessResp(querySupportBankResp);
    }

    @Override
    public Class<QuerySupportBankReq> requestClass() {
        return QuerySupportBankReq.class;
    }
}
