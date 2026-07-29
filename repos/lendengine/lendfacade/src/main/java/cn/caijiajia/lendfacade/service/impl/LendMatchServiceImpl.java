package cn.caijiajia.lendfacade.service.impl;

import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.bo.BankInfoBo;
import cn.caijiajia.lendengine.common.constant.*;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.common.resp.LendRouteV2Resp;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.feignclient.LendEngineRouteFeignClient;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.service.featurehub.FeatureHubService;
import cn.caijiajia.lendengine.lendcommonservice.service.middleware.logmonitor.lendfirstbarrier.LendFirstNodeCode;
import cn.caijiajia.lendengine.lendcommonservice.util.LendConvertUtil;
import cn.caijiajia.lendengine.lendcommonservice.util.TraceNodeConstants;
import cn.caijiajia.lendfacade.common.bo.ExecutionItem;
import cn.caijiajia.lendfacade.common.bo.LendBlockInfo;
import cn.caijiajia.lendfacade.common.bo.RepayTypeBo;
import cn.caijiajia.lendfacade.common.bo.StageBo;
import cn.caijiajia.lendfacade.common.constans.BusinessExecutionEnum;
import cn.caijiajia.lendfacade.common.constans.ErrorCode;
import cn.caijiajia.lendfacade.common.constans.ExecutionItemType;
import cn.caijiajia.lendfacade.common.req.LendMatchRequest;
import cn.caijiajia.lendfacade.common.req.LendRouteRequest;
import cn.caijiajia.lendfacade.common.resp.LendFacadeBaseResp;
import cn.caijiajia.lendfacade.common.resp.LendMatchResponse;
import cn.caijiajia.lendfacade.common.resp.LendRouteResponse;
import cn.caijiajia.lendfacade.common.util.LendExceptionUtils;
import cn.caijiajia.lendfacade.domain.LendExecutionItem;
import cn.caijiajia.lendfacade.domain.LendExecutionItemExample;
import cn.caijiajia.lendfacade.domain.LendMatchSerial;
import cn.caijiajia.lendfacade.mapper.LendExecutionItemMapper;
import cn.caijiajia.lendfacade.mapper.LendMatchSerialMapper;
import cn.caijiajia.lendfacade.service.ILendMatchService;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.riskaccountengine.common.req.GetLimitReq;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import cn.caijiajia.riskbizcore.common.constant.RiskBizBlockType;
import cn.caijiajia.riskbizcore.common.constant.RiskBlockEventEnum;
import cn.caijiajia.riskbizcore.common.req.RiskBizBlockReqV2;
import cn.caijiajia.riskbizcore.common.resp.RiskBizBlockRespV2;
import cn.caijiajia.riskbizcore.feignclient.RiskbizcoreFeignClient;
import cn.caijiajia.tradecommon.logmonitor.service.barriertrack.StepBarrierTracker;
import cn.caijiajia.tradecommon.logmonitor.util.TraceLogData;
import cn.sunline.feignclient.TnqBillClient;
import cn.sunline.feignclient.constants.AssetTagEnum;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.StringUtils;
import org.apache.commons.lang3.EnumUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
public class LendMatchServiceImpl implements ILendMatchService {

    @Autowired
    private LendMatchSerialMapper lendRouteSerialMapper;

    @Autowired
    private LendExecutionItemMapper lendExecutionItemMapper;

    @Autowired
    private RiskbizcoreFeignClient riskbizcoreFeignClient;

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    @Autowired
    private LendEngineRouteFeignClient lendEngineRouteFeignClient;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private LcConfigs lcConfigs;

    @Autowired
    private TnqBillClient tnqBillClient;

    @Autowired
    private LoanMapService loanMapService;

    @Autowired
    @Qualifier("asyncSaveMatchLogThreadPoolExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    private static String REQUEST_CHANNEL = "lendfacade";

    @Autowired
    private FeatureHubService featureHubService;

    @Override
    public LendMatchResponse lendMatch(LendMatchRequest lendMatchRequest) {
        StepBarrierTracker.stepNode(LendFirstNodeCode.lendengine_lendMatch_start);
        LendMatchResponse matchResponse = null;
        TraceLogData.setExtensionPoint("assetType", lendMatchRequest.getAssetType());
        try {
            // 首复借埋点
            String userflowId = ParameterThreadLocal.getUserflowId();
            CompletableFuture.runAsync(() -> {
                String data;
                if (AssetTypeEnum.HEAVY.name().equals(lendMatchRequest.getAssetType())) {
                    data = featureHubService.getFeatureHub(FeatureHubLabelEnum.SJS_XWD_ZSY_ZZC, lendMatchRequest.getUid()).orElse("0");
                } else {
                    data = "light";
                }
                loanMapService.lendMatchSjs(lendMatchRequest.getUid(), lendMatchRequest.getBizSerial(), data, userflowId);
            }, threadPoolTaskExecutor);
            // 1、获取并检查额度数据
            StepBarrierTracker.stepNode(LendFirstNodeCode.lendengine_lendMatch_queryLimit_barrier);
            List<GetLimitResp> limitResp;
            if (AssetTypeEnum.HEAVY.name().equals(lendMatchRequest.getAssetType())) {
                limitResp = loanMapService.heavyAccount(() -> checkAndGetLimit(lendMatchRequest), lendMatchRequest.getUid(), lendMatchRequest.getBizSerial());
            } else if (AssetTypeEnum.LIGHT.name().equals(lendMatchRequest.getAssetType())) {
                limitResp = loanMapService.lightAccount(() -> checkAndGetLimit(lendMatchRequest), lendMatchRequest.getUid(), lendMatchRequest.getBizSerial());
            } else {
                limitResp = checkAndGetLimit(lendMatchRequest);
            }

            // 2、调用风险阻断，并判断风险阻断状态
            LendMatchResponse lendRiskResponse = lendRiskBlockAndBuildExecuteItem(lendMatchRequest);
            LendBlockInfo blockInfo = Optional.ofNullable(lendRiskResponse.getLendBlockInfo()).orElse(LendBlockInfo.builder().build());

            // 被风险阻塞拦截，流程结束
            if (blockInfo != null && (RiskBizBlockType.FORCE_BLOCK.name().equals(blockInfo.getRiskBlockType()))) {
                lendRiskResponse.success();
                matchResponse = lendRiskResponse;
                StepBarrierTracker.stepNode(LendFirstNodeCode.lendengine_lendMatch_riskBizBlock_barrier);
                return lendRiskResponse;
            }

            // 3、调用路由
            StepBarrierTracker.stepNode(LendFirstNodeCode.lendengine_lendMatch_lendRoute_barrier);
            LendRouteResponse lendRouteResponse = this.lendRoute(lendMatchRequest);
            matchResponse = modelMapper.map(lendRouteResponse, LendMatchResponse.class);

            // 4、设置阻断信息 及 执行项到最终的response
            matchResponse.setLendBlockInfo(blockInfo);

            if (matchResponse.getMinLend() != null && limitResp.get(0).getRiskAvailableAcl().compareTo(matchResponse.getMinLend()) < 0) {
                StepBarrierTracker.stepNode(LendFirstNodeCode.lendengine_lendMatch_limitCheck_barrier);
                // 判断用户有无再借订单，如果无，返回一个错误码
                if (!validateLendingOrder(lendMatchRequest.getUid())) {
                    throw LendExceptionUtils.newClientException(ErrorCode.USER_AVAILABLE_LESS_MIN_AMOUNT_NO_LENDING_ORDERS);
                }
                throw LendExceptionUtils.newClientException(ErrorCode.USER_AVAILABLE_LESS_THAN_MIN_LOAN_AMOUNT);
            }

            // 正常不会为0，都是有响应码
            if (matchResponse.getRespCode() == 0) {
                matchResponse.success();
            }

            if (matchResponse.isSuccess()) {
                StepBarrierTracker.stepNode(LendFirstNodeCode.lendengine_lendMatch_end);
            }
        } catch (Exception e) {
            log.warn("lend match error.", e);
            matchResponse = respFail(e, matchResponse);
        } finally {
            this.saveMatchSerial(lendMatchRequest, matchResponse);
        }
        return matchResponse;
    }


    public LendMatchResponse lendRiskBlockAndBuildExecuteItem(LendMatchRequest lendMatchRequest) {
        LendMatchResponse matchResponse = LendMatchResponse.builder().build();

        // 风险阻断请求
        RiskBizBlockRespV2 lendRiskBlockResp = lendRiskBlock(lendMatchRequest);
        if (AssetTypeEnum.HEAVY.name().equals(lendMatchRequest.getAssetType())) {
            lendRiskBlockResp = loanMapService.heavyRiskBlock(()->lendRiskBlock(lendMatchRequest), lendMatchRequest.getUid(), lendMatchRequest.getBizSerial());
        } else if (AssetTypeEnum.LIGHT.name().equals(lendMatchRequest.getAssetType())) {
            lendRiskBlockResp = loanMapService.lightRiskBlock(()->lendRiskBlock(lendMatchRequest),lendMatchRequest.getUid(), lendMatchRequest.getBizSerial());
        } else{
            lendRiskBlockResp = lendRiskBlock(lendMatchRequest);
        }
        if (lendRiskBlockResp != null) {
            LendBlockInfo lendBlockInfo = LendBlockInfo.builder()
                    .riskBlockType(lendRiskBlockResp.getRiskBizBlockType())
                    .executionItems(buildRiskExecutionItem(lendRiskBlockResp))
                    .blockCodeList(lendRiskBlockResp.getBlockCodeList())
                    .riskRespCode(lendRiskBlockResp.getRespCode())
                    .reasonCode(lendRiskBlockResp.getReasonCode())
                    .extendInfoMap(lendRiskBlockResp.getExtendInfoMap())
                    .build();
            matchResponse.setLendBlockInfo(lendBlockInfo);
        }

        TraceLogData.stepTime(TraceNodeConstants.REALRISK_BLOCK);
        // 被风险阻塞拦截，流程结束
        if (lendRiskBlockResp != null && (RiskBizBlockType.FORCE_BLOCK.name().equals(lendRiskBlockResp.getRiskBizBlockType().trim()))) {
            return matchResponse;
        }

        LendBlockInfo blockInfo = Optional.ofNullable(matchResponse.getLendBlockInfo()).orElse(LendBlockInfo.builder().build());
        // 获取产品策略
        List<ExecutionItem> executionItems = blockInfo.getExecutionItems();
        if (CollectionUtils.isEmpty(executionItems)) {
            executionItems = new ArrayList<>();
        }
        executionItems.addAll(buildBusinessExecutionItem());
        blockInfo.setExecutionItems(executionItems);
        if (RiskBizBlockType.PASS.name().equals(blockInfo.getRiskBlockType())) {
            blockInfo.setRiskBlockType(RiskBizBlockType.RISK_BLOCK.name());
        }

        matchResponse.setLendBlockInfo(blockInfo);
        return matchResponse;
    }

    @Override
    public LendRouteResponse lendRoute(LendRouteRequest lendMatchRequest) {
        LendRouteResponse lendRouteResponse = null;
        if (StringUtils.equals(lendMatchRequest.getAssetType(), AssetTypeEnum.HEAVY.name())) {
            LendRouteV3Resp lendRouteV3Resp = lendEngineRouteFeignClient.lendRoute(JSON.parseObject(JSON.toJSONString(lendMatchRequest), Map.class));
            lendRouteResponse = modelMapper.map(lendRouteV3Resp, LendRouteResponse.class);

            List<RepayTypeBo> repayTypeBos =
                    Optional.ofNullable(lendRouteV3Resp.getRepayTypList())
                            .map(repayTypeBoV3s ->
                                    repayTypeBoV3s.stream().map(repayTypeBoV3 -> {
                                        RepayTypeBo repayTypeBo = modelMapper.map(repayTypeBoV3, RepayTypeBo.class);
                                        List<StageBo> stageBos = Optional.ofNullable(repayTypeBoV3.getStageBoV3List()).map(stageBoV3s ->
                                                stageBoV3s.stream().map(stageBoV3 -> modelMapper.map(stageBoV3, StageBo.class)).collect(Collectors.toList())
                                        ).orElse(null);
                                        repayTypeBo.setStageBoList(stageBos);
                                        return repayTypeBo;
                                    }).collect(Collectors.toList())
                            ).orElse(null);

            lendRouteResponse.setRepayTypeList(repayTypeBos);
        } else if (StringUtils.equals(lendMatchRequest.getAssetType(), AssetTypeEnum.LIGHT.name())) {
            LendRouteV3Resp lightLendRouteResp = lightLendRoute(lendMatchRequest);
            if ("v3".equals(lendMatchRequest.getServiceVersion())) {
                // 将lightLendResponse copy到lendRouteResponse
                return modelMapper.map(lightLendRouteResp, LendRouteResponse.class);
            }
            return lightLendRouteRespV3ToV2(lightLendRouteResp);
        }
        return lendRouteResponse;
    }

    /**
     * 风险阻断
     *
     * @param lendMatchRequest
     * @return
     */
    private RiskBizBlockRespV2 lendRiskBlock(LendMatchRequest lendMatchRequest) {
        // 是否需要调用风险阻断，前提是：1、重资产 2、无参
        boolean needCallRiskFlag = StringUtils.equals(lendMatchRequest.getAssetType(), AssetTypeEnum.HEAVY.name())
                && !isHaveLendParams(lendMatchRequest);
        lendMatchRequest.fetchExtendInfo().put("loanAssetType", lendMatchRequest.getAssetType());
        return needCallRiskFlag ? riskbizcoreFeignClient.riskBizBlockV2(buildRiskBizBlock(lendMatchRequest)) : null;
    }

    @Override
    public void saveMatchSerial(LendMatchRequest lendMatchRequest, LendMatchResponse matchResponse) {
        try {
            threadPoolTaskExecutor.execute(() -> {
                // 构建主表数据
                LendMatchSerial lendRouteSerial = buildLendRouteSerial(lendMatchRequest, matchResponse);
                // 构建字表数据
                List<LendExecutionItem> lendSupplementItems = obtainSupplementItems(lendMatchRequest, matchResponse);

                lendRouteSerialMapper.insertSelective(lendRouteSerial);
                lendSupplementItems.stream().forEach(supplementItem -> lendExecutionItemMapper.insertSelective(supplementItem));
            });
        } catch (Exception e) {
            log.warn("save lendRouteSerial error.", e);
        }
    }

    /**
     * 新的轻资产
     *
     * @param lendRouteRequest
     * @return
     */
    private LendRouteV3Resp lightLendRoute(LendRouteRequest lendRouteRequest) {
        LightLendRouteReq lightLendRouteReq = modelMapper.map(lendRouteRequest, LightLendRouteReq.class);
        lightLendRouteReq.setAllowPreLoan(0);
        LendRouteV3Resp lendRouteV3Resp = lendEngineRouteFeignClient.lendRoute(lightLendRouteReq);
        if (lendRouteV3Resp.isLightPreLoan()) { //老接口不支持预借款
            lendRouteV3Resp.setLoanAllow("0");
            lendRouteV3Resp.setLoanMsg("很抱歉，您暂时无法借款，立即申请更多额度吧");
            lendRouteV3Resp.setBanksInfo(null);
            lendRouteV3Resp.setAssetBank(null);
            lendRouteV3Resp.setAssetProductId(null);
        }
        return lendRouteV3Resp;
    }

    @Override
    public List<ExecutionItem> queryLendExecutionItem(String bizSerial) {
        if (Strings.isNullOrEmpty(bizSerial)) {
            log.error("queryLendExecutionItem bizSerial is null");
            return null;
        }

        LendExecutionItemExample example = new LendExecutionItemExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);

        List<LendExecutionItem> lendExecutionItems = lendExecutionItemMapper.selectByExample(example);
        List<ExecutionItem> executionItemList = Optional.ofNullable(lendExecutionItems)
                .map(itemList ->
                        itemList.stream().map(item -> ExecutionItem.builder()
                                .code(item.getExecutionCode())
                                .reason(item.getExecutionReason())
                                .type(item.getExecutionType())
                                .build()
                        ).collect(Collectors.toList())
                )
                .orElse(new ArrayList<>());
        executionItemList.addAll(buildBusinessExecutionItem());
        return executionItemList;
    }

    /**
     * 构建风控执行项
     *
     * @param lendRiskBlockResp
     * @return
     */
    public List<ExecutionItem> buildRiskExecutionItem(RiskBizBlockRespV2 lendRiskBlockResp) {
        List<ExecutionItem> supplementItems = new ArrayList<>();
        Optional.ofNullable(lendRiskBlockResp).ifPresent(blockResp -> {
            Optional.ofNullable(blockResp.getSupplementInfoTypeList()).ifPresent(supplementInfoTypeList -> {
                supplementItems.addAll(convertSuppleItem(supplementInfoTypeList, lendRiskBlockResp.getReasonCode(), ExecutionItemType.FORCE));
            });
            Optional.ofNullable(blockResp.getOtherSupplementInfoTypeList()).ifPresent(supplementInfoTypeList -> {
                // 判断下非强制补件 是否 已存在强制补件中， 避免执行项重复
                List<String> collect = supplementInfoTypeList.stream().filter(item -> !supplementItems.stream().anyMatch(ss -> ss.getCode().equals(item))).collect(Collectors.toList());
                supplementItems.addAll(convertSuppleItem(collect, lendRiskBlockResp.getReasonCode(), ExecutionItemType.COMMON));
            });
        });

        return supplementItems;
    }

    public List<ExecutionItem> convertSuppleItem(List<String> blockSupplementInfoTypeList, String reason, ExecutionItemType executionItemType) {
        List<ExecutionItem> executionItems = new ArrayList<>();
        Optional.ofNullable(blockSupplementInfoTypeList)
                .ifPresent(list ->
                        list.forEach(blockSupplementInfoType -> {
                            ExecutionItem executionItem = ExecutionItem.builder()
                                    .code(blockSupplementInfoType)
                                    .type(executionItemType.name())
                                    .build();
                            if (BlockSupplementInfoType.IDENTIFICATION_INFO.name().equals(blockSupplementInfoType)) {
                                executionItem.setReason(reason);
                            }
                            executionItems.add(executionItem);
                        })
                );

        return executionItems;
    }

    /**
     * 构建业务执行项
     *
     * @return
     */
    public List<ExecutionItem> buildBusinessExecutionItem() {
        return Stream.of(BusinessExecutionEnum.values()).map(item ->
                ExecutionItem.builder()
                        .code(item.name())
                        .type(ExecutionItemType.BUSINESS.name())
                        .build()
        ).collect(Collectors.toList());
    }

    private LendMatchSerial buildLendRouteSerial(LendMatchRequest lendMatchRequest, LendMatchResponse matchResponse) {
        LendMatchSerial lendRouteSerial = new LendMatchSerial();
        lendRouteSerial.setUid(lendMatchRequest.getUid());
        lendRouteSerial.setBizSerial(lendMatchRequest.getBizSerial());
        lendRouteSerial.setBizType(lendMatchRequest.getBizType());
        lendRouteSerial.setLendSource(lendMatchRequest.getLendSource());
        lendRouteSerial.setProductCd(lendMatchRequest.getProductCd());
        lendRouteSerial.setAssetType(lendMatchRequest.getAssetType());
        lendRouteSerial.setBlockStatus(org.apache.commons.lang3.StringUtils.left(matchResponse.getLendBlockInfo().getRiskBlockType(), 40));
        return lendRouteSerial;
    }

    private List<LendExecutionItem> obtainSupplementItems(LendMatchRequest lendMatchRequest, LendMatchResponse matchResponse) {
        final List<LendExecutionItem>[] lendSupplementItemList = new List[]{new ArrayList<>()};
        Optional.ofNullable(matchResponse).ifPresent(response -> {
            if (response.getLendBlockInfo() != null && !CollectionUtils.isEmpty(response.getLendBlockInfo().getExecutionItems())) {
                lendSupplementItemList[0] = response.getLendBlockInfo().getExecutionItems().stream()
                        .map(item -> convertSuppleItem(item, lendMatchRequest)).collect(Collectors.toList());
                ;
            }
        });

        return lendSupplementItemList[0];
    }

    /**
     * 获取资产额度
     *
     * @param lendMatchRequest
     * @return
     */
    public List<GetLimitResp> checkAndGetLimit(LendMatchRequest lendMatchRequest) {
        String accountType = LendConvertUtil.calcAccountType(lendMatchRequest.getAssetType(), lendMatchRequest.getBizType(), lendMatchRequest.getProductCd());
        // 查询额度
        List<GetLimitResp> limitRespList = creditAccountFeignClient.listLimitsV1(GetLimitReq.builder()
                .uid(lendMatchRequest.getUid())
                .businessTypes(Lists.newArrayList(accountType))
                .requireMarketLimit(false)
                .build());
        TraceLogData.stepTime(TraceNodeConstants.AVAILABLE_LIMIT_CHECK);
        if (CollectionUtils.isEmpty(limitRespList)) {
            throw LendExceptionUtils.newClientException(ErrorCode.QUERY_ACCOUNT_LIMIT_ERROR);
        }
        StepBarrierTracker.addField("availableLimit", limitRespList.get(0).getRiskAvailableAcl());
        //REQ-22208 重资产无差别删除 900004 逻辑
        if (org.apache.commons.lang3.StringUtils.isNotBlank(lendMatchRequest.getAssetType())
                && AssetTypeEnum.LIGHT.name().equals(lendMatchRequest.getAssetType())
                && !(limitRespList.get(0).getRiskAvailableAcl().compareTo(0) > 0)) {
            throw LendExceptionUtils.newClientException(ErrorCode.USER_AVAILABLE_NOT_ENOUGH);
        }
        return limitRespList;
    }

    private LendExecutionItem convertSuppleItem(ExecutionItem suppleItem, LendMatchRequest lendMatchRequest) {
        LendExecutionItem lendSupplementItem = new LendExecutionItem();
        lendSupplementItem.setBizSerial(lendMatchRequest.getBizSerial());
        lendSupplementItem.setUid(lendMatchRequest.getUid());
        lendSupplementItem.setExecutionCode(suppleItem.getCode());
        lendSupplementItem.setExecutionReason(suppleItem.getReason());
        lendSupplementItem.setExecutionType(suppleItem.getType());
        return lendSupplementItem;
    }

    /**
     * 借款分有参、无参调用
     *
     * @return
     */
    private boolean isHaveLendParams(LendMatchRequest lendMatchRequest) {
        return lendMatchRequest.getLendAmount() != null
                && lendMatchRequest.getStage() != null
                && lendMatchRequest.getRepayType() != null;
    }

    /**
     * 构造风控请求参数
     *
     * @param lendMatchRequest
     * @return
     */
    private RiskBizBlockReqV2 buildRiskBizBlock(LendMatchRequest lendMatchRequest) {
        return RiskBizBlockReqV2.builder()
                .uid(lendMatchRequest.getUid())
                .cjjId(lendMatchRequest.getCjjId())
                .deviceInfo(lendMatchRequest.getDeviceInfo())
                .requestChannel(REQUEST_CHANNEL)
                .businessType(lendMatchRequest.getBizType())
                .riskBlockEvent(RiskBlockEventEnum.LEND_RISK_BLOCK.name())
                .extendInfo(lendMatchRequest.getExtendInfo())
                .build();
    }

    private <T extends LendFacadeBaseResp> T respFail(Exception e, LendMatchResponse resp) {
        resp = Optional.ofNullable(resp).orElse(new LendMatchResponse());
        if (e instanceof CjjClientException) {
            resp.setRespCode(((CjjClientException) e).getCode());
            resp.setRespMsg(e.getMessage());
            LendBlockInfo blockInfo = LendBlockInfo.builder().build();
            blockInfo.setRiskBlockType(e.getMessage());
            resp.setLendBlockInfo(blockInfo);
        } else if (e instanceof HttpClientException && ((HttpClientException) e).getErrorResponse() != null) {
            ErrorResponse errorResponse = ((HttpClientException) e).getErrorResponse();
            resp.setRespCode(errorResponse.getCode());
            resp.setRespMsg(errorResponse.getMessage());
            LendBlockInfo blockInfo = LendBlockInfo.builder().build();
            blockInfo.setRiskBlockType(errorResponse.getMessage());
            resp.setLendBlockInfo(blockInfo);
        } else {
            resp.setRespCode(ErrorCode.SYSTEM_ERROR.getCode());
            resp.setRespMsg(ErrorCode.SYSTEM_ERROR.getMsg());
        }
        return (T) resp;
    }

    /**
     * 判断用户是否有再借订单
     * 核心订单数据中排除businessType=API_ASSET的订单，且订单的状态为放款中（LENDING）或逾期中（EXCEED）
     *
     * @param uid
     * @return
     */
    private boolean validateLendingOrder(String uid) {
        TNQBillRespFeign respFeign = queryTnqBill(uid, Lists.newArrayList("N", "O"));
        if (respFeign == null || CollectionUtils.isEmpty(respFeign.getLoanList())) {
            return false;
        }

        return respFeign.getLoanList().stream()
                .filter(item -> !AssetTagEnum.PRE_SOLD_LOAN_CORE.getTagType().equals(item.getProcessTagType()))
                .filter(item -> !BusinessTypeEnum.API_ASSET.name().equals(item.getBusinessType()))
                .count() > 0;
    }

    private TNQBillRespFeign queryTnqBill(String uid, List<String> statusList) {
        TNQBillReqFeign req = new TNQBillReqFeign();
        req.setUid(uid);
        req.setRange(ContractQueryRangeEnum.LOAN.getRange());
        if (!CollectionUtils.isEmpty(statusList)) {
            req.setStatuses(statusList);
        }
        TNQBillRespFeign tnqBillRespFeign = tnqBillClient.tnqBill(req);
        return tnqBillRespFeign;
    }

    private LendRouteResponse lightLendRouteRespV3ToV2(LendRouteV3Resp lightLendRouteResp) {
        LendRouteResponse lendRouteResponse = new LendMatchResponse();
        if (lightLendRouteResp.isLightPreLoan() || !StringUtils.equals("1", lightLendRouteResp.getLoanAllow())
                || CollectionUtils.isEmpty(lightLendRouteResp.getBanksInfo())) {
            lendRouteResponse.setRespCode(ErrorRspCode.LIGHT_FUND_LIST_EMPTY.getCode());
            lendRouteResponse.setRespMsg(ErrorRspCode.LIGHT_FUND_LIST_EMPTY.getMsg());
            return lendRouteResponse;
        }
        BankInfoBo bankInfoBo = lightLendRouteResp.getBanksInfo().stream().filter(x -> x.isEnable()).findFirst().orElse(null);
        if (bankInfoBo == null || CollectionUtils.isEmpty(bankInfoBo.getStageBos())) {
            lendRouteResponse.setRespCode(ErrorRspCode.LIGHT_FUND_LIST_EMPTY.getCode());
            lendRouteResponse.setRespMsg(ErrorRspCode.LIGHT_FUND_LIST_EMPTY.getMsg());
            return lendRouteResponse;
        }
        lendRouteResponse.success();
        lendRouteResponse.setMaxLend(bankInfoBo.getAvailableLimit());
        lendRouteResponse.setMinLend(bankInfoBo.getMinLoanAmount());
        lendRouteResponse.setAssetBank(bankInfoBo.getBank());
        lendRouteResponse.setAssetProductId(bankInfoBo.getAssetId());
        RepaymentEnum repayType = EnumUtils.getEnum(RepaymentEnum.class, bankInfoBo.getRepayType());
        if (repayType == null) {
            repayType = RepaymentEnum.PLAN_REPAY;
        }
        lendRouteResponse.setRepayTypeList(Lists.newArrayList(RepayTypeBo.builder().repayTypCode(repayType.name()).repayTypName(repayType.getCaption())
                .cornerMark(bankInfoBo.getCornerMark()).defaultRepay(true).enable(true).remark("提前还款正常计息,综合年化成本{nominalCost}").build()));
        lendRouteResponse.setStageList(bankInfoBo.getStageBos().stream().map(x -> modelMapper.map(x, StageBo.class)).collect(Collectors.toList()));
        lendRouteResponse.getStageList().get(0).setCornerMark("推荐");
        return lendRouteResponse;
    }

}
