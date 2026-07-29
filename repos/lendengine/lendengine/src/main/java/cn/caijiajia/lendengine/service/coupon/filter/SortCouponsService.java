package cn.caijiajia.lendengine.service.coupon.filter;


import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import cn.caijiajia.lendengine.service.coupon.AccountService;
import cn.caijiajia.lendengine.util.LEUtils;
import com.alibaba.fastjson.JSON;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 优惠券排序
 *
 * @author sjh
 * @date 2021/7/21 4:00 PM
 */
@Service
@Slf4j
public class SortCouponsService {
    @Autowired
    private AccountService accountService;

    @Resource(name = "couponTrialExecutor")
    private ThreadPoolTaskExecutor executor;

    /**
     * 优惠券最优解排序
     *
     * @param couponInfoList  优惠券列表
     * @param couponFilterReq 用户请求入参
     */
    public List<CouponInfoBo> sortCouponDomList(List<CouponInfoBo> couponInfoList, CouponFilterReq couponFilterReq) {
        //1 按effective分组
        Map<Boolean, List<CouponInfoBo>> map = couponInfoList.stream().collect(Collectors.partitioningBy(
                CouponInfoBo::getEffective));

        //不可用优惠券列表
        List<CouponInfoBo> unAbleCouponDomList = map.get(false);
        //可用优惠券里列表
        List<CouponInfoBo> ableCouponDomList = map.get(true);

        couponInfoList.clear();

        //2 可用优惠券列表获取折扣金额
        int ableSize = ableCouponDomList.size();
        if (ableSize > 0) {
            CountDownLatch countDownLatch = new CountDownLatch(ableSize);
            Long start = System.currentTimeMillis();
            List<Future<Map<String, LoanTrialResp>>> futures = new ArrayList<>(ableSize);

            for (CouponInfoBo couponInfoVo : ableCouponDomList) {
                futures.add(executor.submit(new CouponWorker(countDownLatch, couponInfoVo, couponFilterReq)));
            }
            try {
                if (countDownLatch.await(1, TimeUnit.SECONDS)) {
                    for (Future<Map<String, LoanTrialResp>> future : futures) {
                        Map<String, LoanTrialResp> tMap = future.get();
                        if (MapUtils.isNotEmpty(tMap)) {
                            Map.Entry<String, LoanTrialResp> next = tMap.entrySet().iterator().next();
                            for (CouponInfoBo couponInfoVo : ableCouponDomList) {
                                if (couponInfoVo.getCouponId().equals(next.getKey())) {
                                    couponInfoVo.setDiscountAmount(LEUtils.toStr(next.getValue().getDiscountAmount()));
                                    couponInfoVo.setActualAnnualFeeRate(LEUtils.toStr(next.getValue().getActualAnnualFeeRate()));
                                    break;
                                }
                            }
                        }
                    }
                } else {
                    log.warn("优惠券试算超时,uid:{}", couponFilterReq.getUid());
                }
            } catch (Exception e) {
                log.warn("优惠券试算异常" + e);
            }
            log.info("优惠券试算耗时" + (System.currentTimeMillis() - start) + "(ms)");
        }
        //3 排序
        /**
         * 可用券列表排序规则
         *
         * 按照实际减免金额由大到小降序排列
         * 对于实际减免金额相等的情况、按照会员券（若有）-其他券排列
         * 对于实际减免金额相等的情况，按照优惠券最低借款金额门槛由大到小降序排列
         * 对于实际减免金额相等、优惠券最低借款金额门槛相等的情况，按照优惠券到期日由近到远升序排列
         * 对于实际减免金额相等、优惠券最低借款金额门槛相等、优惠券到期日相同的情况，按照优惠券优惠最大面值由大到小降序排列
         * 对于实际减免金额相等、优惠券最低借款金额门槛相等、优惠券到期日相同、优惠券优惠最大面值相同的情况，优惠券顺序随机展示即可
         */
        log.info("ableCouponDomList可用券列表:{},uid:{},r_i:{}", JSON.toJSONString(ableCouponDomList), ParameterThreadLocal.getUid(), ParameterThreadLocal.getRequestId());
        ableCouponDomList = ableCouponDomList.stream()
                .sorted(Comparator.comparing((CouponInfoBo couponDomStream) -> LEUtils.covertStringToInteger(
                                couponDomStream.getDiscountAmount()), Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(x -> "VIPSHIP".equals(x.getCampaignCode()), Comparator.nullsFirst(Comparator.reverseOrder()))
                        .thenComparing(CouponInfoBo::getMinLoan, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(CouponInfoBo::getEffectiveTo, Comparator.nullsFirst(Comparator.naturalOrder()))
                        .thenComparing(CouponInfoBo::getValue, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
        couponInfoList.addAll(ableCouponDomList);

        couponInfoList.addAll(unAbleCouponDomList);
        return couponInfoList;
    }

    @Data
    @AllArgsConstructor
    public final class CouponWorker implements Callable<Map<String, LoanTrialResp>> {
        private CountDownLatch countDownLatch;
        private CouponInfoBo couponInfoBo;
        private CouponFilterReq couponFilterReq;

        @Override
        public Map<String, LoanTrialResp> call() {
            Map<String, LoanTrialResp> map = new HashMap<>();
            LoanTrialResp loanTrialResp = new LoanTrialResp();
            try {
                loanTrialResp = accountService.loanTrial(couponInfoBo, couponFilterReq);
            } catch (Exception e) {
                log.warn("优惠券ID:{},调用试算接口异常:{},uid:{}", couponInfoBo.getCouponId(), e, couponFilterReq.getUid());
            }
            map.put(couponInfoBo.getCouponId(), loanTrialResp);
            countDownLatch.countDown();
            return map;
        }
    }
}
