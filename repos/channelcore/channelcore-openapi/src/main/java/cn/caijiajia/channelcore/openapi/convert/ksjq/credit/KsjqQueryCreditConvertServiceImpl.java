package cn.caijiajia.channelcore.openapi.convert.ksjq.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.convert.ksqb.credit.KsqbQueryCreditConvertServiceImpl;
import org.springframework.stereotype.Service;


/**
 * 授信结果查询
 */
@Service
public class KsjqQueryCreditConvertServiceImpl extends KsqbQueryCreditConvertServiceImpl {

    @Override
    public String channel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }
}
