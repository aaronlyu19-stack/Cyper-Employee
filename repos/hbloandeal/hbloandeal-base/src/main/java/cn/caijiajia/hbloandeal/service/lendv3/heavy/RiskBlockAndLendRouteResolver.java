package cn.caijiajia.hbloandeal.service.lendv3.heavy;


import cn.caijiajia.applycenter.feignclient.ApplycenterFeignClient;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.bo.supplement.SpecialBlockBo;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementBlockInfo;
import cn.caijiajia.hbloandeal.common.constants.HbloandealServiceMapConstant;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.EfuelFeignClient;
import cn.caijiajia.hbloandeal.lend.v2.common.LoanQuestion;
import cn.caijiajia.hbloandeal.lend.v2.common.SupplementCommonBo;
import cn.caijiajia.hbloandeal.lend.v2.common.SupplementLoanLogBo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v3.PositionGrayInfo;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.SupplementLoanService;
import cn.caijiajia.hbloandeal.service.lendApplet.AppletSupportService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolver;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.FeatureHubLendService;
import cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage.LendMatchManage;
import cn.caijiajia.hbloandeal.service.lendv4.riskBlock.LendBlockService;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import cn.caijiajia.lendengine.common.bo.ExecutionItemV2;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendfacade.common.bo.ExecutionItem;
import cn.caijiajia.lendfacade.common.bo.LendBlockInfo;
import cn.caijiajia.lendfacade.common.constans.ExecutionItemType;
import cn.caijiajia.lendfacade.common.resp.LendMatchResponse;
import cn.caijiajia.riskbizcore.common.bo.ContactSupplementResBo;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.assertj.core.util.Lists;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.hbloandeal.service.lendv3.common.LendV3Constants.FORCE_BLOCK;
import static cn.caijiajia.hbloandeal.service.lendv3.common.LendV3Constants.RISK_BLOCK;


/**
 * @author gyk
 * @describle: 重资产风险阻断策略
 */
@Slf4j
@Service
public class RiskBlockAndLendRouteResolver implements LendResolver<TryLendV2Req, TryLendV2Resp> {

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private LendPrepositionRecordService recordService;

    @Autowired
    private Configs configs;

    @Autowired
    private RiskBlockDealService riskBlockDealService;

    @Autowired
    private LendBlockService lendBlockService;

    @Autowired
    private AppletSupportService appletSupportService;

    @Autowired
    private FeatureHubLendService featureHubLendService;

    @Autowired
    private ApplycenterFeignClient applyCenterFeignClient;

    @Resource(name = "silenceActionThreadPoolTaskExecutor")
    private ThreadPoolTaskExecutor silenceActionThreadPoolTaskExecutor;

    private static final String PREPOSITION = "prePosition";
    private static final String POSTPOSITION = "postPosition";


    /**
     * 借款第一步处理逻辑
     * @param req 请求入参
     * @return 如果被拒或者需要补件会返回不为空；如果为空，需要异步进行静默补件流程
     */
    @Override
    public TryLendV2Resp resolveLendProcess(TryLendV2Req req) {

        TryLendV2Resp tryLendV2Resp;
        if (appletSupportService.isHitGray()) {
            //小程序逻辑
            tryLendV2Resp = resolveAppletProcess(req);
        }else {
            // app逻辑
            tryLendV2Resp = resolveLendV4Process(req);
        }
        // 不需要阻断的起一个异步线程，静默OCR识别
        asyncSilenceOcr(tryLendV2Resp, req.getUid(), req.getLoanLifeToken());
        return tryLendV2Resp;
    }

    /**
     * 小程序- 风险阻断处理
     *
     * @param req
     * @return TryLendV2Resp
     */
    private TryLendV2Resp resolveAppletProcess(TryLendV2Req req) {
        //借款前置流水表
        LendMatchV2Resp matchV2Resp = cacheService.queryLendMatchV2(req.getLoanLifeToken());
        log.info("借款小程序前置风险阻断lendMatch返回:{}", JSON.toJSONString(matchV2Resp));
        LendMatchV2Resp.LendRiskBlockRespForLendMatch lendRiskBlockResp = matchV2Resp.getLendRiskBlockResp();
        if (null == lendRiskBlockResp) {
            return null;
        }
        String riskBlockType = lendRiskBlockResp.getRiskBlockType();
        //获取补件列表
        List<ExecutionItemV2> executionItemV2List = lendRiskBlockResp.getExecutionItemV2List();

        //过滤获取风险补件列表
        executionItemV2List = lendBlockService.filterGetRiskItems(executionItemV2List);
        lendRiskBlockResp.setExecutionItemV2List(executionItemV2List);

        //处理通过
        if (LendRiskBlockType.PASS.name().equals(riskBlockType)) {
            return null;
        }
        //补件+阻断 当成阻断处理
        if (CollectionUtils.isNotEmpty(executionItemV2List) && LendRiskBlockType.BLOCK.name().equals(riskBlockType)) {
            return lendBlockService.dealForceBlock(req.getUid(), lendRiskBlockResp);
        }

        //补件 当成通过处理
        if (CollectionUtils.isNotEmpty(executionItemV2List)) {
            return null;
        }

        //处理纯阻断
        if (LendRiskBlockType.BLOCK.name().equals(riskBlockType)) {
            return lendBlockService.dealForceBlock(req.getUid(), lendRiskBlockResp);
        }
        return null;
    }


    /**
     * 借款4.0 - 风险阻断
     *
     * @param req
     * @return TryLendV2Resp
     */
    private TryLendV2Resp resolveLendV4Process(TryLendV2Req req) {
        long start = System.currentTimeMillis();
        //借款前置流水表
        LendMatchV2Resp matchV2Resp = cacheService.queryLendMatchV2(req.getLoanLifeToken());
        log.info("借款4.0前置风险阻断lendMatch返回:{}", JSON.toJSONString(matchV2Resp));
        LendMatchV2Resp.LendRiskBlockRespForLendMatch lendRiskBlockResp = matchV2Resp.getLendRiskBlockResp();
        if (null == lendRiskBlockResp) {
            return null;
        }
        String riskBlockType = lendRiskBlockResp.getRiskBlockType();
        //获取补件列表
        List<ExecutionItemV2> executionItemV2List = lendRiskBlockResp.getExecutionItemV2List();

        //过滤获取风险补件列表
        executionItemV2List = lendBlockService.filterGetRiskItems(executionItemV2List);

        // 借款5.0标识为true，则不支持通讯录
        if (BooleanUtils.isTrue(req.getLendV5Flag())){
            executionItemV2List = executionItemV2List.stream().filter(x -> !BlockSupplementInfoType.CONTACT_INFO.name().equals(x.getCode())).collect(Collectors.toList());
        }
        lendRiskBlockResp.setExecutionItemV2List(executionItemV2List);

        //前置补件-校验补件种类
        if (!lendBlockService.isSupportContact(executionItemV2List)) {
            return null;
        }
        //前置补件-校验补件类型
        if (!lendBlockService.isSupportRiskAndBlock(executionItemV2List, riskBlockType)) {
            return null;
        }
        log.info("前置过滤后的补件列表:{}", JSON.toJSONString(executionItemV2List));
        // 打印耗时排查日志，后续删除
        log.debug("trylend获取补件列表逻辑,资产类型:{},耗时：{}", req.getAccountType(), System.currentTimeMillis() - start);
        //不需要补件
        if (CollectionUtils.isEmpty(executionItemV2List)) {
            if (LendRiskBlockType.PASS.name().equals(riskBlockType)) {
                return null;
            }
            //强制阻断
            if (LendRiskBlockType.BLOCK.name().equals(riskBlockType)) {
                return lendBlockService.dealForceBlock(req.getUid(), lendRiskBlockResp);
            }
        }
        //需要补件
        return lendBlockService.dealRiskBlock(req, lendRiskBlockResp);
    }


    /**
     * 执行前置补件，借款3.0v
     */
    @Nullable
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_TRYLEND_SUPPLEMENT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public TryLendV2Resp tryLendSupplement(@FlowNodeBizData(type = ContextBizDataType.PROXY) TryLendV2Req req, SupplementLoanLogBo bo, LendPrepositionRecord record, String uid, SupplementBlockInfo supplementBlockInfo, List<ExecutionItem> preItems) {
        supplementBlockInfo.setSupplementItems(preItems);
        log.info("全链路，{}前置补件{}", uid, JSON.toJSONString(preItems));
        SupplementCommonBo supplementCommonBo = riskBlockDealService.dealRiskBlock(supplementBlockInfo, req.getUid(), bo);
        log.info("通讯里前置补件列表:{}", JSON.toJSONString(supplementCommonBo));
        //针对前置补件，返回补通讯录,做特殊逻辑处理
        supplementCommonBo = contactSupplement(req.getLoanLifeToken(), supplementCommonBo, record);
        if (null != supplementCommonBo) {
            //记录前置补件流水
            record.setReasonCode("888888");
            record.setReasonDesc("前置补件阻断");
            recordService.sendMetricsLogger(record);
            return (TryLendV2Resp) supplementCommonBo;
        }
        return null;
    }

    public SupplementCommonBo contactSupplement(String loanLifeToken, SupplementCommonBo supplementCommonBo, LendPrepositionRecord record) {
        List<String> contactSupplementAppFilter = configs.getContactSupplementAppFilter();

        if (null != supplementCommonBo && AppVersionConfig.supported(AppVersionEnum.CONTACT_SUPPLEMENT, configs)
                && (CollectionUtils.isNotEmpty(contactSupplementAppFilter) && contactSupplementAppFilter.contains(ParameterThreadLocal.getRequestChannel()))) {
            if (TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT.equals(supplementCommonBo.getNextStep())) {
                //说明是单个补件为通讯录,把通讯录相关信息放入缓存
                cacheService.cacheContactSupplement(loanLifeToken, supplementCommonBo);
                record.setReasonCode("600001");
                record.setReasonDesc("单补通讯录逻辑，正常进入借款页面");
                recordService.sendMetricsLogger(record);
                return null;
            }
        }
        return supplementCommonBo;
    }


    /**
     * 获取要进行执行的项
     * 前置执行的后置执行的
     *
     * @param position
     * @param preItems
     * @param postItems
     */
    public void pickRiskBlockItem(Map<String, List<String>> position, List<ExecutionItem> preItems, List<ExecutionItem> postItems, List<ExecutionItem> executionItems) {
        if (null == executionItems || CollectionUtils.isEmpty(executionItems)) {
            return;
        }
        List<String> prePositions = position.get(PREPOSITION);
        List<String> postPositions = position.get(POSTPOSITION);
        if (CollectionUtils.isNotEmpty(prePositions)) {
            for (String prePosition : prePositions) {
                List<ExecutionItem> preExecute = executionItems.stream().filter(x -> x.getCode().equals(prePosition)).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(preExecute)) {
                    preItems.addAll(preExecute);
                }
            }
        }
        if (CollectionUtils.isNotEmpty(postPositions)) {
            for (String postPosition : postPositions) {
                List<ExecutionItem> postExecute = executionItems.stream().filter(x -> x.getCode().equals(postPosition)).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(postExecute)) {
                    postItems.addAll(postExecute);
                }
            }
        }
    }

    /**
     * 特殊场景数据缓存
     *
     * @param loanLifeToken
     * @param items
     * @return
     */
    private List<ExecutionItem> cacheSpecialItems(String loanLifeToken, List<ExecutionItem> items, SupplementBlockInfo supplementBlockInfo, SupplementLoanLogBo bo) {
        List<ExecutionItem> exeItems = items;

        //解析联系人：根据le返回的信息组装个数和顺序，然后把联系人置换成一个     NEW_CONTACT_INFO
        List<String> blockContactType = Arrays.asList(BlockSupplementInfoType.CONTACT_1.name(), BlockSupplementInfoType.CONTACT_2.name(), BlockSupplementInfoType.CONTACT_3.name(), BlockSupplementInfoType.CONTACT_4.name());
        List<ExecutionItem> blockContactItems = items.stream().filter(x ->
                blockContactType.contains(x.getCode())).collect(Collectors.toList());
        ContactSupplementResBo conSupBo = getContactItem(blockContactItems);
        SpecialBlockBo specialBlockBo = new SpecialBlockBo();
        if (null != conSupBo) {
            String contactType = conSupBo.getForceContactCount() > 0 ? ExecutionItemType.FORCE.name() : ExecutionItemType.COMMON.name();
            exeItems = items.stream().filter(x ->
                    !blockContactType.contains(x.getCode())).collect(Collectors.toList());
            exeItems.add(ExecutionItem.builder().code(BlockSupplementInfoType.NEW_CONTACT_INFO.name()).type(contactType).build());
            supplementBlockInfo.setContact(conSupBo);
        }

        // 解析是否有修改手机号；
        List<ExecutionItem> modifyMobileItems = items.stream().filter(x ->
                BlockSupplementInfoType.MOBILE_PHONE_INFO.name().equals(x.getCode())).collect(Collectors.toList());

        if (CollectionUtils.isNotEmpty(modifyMobileItems)) {
            ExecutionItem executionItem = modifyMobileItems.get(0);
            //bo.setCodeSupp(ExecutionItemType.COMMON.name().equals(executionItem.getType())? );
            specialBlockBo.setChangeMobile(executionItem);
            cacheService.cacheLendBlockSpecialInfo(loanLifeToken, specialBlockBo);
        }

        return exeItems;
    }

    public ContactSupplementResBo getContactItem(List<ExecutionItem> blockContactItems) {
        if (CollectionUtils.isNotEmpty(blockContactItems)) {
            ContactSupplementResBo bo = new ContactSupplementResBo();
            int forceContactCount = 0;
            int optionalContactCount = 0;
            List<String> forceContactOrder = new ArrayList<>();
            List<String> optionalContactOrder = new ArrayList<>();
            for (ExecutionItem blockContactItem : blockContactItems) {
                String code = blockContactItem.getCode();
                switch (BlockSupplementInfoType.valueOf(blockContactItem.getCode())) {
                    case CONTACT_1:
                    case CONTACT_2:
                    case CONTACT_3:
                    case CONTACT_4:
                        if (ExecutionItemType.FORCE.name().equals(blockContactItem.getType())) {
                            forceContactCount++;
                            forceContactOrder.add(code.replace("CONTACT_", ""));
                        } else {
                            optionalContactCount++;
                            optionalContactOrder.add(code.replace("CONTACT_", ""));
                        }
                        break;
                    default:
                        break;
                }
            }
            bo.setForceContactCount(forceContactCount);
            bo.setOptionalContactCount(optionalContactCount);

            if (CollectionUtils.isNotEmpty(forceContactOrder)) {
                bo.setForceContactOrder(Joiner.on(",").join(forceContactOrder));
            }
            if (CollectionUtils.isNotEmpty(optionalContactOrder)) {
                bo.setOptionalContactOrder(Joiner.on(",").join(optionalContactOrder));
            }
            return bo;
        }
        return null;
    }

    /**
     * 补件所需特征平台调用
     */
    public boolean featureHubPosition(String uid, String tagId) {
        try {
            List tagIds = Lists.newArrayList(tagId);
            List<Map<String, String>> featureHubData = featureHubLendService.getFeatureValues(uid, Lists.newArrayList(tagId), configs.getConvenientFeatureHubTime());
            for (Map<String, String> map : featureHubData) {
                for (Map.Entry<String, String> entry : map.entrySet()) {
                    if (tagIds.contains(entry.getKey()) && "1".equals(entry.getValue())) {
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception e) {
            log.info("补件所需特征平台调用异常:{}", uid);
        }
        return true;
    }


    /**
     * 异步静默OCR识别身份证信息。
     * 此方法将提交一个任务到线程池中，以异步的方式进行身份证的OCR识别。
     * 不返回任何结果
     *
     * @param tryLendV2Resp 补件返回
     * @param uid           用户唯一标识符。
     * @param loanLifeToken 借款生命周期
     */
    private void asyncSilenceOcr(TryLendV2Resp tryLendV2Resp, String uid, String loanLifeToken) {
        if(null != tryLendV2Resp){
            return;
        }
        // 使用线程池执行OCR识别任务
        silenceActionThreadPoolTaskExecutor.execute(() -> {
            try {
                // 调用OCR服务进行身份证信息识别
                applyCenterFeignClient.silenceOcrIdCard(uid, loanLifeToken);
            } catch (Exception e) {
                log.error("silenceActionThreadPoolTaskExecutor error", e);
            }
        });
    }


}
