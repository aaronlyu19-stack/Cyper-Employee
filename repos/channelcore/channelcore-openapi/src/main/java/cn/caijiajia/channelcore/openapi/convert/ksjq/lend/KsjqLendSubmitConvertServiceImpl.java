package cn.caijiajia.channelcore.openapi.convert.ksjq.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.convert.ksqb.lend.KsqbLendSubmitConvertServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


/**
 * 快手借款提交转换
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
@Slf4j
public class KsjqLendSubmitConvertServiceImpl extends KsqbLendSubmitConvertServiceImpl {

    @Override
    public String channel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }
}
