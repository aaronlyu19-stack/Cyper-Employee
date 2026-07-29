package cn.caijiajia.channelcore.openapi.convert.ksjq.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.convert.ksqb.credit.KsqbCreditLimitConvertServiceImpl;
import org.springframework.stereotype.Service;


/**
 * 授信额度查询
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class KsjqCreditLimitConvertServiceImpl extends KsqbCreditLimitConvertServiceImpl {

    @Override
    public String channel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }
}
