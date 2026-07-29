package cn.caijiajia.channelcore.service.common.repay.impl;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.channelcore.constants.EventCode;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.mqdto.RebackNoticeMsg;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayNoticeService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.dict.starter.annotations.Dict;
import cn.caijiajia.dict.starter.entity.DictItem;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.msg.PlanRepayEnhanceDetail;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 还款通知
 */
@Slf4j
@Service
public class RepayNoticeServiceImpl implements IRepayNoticeService {

    /**
     * 默认错误信息
     */
    private static String DEFAULT_SAFETY_MSG_CODE = "DEFAULT";
    @Resource
    private IRepayBasicService repayBasicService;
    @Autowired
    private EventProducer eventProducer;
    @Autowired
    private ConfigsUtil configsUtil;
    @Dict(code = "REPAY_ERROR_MSG")
    private LinkedHashMap<String, DictItem> repayErrorMsg;

    /**
     * 用户主动还款有返现时通知用户,该方法发送了全部的还款事件,返现由事件平台过滤
     * @param repayApplyResult 还款结果
     */
    @Override
    public void rebackNotice(RepayApplyResultMsg repayApplyResult) {
        try {
            RepayOrder repayOrder = repayBasicService.queryByInnerSerial(repayApplyResult.getBizSerial());
            if(Objects.isNull(repayOrder)){
                log.info("[{}]非用户主动还款订单,无需处理返现通知",repayApplyResult.getBizSerial());
                return;
            }
            boolean inGray = configsUtil.commonInGray(CommonGraySwitch.REBACK_NOTICE_MSG, repayOrder.getChannel(), repayOrder.getUid());
            if(!inGray){
                return;
            }
            RebackNoticeMsg msg = buildRebackNoticeMsg(repayOrder, repayApplyResult);
            eventProducer.send(EventCode.USR_RPY_ACT_APIC, (new Date()).getTime(),repayOrder.getUid(), msg);
        }catch (Exception e){
            log.error("[{}]发送返现通知异常", repayApplyResult.getBizSerial(),e);
        }
    }

    private RebackNoticeMsg buildRebackNoticeMsg(RepayOrder repayOrder, RepayApplyResultMsg repayApplyResultResp) {
        String productcds = "";
        List<PlanRepayEnhanceDetail> repayEnhanceDetailList = repayApplyResultResp.getRepayEnhanceDetailList();
        if(CollectionUtils.isNotEmpty(repayEnhanceDetailList)){
            List<String> productcdList = repayEnhanceDetailList.stream().map(PlanRepayEnhanceDetail::getProductCd).distinct().collect(Collectors.toList());
            productcds = StringUtils.join(productcdList,",");
        }

        String safetyMsg = convertFailMsg(repayApplyResultResp.getStatus(),repayApplyResultResp.getStandardCodeList());

        return RebackNoticeMsg.builder()
                .uid(repayOrder.getUid())
                .channel(repayOrder.getChannel())
                .channel_group(configsUtil.getApiConfigMap(repayOrder.getChannel()))
                .productCds(productcds)
                .orderNo(repayOrder.getOrderNo())
                .repayStatus(repayApplyResultResp.getStatus().name())
                .failCauseForCustomer(safetyMsg)
                .repaySuccessAmount(repayApplyResultResp.getSuccessAmount())
                .repayFailureAmount(repayApplyResultResp.getFailureAmount())
                .reduceAmount(repayApplyResultResp.getReduceAmount())
                .rebackAmount(repayApplyResultResp.getRebackAmount())
                .rebackChannel(repayApplyResultResp.getRebackChannel())
                .repayWay(repayApplyResultResp.getRepayWay().name())
                .businessType("API_ASSET")
                .sceneCode(repayApplyResultResp.getSceneCode())
                .build();
    }

    private boolean isFailed(RepayStatus status){
        return RepayStatus.INIT_ABORT.equals(status) || RepayStatus.FAILURE.equals(status) || RepayStatus.PART_SUCCESS.equals(status);
    }

    private String convertFailMsg(RepayStatus repayStatus,List<String> standardCodeList){
        String safetyMsg = "";
        // 还款失败安全话术转换
        if (isFailed(repayStatus) && CollectionUtils.isNotEmpty(standardCodeList) && repayErrorMsg != null) {
            Collection<DictItem> dictItems = repayErrorMsg.values();
            if (CollectionUtils.isNotEmpty(dictItems)) {
                safetyMsg = dictItems.stream()
                        .filter(dictItem -> standardCodeList.contains(dictItem.getDictItemCode()))
                        .map(DictItem::getDictItemName)
                        .findFirst().orElse(null);
                if (StringUtils.isBlank(safetyMsg)) {
                    safetyMsg = dictItems.stream()
                            .filter(dictItem -> dictItem.getDictItemCode().equals(DEFAULT_SAFETY_MSG_CODE))
                            .map(DictItem::getDictItemName)
                            .findFirst().orElse(null);
                }
            }
        }
        return safetyMsg;
    }


}
