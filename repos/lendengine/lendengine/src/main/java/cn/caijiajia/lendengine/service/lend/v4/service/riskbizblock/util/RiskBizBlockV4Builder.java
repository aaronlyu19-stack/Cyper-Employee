package cn.caijiajia.lendengine.service.lend.v4.service.riskbizblock.util;

import cn.caijiajia.lendengine.common.bo.ExecutionItemV2;
import cn.caijiajia.lendengine.common.constant.ExecutionItemTypeV2;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockCommonOutput;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendMatch;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit;
import cn.caijiajia.lendengine.service.lend.v4.dto.input.LendMatchV2Input;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseResp;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import cn.caijiajia.riskbizcore.common.req.RiskBizBlockExecuteReq;
import cn.caijiajia.riskbizcore.common.resp.RiskBizBlockAsyncResultResp;
import cn.caijiajia.riskbizcore.common.resp.RiskBizBlockExecuteResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author limingliang
 */
@Slf4j
public class RiskBizBlockV4Builder {

    private static final String HEAVY_ASSET_SUPPLEMENT = "HB";

    private static final String HEAVY_ASSET_SCENE = "Heavy";

    private RiskBizBlockV4Builder() {
    }

    public static RiskBizBlockExecuteReq buildRiskBizBlockExecuteReq(LendMatchV2Input lendMatchV2Input) {
        RiskBizBlockExecuteReq req = new RiskBizBlockExecuteReq();
        req.setAssetScene(RiskBizBlockV4Utils.convertAssetScene(lendMatchV2Input.getUserAccType()));
        req.setBizSerialNo(lendMatchV2Input.getBizSerial());
        req.setBusinessType(lendMatchV2Input.getAccountType());
        req.setUid(lendMatchV2Input.getUid());
        req.setChannel(LendSourceService.getChannel(lendMatchV2Input.getLendSource()));
        if (StringUtils.isNotBlank(lendMatchV2Input.getBizTypeTag())) {
            req.setExtInfo(LEUtils.asMap("bizTypeTag", lendMatchV2Input.getBizTypeTag()));
        }
        return req;
    }

    public static LendRiskBlockOutputForLendMatch buildLendRiskBlockOutputForLendMatch(HttpFuseResp<RiskBizBlockExecuteResp> httpFuseResp) {
        LendRiskBlockOutputForLendMatch blockOutputForLendMatch = new LendRiskBlockOutputForLendMatch();
        RiskBizBlockExecuteResp resp = httpFuseResp.getData();
        assembleForFuse(blockOutputForLendMatch, httpFuseResp);
        assembleForApplyRiskType(blockOutputForLendMatch, resp.getApplyRiskType());
        blockOutputForLendMatch.setRiskRespCode(resp.getApplyRespCode());
        blockOutputForLendMatch.setRbDays(resp.getRbDays());
        blockOutputForLendMatch.setRbEdDays(resp.getRbEdDays());
        blockOutputForLendMatch.setRbDeregulationDate(resp.getRbDeregulationDate());
        return blockOutputForLendMatch;
    }

    public static LendRiskBlockOutputForLendSubmit buildLendRiskBlockOutputForLendSubmit(HttpFuseResp<RiskBizBlockAsyncResultResp> httpFuseResp) {
        LendRiskBlockOutputForLendSubmit blockOutputForLendSubmit = new LendRiskBlockOutputForLendSubmit();
        RiskBizBlockAsyncResultResp resp = httpFuseResp.getData();
        assembleForFuse(blockOutputForLendSubmit, httpFuseResp);
        assembleForApplyRiskType(blockOutputForLendSubmit, resp.getSubmitRiskType());
        assembleForExecutionItemV2(blockOutputForLendSubmit, resp);
        blockOutputForLendSubmit.setRiskRespCode(resp.getSubmitRespCode());
        processForOcrReasonCode(blockOutputForLendSubmit, resp);
        return blockOutputForLendSubmit;
    }

    public static RiskBizBlockExecuteResp buildDefaultRiskBizBlockExecuteResp() {
        RiskBizBlockExecuteResp resp = new RiskBizBlockExecuteResp();
        resp.setApplyRiskType("0");
        return resp;
    }

    public static RiskBizBlockAsyncResultResp buildDefaultRiskBizBlockAsyncResultResp() {
        RiskBizBlockAsyncResultResp resp = new RiskBizBlockAsyncResultResp();
        resp.setSubmitRiskType("0");
        return resp;
    }

    private static void assembleForFuse(LendRiskBlockCommonOutput lendRiskBlock, HttpFuseResp<?> httpFuseResp) {
        lendRiskBlock.setFused(httpFuseResp.isFused());
        lendRiskBlock.setDesc(httpFuseResp.getFuseDesc());
    }

    private static void assembleForApplyRiskType(LendRiskBlockOutputForLendMatch blockOutputForLendMatch, String applyRiskType) {
        if ("0".equals(applyRiskType)) {
            blockOutputForLendMatch.setRiskBlockType(LendRiskBlockType.PASS);

        } else if ("1".equals(applyRiskType)) {
            blockOutputForLendMatch.setRiskBlockType(LendRiskBlockType.BLOCK);

        } else if ("2".equals(applyRiskType)) {
            blockOutputForLendMatch.setRiskBlockType(LendRiskBlockType.PASS);
            blockOutputForLendMatch.setExecutionItemV2List(new ArrayList<>(Arrays.asList(buildExecutionItemV2ForContacts())));

        } else if ("3".equals(applyRiskType)) {
            blockOutputForLendMatch.setRiskBlockType(LendRiskBlockType.BLOCK);
            blockOutputForLendMatch.setExecutionItemV2List(new ArrayList<>(Arrays.asList(buildExecutionItemV2ForContacts())));

        } else {
            LELog.warn(log, null, () -> LogPayLoad.of("前置风险阻断「LendMatch」响应状态有误，已设为默认值", applyRiskType));
            blockOutputForLendMatch.setRiskBlockType(LendRiskBlockType.PASS);
        }
    }

    private static ExecutionItemV2 buildExecutionItemV2ForContacts() {
        ExecutionItemV2 executionItemV2 = new ExecutionItemV2();
        executionItemV2.setCode(BlockSupplementInfoType.CONTACT_INFO.name());
        executionItemV2.setType(ExecutionItemTypeV2.FORCE.name());
        return executionItemV2;
    }

    private static void processForOcrReasonCode(LendRiskBlockOutputForLendSubmit blockOutputForLendSubmit, RiskBizBlockAsyncResultResp resp) {
        String ocrReasonCode = resp.getOcrReasonCode();
        if (StringUtils.isBlank(ocrReasonCode)) {
            return;
        }
        for (ExecutionItemV2 executionItemV2 : blockOutputForLendSubmit.fetchExecutionItemV2List()) {
            if (BlockSupplementInfoType.IDENTIFICATION_INFO.name().equals(executionItemV2.getCode())) {
                executionItemV2.setReason(ocrReasonCode);
            }
        }
    }

    private static void assembleForExecutionItemV2(LendRiskBlockOutputForLendSubmit blockOutputForLendSubmit, RiskBizBlockAsyncResultResp resp) {
        // 轻资产补件项处理
        if (!HEAVY_ASSET_SCENE.equals(resp.getAssetScene())) {
            assembleForExecutionItemV2LightAsset(blockOutputForLendSubmit, resp);
            return;
        }
        List<ExecutionItemV2> executionItemV2List = blockOutputForLendSubmit.fetchExecutionItemV2List();
        if (resp.getSupplementList() != null) {
            List<String> supplementList = resp.getSupplementList().get(HEAVY_ASSET_SUPPLEMENT);
            if (CollectionUtils.isNotEmpty(supplementList)) {
                List<ExecutionItemV2> forceList = supplementList.stream()
                        .map(RiskBizBlockV4Builder::buildExecutionItemV2Force)
                        .collect(Collectors.toList());
                executionItemV2List.addAll(forceList);
            }
        }
        if (resp.getOtherSupplementList() != null) {
            List<String> supplementList = resp.getOtherSupplementList().get(HEAVY_ASSET_SUPPLEMENT);
            if (CollectionUtils.isNotEmpty(supplementList)) {
                List<ExecutionItemV2> commonList = supplementList.stream()
                        .map(RiskBizBlockV4Builder::buildExecutionItemV2Common)
                        .collect(Collectors.toList());
                executionItemV2List.addAll(commonList);
            }
        }
    }

    private static void assembleForExecutionItemV2LightAsset(LendRiskBlockOutputForLendSubmit blockOutputForLendSubmit, RiskBizBlockAsyncResultResp resp) {
        List<ExecutionItemV2> executionItemV2List = blockOutputForLendSubmit.fetchExecutionItemV2List();
        if (resp.getSupplementList() != null) {
            resp.getSupplementList().forEach((key, val) -> {
                if (!StringUtils.equals(key, HEAVY_ASSET_SUPPLEMENT)) {
                    if (CollectionUtils.isNotEmpty(val)) {
                        List<ExecutionItemV2> forceList = val.stream()
                                .map(RiskBizBlockV4Builder::buildExecutionItemV2Force)
                                .collect(Collectors.toList());
                        executionItemV2List.addAll(forceList);
                    }
                }
            });
        }
        if (resp.getOtherSupplementList() != null) {
            resp.getOtherSupplementList().forEach((key, val) -> {
                if (!StringUtils.equals(key, HEAVY_ASSET_SUPPLEMENT)) {
                    if (CollectionUtils.isNotEmpty(val)) {
                        List<ExecutionItemV2> commonList = val.stream()
                                .map(RiskBizBlockV4Builder::buildExecutionItemV2Common)
                                .collect(Collectors.toList());
                        executionItemV2List.addAll(commonList);
                    }
                }
            });
        }
    }

    private static ExecutionItemV2 buildExecutionItemV2Force(String code) {
        return buildExecutionItemV2(code, ExecutionItemTypeV2.FORCE);
    }

    private static ExecutionItemV2 buildExecutionItemV2Common(String code) {
        return buildExecutionItemV2(code, ExecutionItemTypeV2.COMMON);
    }

    private static ExecutionItemV2 buildExecutionItemV2(String code, ExecutionItemTypeV2 type) {
        ExecutionItemV2 executionItemV2 = new ExecutionItemV2();
        executionItemV2.setCode(code);
        executionItemV2.setType(type.name());
        return executionItemV2;
    }

    private static void assembleForApplyRiskType(LendRiskBlockOutputForLendSubmit blockOutputForLendSubmit, String submitRiskType) {
        if ("0".equals(submitRiskType)) {
            blockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.PASS);

        } else if ("1".equals(submitRiskType)) {
            blockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.BLOCK);

        } else {
            LELog.warn(log, null, () -> LogPayLoad.of("后置风险阻断「LendSubmit」响应状态有误，已设为默认值", submitRiskType));
            blockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.PASS);
        }
    }
}
