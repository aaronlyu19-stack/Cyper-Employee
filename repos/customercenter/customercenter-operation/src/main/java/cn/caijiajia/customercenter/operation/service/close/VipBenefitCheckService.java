package cn.caijiajia.customercenter.operation.service.close;

import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.vipship.common.resp.CanCancelAccountVipInfoResp;
import cn.caijiajia.vipship.feignclient.VipAccountFeignClient;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 功能描述：会员领域注销校验,需校验是否有未终态的会员和权益卡订单
 *
 * @author 陈敬轩
 * @date 2025/8/3 17:08
 */
@Service
@Slf4j
public class VipBenefitCheckService implements CloseCheckServiceInterface {

    // 权益类型
    public static final String VIP_ACCOUNT = "会员";

    @Resource
    private VipAccountFeignClient vipAccountFeignClient;

    @Override
    public SystemCheckResult checkClose(String uid) {
        SystemCheckResult checkResult = SystemCheckResult.builder()
                .systemType(getSystemType())
                .build();
        try {
            // 会员注销校验
            CanCancelAccountVipInfoResp vipCancelResp = vipAccountFeignClient.canCancelAccountVipInfo(uid);
            Boolean passed = vipCancelResp.getCanCancelAccount();
            // 注销通过
            if (passed.equals(Boolean.TRUE)) {
                checkResult.markAsPassed();
                return checkResult;
            }
            // 注销未通过
            CloseCheckDetail detail = buildVipCheckDetail(vipCancelResp);
            LogUtil.info("会员注销校验未通过", "checkClose", uid, detail);
            checkResult.markAsNotPassed(detail);
        } catch (Exception e) {
            LogUtil.warn("会员注销校验未通过", "checkClose", e, uid);
            checkResult.markAsFailed(e);
        }
        return checkResult;
    }

    /**
     * 构造会员注销校验详情
     *
     * @param vipCancelResp 会员校验结果
     * @return 会员注销校验详情
     */
    private CloseCheckDetail buildVipCheckDetail(CanCancelAccountVipInfoResp vipCancelResp) {
        List<CanCancelAccountVipInfoResp.Order> orders = vipCancelResp.getOrders();
        // 非终态会员订单列表
        List<CloseCheckDetail.VipOrder> vipOrders = orders.stream()
                .map(order -> CloseCheckDetail.VipOrder.builder()
                        .orderNo(order.getOrderNo())
                        .productClass(order.getProductClass())
                        .status(order.getStatus()).build())
                .collect(Collectors.toList());
        return CloseCheckDetail.builder()
                .vipOrders(vipOrders)
                .build();
    }

    /**
     * 获取系统类型
     *
     * @return 系统枚举
     */
    @Override
    public InternalCheckSystemEnum getSystemType() {
        return InternalCheckSystemEnum.VIP_BENEFIT;
    }

}
