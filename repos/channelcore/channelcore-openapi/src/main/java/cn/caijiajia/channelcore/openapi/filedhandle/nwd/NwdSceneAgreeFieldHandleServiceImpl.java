package cn.caijiajia.channelcore.openapi.filedhandle.nwd;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.CreditFieldHandleVo;
import cn.caijiajia.channelcore.config.service.handle.item.SceneAgreeFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdContractSceneType;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * <pre>
 * 你我贷合同列表查询字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service("nwdSceneAgreeFieldHandleServiceImpl")
public class NwdSceneAgreeFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.SCENE_AGREE.name();
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }

    /**
     * 协议场景映射
     *
     * @param handleVo handleVo
     * @return 协议场景
     */
    public List<String> scenesConvert(SceneAgreeFieldHandleVo handleVo) {
        final String scene = handleVo.getScene();
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(scene), () -> new ParamCheckException("type不能为空"));
        final NwdContractSceneType contractSceneType = NwdContractSceneType.valueFrom(scene);
        PreconditionUtil.checkArgument(contractSceneType != null, () -> new ParamCheckException("type非法"));
        return contractSceneType.getSceneCodes();
    }


    /**
     * 根据进件流水号获取渠道用户ID
     * @param handleVo handleVo
     * @return 你我贷渠道用户ID
     */
    public String getCuidBySerial(SceneAgreeFieldHandleVo handleVo){
        final String serial = handleVo.getApplyNo();
        String scene = handleVo.getScene();
        if(NwdContractSceneType.LEND.getCode().equals(scene) || NwdContractSceneType.BIND_CARD.getCode().equals(scene)){
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(serial), () -> new ParamCheckException("进件ID不能为空"));
        }
        if (StringUtils.isNotBlank(serial)) {
            final String requestChannel = ParameterThreadLocal.getRequestChannel();
            final UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(serial, requestChannel);
            PreconditionUtil.checkArgument(userApply != null, () -> new ParamCheckException("进件流水号非法"));
            return userApply.getCuid();
        }
        return null;
    }

}
