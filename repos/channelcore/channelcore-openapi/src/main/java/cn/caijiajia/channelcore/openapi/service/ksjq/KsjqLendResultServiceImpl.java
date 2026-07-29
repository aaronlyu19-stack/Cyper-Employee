package cn.caijiajia.channelcore.openapi.service.ksjq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.service.ksqb.KsqbLendResultServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 借款结果处理
 *
 * @author wuxiaoxing
 * @date 2022/11/2 15:05
 */
@Slf4j
@Service
public class KsjqLendResultServiceImpl extends KsqbLendResultServiceImpl {

    @Override
    public String getCreditChannel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }

}
