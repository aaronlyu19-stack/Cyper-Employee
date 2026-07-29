package cn.caijiajia.channelcore.openapi.service.ksjq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.service.ksqb.KsqbBeforeLendSubmitServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 贷中补件
 */
@Service
@Slf4j
public class KsjqBeforeLendSubmitServiceImpl extends KsqbBeforeLendSubmitServiceImpl {

    @Override
    public String getCreditChannel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }

}
