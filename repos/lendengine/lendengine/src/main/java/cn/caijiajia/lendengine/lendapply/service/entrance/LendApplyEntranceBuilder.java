package cn.caijiajia.lendengine.lendapply.service.entrance;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.lendapply.req.LendApplyCommitReq;
import cn.caijiajia.lendengine.common.lendapply.req.LendApplyResumeReq;
import cn.caijiajia.lendengine.common.lendapply.req.LendApplyTerminateReq;
import cn.caijiajia.lendengine.common.lendapply.resp.LendApplyCommitResp;
import cn.caijiajia.lendengine.common.lendapply.resp.LendApplyResumeResp;
import cn.caijiajia.lendengine.common.lendapply.resp.LendApplyTerminateResp;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.BlockSceneOutput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.FlowTransfer;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyResumeInput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyTerminateInput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.output.ICommonLendApplyOutputStatusSetter;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.output.LendApplyCommitOutput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.output.LendApplyResumeOutput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.output.LendApplyTerminateOutput;
import cn.caijiajia.lendengine.lendapply.service.middleware.exception.parser.ExceptionMsgParser;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.constants.LeLogMonitorEntranceKey;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.dto.EntranceExceptionTraceDto;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.tradecommon.dto.RpcExceptionMsgBody;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.BlockScenePayload;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.BizFlowIdentifierUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.MonitorExceptionUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * 仅用于controller层或类controller层DTO对象的构建
 *
 * @author liMingLiang
 */
@Slf4j
@Service
public class LendApplyEntranceBuilder {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ConfigFunctions configFunctions;

    public static String buildSnapshotForLendRecord(LendApplyBo lendApplyBo) {
        return JSON.toJSONString(lendApplyBo);
    }

    public static LendApplyBo restoreLendApplyBo(String lendSnapshot) {
        return JSON.parseObject(lendSnapshot, LendApplyBo.class);
    }

    /**
     * 是否为使用bizFlow的新流程
     */
    public static boolean useBizFlow(String lendSnapshot) {
        LendApplyBo lendApplyBo = JSON.parseObject(lendSnapshot, LendApplyBo.class);
        if (lendApplyBo == null || lendApplyBo.getExtField() == null) {
            return false;
        }
        return BizFlowIdentifierUtils.isCommonLendApplyForBizFlow(MapUtils.getString(lendApplyBo.getExtField(), BizFlowIdentifierUtils.fetchFieldKeyBizFlowIdentifier()));
    }

    public static void assembleOutputStatusCommon(ICommonLendApplyOutputStatusSetter outputStatusSetter, LendApply lendApply, LendRecord lendRecord) {
        outputStatusSetter.setApplyStatus(lendApply.getApplyStatus());
        outputStatusSetter.setApplyStatusDesc(lendApply.getStatusDesc());
        if (lendRecord != null) {
            outputStatusSetter.setRecordStatus(lendRecord.getLendStatus());
            outputStatusSetter.setRecordStatusDesc(lendRecord.getStatusDesc());
        }
    }

    /**
     * 构建LendApplyCommitContext
     * 注入数据仅应包含借款提交的通用数据，不应包含特定流程的特定数据
     */
    public static LendApplyCommitContext buildLendApplyCommitContext(LendApplyCommitInput input) {
        LendApplyCommitContext context = new LendApplyCommitContext();
        context.setInput(input);
        context.setBlockSceneOutput(new BlockSceneOutput());
        context.setFlowTransfer(new FlowTransfer());

        LendApplyBo lendApplyBo = new LendApplyBo();
        context.setLendApplyBo(lendApplyBo);
        if (input.getExtField() == null) {
            input.setExtField(Maps.newHashMap());
        }
        lendApplyBo.setExtField(JSON.parseObject(JSON.toJSONString(input.getExtField())));
        lendApplyBo.setLeFlowIdentifier(BizFlowIdentifierUtils.buildFlowIdentifier(input.getBfLendApplyFlowEntranceEnum()));
        lendApplyBo.getExtField().put(BizFlowIdentifierUtils.fetchFieldKeyBizFlowIdentifier(), lendApplyBo.getLeFlowIdentifier());
        lendApplyBo.getExtField().put(BizFlowIdentifierUtils.fetchFieldKeyFlowSerial(), input.getBizSerial());
        lendApplyBo.setFundLendMode(input.getFundLendMode());
        lendApplyBo.setChannel(LendSourceService.getChannel(input.getLendSource()));
        return context;
    }

    /**
     * 检查LendRecord的借款状态是否匹配业务流程期望的借款状态
     *
     * @param param               检索参数
     * @param lendRecord          lendRecord
     * @param expectLendStatusSet 期望的借款状态
     */
    public static void checkMatchLendStatus(String param, LendRecord lendRecord, Set<LendStatus> expectLendStatusSet) {
        if (lendRecord == null) {
            throw ExceptionUtils.newClientException(ErrorRspCode.LEND_RECORD_NOT_FOUND, param);
        }
        if (!expectLendStatusSet.contains(lendRecord.getLendStatus())) {
            throw ExceptionUtils.newClientException(ErrorRspCode.LEND_STATUS_ERROR, lendRecord.getLendStatus(),
                    StringUtils.join(expectLendStatusSet, ", "));
        }
    }

    public static void parseBlockSceneOutput(BlockSceneOutput blockSceneOutput, EntranceExceptionTraceDto exceptionTraceDto) {
        if (BooleanUtils.isNotTrue(blockSceneOutput.getInvalid())) {
            return;
        }
        exceptionTraceDto.setEntranceKey(LeLogMonitorEntranceKey.LEND_APPLY_COMMIT_BIZ_FLOW_EXCEPTION);
        BlockScenePayload blockScenePayload = blockSceneOutput.getBlockScenePayload();
        if (blockScenePayload == null) {
            blockScenePayload = new BlockScenePayload();
        }
        BlockScenePayload finalBlockScenePayload = blockScenePayload;
        String parsedDesc = ExceptionMsgParser.httpClientExceptionMsgParse(finalBlockScenePayload.getErrorMessage())
                .map(RpcExceptionMsgBody::getParsedDesc)
                .filter(StringUtils::isNotBlank)
                .orElse("未识别异常原因");
        LELog.warn(log, null, () -> LogPayLoad.of("放款提交拦截: " + parsedDesc, finalBlockScenePayload));
        throw MonitorExceptionUtil.newClientException(blockScenePayload.getErrorCode(), blockScenePayload.getErrorMessage(), blockScenePayload.getBlockedSceneSeqNo());
    }

    public LendApplyCommitInput buildLendApplyCommitInput(LendApplyCommitReq lendApplyCommitReq) {
        LendApplyCommitInput input = modelMapper.map(lendApplyCommitReq, LendApplyCommitInput.class);
        input.setLendSource(LendSourceService.forName(configFunctions.convertLendSource(lendApplyCommitReq.getLendSource(), lendApplyCommitReq.getUid())));
        return input;
    }

    public LendApplyCommitResp buildLendApplyCommitResp(LendApplyCommitOutput lendApplyCommitOutput) {
        return modelMapper.map(lendApplyCommitOutput, LendApplyCommitResp.class);
    }

    public LendApplyTerminateInput buildLendApplyTerminateInput(LendApplyTerminateReq lendApplyTerminateReq) {
        return modelMapper.map(lendApplyTerminateReq, LendApplyTerminateInput.class);
    }

    public LendApplyTerminateResp buildLendApplyTerminateResp(LendApplyTerminateOutput lendApplyTerminateOutput) {
        return modelMapper.map(lendApplyTerminateOutput, LendApplyTerminateResp.class);
    }

    public LendApplyResumeInput buildLendApplyResumeInput(LendApplyResumeReq lendApplyResumeReq) {
        return modelMapper.map(lendApplyResumeReq, LendApplyResumeInput.class);
    }

    public LendApplyResumeResp buildLendApplyResumeResp(LendApplyResumeOutput lendApplyResumeOutput) {
        return modelMapper.map(lendApplyResumeOutput, LendApplyResumeResp.class);
    }
}
