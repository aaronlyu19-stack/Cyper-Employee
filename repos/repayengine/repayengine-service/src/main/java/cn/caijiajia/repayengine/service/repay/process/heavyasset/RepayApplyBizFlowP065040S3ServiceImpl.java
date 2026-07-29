package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.common.resp.*;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.route.RepayChannelStrategyResp;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.deduct.dto.DeductBillComposeStorage;
import cn.caijiajia.repayengine.service.deduct.dto.DeductBillDefinition;
import cn.caijiajia.repayengine.service.deduct.util.DeductBillBuilder;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.middleware.validator.RepayPropertyValidator;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.billextend.RepayTrialResultComponent;
import cn.caijiajia.repayengine.service.route.decisionroute.repaychannel.RepayChannelStrategyRespParser;
import cn.caijiajia.repayengine.util.NumberUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * BY决策结果聚合拆扣款单
 *
 * @author limingliang
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP065040S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IRepayCommonTrialService repayTrialService;

    @Autowired
    private RepayPropertyValidator validator;
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private BankGateWayClient bankGateWayClient;
    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P065040S3;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "BY蚁盾决策结果聚合拆扣款单「P065040S3」异常");
            throw e;
        }
        return createSuccessProcessResult();
    }

    private void dealProcess(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        BaseRepaymentBill repaymentBill = RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());
        RepayChannelStrategyResp repayChannelStrategyResp = repaymentBill.getRepayChannelStrategyResp();
        RepayTrialBill repayTrialBill = repayTrialService.safetyGetOneByTrialBillNo(repaymentBill.getRepaymentBillNo());
        PayToolItem payToolItem = getPayTypeItem(repayApplyBo.getPayToolItemList());
        // todolml 需要考虑小贷ABS打标的兼容
        List<DeductBillDefinition> deductBillDefinitionList = resolveBillDefinitions(repayChannelStrategyResp, repayTrialBill, payToolItem.getPayType());
        try {
            checkDeductBillDefinitionList(deductBillDefinitionList);
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of(ErrorCode.REPAY_YIDUN_CONF_ERROR.getMsg(), deductBillDefinitionList));
            throw e;
        }
        List<DeductBill> deductBillList = resolveDeductBill(deductBillDefinitionList, repayTrialBill, repaymentBill, payToolItem);
        //因拆扣款单时按照策略返回的渠道拆，会出现策略输出的成分渠道无成分值，即该成分金额为0，会生成金额为0 的扣款单，此处过滤掉。
        deductBillList = deductBillList.stream().filter(deductBill -> deductBill.getDeductAmount() > 0).collect(Collectors.toList());
        //金额检查及随借随还则不进行限额拆单处理
        checkDeductBillAmount(repaymentBill, deductBillList);
        repayApplyBo.setCurrentDeductBillList(deductBillList);
    }

    private void checkDeductBillAmount(BaseRepaymentBill repaymentBill, List<DeductBill> deductBillList) {
        int deductBillAmountSum = deductBillList.stream().mapToInt(DeductBill::getDeductAmount).sum();
        int repaymentBillAmount = repaymentBill.getRepayAmount();
        if (deductBillAmountSum != repaymentBillAmount) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAY_BILL_AMOUNT_ERROR.getMsg(), "deductBillAmountSum:" + deductBillAmountSum + ", repaymentBillAmount:" + repaymentBillAmount));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_BILL_AMOUNT_ERROR);
        }
        List<StagePlanItem> stagePlanItemList = repaymentBill.getStageOrderItemList().stream().map(StageOrderItem::getStagePlanItemList).flatMap(Collection::stream).collect(Collectors.toList());
        //如果是随借随还则不进行限额拆单
        if(CollectionUtils.isNotEmpty(stagePlanItemList) && ProductEnum.ANY_REPAY.equals(stagePlanItemList.get(0).getProduct())){
            deductBillList.forEach(deductBill -> {
                deductBill.fetchExtInfo().setCanSplit(Boolean.FALSE);
                deductBill.fetchExtInfo().setBottomCanSplit(Boolean.FALSE);
            });
        }
    }

    /**
     * 根据 DeductBill 元数据定义等，构建 DeductBill
     */
    private List<DeductBill> resolveDeductBill(List<DeductBillDefinition> deductBillDefinitionList, RepayTrialBill repayTrialBill, BaseRepaymentBill repaymentBill, PayToolItem payToolItem) {
        List<RepayTrialV3Resp.StagePlanRepayComponent> stageOrderRepayComponentList = repayTrialBill.getTrialResultComponent().getStageOrderRepayComponentList().stream()
                .map(RepayTrialV3Resp.StageOrderRepayComponent::getStagePlanRepayComponentList)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());

        //线下还款指定扣款明细时
        if(CollectionUtils.isNotEmpty(repaymentBill.getDeductDetailInfos())){
            return repaymentBill.getDeductDetailInfos().stream().map(deductDetailInfo -> {
                return DeductBillBuilder.buildSpecifyDeductBill(deductDetailInfo,repaymentBill,payToolItem,stageOrderRepayComponentList);
            }).collect(Collectors.toList());
        }

        //其他场景按照策略结果处理
        List<DeductBillComposeStorage> deductBillComposeStorageList ;
        if(configFunctions.newSplitDeductStrategy(repaymentBill.getAssetBank(),repaymentBill.getAssetId())){
            deductBillComposeStorageList = buildDeductBillComposeStorage(deductBillDefinitionList, stageOrderRepayComponentList,repaymentBill);
        } else {
            deductBillComposeStorageList = assembleDeductBillComposeStorage(deductBillDefinitionList, stageOrderRepayComponentList);
        }
        return deductBillComposeStorageList.stream().filter(item -> MapUtils.isNotEmpty(item.getStagePlanRepayComponentMap()))
                .map(deductBillComposeStorage -> DeductBillBuilder.buildDeductBill(deductBillComposeStorage, repaymentBill, payToolItem))
                .collect(Collectors.toList());
    }


    private List<DeductBillComposeStorage> buildDeductBillComposeStorage(List<DeductBillDefinition> deductBillDefinitionList, List<RepayTrialV3Resp.StagePlanRepayComponent> stagePlanRepayComponentList,BaseRepaymentBill repaymentBill) {

        List<DeductBillComposeStorage> allDeductBillComposeStorageList  = Lists.newArrayList();
        //客账成分处理
        assembleCustomerAccountComponent(allDeductBillComposeStorageList,deductBillDefinitionList.stream().filter(item -> !item.getComponentsEnumList().contains(ComponentInfoEnum.FUND_DEDUCT)
                && !item.getComponentsEnumList().contains(ComponentInfoEnum.PAYMENT_DEDUCT)).collect(Collectors.toList()),stagePlanRepayComponentList);

        //资方扣款处理
        assembleFundDeductComponent(allDeductBillComposeStorageList,deductBillDefinitionList.stream()
                .filter(item -> item.getComponentsEnumList().contains(ComponentInfoEnum.FUND_DEDUCT)).collect(Collectors.toList()),stagePlanRepayComponentList,repaymentBill);

        //兜底扣款处理
        assemblePaymentDeductComponent(allDeductBillComposeStorageList,deductBillDefinitionList.stream()
                .filter(item -> item.getComponentsEnumList().contains(ComponentInfoEnum.PAYMENT_DEDUCT)).collect(Collectors.toList()),repaymentBill.getRepayAmount());

        return allDeductBillComposeStorageList;
    }


    private void assembleCustomerAccountComponent(List<DeductBillComposeStorage> allDeductBillComposeStorageList, List<DeductBillDefinition> deductBillDefinitionList, List<RepayTrialV3Resp.StagePlanRepayComponent> stagePlanRepayComponentList) {
        if(CollectionUtils.isEmpty(deductBillDefinitionList)) {
            return;
        }
        List<DeductBillComposeStorage> deductBillComposeStorageList = deductBillDefinitionList.stream().map(deductBillDefinition -> {
            DeductBillComposeStorage deductBillComposeStorage = new DeductBillComposeStorage();
            deductBillComposeStorage.setDeductBillDefinition(deductBillDefinition);
            deductBillComposeStorage.setStagePlanRepayComponentMap(Maps.newHashMap());
            return deductBillComposeStorage;
        }).collect(Collectors.toList());
        Map<ComponentInfoEnum, DeductBillComposeStorage> map = Maps.newHashMap();
        deductBillComposeStorageList.forEach(deductBillComposeStorage ->
                deductBillComposeStorage.getDeductBillDefinition().getComponentsEnumList().forEach(componentsEnum ->
                        map.put(componentsEnum, deductBillComposeStorage)));
        stagePlanRepayComponentList.forEach(stagePlanRepayComponent ->{
            List<RepayTotalComponentInfo> repayComponentInfoList = rebuildRepayTotalComponentInfo(stagePlanRepayComponent.getRepayComponentInfoList(),stagePlanRepayComponent.getSubRepayComponentInfo());
            repayComponentInfoList.forEach(repayComponentInfo ->
                    buildDeductBillComposeStorageByRepayComponent(repayComponentInfo, stagePlanRepayComponent, map));
        });

        allDeductBillComposeStorageList.addAll(deductBillComposeStorageList);
    }

    private void buildDeductBillComposeStorageByRepayComponent(RepayTotalComponentInfo repayComponentInfo, RepayTrialV3Resp.StagePlanRepayComponent stagePlanRepayComponent, Map<ComponentInfoEnum, DeductBillComposeStorage> map) {
        DeductBillComposeStorage storage;
        if (map.containsKey(ComponentInfoEnum.AMOUNT)) {
            storage = map.get(ComponentInfoEnum.AMOUNT);
        } else {
            storage = map.get(repayComponentInfo.getComponentsEnum());
        }
        if(storage == null){
            return;
        }
        if (!storage.getStagePlanRepayComponentMap().containsKey(stagePlanRepayComponent.getStagePlanNo())) {
            storage.getStagePlanRepayComponentMap().put(stagePlanRepayComponent.getStagePlanNo(), buildTemplateStagePlanRepayComponent(stagePlanRepayComponent));
        }
        storage.getStagePlanRepayComponentMap().get(stagePlanRepayComponent.getStagePlanNo()).getRepayComponentInfoList().add(buildRepayComponentInfo(repayComponentInfo));
    }



    private void assembleFundDeductComponent(List<DeductBillComposeStorage> allDeductBillComposeStorageList, List<DeductBillDefinition> deductBillDefinitionList, List<RepayTrialV3Resp.StagePlanRepayComponent> stagePlanRepayComponentList,BaseRepaymentBill repaymentBill) {
        if(CollectionUtils.isEmpty(deductBillDefinitionList)) {
            return;
        }

        List<String> orderNoList = stagePlanRepayComponentList.stream().map(RepayTrialV3Resp.StagePlanRepayComponent::getStageOrderNo).distinct().collect(Collectors.toList());
        if(orderNoList.size() > 1){
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_YIDUN_CONF_ERROR);
        }
        CommonRepayTrialResp commonRepayTrialResp = bankGateWayClient.commonTrial(CommonRepayTrialReq.builder()
                .bank(repaymentBill.getAssetBank().name())
                .orderNo(orderNoList.get(0))
                .stageNoList(stagePlanRepayComponentList.stream().map(RepayTrialV3Resp.StagePlanRepayComponent::getStageNo).collect(Collectors.toList()))
                .uid(repaymentBill.getUid())
                .build());
        if(commonRepayTrialResp == null || commonRepayTrialResp.getRepayAmount() == null || commonRepayTrialResp.getRepayAmount() <= 0){
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_RESULT_NOT_NULL,commonRepayTrialResp);
        }

        Map<String, StagePlanRepayTotalComponent>  fundDeductComponentMap = Maps.newHashMap();
        fundDeductComponentMap.put(ComponentInfoEnum.FUND_DEDUCT.name(),StagePlanRepayTotalComponent.builder()
                .repayComponentInfoList(Lists.newArrayList(RepayTotalComponentInfo.builder()
                        .componentsEnum(ComponentInfoEnum.AMOUNT)
                        .repayAmount(commonRepayTrialResp.getRepayAmount())
                        .build()))
                .build());


        allDeductBillComposeStorageList.add(DeductBillComposeStorage.builder()
                .deductBillDefinition(deductBillDefinitionList.get(0))
                .stagePlanRepayComponentMap(fundDeductComponentMap)
                .build());
    }

    private void assemblePaymentDeductComponent(List<DeductBillComposeStorage> allDeductBillComposeStorageList, List<DeductBillDefinition> deductBillDefinitionList, Integer repayAmount) {
        if(CollectionUtils.isEmpty(deductBillDefinitionList)) {
            return;
        }

        int calRepayAmount = allDeductBillComposeStorageList.stream().map(DeductBillComposeStorage::getStagePlanRepayComponentMap)
                .map(Map::values)
                .flatMap(Collection::stream)
                .map(StagePlanRepayTotalComponent::getRepayComponentInfoList)
                .flatMap(Collection::stream)
                .mapToInt(RepayTotalComponentInfo::getRepayAmount)
                .sum();

        if(calRepayAmount >= repayAmount){
            return;
        }

        Map<String, StagePlanRepayTotalComponent>  paymentDeductComponentMap = Maps.newHashMap();
        paymentDeductComponentMap.put(ComponentInfoEnum.PAYMENT_DEDUCT.name(),StagePlanRepayTotalComponent.builder()
                .repayComponentInfoList(Lists.newArrayList(RepayTotalComponentInfo.builder()
                        .componentsEnum(ComponentInfoEnum.AMOUNT)
                        .repayAmount(repayAmount - calRepayAmount)
                        .build()))
                .build());

        allDeductBillComposeStorageList.add(DeductBillComposeStorage.builder()
                .deductBillDefinition(deductBillDefinitionList.get(0))
                .stagePlanRepayComponentMap(paymentDeductComponentMap)
                .build());
    }


    private List<DeductBillComposeStorage> assembleDeductBillComposeStorage(List<DeductBillDefinition> deductBillDefinitionList, List<RepayTrialV3Resp.StagePlanRepayComponent> stagePlanRepayComponentList) {
        List<DeductBillComposeStorage> deductBillComposeStorageList = deductBillDefinitionList.stream().map(deductBillDefinition -> {
            DeductBillComposeStorage deductBillComposeStorage = new DeductBillComposeStorage();
            deductBillComposeStorage.setDeductBillDefinition(deductBillDefinition);
            deductBillComposeStorage.setStagePlanRepayComponentMap(Maps.newHashMap());
            return deductBillComposeStorage;
        }).collect(Collectors.toList());
        Map<ComponentInfoEnum, DeductBillComposeStorage> map = Maps.newHashMap();
        deductBillComposeStorageList.forEach(deductBillComposeStorage ->
                deductBillComposeStorage.getDeductBillDefinition().getComponentsEnumList().forEach(componentsEnum ->
                        map.put(componentsEnum, deductBillComposeStorage)));
        stagePlanRepayComponentList.forEach(stagePlanRepayComponent ->{
            List<RepayTotalComponentInfo> repayComponentInfoList = rebuildRepayTotalComponentInfo(stagePlanRepayComponent.getRepayComponentInfoList(),stagePlanRepayComponent.getSubRepayComponentInfo());
            repayComponentInfoList.forEach(repayComponentInfo ->
                    assembleDeductBillComposeStorageByRepayComponent(repayComponentInfo, stagePlanRepayComponent, map));
        });
        return deductBillComposeStorageList;
    }

    /**
     * 根据试算结果。整合各成分，即包含子成分时拍平为同级，其父成分设置为0
     * @return
     */
    private List<RepayTotalComponentInfo> rebuildRepayTotalComponentInfo(List<RepayComponentInfo> repayComponentInfoList, List<RepaySubComponentInfo> subRepayComponentInfoList) {
        List<RepayTotalComponentInfo> repayTotalComponentInfoList = Lists.newArrayList();
        repayComponentInfoList.forEach(repayComponentInfo -> {
            repayTotalComponentInfoList.add(RepayTotalComponentInfo.builder()
                    .componentsEnum(ComponentInfoEnum.valueOf(repayComponentInfo.getComponentsEnum().name()))
                    .repayAmount(repayComponentInfo.getRepayAmount())
                    .build());
        });
        if(CollectionUtils.isNotEmpty(subRepayComponentInfoList)){
            subRepayComponentInfoList.stream().filter(item -> item.getRepayAmount() > 0).forEach(subRepayComponentInfo -> {
                ComponentInfoEnum componentInfoEnum = ComponentInfoEnum.valueOf(subRepayComponentInfo.getComponentsEnum().name());
                //添加子成分
                repayTotalComponentInfoList.add(RepayTotalComponentInfo.builder()
                        .componentsEnum(componentInfoEnum)
                        .repayAmount(subRepayComponentInfo.getRepayAmount())
                        .build());
                //删除父成分
                repayTotalComponentInfoList.removeIf(item -> componentInfoEnum.getParentEnum() == item.getComponentsEnum());
            });
        }
        return repayTotalComponentInfoList;
    }

    private void assembleDeductBillComposeStorageByRepayComponent(RepayTotalComponentInfo repayComponentInfo, RepayTrialV3Resp.StagePlanRepayComponent stagePlanRepayComponent, Map<ComponentInfoEnum, DeductBillComposeStorage> map) {
        DeductBillComposeStorage storage;
        if (map.containsKey(ComponentInfoEnum.AMOUNT)) {
            storage = map.get(ComponentInfoEnum.AMOUNT);
        } else {
            storage = map.get(repayComponentInfo.getComponentsEnum());
        }
        if (!storage.getStagePlanRepayComponentMap().containsKey(stagePlanRepayComponent.getStagePlanNo())) {
            storage.getStagePlanRepayComponentMap().put(stagePlanRepayComponent.getStagePlanNo(), buildTemplateStagePlanRepayComponent(stagePlanRepayComponent));
        }
        storage.getStagePlanRepayComponentMap().get(stagePlanRepayComponent.getStagePlanNo()).getRepayComponentInfoList().add(buildRepayComponentInfo(repayComponentInfo));
    }

    private RepayTotalComponentInfo buildRepayComponentInfo(RepayTotalComponentInfo repayComponentInfo) {
        return JSON.parseObject(JSON.toJSONString(repayComponentInfo), RepayTotalComponentInfo.class);
    }

    private StagePlanRepayTotalComponent buildTemplateStagePlanRepayComponent(RepayTrialV3Resp.StagePlanRepayComponent stagePlanRepayComponent) {
        return StagePlanRepayTotalComponent.builder()
                .stageOrderNo(stagePlanRepayComponent.getStageOrderNo())
                .stagePlanNo(stagePlanRepayComponent.getStagePlanNo())
                .stageNo(stagePlanRepayComponent.getStageNo())
                .repayComponentInfoList(Lists.newArrayList())
                .build();
    }

    /**
     * 根据蚁盾决策结果，还款试算结果，支付工具等，构建「DeductBill 元数据定义」
     */
    private List<DeductBillDefinition> resolveBillDefinitions(RepayChannelStrategyResp repayChannelStrategyResp, RepayTrialBill repayTrialBill, PayType payType) {
        List<DeductBillDefinition> deductBillDefinitionList;
        if (payType == PayType.AO_OFFLINE_PAY || payType == PayType.WECHAT_PAY) {
            deductBillDefinitionList = RepayChannelStrategyRespParser.buildMergedDeductBillDefinition();
        } else {
            if(repayChannelStrategyResp == null){
                deductBillDefinitionList = RepayChannelStrategyRespParser.buildDeductBillDefinitionForSystemChannel();
            } else{
                deductBillDefinitionList = buildDebitCardDeductBillDefinition(repayChannelStrategyResp, repayTrialBill);
            }
        }
        deductBillDefinitionList.forEach(definition -> {
            definition.setDeductBillType(configFunctions.getDeductBillType(definition.getComponentsEnumList()));
        });

        deductBillDefinitionList.forEach(validator::validate);
        return deductBillDefinitionList;
    }

    /**
     * 从技术和业务角度对DeductBill定义结果进行校验，如果不符合业务设计或技术设计，则直接拦截
     */
    private void checkDeductBillDefinitionList(List<DeductBillDefinition> deductBillDefinitionList) {
        if (deductBillDefinitionList.stream().anyMatch(DeductBillDefinition::getThreeSplitAccount) && CollectionUtils.size(deductBillDefinitionList) > 1) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_YIDUN_CONF_ERROR);
        }
    }

    private void checkRepayComponent(RepayTrialResultComponent trialResultComponent, Map<ComponentInfoEnum, RepayChannelStrategyResp.RepayComponentInfo> repayComponentInfoMap) {
        if (repayComponentInfoMap.containsKey(ComponentInfoEnum.AMOUNT)) {
            return;
        }
        Map<ComponentsEnum, List<RepayComponentInfo>> componentsEnumListMap = trialResultComponent.getStageOrderRepayComponentList().stream()
                .map(RepayTrialV3Resp.StageOrderRepayComponent::getStagePlanRepayComponentList)
                .flatMap(Collection::stream)
                .map(RepayTrialV3Resp.StagePlanRepayComponent::getRepayComponentInfoList)
                .flatMap(Collection::stream)
                .filter(repayComponentInfo -> NumberUtils.intValue(repayComponentInfo.getRepayAmount()) != 0)
                .collect(Collectors.groupingBy(RepayComponentInfo::getComponentsEnum));
        for (ComponentsEnum componentsEnum : componentsEnumListMap.keySet()) {
            if (!repayComponentInfoMap.containsKey(ComponentInfoEnum.valueOf(componentsEnum.name()))){
                RE_LOG.warn(null, LogPayLoad.of(String.format(ErrorCode.REPAY_YIDUN_CONF_ERROR.getMsg(), componentsEnum), componentsEnumListMap));
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_YIDUN_CONF_ERROR, componentsEnum);
            }
        }
    }

    private List<DeductBillDefinition> buildDebitCardDeductBillDefinition(RepayChannelStrategyResp repayChannelStrategyResp, RepayTrialBill repayTrialBill) {
        return RepayChannelStrategyRespParser.resolveDeductBillDefinitionList(repayChannelStrategyResp);
    }

    private PayToolItem getPayTypeItem(List<PayToolItem> payToolItemList) {
        if (payToolItemList.size() != 1) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_PAY_TOOL_ERROR, JSON.toJSONString(payToolItemList));
        }
        return payToolItemList.get(0);
    }
}
