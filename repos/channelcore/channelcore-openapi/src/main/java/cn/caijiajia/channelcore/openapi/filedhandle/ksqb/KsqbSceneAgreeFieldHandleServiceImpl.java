package cn.caijiajia.channelcore.openapi.filedhandle.ksqb;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.SceneAgreeFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbAgreementForStep;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 协议列表查询字段转换
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service
public class KsqbSceneAgreeFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.SCENE_AGREE.name();
    }

    @Override
    public String channel() {
        return SystemConstant.KSQB_ROUTENAME;
    }

    /**
     * 协议场景映射
     *
     * @param handleVo 处理对象，包含需要转换字段。
     * @return 返回转换后描述
     */
    public List<String> scenesConvert(SceneAgreeFieldHandleVo handleVo) {
        if (StringUtils.isNotBlank(handleVo.getScene())) {
            return KsqbAgreementForStep.valueOf(handleVo.getScene()).getSceneCodes();
        }
        return Lists.newArrayList();
    }


}
