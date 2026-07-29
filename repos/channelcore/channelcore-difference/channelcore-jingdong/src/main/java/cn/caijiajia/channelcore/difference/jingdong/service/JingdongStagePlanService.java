package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.utils.DateUtil;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2023/11/20 14:37
 */
@Service
public class JingdongStagePlanService {

    /**
     * INIT 未到还款日
     * OVERDUE 已逾期
     * PARTPAY 部分还款
     * PAID 已还款
     */
    public String convertPlanStatus(OrderPlanResp planResp) {
        if ("PAY_OFF".equals(planResp.getLendStatus()) || Indicator.Y.name().equals(planResp.getSoldPayoff())) {
            return "PAID";
        } else {
            if (!"M0".equals(planResp.getExceedStatus())) {
                return "OVERDUE";
            } else {
                if (0 < planResp.getPaidAmount()) {
                    return "PARTPAY";
                } else {
                    return "INIT";
                }
            }
        }
    }

    /**
     * 实时还款信息处理
     * repaidAt 实际还款日
     * soldPayoffTime 出让结清时间
     *
     * @param planResp 订单计划响应对象，包含还款时间信息
     * @return 转换后的日期字符串，如果没有有效信息则返回null
     */
    public String  repaymentRealTime(OrderPlanResp planResp){
        if(Objects.nonNull(planResp.getRepaidAt())){
            return DateUtil.convertSimpleTimeString(planResp.getRepaidAt());
        }

        if(Objects.nonNull(planResp.getSoldPayoffTime())){
            return DateUtil.convertSimpleTimeString(planResp.getSoldPayoffTime());
        }
        return null;
    }
}
