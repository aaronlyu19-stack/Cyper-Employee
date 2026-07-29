package cn.caijiajia.channelcore.openapi.service.ksjq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.service.ksqb.KsqbRepayResultServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 还款结果
 *
 * @author wuxiaoxing
 * @date 2022/11/6 17:11
 */
@Slf4j
@Service
public class KsjqRepayResultServiceImpl extends KsqbRepayResultServiceImpl {

    @Override
    public String getCreditChannel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }

}
