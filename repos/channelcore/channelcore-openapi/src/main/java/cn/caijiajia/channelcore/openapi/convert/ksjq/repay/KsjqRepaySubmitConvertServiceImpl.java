package cn.caijiajia.channelcore.openapi.convert.ksjq.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.convert.ksqb.repay.KsqbRepaySubmitConvertServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 快手还款提交转换
 *
 * @author wuxiaoxing
 * @date 2023/6/14 14:58
 */
@Service
public class KsjqRepaySubmitConvertServiceImpl extends KsqbRepaySubmitConvertServiceImpl {

    @Override
    public String channel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }
}
