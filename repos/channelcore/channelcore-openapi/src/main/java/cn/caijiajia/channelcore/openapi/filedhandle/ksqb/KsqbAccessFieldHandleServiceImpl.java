package cn.caijiajia.channelcore.openapi.filedhandle.ksqb;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.AccessFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsLoanModelScore;
import cn.caijiajia.channelcore.service.consts.StrategyRefused;
import com.alibaba.fastjson.JSONArray;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 撞库字段处理
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service
public class KsqbAccessFieldHandleServiceImpl implements IFieldHandleDifferenceService {


    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.ACCESS.name();
    }

    @Override
    public String channel() {
        return SystemConstant.KSQB_ROUTENAME;
    }


    /**
     * 根据原因字段处理结果转换为对应的文案信息。
     *
     * @param accessFieldHandleVo 合约字段处理的Vo对象，包含处理结果和拒绝原因等信息。
     * @return 返回对应的文案信息，可能的结果包括"成功"、"拒绝"、"准备失败"。
     */
    public String reasonMsgConvert(AccessFieldHandleVo accessFieldHandleVo) {
        // 判断处理结果是否为成功
        if (RespChannelCoreCode.STATUS_S.getCode().equals(accessFieldHandleVo.getResult())) {
            return "成功";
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
     * 扩展字段处理-快手质量分
     *
     * @param accessFieldHandleVo 撞库字段映射对象
     * @return 快手质量分
     */
    public String ksLoanQualityScoreConvert(AccessFieldHandleVo accessFieldHandleVo) {
        final JSONArray accessExtendArray = accessFieldHandleVo.getAccessExtendArray();
        if (accessExtendArray == null || accessExtendArray.isEmpty()) {
            return null;
        }
        final List<KsLoanModelScore> ksLoanModelScores = accessExtendArray.toJavaList(KsLoanModelScore.class);
        if (CollectionUtils.isEmpty(ksLoanModelScores)) {
            return null;
        }
        return ksLoanModelScores.stream()
                .filter(item -> "ksloan_quality_score".equals(item.getKsLoanModelScoreKey()))
                .map(KsLoanModelScore::getKsLoanModelScoreValue)
                .findFirst()
                .orElse(null);
    }

    /**
     * 扩展字段处理-快手意愿分
     *
     * @param accessFieldHandleVo 撞库字段映射对象
     * @return 快手意愿分
     */
    public String ksLoanWillingnessScoreConvert(AccessFieldHandleVo accessFieldHandleVo) {
        final JSONArray accessExtendArray = accessFieldHandleVo.getAccessExtendArray();
        if (accessExtendArray == null || accessExtendArray.isEmpty()) {
            return null;
        }
        final List<KsLoanModelScore> ksLoanModelScores = accessExtendArray.toJavaList(KsLoanModelScore.class);
        if (CollectionUtils.isEmpty(ksLoanModelScores)) {
            return null;
        }
        return ksLoanModelScores.stream()
                .filter(item -> "ksloan_willingness_score".equals(item.getKsLoanModelScoreKey()))
                .map(KsLoanModelScore::getKsLoanModelScoreValue)
                .findFirst()
                .orElse(null);
    }
}
