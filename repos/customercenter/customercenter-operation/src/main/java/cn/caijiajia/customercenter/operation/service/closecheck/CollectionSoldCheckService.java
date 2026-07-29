package cn.caijiajia.customercenter.operation.service.closecheck;

import cn.caijiajia.customeroperation.common.enums.CloseCheckTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseAuditReport;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.hutool.core.util.StrUtil;
import com.google.common.base.Joiner;
import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 功能描述：出让订单检查
 *
 * @author 刘豪
 * @date 2024/5/24 16:29
 */

@Slf4j
@Service
public class CollectionSoldCheckService extends CheckService {
    public static final String SETTLED = "SETTLED";
    public static final String NOT_SETTLED = "NOT_SETTLED";
    public static final String NODE_SOLD_ORDER_REASON = "无出让订单";
    public static final String ALL_SOLD_SETTLED_REASON = "出让全部已结清";
    @Resource
    private LoanFeignClientProxy loanFeignClientProxy;

    @Resource
    private ListHubService listHubService;

    @Override
    public CustomerCloseAuditReport checkClose(String uid) {
        CustomerCloseAuditReport auditReport = CustomerCloseAuditReport.builder()
                .stepType(CloseCheckTypeEnum.SOLD.name())
                .stepName(CloseCheckTypeEnum.SOLD.getDesc())
                .customerUid(uid)
                .dataSource(Joiner.on(",").join("/loan/ordersInfo", "stageControllerProxy.getOrdersInfo"))
                .build();

        try {

            StageOrdersResp res = getSoldOrderList(uid);
            if (CollectionUtils.isEmpty(res.getOrdersInfoList())) {
                auditReport.setAuditFlag(true);
                auditReport.setAuditReason(NODE_SOLD_ORDER_REASON);
                return auditReport;
            }

            return generateSoldCheckReport(res, auditReport);


        } catch (Exception e) {
            log.warn("用户注销 - 失败 - uid: {} - 原因: {}", uid, e.getMessage(), e);
            auditReport.setAuditFlag(false);
            auditReport.setSkipAuditFlag(false);
            auditReport.setAuditReason(e.getMessage());
        }

        return auditReport;
    }

    /**
     * 生成出售检查报告。
     * 该方法通过对给定的订单信息进行结清状态检查，并根据检查结果生成相应报告。
     *
     * @param res         包含订单信息的响应对象，这些订单需要被检查结清状态。
     * @param auditReport 用于记录检查结果的审计报告对象。
     */
    private CustomerCloseAuditReport generateSoldCheckReport(StageOrdersResp res,
                                                             CustomerCloseAuditReport auditReport) {
        List<String> transferOrderNoList = res.getOrdersInfoList().stream()
                .map(OrdersInfo::getOrderNo)
                .collect(Collectors.toList());

        // 先在出让里查是否结清；如果没查到，就在诉讼里查是否结清
        Map<String, List<String>> resultMap = transferOrderNoList.stream()
                .map(orderNo -> {
                    String isSettled = SETTLED;
                    int transferStatus = listHubService.orderTransferStatusCheck(orderNo);
                    switch (transferStatus) {
                        case 0:
                            /*
                             * 针对未查询到出让状态的，再查询一次法诉订单
                             *
                             * 核销一般是法诉（也有可能资产包待转让，主要看是不是在法诉名单）
                             * 法诉结清的，未收到机构分润的我们在法诉名单更改标签“已结清” ，还在核销状态可以注销
                             * 法诉结清的，收到机构分润的核销标签我们修改为出让， 体现受让方， 转让名单出现出让_1可结清
                             */
                            isSettled = settledCheck(orderNo);
                            break;
                        case 1:
                            isSettled = SETTLED;
                            break;
                        case 2:
                            Preconditions.checkState(false, "%s - 出让未结清 - 具体订单:(%s)",
                                    auditReport.getStepName(), orderNo);
                            break;
                        default:
                            break;
                    }
                    return ImmutablePair.of(isSettled, orderNo);
                })
                .collect(Collectors.groupingBy(
                                ImmutablePair::getLeft,
                                Collectors.mapping(ImmutablePair::getRight, Collectors.toList())
                        )
                );

        if (resultMap.containsKey(NOT_SETTLED)) {
            auditReport.setAuditFlag(false);
            auditReport.setSkipAuditFlag(false);
            auditReport.setAuditReason(StrUtil.format("出让未结清 - 具体订单:{}", Joiner.on(",").join(resultMap.get(
                    NOT_SETTLED))));
            return auditReport;

        }
        auditReport.setAuditFlag(true);
        auditReport.setAuditReason(ALL_SOLD_SETTLED_REASON);
        return auditReport;

    }

    /**
     * 获取出让订单
     * 订单状态：
     * [
     * "WRITE_OFF",
     * "SOLD"
     * ]
     *
     * @param uid
     * @return
     */
    private StageOrdersResp getSoldOrderList(String uid) {
        StageOrdersResp res = null;
        String datasourceName = "通用查询订单信息-出让订单";

        try {
            res = loanFeignClientProxy.getOrdersInfo(uid, null, null, configs.getTransferStatusList(), null,
                    null); // 获取出让订单异常
        } catch (Exception e) {
            log.warn("{} - 请求失败 - {}", datasourceName, uid, e);
            Preconditions.checkState(false, "%s - 请求失败", datasourceName);
        }

        Preconditions.checkState(res != null, "%s - 返回为空(null)", datasourceName);
        return res;


    }


    /**
     * 出让结清判断
     *
     * @param orderNo 订单号
     * @return {@link String} 结清状态
     */
    private String settledCheck(String orderNo) {
        String isSettled = SETTLED;
        int lawsuitStatus = listHubService.orderLawsuitStatusCheck(orderNo);
        switch (lawsuitStatus) {
            case 0:
                break;
            case 1:
            case 3:
            case 4:
                isSettled = NOT_SETTLED;
                break;
            case 2:
                Preconditions.checkState(false, "通用查询订单信息-出让订单 - 请求失败");
                break;
            default:
                break;
        }
        return isSettled;
    }
}
