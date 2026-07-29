package cn.caijiajia.lendengine.lendapply.bizflow.util;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.BlockSceneOutput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyContext;
import cn.caijiajia.lendengine.lendapply.service.middleware.exception.parser.ExceptionMsgParser;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.tradecommon.dto.RpcExceptionMsgBody;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.BlockScenePayload;
import cn.caijiajia.lendengine.lendapply.util.MonitorAdaptorUtils;
import org.apache.commons.lang3.StringUtils;

/**
 * @author liMingLiang
 */
public class BizFlowResponseUtils {

    private BizFlowResponseUtils() {
    }

    public static void assembleSceneForBlock(LendApplyContext context, CjjException exception) {
        String parsedDesc = ExceptionMsgParser.parse(exception)
                .map(RpcExceptionMsgBody::getParsedDesc)
                .filter(StringUtils::isNotBlank)
                .orElse(StringUtils.left(exception.getMessage(), 250));
        BlockScenePayload blockScenePayload = MonitorAdaptorUtils.createBlockScenePayloadWithSeqNo(exception.getCode(), parsedDesc, exception.getDeveloperMessage());
        assembleSceneForBlock(context, exception, blockScenePayload);
    }

    public static void assembleSceneForBlock(LendApplyContext context, Exception exception) {
        String parsedDesc = ExceptionMsgParser.parse(exception)
                .map(RpcExceptionMsgBody::getParsedDesc)
                .filter(StringUtils::isNotBlank)
                .orElse(StringUtils.left(exception.getMessage(), 250));
        BlockScenePayload blockScenePayload = MonitorAdaptorUtils.createBlockScenePayloadWithSeqNo(ErrorRspCode.RPC_COMMON_EXCEPTION.getCode(), parsedDesc, BlockedSenceConstants.LOAN_STEP_END_DEFAULT);
        assembleSceneForBlock(context, exception, blockScenePayload);
    }

    public static void assembleSceneForBlock(LendApplyContext context, BlockScenePayload blockScenePayload) {
        BlockSceneOutput blockSceneOutput = context.getBlockSceneOutput();
        blockSceneOutput.setInvalid(true);
        blockSceneOutput.setBlockScenePayload(blockScenePayload);
    }

    private static void assembleSceneForBlock(LendApplyContext context, Exception exception, BlockScenePayload blockScenePayload) {
        BlockSceneOutput output = new BlockSceneOutput();
        output.setBlockScenePayload(blockScenePayload);
        output.setInvalid(true);
        assembleStackTrace(exception, blockScenePayload);
        context.setBlockSceneOutput(output);
    }

    public static void assembleStackTrace(Exception exception, BlockScenePayload blockScenePayload) {
        StackTraceElement[] st = exception.getStackTrace();
        if (st == null) {
            return;
        }
        for (StackTraceElement stackTraceElement : st) {
            if (StringUtils.contains(stackTraceElement.getClassName(), "ExceptionUtil")) {
                continue;
            }
            blockScenePayload.setClassName(stackTraceElement.getClassName());
            blockScenePayload.setMethod(stackTraceElement.getMethodName());
            blockScenePayload.setLineNumber(stackTraceElement.getLineNumber());
            break;
        }
    }
}
