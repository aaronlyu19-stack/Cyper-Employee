package cn.caijiajia.lendengine.lendapply.util;

import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.BlockScenePayload;
import cn.caijiajia.lendengine.util.LEUtils;

/**
 * 监控服务适配器，用于模拟原 {@linkplain cn.caijiajia.lendengine.util.MonitorExceptionUtil} 的功能
 *
 * @author liMingLiang
 */
public class MonitorAdaptorUtils {

    private MonitorAdaptorUtils() {
    }

    public static BlockScenePayload createBlockScenePayload(ErrorRspCode errorRspCode) {
        return createBlockScenePayloadWithSeqNo(errorRspCode, BlockedSenceConstants.LOAN_STEP_END_DEFAULT);
    }

    public static BlockScenePayload createBlockScenePayload(ErrorRspCode errorRspCode, Object... arguments) {
        return createBlockScenePayloadWithSeqNo(errorRspCode, String.format(errorRspCode.getMsg(), arguments), BlockedSenceConstants.LOAN_STEP_END_DEFAULT);
    }

    public static BlockScenePayload createBlockScenePayload(int code, String message) {
        return createBlockScenePayloadWithSeqNo(code, message, BlockedSenceConstants.LOAN_STEP_END_DEFAULT);
    }

    public static BlockScenePayload createBlockScenePayload(int code, String msgFormat, Object... arguments) {
        return createBlockScenePayloadWithSeqNo(code, String.format(msgFormat, arguments), BlockedSenceConstants.LOAN_STEP_END_DEFAULT);
    }

    public static BlockScenePayload createBlockScenePayloadWithSeqNo(ErrorRspCode errorRspCode, String msg, Integer seqNo) {
        return BlockScenePayload.builder()
                .errorCode(errorRspCode.getCode())
                .errorMessage(LEUtils.nvl(msg, errorRspCode.getMsg()))
                .blockedSceneSeqNo(seqNo.toString())
                .build();
    }

    public static BlockScenePayload createBlockScenePayloadWithSeqNo(int code, String message, Integer seqNo) {
        return BlockScenePayload.builder()
                .errorCode(code)
                .errorMessage(message)
                .blockedSceneSeqNo(seqNo.toString())
                .build();
    }

    public static BlockScenePayload createBlockScenePayloadWithSeqNo(int code, String message, String seqNo) {
        return BlockScenePayload.builder()
                .errorCode(code)
                .errorMessage(message)
                .blockedSceneSeqNo(seqNo)
                .build();
    }

    public static BlockScenePayload createBlockScenePayloadWithSeqNo(ErrorRspCode errorRspCode, Integer seqNo) {
        return BlockScenePayload.builder()
                .errorCode(errorRspCode.getCode())
                .errorMessage(errorRspCode.getMsg())
                .blockedSceneSeqNo(seqNo.toString())
                .build();
    }

    public static BlockScenePayload createBlockScenePayloadWithSeqNo(ErrorRspCode errorRspCode, String seqNo) {
        return BlockScenePayload.builder()
                .errorCode(errorRspCode.getCode())
                .errorMessage(errorRspCode.getMsg())
                .blockedSceneSeqNo(seqNo)
                .build();
    }

    public static BlockScenePayload createBlockScenePayloadWithSeqNoAndDevMsg(ErrorRspCode errorRspCode, String seqNo, String msg) {
        return BlockScenePayload.builder()
                .errorCode(errorRspCode.getCode())
                .errorMessage(msg)
                .blockedSceneSeqNo(seqNo)
                .build();
    }
}
