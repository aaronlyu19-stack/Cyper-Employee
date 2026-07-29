package cn.caijiajia.channelcore.openapi.filedhandle.msxj;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.AccessFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.service.consts.StrategyRefused;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

/**
 * 撞库字段处理
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service
public class MsxjAccessFieldHandleServiceImpl implements IFieldHandleDifferenceService {


    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.ACCESS.name();
    }

    @Override
    public String channel() {
        return SystemConstant.MSXJ_ROUTENAME;
    }

    /**
     * 根据原因字段处理结果转换为对应的文案信息。
     *
     * @param accessFieldHandleVo 合约字段处理的Vo对象，包含处理结果和拒绝原因等信息。
     * @return 返回对应的文案信息，可能的结果包括"成功"、"拒绝"、"准备失败"。
     */
    public String rejectReasonConvert(AccessFieldHandleVo accessFieldHandleVo) {
        // 判断处理结果是否为成功
        if (StringUtils.isBlank(accessFieldHandleVo.getResult()) ||
                RespChannelCoreCode.STATUS_S.getCode().equals(accessFieldHandleVo.getResult())) {
            return null;
        }
        // 判断拒绝原因是否为空
        if (StringUtils.isBlank(accessFieldHandleVo.getReasonMsg())) {
            return "拒绝";
        }
        // 根据拒绝原因码获取对应的拒绝策略信息
        StrategyRefused strategyRefused = StrategyRefused.valueFrom(accessFieldHandleVo.getReasonMsg());
        // 返回对应的拒绝策略信息，若不存在则默认为"准备失败"
        return Optional.ofNullable(strategyRefused).map(StrategyRefused::getRefusedMsg).orElse("准入失败");
    }


    /**
     * 根据访问字段处理结果和拒绝原因，转换为对应的拒绝代码。
     * 001:黑名单 002:存量用户 003:内部初审未通过 999:其他
     *
     * @param accessFieldHandleVo 包含处理结果和拒绝原因的访问字段处理VO。
     * @return 对应的拒绝代码。如果结果为成功或拒绝原因为空，则返回null；如果无法匹配到具体的拒绝策略，则返回"999"；否则，返回特定的拒绝代码。
     */
    public String rejectCodeConvert(AccessFieldHandleVo accessFieldHandleVo) {

        // 判断处理结果是否为成功，是则直接返回null
        if (StringUtils.isBlank(accessFieldHandleVo.getResult()) ||
                RespChannelCoreCode.STATUS_S.getCode().equals(accessFieldHandleVo.getResult())) {
            return null;
        }
        // 检查拒绝原因是否为空，是则返回通用拒绝代码"999"
        if (StringUtils.isBlank(accessFieldHandleVo.getReasonMsg())) {
            return "999";
        }
        // 根据拒绝原因码尝试匹配拒绝策略
        // 根据拒绝原因码获取对应的拒绝策略信息
        StrategyRefused strategyRefused = StrategyRefused.valueFrom(accessFieldHandleVo.getReasonMsg());
        // 如果无法匹配到具体的拒绝策略，则返回通用拒绝代码"999"
        if (Objects.isNull(strategyRefused)) {
            return "999";
        }
        // 根据匹配到的拒绝策略，返回对应的拒绝代码
        switch (strategyRefused) {
            case STOCK_CUSTOMERS:
                return "002";
            case DISQUALIFICATION:
                return "003";
            default:
                return "999";
        }
    }
}
