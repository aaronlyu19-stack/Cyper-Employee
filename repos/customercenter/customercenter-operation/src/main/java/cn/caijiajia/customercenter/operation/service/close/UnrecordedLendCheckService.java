package cn.caijiajia.customercenter.operation.service.close;

import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.lendengine.common.resp.OrderStatusCheckResp;
import cn.caijiajia.lendengine.feignclient.LendViewFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 功能描述：未入账订单注销校验，需校验是否有未终态的未入账订单
 *
 * @author 陈敬轩
 * @date 2025/8/3 17:08
 */
@Service
@Slf4j
public class UnrecordedLendCheckService implements CloseCheckServiceInterface {

    @Resource
    private LendViewFeignClient lendViewFeignClient;

    @Override
    public SystemCheckResult checkClose(String uid) {
        SystemCheckResult checkResult = SystemCheckResult.builder()
                .systemType(getSystemType())
                .build();
        try {
            // 获取未入账订单注销校验结果
            OrderStatusCheckResp orderStatusCheckResp = lendViewFeignClient.closeOrderStatusCheck(uid);
            Boolean passed = orderStatusCheckResp.getCanClose();
            // 校验通过
            if (passed.equals(Boolean.TRUE)) {
                checkResult.markAsPassed();
                return checkResult;
            }
            CloseCheckDetail detail = buildLendCheckDetail(orderStatusCheckResp);
            LogUtil.info("未入账订单注销校验未通过", "checkClose", uid, detail);
            checkResult.markAsNotPassed(detail);
        } catch (Exception e) {
            LogUtil.warn("未入账订单注销校验异常", "checkClose", e, uid);
            checkResult.markAsFailed(e);
        }
        return checkResult;
    }

    /**
     * 构造未入账订单注销校验详情
     *
     * @param orderStatusCheckResp 校验结果
     * @return 注销校验详情
     */
    private CloseCheckDetail buildLendCheckDetail(OrderStatusCheckResp orderStatusCheckResp) {
        List<CloseCheckDetail.UnrecordedOrderDetail> unrecordedOrders = orderStatusCheckResp.getUnfinishedOrders().stream()
                .map(order -> CloseCheckDetail.UnrecordedOrderDetail.builder()
                        .orderNo(order.getOrderNo())
                        .assetId(order.getAssetId())
                        .loanAmount(order.getLendAmount())
                        .build())
                .collect(Collectors.toList());
        CloseCheckDetail detail = CloseCheckDetail.builder()
                .unrecordedOrders(unrecordedOrders)
                .build();
        return detail;
    }

    /**
     * 获取系统类型
     *
     * @return 系统枚举
     */
    @Override
    public InternalCheckSystemEnum getSystemType() {
        return InternalCheckSystemEnum.UNRECORDED_LEND;
    }
}
