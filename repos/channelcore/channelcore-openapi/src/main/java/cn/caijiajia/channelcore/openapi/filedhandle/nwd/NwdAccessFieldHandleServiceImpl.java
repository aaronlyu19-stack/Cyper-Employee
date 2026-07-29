package cn.caijiajia.channelcore.openapi.filedhandle.nwd;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.AccessFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdAccessStatus;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdAccessType;
import cn.caijiajia.channelcore.service.consts.StrategyRefused;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

/**
 * <pre>
 * 你我贷撞库字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service("nwdAccessFieldHandleServiceImpl")
public class NwdAccessFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.ACCESS.name();
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }

    /**
     * 手机号md5映射
     *
     * @param accessFieldHandleVo 撞库参数对象
     * @return 手机号md5
     */
    public String mobileMd5Convert(AccessFieldHandleVo accessFieldHandleVo) {
        Map<String, String> accessTypeMap = this.parseAccessTypeMap(accessFieldHandleVo);
        final String mobileMd5 = accessTypeMap.entrySet().stream()
                .filter(entry -> NwdAccessType.MOBILE_MD5.getCode().equals(entry.getKey()))
                .findFirst()
                .map(Map.Entry::getValue)
                .orElse(null);
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(mobileMd5), () -> new ParamCheckException("手机号md5不能为空"));
        return mobileMd5;
    }

    /**
     * 身份证md5映射
     *
     * @param accessFieldHandleVo 撞库参数对象
     * @return 身份证号md5
     */
    public String identityMd5Convert(AccessFieldHandleVo accessFieldHandleVo) {
        Map<String, String> accessTypeMap = this.parseAccessTypeMap(accessFieldHandleVo);
        final String identityMd5 = accessTypeMap.entrySet().stream()
                .filter(entry -> NwdAccessType.IDENTITY_MD5.getCode().equals(entry.getKey()))
                .findFirst()
                .map(Map.Entry::getValue)
                .orElse(null);
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(identityMd5), () -> new ParamCheckException("身份证md5不能为空"));
        return identityMd5;
    }

    /**
     * 是否可以进行授信申请映射
     *
     * @param accesstFieldHandleVo 撞库字段对象
     * @return 你我贷撞库响应状态
     */
    public Integer bizCodeConvert(AccessFieldHandleVo accesstFieldHandleVo) {
        if (RespChannelCoreCode.STATUS_S.getCode().equals(accesstFieldHandleVo.getResult())) {
            return NwdAccessStatus.ALLOW.getCode();
        }
        return NwdAccessStatus.REJECT.getCode();
    }

    /**
     * 拒绝原因映射
     *
     * @param accessFieldHandleVo 撞库字段对象
     * @return 你我贷撞库响应状态描述
     */
    public String descConvert(AccessFieldHandleVo accessFieldHandleVo) {
        if (RespChannelCoreCode.STATUS_S.getCode().equals(accessFieldHandleVo.getResult())) {
            return NwdAccessStatus.ALLOW.getMsg();
        }
        if (StringUtils.isBlank(accessFieldHandleVo.getReasonMsg())) {
            return NwdAccessStatus.REJECT.getMsg();
        }
        StrategyRefused strategyRefused = StrategyRefused.valueFrom(accessFieldHandleVo.getReasonMsg());
        return Optional.ofNullable(strategyRefused).map(StrategyRefused::getRefusedMsg).orElse(NwdAccessStatus.REJECT.getMsg());
    }

    /**
     * 根据入参type和Value解析
     *
     * @param accessFieldHandleVo 撞库字段对象
     * @return 撞库类型+撞库参数
     */
    private Map<String, String> parseAccessTypeMap(AccessFieldHandleVo accessFieldHandleVo) {
        final String accessType = accessFieldHandleVo.getAccessType();
        final String accessValue = accessFieldHandleVo.getAccessValue();
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(accessType), () -> new ParamCheckException("type不能为空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(accessValue), () -> new ParamCheckException("value不能为空"));
        final String[] accessTypeSplit = accessType.split(",");
        final String[] accessValueSplit = accessValue.split(",");
        PreconditionUtil.checkArgument(accessTypeSplit.length == accessValueSplit.length, () -> new ParamCheckException("type和value不匹配"));
        Map<String, String> accessTypeMap = Maps.newHashMap();
        for (int i = 0; i < accessTypeSplit.length; i++) {
            accessTypeMap.put(accessTypeSplit[i], accessValueSplit[i]);
        }
        return accessTypeMap;
    }
}
