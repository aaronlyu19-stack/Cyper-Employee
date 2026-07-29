package cn.caijiajia.channelcore.openapi.filedhandle.dxm;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.SceneAgreeFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmFlowType;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <pre>
 * 小赢快贷合同列表查询字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service
public class DxmSceneAgreeFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.SCENE_AGREE.name();
    }

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }

    /**
     * 协议场景映射
     *
     * @param handleVo
     * @return
     */
    public List<String> scenesConvert(SceneAgreeFieldHandleVo handleVo) {
        final DxmFlowType dxmFlowType = DxmFlowType.valueFrom(handleVo.getFlowType());
        PreconditionUtil.checkArgument(dxmFlowType != null, () -> new ParamCheckException("flowType非法"));
        return dxmFlowType.getSceneCodes();
    }


    public String protocolTypeConvert(SceneAgreeFieldHandleVo handleVo){
        return configsUtil.contractCodeMapping(handleVo.getChannel(),handleVo.getContractCode());
    }


}
