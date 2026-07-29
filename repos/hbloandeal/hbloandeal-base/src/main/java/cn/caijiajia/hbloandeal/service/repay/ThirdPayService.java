package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.enums.StageOrderStatus;
import cn.caijiajia.hbloandeal.config.ApiChannelCoreConfiguration;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.RepayFrontFeignClient;
import cn.caijiajia.hbloandeal.repay.bo.PendingRepayBuildBo;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.loancore.LoanCoreUtil;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayfront.common.req.RepayToolCheckReq;
import cn.caijiajia.repayfront.common.resp.repaytool.RepayToolCheckResp;
import cn.caijiajia.repayfront.common.resp.repaytool.RepayToolCheckWrapper;
import cn.caijiajia.tradeorder.common.req.view.PendingPlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.view.PendingPlanQueryResp;
import cn.caijiajia.tradeorder.common.resp.view.dom.PendingBillDom;
import cn.caijiajia.tradeorder.common.resp.view.dom.StageOrderDom;
import cn.caijiajia.tradeorder.feignclient.TradeViewFeignClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author shehong
 * @date 2019/7/16
 */
@Service
@Slf4j
public class ThirdPayService {

    @Autowired
    private Configs configs;

    @Autowired
    private RepayFrontFeignClient repayFrontFeignClient;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private ApiChannelCoreConfiguration apiChannelCoreConfiguration;

    @Resource
    private TradeViewFeignClient tradeViewFeignClient;

    @Autowired
    private LoanCoreUtil loanCoreUtil;

    public boolean isSupportOSAndVersionOfThirdPay() {
        String os = ParameterThreadLocal.getOs();
        Integer iv = ParameterThreadLocal.getIv();
        Map<String, Integer> supportOsAndVersion = configs.getThirdPaySupportOsAndVersion();
        if (MapUtils.isEmpty(supportOsAndVersion)) {
            return false;
        }
        return supportOsAndVersion.get(os) != null && supportOsAndVersion.get(os) <= iv;
    }

    public boolean isSupportWeChatPay(String bank) {
        List<String> banks = configs.getThirdPaySupportBanks();
        if (CollectionUtils.isEmpty(banks)) {
            return false;
        }
        return banks.contains(bank);
    }

    /**
     * 是否在微信支付是否支持走repayfront资方列表
     *
     * @param bank
     * @return
     */
    public boolean graySupportWeChatPay(String bank) {
        return configs.getThirdPayFromRepayFrontList() != null && configs.getThirdPayFromRepayFrontList().contains(bank);
    }

    /**
     * 判断微信支付是否支持
     *
     * @param repayToolCheckWrapperList
     * @return
     */
    public boolean supportWeChatPay(List<RepayToolCheckWrapper> repayToolCheckWrapperList) {
        if (CollectionUtils.isNotEmpty(repayToolCheckWrapperList)) {
            return repayToolCheckWrapperList.stream().anyMatch(repayToolCheckWrapper -> PayType.WECHAT_PAY.name().equals(repayToolCheckWrapper.getPayType())
                    && BooleanUtils.isTrue(repayToolCheckWrapper.getWeChat().getExposed())
                    && BooleanUtils.isTrue(repayToolCheckWrapper.getWeChat().getSupported()));
        }
        return false;
    }

    /**
     * 通过repayfront进行判断是否支持微信支付
     *
     * @param uid
     * @param orderNoList
     * @return
     */
    public List<RepayToolCheckWrapper> getThirdPayList(String uid, List<String> orderNoList) {

        List<RepayToolCheckReq.StageOrderInfo> stageOrderInfoList = getCheckBoFromOrderID(uid, orderNoList);
        if (CollectionUtils.isNotEmpty(stageOrderInfoList)) {
            RepayToolCheckResp repayToolCheckResp = repayFrontFeignClient.repayToolCheck(RepayToolCheckReq.builder()
                    .uid(uid)
                    .bizSerial(UUID.randomUUID().toString())
                    .stageOrderInfoList(stageOrderInfoList)
                    .build());
            if (repayToolCheckResp != null && CollectionUtils.isNotEmpty(repayToolCheckResp.getRepayToolCheckWrapperList()) && isSupportOSAndVersionOfThirdPay()) {
                return repayToolCheckResp.getRepayToolCheckWrapperList();
            }
        }
        return null;
    }

    /**
     * 通过repayfront进行判断是否支持三方支付
     *
     * @param uid
     * @param billCycle
     * @return
     */
    public List<RepayToolCheckWrapper> getThirdPayListEnjoyPay(String uid, List<String> billCycle) {
        if (CollectionUtils.isNotEmpty(billCycle)) {
            RepayToolCheckResp repayToolCheckResp = repayFrontFeignClient.repayToolCheck(RepayToolCheckReq.builder()
                    .uid(uid)
                    .billNoList(billCycle)
                    .bizSerial(UUID.randomUUID().toString())
                    .repayCategory(RepayCategory.BILL)
                    .build());
            if (repayToolCheckResp != null && CollectionUtils.isNotEmpty(repayToolCheckResp.getRepayToolCheckWrapperList()) && isSupportOSAndVersionOfThirdPay()) {
                return repayToolCheckResp.getRepayToolCheckWrapperList();
            }
        }
        return null;
    }

    /**
     * 获取repayCheck StageOrderInfo
     *
     * @param uid
     * @param orderNoList
     * @return
     */
    private List<RepayToolCheckReq.StageOrderInfo> getCheckBoFromOrderID(String uid, List<String> orderNoList) {
        //核心获取assetId
        StageOrdersResp stageOrdersResp = loanFeignClient.getOrdersInfo(uid, null,
                orderNoList, null, false, false);
        List<RepayToolCheckReq.StageOrderInfo> stageOrderInfoList = Lists.newArrayList();

        if (stageOrdersResp != null && CollectionUtils.isNotEmpty(stageOrdersResp.getOrdersInfoList())) {
            stageOrdersResp.getOrdersInfoList().forEach(ordersInfo -> {
                if (StageOrderStatus.EXCEED.name().equals(ordersInfo.getLendStatus())
                        || StageOrderStatus.LENDING.name().equals(ordersInfo.getLendStatus())) {
                    String assetId = "";
                    if (StringUtils.isEmpty(ordersInfo.getAssetId())) {
                        //核心获取不到
                        if (assetBankConfigService.isLightAssetBank(ordersInfo.getBank())) {
                            assetId = transLogService.getAssetIdByOrderNo(ordersInfo.getOrderNo());
                        }
                        //重资产assetId为bank
                        if (StringUtils.isEmpty(assetId)) {
                            assetId = ordersInfo.getBank();
                        }
                    } else {
                        assetId = ordersInfo.getAssetId();
                    }
                    stageOrderInfoList.add(RepayToolCheckReq.StageOrderInfo.builder()
                            .orderNo(ordersInfo.getOrderNo())
                            .assetBank(ordersInfo.getBank())
                            .assetId(assetId)
                            .build());
                }

            });
        }
        return stageOrderInfoList;
    }


    /**
     * 通过repayfront进行判断是否支持签约
     *
     * @param uid
     * @param pendingPlanQueryResp
     * @return
     */
    public List<RepayToolCheckWrapper> getThirdPaySignList(String uid, PendingPlanQueryResp pendingPlanQueryResp) {
        if (null == pendingPlanQueryResp) {
            PendingPlanQueryReq pendingPlanQueryReq = PendingPlanQueryReq.builder().uid(uid).excludeChannelList(apiChannelCoreConfiguration.filterChannelList()).dayInterval(0).build();
            pendingPlanQueryResp = tradeViewFeignClient.queryPendingPlans(pendingPlanQueryReq);
        }

        List<RepayToolCheckReq.StageOrderInfo> stageOrderInfoList = Lists.newArrayList();

        for (StageOrderDom stageOrderDom : pendingPlanQueryResp.getStageOrderDomList()) {
            stageOrderInfoList.add(RepayToolCheckReq.StageOrderInfo.builder()
                    .orderNo(stageOrderDom.getOrderNo())
                    .assetBank(stageOrderDom.getAssetBank())
                    .assetId(stageOrderDom.getAssetId())
                    .build());
        }
        if (null != pendingPlanQueryResp.getPendingBillDomList()) {

            List<String> billNos = pendingPlanQueryResp.getPendingBillDomList().stream().map(PendingBillDom::getStmtNo).collect(Collectors.toList());
            List<String> billOrderNoList = loanCoreUtil.getBillOrderNos(uid, billNos);
            List<RepayToolCheckReq.StageOrderInfo> billStageOrderInfos = getCheckBoFromOrderID(uid, billOrderNoList);
            stageOrderInfoList.addAll(billStageOrderInfos);
        }
        if (CollectionUtils.isNotEmpty(stageOrderInfoList)) {
            RepayToolCheckResp repayToolCheckResp = repayFrontFeignClient.repayToolCheck(RepayToolCheckReq.builder()
                    .uid(uid)
                    .bizSerial(UUID.randomUUID().toString())
                    .stageOrderInfoList(stageOrderInfoList)
                    .build());
            if (repayToolCheckResp != null && CollectionUtils.isNotEmpty(repayToolCheckResp.getRepayToolCheckWrapperList()) && isSupportOSAndVersionOfThirdPay()) {
                return repayToolCheckResp.getRepayToolCheckWrapperList();
            }
        }
        return null;
    }

}
