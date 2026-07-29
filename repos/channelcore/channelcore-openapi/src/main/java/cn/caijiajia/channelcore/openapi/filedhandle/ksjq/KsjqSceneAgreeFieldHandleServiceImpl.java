package cn.caijiajia.channelcore.openapi.filedhandle.ksjq;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.filedhandle.ksqb.KsqbSceneAgreeFieldHandleServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 协议列表查询字段转换
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service
public class KsjqSceneAgreeFieldHandleServiceImpl extends KsqbSceneAgreeFieldHandleServiceImpl {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.SCENE_AGREE.name();
    }

    @Override
    public String channel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }

}
