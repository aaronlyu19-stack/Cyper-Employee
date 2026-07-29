package cn.caijiajia.channelcore.openapi.convert.ksjq.card;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.convert.ksqb.card.KsqbSignCardConvertServiceImpl;
import org.springframework.stereotype.Service;


/**
 * 绑卡签约
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class KsjqSignCardConvertServiceImpl extends KsqbSignCardConvertServiceImpl {

    @Override
    public String channel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }
}
