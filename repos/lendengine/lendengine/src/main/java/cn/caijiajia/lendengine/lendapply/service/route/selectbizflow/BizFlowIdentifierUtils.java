package cn.caijiajia.lendengine.lendapply.service.route.selectbizflow;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lendapply.LendApplyExtFieldConstants;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Optional;

/**
 * 新版借款提交业务流程判断相关工具方法
 *
 * @author limingliang
 */
@Slf4j
public class BizFlowIdentifierUtils {

    /**
     * bizFlow业务流程
     */
    private static final String FLOW_IDENTIFIER_PREFIX_LEND_APPLY = "LE_BF_LEND_APPLY";

    private BizFlowIdentifierUtils() {
    }

    /**
     * 通用 lendengine 流程版本key
     */
    public static String fetchFieldKeyBizFlowIdentifier() {
        return LendApplyExtFieldConstants.KEY_FLOW_IDENTIFIER;
    }

    /**
     * 通用 lendengine 流程流水号
     */
    public static String fetchFieldKeyFlowSerial() {
        return LendApplyExtFieldConstants.KEY_FLOW_BIZ_SERIAL;
    }

    /**
     * 是否为 BizFlow LendApply 业务流程
     */
    public static boolean isCommonLendApplyForBizFlow(String leFlowIdentifier) {
        return StringUtils.startsWith(leFlowIdentifier, FLOW_IDENTIFIER_PREFIX_LEND_APPLY);
    }

    /**
     * 根据流程版本识别符选择bizFlow业务流程入口枚举
     *
     * @param leFlowIdentifier 流程版本识别符
     * @return bizFlow业务流程入口枚举
     */
    public static BfLendApplyFlowEntranceEnum safetySelectBfLendApplyFlowEntrance(String leFlowIdentifier) {
        return BizFlowIdentifierUtils.selectBfLendApplyFlowEntrance(leFlowIdentifier)
                .orElseThrow(() -> {
                    LELog.warn(log, null, () -> LogPayLoad.of(String.format(ErrorRspCode.PARAM_FORMAT_ERROR.getMsg(), BizFlowIdentifierUtils.fetchFieldKeyBizFlowIdentifier()), leFlowIdentifier));
                    return ExceptionUtils.newClientException(ErrorRspCode.PARAM_FORMAT_ERROR, BizFlowIdentifierUtils.fetchFieldKeyBizFlowIdentifier());
                });
    }

    /**
     * 根据流程版本识别符选择bizFlow业务流程入口枚举
     *
     * @param leFlowIdentifier 流程版本识别符
     * @return bizFlow业务流程入口枚举
     */
    private static Optional<BfLendApplyFlowEntranceEnum> selectBfLendApplyFlowEntrance(String leFlowIdentifier) {
        if (isCommonLendApplyForBizFlow(leFlowIdentifier)) {
            String[] args = StringUtils.split(leFlowIdentifier, "-");
            if (args.length != 2) {
                LELog.warn(log, null, () -> LogPayLoad.of(String.format(ErrorRspCode.PARAM_FORMAT_ERROR.getMsg(), BizFlowIdentifierUtils.fetchFieldKeyBizFlowIdentifier()), leFlowIdentifier));
                throw ExceptionUtils.newClientException(ErrorRspCode.PARAM_FORMAT_ERROR, BizFlowIdentifierUtils.fetchFieldKeyBizFlowIdentifier());
            }
            return EnumUtils.getIfPresent(BfLendApplyFlowEntranceEnum.class, args[1]);
        }
        return Optional.empty();
    }

    /**
     * 构建完整的流程版本识别符
     *
     * @param lendApplyEntranceEnum 业务流程枚举
     * @return 完整的流程版本识别符
     */
    public static String buildFlowIdentifier(BfLendApplyFlowEntranceEnum lendApplyEntranceEnum) {
        return FLOW_IDENTIFIER_PREFIX_LEND_APPLY + "-" + lendApplyEntranceEnum.name();
    }
}
