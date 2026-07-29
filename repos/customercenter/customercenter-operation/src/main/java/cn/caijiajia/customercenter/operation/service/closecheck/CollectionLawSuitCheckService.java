package cn.caijiajia.customercenter.operation.service.closecheck;

import cn.caijiajia.customeroperation.common.enums.CloseCheckTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseAuditReport;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.hutool.core.util.StrUtil;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 功能描述：注销校验诉讼
 *
 * @author 刘豪
 * @date 2024/5/24 16:13
 */
@Service
@Slf4j
public class CollectionLawSuitCheckService extends CheckService {
    public static final String LAWSUIT = "LAWSUIT";
    public static final String NOT_LAWSUIT = "NOT_LAWSUIT";
    public static final String SETTLE_REASON = "法诉已结清";
    public static final String NOT_SETTLE_REASON = "法诉未结清 - 具体订单:{}";
    public static final String NO_EXCEED_REASON = "无逾期订单，非法诉用户";
    @Resource
    private LoanFeignClientProxy loanFeignClientProxy;
    @Resource
    private ListHubService listHubService;

    private static final String DATA_SOURCE_NAME = "法诉催收检查";

    @Override
    public CustomerCloseAuditReport checkClose(String uid) {

        CustomerCloseAuditReport auditReport = CustomerCloseAuditReport.builder()
                .stepName(CloseCheckTypeEnum.COLLECTION.getDesc())
                .stepType(CloseCheckTypeEnum.COLLECTION.name())
                .customerUid(uid)
                .dataSource("/listhub/listContent/getContentList")
                .build();

        try {
            StageOrdersResp res = getExceedOrder(uid);
            if (CollectionUtils.isEmpty(res.getOrdersInfoList())) {
                auditReport.setAuditFlag(true);
                auditReport.setAuditReason(NO_EXCEED_REASON);
                return auditReport;
            }
            return generateCollectionReport(res, auditReport);

        } catch (Exception e) {
            if (isEnabled("users:tickets:cancellation:v2:exception_verbos")) {
                log.error("用户注销 - 失败 - uid: {} - 原因: {}", uid, e.getMessage(), e);
            } else {
                log.warn("用户注销 - 失败 - uid: {} - 原因: {}", uid, e.getMessage(), e);
            }

            auditReport.setAuditFlag(false);
            auditReport.setSkipAuditFlag(false);
            auditReport.setAuditReason(e.getMessage());
        }

        return auditReport;
    }

    /**
     * 获取催收诉讼订单检查报告
     * 根据平台平台返回的诉讼状态：
     * * 0 ：订单诉讼已结清
     * * 1 ：订单未诉讼
     * * 2 ：是否诉讼未确定
     * * 3 ：诉讼中
     * * 4 ：诉讼未结清
     *
     * @param res         逾期订单
     * @param auditReport 诉讼订单检查报告
     * @return 诉讼订单检查报告
     */
    private CustomerCloseAuditReport
    generateCollectionReport(StageOrdersResp res, CustomerCloseAuditReport auditReport) {
        Map<String, List<String>> resultMap = res.getOrdersInfoList().stream()
                .map(each -> {
                    String isLawsuit = LAWSUIT;
                    int lawsuitStatus = listHubService.orderLawsuitStatusCheck(each.getOrderNo());
                    switch (lawsuitStatus) {
                        case 0:
                        case 1:
                            isLawsuit = NOT_LAWSUIT;
                            break;
                        case 2:
                            Preconditions.checkState(false, "%s - 请求失败", DATA_SOURCE_NAME);
                            break;
                        case 3:
                        case 4:
                        default:
                            break;
                    }
                    return ImmutablePair.of(isLawsuit, each.getOrderNo());
                })
                .collect(Collectors.groupingBy(
                        ImmutablePair::getLeft,
                        Collectors.mapping(ImmutablePair::getRight, Collectors.toList())));

        if (resultMap.containsKey(LAWSUIT)) {
            auditReport.setAuditFlag(false);
            auditReport.setSkipAuditFlag(false);
            auditReport.setAuditReason(StrUtil.format(NOT_SETTLE_REASON, String.join(",", resultMap.get(
                    LAWSUIT))));
            return auditReport;
        }
        auditReport.setAuditFlag(true);
        auditReport.setAuditReason(SETTLE_REASON);
        return auditReport;
    }

    /**
     * 获取逾期订单
     *
     * @param uid 用户id
     * @return 逾期订单
     */
    private StageOrdersResp getExceedOrder(String uid) {
        StageOrdersResp res = null;
        try {
            res = loanFeignClientProxy.getOrdersInfo(uid, null, null,
                    Lists.newArrayList(StageOrderStatus.EXCEED.toString()), null, null); // 获取出让订单异常
        } catch (Exception e) {
            log.warn("{} - 请求失败 - {}", DATA_SOURCE_NAME, uid, e);
            Preconditions.checkState(false, "%s - 请求失败", DATA_SOURCE_NAME);
        }

        Preconditions.checkState(res != null, "%s - 返回为空(null)", DATA_SOURCE_NAME);
        return res;
    }
}
