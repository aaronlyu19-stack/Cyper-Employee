package cn.caijiajia.channelcore.openapi.convert.ksjq.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.convert.ksqb.credit.KsqbCreditApplyConvertServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


/**
 * <pre>
 * 快手钱包用户进件
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
@Slf4j
public class KsjqCreditApplyConvertServiceImpl extends KsqbCreditApplyConvertServiceImpl {

    @Override
    public String channel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }
}
