package cn.caijiajia.channelcore.openapi.filedhandle.xykd;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.AccessFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.openapi.constant.xykd.AccessStatus;
import cn.caijiajia.channelcore.service.consts.StrategyRefused;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * <pre>
 * 小赢快贷撞库字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service("xykdAccessFieldHandleServiceImpl")
public class AccessFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.ACCESS.name();
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }

    /**
     * 是否可以进行授信申请映射
     *
     * @param contractFieldHandleVo
     * @return
     */
    public Integer canLoanConvert(AccessFieldHandleVo contractFieldHandleVo) {
        if (RespChannelCoreCode.STATUS_S.getCode().equals(contractFieldHandleVo.getResult())) {
            return AccessStatus.ALLOW.getCode();
        }
        return AccessStatus.REJECT.getCode();
    }

    /**
     * 拒绝原因映射
     *
     * @param contractFieldHandleVo
     * @return
     */
    public String rejectReasonConvert(AccessFieldHandleVo contractFieldHandleVo) {
        if (RespChannelCoreCode.STATUS_S.getCode().equals(contractFieldHandleVo.getResult())) {
            return AccessStatus.ALLOW.getMsg();
        }
        if (StringUtils.isBlank(contractFieldHandleVo.getReasonMsg())) {
            return AccessStatus.REJECT.getMsg();
        }
        StrategyRefused strategyRefused = StrategyRefused.valueFrom(contractFieldHandleVo.getReasonMsg());
        return Optional.ofNullable(strategyRefused).map(StrategyRefused::getRefusedMsg).orElse(AccessStatus.REJECT.getMsg());
    }
}
