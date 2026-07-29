package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.gray.IGrayRouteService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialFormer;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.impl.*;
import cn.caijiajia.repayengine.service.route.grayroute.GrayRepayBizFlowRouteService;
import cn.caijiajia.repayengine.service.route.grayroute.GrayRouteOrderInfo;
import cn.caijiajia.repayengine.util.REUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import jodd.util.StringUtil;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @desc: 还款试算调用
 * @date: 2019-08-02 15:35
 * @author: lizhenjie
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayTrialBizFlowP010040ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private FeecalculatorRepayTrialTemplate feecalculatorRepayTrialTemplate;

    @Autowired
    private BgRepayTrialForLightAssetTemplate bgRepayTrialForLightAssetTemplate;

    @Autowired
    private BgRepayTrialForHeavyAssetTemplate bgRepayTrialForHeavyAssetTemplate;

    @Autowired
    private FeecalculatorRepayTrialForBillTemplate feecalculatorRepayTrialForBillTemplate;

    @Autowired
    private RepayTrialForGrayTemplate repayTrialForGrayTemplate;

    @Autowired
    private ConfigFunctions config;

    @Autowired
    private Configs configs;

    @Autowired
    private IGrayRouteService grayRouteService;

    @Autowired
    private GrayRepayBizFlowRouteService grayRepayBizFlowRouteService;


    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_TRIAL_PROCESS_NODE_P010040;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayTrialContext repayContext) {

        try {
            RepayTrialResp repayTrialResp = changeRepayTrialFormer(repayContext).doRepayTrial(repayContext);

            repayTrialResp.setUid(repayContext.getUid());
            repayTrialResp.setBizSerial(repayContext.getBizSerial());
            repayContext.setResp(repayTrialResp);
            return createSuccessProcessResult();
        }catch (Exception e){
            log.warn(e.getLocalizedMessage());
            return createErrorProcessResult(REUtils.mappingResultDesc(e.getMessage()));
        }
    }


    // 获取计算模板
    private RepayTrialFormer changeRepayTrialFormer(RepayTrialContext repayContext) {

        List<StageOrderWrapper> stageOrderWrapperList = repayContext.getBo().getStageOrderWrapperList();

        if (RepayCategory.isBill(repayContext.getBo().getRepayCategory())) {
            return feecalculatorRepayTrialForBillTemplate;
        }

        // 轻资产3.0灰度逻辑
        if (lightAssetRepayBizFlow_v3_0(repayContext)) {
            return bgRepayTrialForLightAssetTemplate;
        }

        // 灰度策略 不满足灰度直接直接按照原始数据封装返回 不进灰度，直接拼装返回
        if (!needRepayTrial(repayContext)) {
            return repayTrialForGrayTemplate;
        }


        // 下面都是灰度逻辑
        long lightAssetCount = stageOrderWrapperList.stream().filter(item -> Constant.LIGHT_ASSET.equals(item.getAssetsAttribute())).count();
        if (lightAssetCount > 0) {
            return bgRepayTrialForLightAssetTemplate;
        }

        long bgRepayTrial = stageOrderWrapperList.stream().filter(stageOrderWrapper -> config.bgRepayTrial(stageOrderWrapper.getBank())).count();
        if (bgRepayTrial > 0) {
            return bgRepayTrialForHeavyAssetTemplate;
        }

        return feecalculatorRepayTrialTemplate;
    }

    private Boolean needRepayTrial(RepayTrialContext repayContext) {
        List<GrayRouteOrderInfo> orderInfos = Lists.newArrayList();
        List<String> stageOrderNoList = Lists.newArrayList();
        repayContext.getBo().getStageOrderWrapperList().forEach(stageOrderWrapper -> {
            GrayRouteOrderInfo grayRouteOrderInfo = GrayRouteOrderInfo
                    .builder()
                    .firstInterestDate(stageOrderWrapper.getFirstInterestDate())
                    .bankAssertIdList(Lists.newArrayList(new StringBuffer(stageOrderWrapper.getBank().name()).append("-").append(stageOrderWrapper.getAssetId()).toString()))
                    .repaymentBankList(Lists.newArrayList(stageOrderWrapper.getBank().name()))
                    .build();
            stageOrderNoList.add(stageOrderWrapper.getOrderNo());
            orderInfos.add(grayRouteOrderInfo);
        });
        Boolean needRepayTrial = grayRepayBizFlowRouteService.repayUseBizFlow(configs, repayContext.getUid(), repayContext.getRepayWay().name(), repayContext.getRepayType().name(), orderInfos);

        Boolean isAnyRepayTrail = grayRouteService.switchForRepayAny(repayContext.getUid(), stageOrderNoList);
        return BooleanUtils.isTrue(needRepayTrial || isAnyRepayTrail);
    }


    private Boolean lightAssetRepayBizFlow_v3_0(RepayTrialContext repayContext) {

        Map<String, Object> map = configs.getLightAssetRepayApllyUseBizFlow();
        if (map.isEmpty()) {
            return false;
        }

        long lightAsset = repayContext.getBo().getStageOrderWrapperList().stream().filter(item -> Constant.LIGHT_ASSET.equals(item.getAssetsAttribute())).count();

        if (lightAsset <= 0) {
            return false;
        }

        List<String> repayWayList = (List<String>) map.get("repayWay");

        boolean repayWayUseBizFlow = false;
        for (String repayWay : repayWayList) {
            if(repayContext.getBo().getRepayWay()==null){
                //针对通过还款试算入口进入，没有还款方式的情况基于默认值
                repayContext.getBo().setRepayWay(RepayWay.MANUAL_REPAY);
            }
            if (repayWay.equals(repayContext.getBo().getRepayWay().name())) {
                repayWayUseBizFlow = true;
            }
        }

        // 资方->uid
        Map<String, List<String>> assetAndUidList = (Map<String, List<String>>) map.get("assetBank");//资方
        if (assetAndUidList == null || assetAndUidList.isEmpty()) {
            return false;
        }
        List<String> bankList = new ArrayList<>(assetAndUidList.keySet());//资方编号列表

        boolean uidPreFixUseBizFlow = false;
        List<String> banks = repayContext.getBo().getStageOrderWrapperList().stream().map(item -> item.getBank().name()).collect(Collectors.toList());
        if (bankList.containsAll(banks)) {
            int count = 0;
            for (String bank : banks) {
                List<String> uidPreFix = assetAndUidList.get(bank);
                if (CollectionUtils.isEmpty(uidPreFix)) {
                    count++;
                }
                for (String uidPre : uidPreFix) {
                    if (repayContext.getBo().getUid().startsWith(uidPre)) {
                        count++;
                        break;
                    }
                }
            }
            if (count == banks.size()) {
                uidPreFixUseBizFlow = true;
            }
        }

        return uidPreFixUseBizFlow && repayWayUseBizFlow;
    }

}
