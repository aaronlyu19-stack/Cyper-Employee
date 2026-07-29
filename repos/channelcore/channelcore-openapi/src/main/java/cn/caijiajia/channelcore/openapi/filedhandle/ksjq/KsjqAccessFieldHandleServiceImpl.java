package cn.caijiajia.channelcore.openapi.filedhandle.ksjq;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.filedhandle.ksqb.KsqbAccessFieldHandleServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 撞库字段处理
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service
public class KsjqAccessFieldHandleServiceImpl extends KsqbAccessFieldHandleServiceImpl {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.ACCESS.name();
    }
    
    @Override
    public String channel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }

}
