package cn.caijiajia.customercenter.operation.service.closecheck;

import cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum;
import cn.caijiajia.customeroperation.common.enums.CloseCheckTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseAuditReport;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import cn.caijiajia.tradeorder.feignclient.TradeViewFeignClient;
import cn.hutool.core.util.StrUtil;
import com.google.common.base.Joiner;
import com.google.common.base.Preconditions;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 功能描述：在贷订单校验
 *
 * @author 刘豪
 * @date 2024/5/24 16:00
 */
@Service
@Slf4j
public class OrderCheckService extends CheckService {

    public static final String TRADEORDER_VIEW = "/tradeorder/view/*";
    public static final String ASSET = "ASSET";
    public static final String ASSET_PRODUCT = "ASSET_PRODUCT";
    public static final String CLOSE_ORDER_REASON = "【允许注销】存在不合作资方未结清订单：{}";
    public static final String ALL_SETTLE_REASON = "无未结清订单";
    public static final String ENJOY_PAY_DETAIL = "还享花订单：未还总计{} 元";
    public static final String STAGORDER_DETAIL = "普通订单：未还 {} 笔，本金总计 {} 元";
    public static final String ORDER_REASON = "系统检测到您有未结清订单，暂无法注销：{}";
    public static final String ASSWER_FREE_URI = "/tradeorder/view/asset/free/{uid}";
    public static final String STAGE_ORDER_PLAN_URI = "/tradeorder/view/stageOrder/plan";
    public static final String DOWNGRADEORDER_REASON = "%d 个降级订单，具体:%s";
    @Resource

    private TradeViewFeignClient tradeViewFeignClient;

    /**
     * 检查用户关闭状态的审计报告。
     * <p>
     * 该方法首先构建一个初始的审计报告，然后逐步检查用户是否有未结清的订单或其他需要考虑的条件，
     * 根据检查的结果生成并返回相应的审计报告。
     * </p>
     *
     * @param uid 用户唯一标识符
     * @return CustomerCloseAuditReport 用户关闭状态的审计报告，包含了检查的结果和相关详情
     */
    @Override
    public CustomerCloseAuditReport checkClose(String uid) {

        //1. 构建初始的审计报告
        CustomerCloseAuditReport auditReport = CustomerCloseAuditReport.builder()
                .stepName(CloseCheckTypeEnum.LOAN.getDesc())
                .stepType(CloseCheckTypeEnum.LOAN.name())
                .customerUid(uid)
                .dataSource(TRADEORDER_VIEW)
                .build();
        try {


            //2. 检查用户是否有未结清订单
            CustomerCloseAuditReport freeAssetReport = checkFreeAsset(auditReport, uid);
            if (null != freeAssetReport) {
                return freeAssetReport;
            }

            //3. 获取用户未结清订单详情
            List<StagePlanDom> stagePlanDomList = getPendingOrder(uid);
            //暂存stagePlanDomList
            OrderInfo orderInfo = OrderInfo.builder().stagePlanDomList(stagePlanDomList).build();


            //4.  针对部分不合作资方白名单，不再需要校验是否结清
            CustomerCloseAuditReport closeAssetAuditReport = filterCloseAssetOrder(orderInfo, auditReport);
            if (null != closeAssetAuditReport) {
                return closeAssetAuditReport;
            }

            // 5. 生成最终的订单审计报告
            return generationOrderAuditReport(orderInfo.getStagePlanDomList(), auditReport);

        } catch (Exception e) {
            // 记录异常信息，并设置审计报告的相关字段
            log.warn("用户注销 - 失败 - uid: {} - 原因: {}", uid, e.getMessage(), e);
            auditReport.setAuditFlag(false);
            auditReport.setSkipAuditFlag(false);
            auditReport.setAuditReason(e.getMessage());
        }

        // 返回可能已经被修改的审计报告
        return auditReport;
    }


    /**
     * 生成订单审核报告。
     * 此方法主要功能是根据传入的阶段计划DOM列表，检查是未结清的还享花和非还享花订单，
     * 并据此生成客户关闭审核报告。
     *
     * @param stagePlanDomList 阶段计划DOM列表，包含账户类型和订单相关信息。
     * @param auditReport      客户关闭审核报告，用于输出审核结果。
     * @return 返回客户关闭审核报告。
     * @throws CjjClientException 如果存在降级订单或未知类型的特殊订单，抛出此异常。
     */
    private CustomerCloseAuditReport generationOrderAuditReport(List<StagePlanDom> stagePlanDomList,
                                                                CustomerCloseAuditReport auditReport) {
        // 5.1 检查是否存在降级订单
        List<String> downgradeOrder =
                stagePlanDomList.stream().filter(StagePlanDom::isDownGrading).map(StagePlanDom::getOrderNo).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(downgradeOrder)) {
            throw new CjjClientException(500, String.format(DOWNGRADEORDER_REASON, downgradeOrder.size(), Joiner.on("," +
                    " ").join(downgradeOrder)));
        }

        // 5.2 分类订单：还享花订单和非还享花订单
        List<StagePlanDom> enjoyPayList = new ArrayList<>();
        List<StagePlanDom> nonEnjoyPayList = new ArrayList<>();
        List<String> nonEnjoyPayOrderNoList = new ArrayList<>();
        for (StagePlanDom dom : stagePlanDomList) {
            if (BusinessTypeEnum.ENJOY_PAY.name().equals(dom.getAccountType())) {
                enjoyPayList.add(dom);
            } else if (dom.getOrderNo() != null && !nonEnjoyPayOrderNoList.contains(dom.getOrderNo())) {
                nonEnjoyPayOrderNoList.add(dom.getOrderNo());
                nonEnjoyPayList.add(dom);
            }
        }

        //5.3  计算未结清的还享花订单总额
        String enjoyPayStr = null;
        if (CollectionUtils.isNotEmpty(enjoyPayList)) {
            int totalLeftAmount = enjoyPayList.stream()
                    .filter(item -> item.getLeftAmount() != null)
                    .mapToInt(StagePlanDom::getLeftAmount)
                    .sum();
            enjoyPayStr = StrUtil.format(ENJOY_PAY_DETAIL, totalLeftAmount / 100);
        }

        // 5.4 计算未结清的非还享花订单本金总额
        String nonEnjoyPayStr = null;
        if (CollectionUtils.isNotEmpty(nonEnjoyPayList)) {
            int totalPrinciple = nonEnjoyPayList.stream()
                    .filter(item -> item.getOrderPrincipal() != null)
                    .mapToInt(StagePlanDom::getOrderPrincipal)
                    .sum();
            nonEnjoyPayStr = StrUtil.format(STAGORDER_DETAIL, nonEnjoyPayList.size(), totalPrinciple / 100);
        }

        // 5.5 组合还享花和非还享花订单的详情字符串
        String detailString = Joiner.on(";").skipNulls().join(enjoyPayStr, nonEnjoyPayStr);
        Preconditions.checkState(StringUtils.isNotBlank(detailString), "可能存在未知类型的特殊订单");

        // 设置审核报告的相关字段
        auditReport.setAuditFlag(false);
        auditReport.setSkipAuditFlag(false);
        auditReport.setAuditReason(StrUtil.format(ORDER_REASON, detailString));
        return auditReport;
    }

    /**
     * 判断用户是否有未结清订单
     *
     * @param uid         用户UID
     * @param auditReport 注销校验报告
     * @return 注销校验报告
     */
    private CustomerCloseAuditReport checkFreeAsset(CustomerCloseAuditReport auditReport, String uid) {
        Boolean freeAsset = null;
        String datasourceName = ASSWER_FREE_URI;
        try {
            // 判断用户是否有未结清订单
            freeAsset = tradeViewFeignClient.isFreeAsset(uid);
        } catch (Exception e) {
            log.warn("{} - 请求失败 - {}", datasourceName, uid, e);
            Preconditions.checkState(false, "%s - 请求失败", datasourceName);
        }

        Preconditions.checkState(freeAsset != null, "%s - 返回为空(null)", datasourceName);

        if (freeAsset) { // 没有未结清订单，直接返回
            auditReport.setAuditFlag(true);
            auditReport.setAuditReason(ALL_SETTLE_REASON);
            return auditReport;
        }
        return null;
    }


    /**
     * 获取未结清订单分期信息
     *
     * @param uid 用户ID
     * @return 未结清订单分期信息列表
     */
    private List<StagePlanDom> getPendingOrder(String uid) {
        List<StagePlanDom> stagePlanDomList = null;
        String datasourceName = null;
        try {
            // 判断用户是否有未结清订单
            datasourceName = STAGE_ORDER_PLAN_URI;
            StagePlanQueryReq req = StagePlanQueryReq.builder()
                    .uid(uid)
                    .fetchPendingPlan(true)
                    .build();
            stagePlanDomList = tradeViewFeignClient.queryStagePlan(req);

        } catch (Exception e) {
            log.warn("{} - 请求失败 - {}", datasourceName, uid, e);
            Preconditions.checkState(false, "%s - 请求失败", datasourceName);
        }

        Preconditions.checkState(stagePlanDomList != null, "%s - 返回为空(null)", datasourceName);

        Preconditions.checkState(CollectionUtils.isNotEmpty(stagePlanDomList), "订单分期可能未生成)");
        return stagePlanDomList;
    }

    /**
     * 资方业务不合作处理，过滤掉不合作资方，如果订单过滤完为空，则直接返回记录
     *
     * @param orderInfo 未接结清订单
     * @param auditReport      报告
     * @return 正常过滤返回null;如果订单过滤完为空，则直接返回记录
     */
    private CustomerCloseAuditReport filterCloseAssetOrder(OrderInfo orderInfo,
                                                           CustomerCloseAuditReport auditReport) {
        String note = null;
        List<StagePlanDom> stagePlanDomList = orderInfo.getStagePlanDomList();
        Map<String, List<String>> assetFilterMap = configs.getAssetFilterMap();
        if (MapUtils.isEmpty(assetFilterMap)) {
            return null;
        }
        List<String> assetList = assetFilterMap.get(ASSET);
        Set<String> filterOrderSet = new HashSet<>();
        if (CollectionUtils.isNotEmpty(assetList)
                && CollectionUtils.isNotEmpty(stagePlanDomList)) {
            stagePlanDomList = stagePlanDomList.stream()
                    .filter(each -> {
                        if (!assetList.contains(each.getAssetBank())) {
                            return true;
                        }
                        filterOrderSet.add(each.getOrderNo());
                        return false;
                    })
                    .collect(Collectors.toList());
        }

        List<String> assetPruductList = assetFilterMap.get(ASSET_PRODUCT);
        if (CollectionUtils.isNotEmpty(assetPruductList)
                && CollectionUtils.isNotEmpty(stagePlanDomList)) {
            stagePlanDomList = stagePlanDomList.stream()
                    .filter(each -> {
                        if (!assetPruductList.contains(each.getAssetProductId())) {
                            return true;
                        }
                        filterOrderSet.add(each.getOrderNo());
                        return false;
                    })
                    .collect(Collectors.toList());
        }
        if (CollectionUtils.isNotEmpty(filterOrderSet)) {
            note = StrUtil.format(CLOSE_ORDER_REASON, Joiner.on(",").skipNulls().join(filterOrderSet));
        }
        if (CollectionUtils.isEmpty(stagePlanDomList)) {
            auditReport.setAuditFlag(true);
            auditReport.setAuditReason(null);
            auditReport.setNote(note);
            return auditReport;
        }
        orderInfo.setStagePlanDomList(stagePlanDomList);
        return null;
    }
    //内部类OrderInfo
    @Builder
    @Getter
    @Setter
    protected static class OrderInfo {
       List<StagePlanDom> stagePlanDomList;
    }
}
