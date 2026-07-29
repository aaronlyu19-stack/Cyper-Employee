package cn.caijiajia.channelcore.openapi.convert.ksjq.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.convert.ksqb.lend.KsqbLendQueryConvertServiceImpl;
import org.springframework.stereotype.Service;


/**
 * 快手借款结果查询
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class KsjqLendQueryConvertServiceImpl extends KsqbLendQueryConvertServiceImpl {

    @Override
    public String channel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }
}
