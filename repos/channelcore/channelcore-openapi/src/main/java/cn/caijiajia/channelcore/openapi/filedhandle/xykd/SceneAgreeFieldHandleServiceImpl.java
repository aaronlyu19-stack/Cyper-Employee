package cn.caijiajia.channelcore.openapi.filedhandle.xykd;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.SceneAgreeFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.constant.xykd.ContractSceneType;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * <pre>
 * 小赢快贷合同列表查询字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service("xykdSceneAgreeFieldHandleServiceImpl")
public class SceneAgreeFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.SCENE_AGREE.name();
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }

    /**
     * 协议场景映射
     *
     * @param handleVo
     * @return
     */
    public List<String> scenesConvert(SceneAgreeFieldHandleVo handleVo) {
        final String scene = handleVo.getScene();
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(scene), () -> new ParamCheckException("scene不能为空"));
        final ContractSceneType contractSceneType = ContractSceneType.valueFrom(scene);
        PreconditionUtil.checkArgument(contractSceneType != null, () -> new ParamCheckException("scene非法"));
        return contractSceneType.getSceneCodes();
    }

}
