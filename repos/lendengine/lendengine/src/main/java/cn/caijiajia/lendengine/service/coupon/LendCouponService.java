package cn.caijiajia.lendengine.service.coupon;

import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.constant.CouponUseLimitEnum;
import cn.caijiajia.lendengine.common.req.CouponAvailableReq;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendcommonservice.util.SpringContextHelper;
import cn.caijiajia.lendengine.service.coupon.check.CouponUseLimitCheck;
import cn.caijiajia.lendengine.service.coupon.filter.HbAvailableCouponFilterService;
import cn.caijiajia.lendengine.util.LEUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 借款优惠券处理服务
 *
 * @author 黄昊
 * @date 2024/6/18 2:17 PM
 */
@Service
@Slf4j
public class LendCouponService {

    @Autowired
    private HbAvailableCouponFilterService hbAvailableCouponFilterService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private Configs configs;

    @Resource(name = "couponTrialExecutor")
    private ThreadPoolTaskExecutor executor;


    /**
     * @param couponAvailableReq 营销券入参
     * @return 营销券返回
     */
    public List<CouponInfoBo> getMarketCouponInfo(CouponAvailableReq couponAvailableReq) {
        //可用优惠券列表
        if (CollectionUtils.isEmpty(couponAvailableReq.getAbleCouponDomList())) {
            return new ArrayList<>();
        }
        List<CouponInfoBo> ableCouponDomList = couponAvailableReq.getAbleCouponDomList();
        CouponFilterReq couponFilterReq = new CouponFilterReq();
        BeanUtils.copyProperties(couponAvailableReq, couponFilterReq);

        //优惠券限制使用条件,如果全部为不可用返回
        couponUseConditions(ableCouponDomList, couponFilterReq);
        if (ableCouponDomList.stream().allMatch(couponInfoVo -> couponInfoVo.getEffective().equals(false))) {
            return ableCouponDomList;
        }

        List<CouponInfoBo> ableCouponList = ableCouponDomList.stream().filter(couponInfoVo -> couponInfoVo.getEffective().equals(true)).collect(Collectors.toList());
        List<CouponInfoBo> unAbleCouponList = ableCouponDomList.stream().filter(couponInfoVo -> couponInfoVo.getEffective().equals(false)).collect(Collectors.toList());


        //可用优惠券列表获取折扣金额
        int ableSize = ableCouponList.size();
        if (ableSize == 0) {
            List<CouponInfoBo> allCouponList = new ArrayList<>();
            allCouponList.addAll(ableCouponList);
            allCouponList.addAll(unAbleCouponList);
            return allCouponList;
        }

        CountDownLatch countDownLatch = new CountDownLatch(ableSize);
        long start = System.currentTimeMillis();
        List<Future<Map<String, Integer>>> futures = new ArrayList<>(ableSize);
        for (CouponInfoBo couponInfoVo : ableCouponList) {
            futures.add(executor.submit(new CouponWorker(countDownLatch, couponInfoVo, couponFilterReq)));
        }
        try {
            if (!countDownLatch.await(configs.getMarketCouponLoanTrialWaiting(), TimeUnit.MILLISECONDS)) {
                log.warn("优惠券试算超时");
            }
            for (Future<Map<String, Integer>> future : futures) {
                Map<String, Integer> tMap = future.get();
                if (MapUtils.isEmpty(tMap)) {
                    continue;
                }
                Map.Entry<String, Integer> next = tMap.entrySet().iterator().next();
                for (CouponInfoBo couponInfoVo : ableCouponList) {
                    if (couponInfoVo.getCouponId().equals(next.getKey())) {
                        couponInfoVo.setDiscountAmount(LEUtils.toStr(next.getValue()));
                        break;
                    }
                }
            }

        } catch (Exception e) {
            log.warn("优惠券试算异常" + e);
        }
        log.info("优惠券试算耗时" + (System.currentTimeMillis() - start) + "(ms)");

        List<CouponInfoBo> allCouponList = new ArrayList<>();
        allCouponList.addAll(ableCouponList);
        allCouponList.addAll(unAbleCouponList);
        return allCouponList;

    }

    /**
     * 优惠券限制使用条件
     *
     * @param ableCouponDomList 可用券列表
     * @param couponFilterReq   优惠券入参
     */
    private void couponUseConditions(List<CouponInfoBo> ableCouponDomList, CouponFilterReq couponFilterReq) {
        ableCouponDomList.forEach(couponInfoVo -> {
            List<UseConditionsBo> useConditions = couponInfoVo.getUseConditionInfo();
            if (CollectionUtils.isEmpty(useConditions)) {
                return;
            }

            // 根据还呗借款限制使用条件，获取对应的限制项进行校验
            UseConditionsBo useConditionsInfo = useConditions.get(0);
            couponInfoVo.setMinLoan(useConditionsInfo.getMinLoan());
            List<String> useCheckList = hbAvailableCouponFilterService.hbBuildUseCheckList(useConditionsInfo, couponInfoVo);
            if (CollectionUtils.isEmpty(useCheckList)) {
                return;
            }

            // 营销优惠券各项检查，只要有一项不满足就不可用
            marketCouponCheckList(useCheckList, couponFilterReq, useConditionsInfo, couponInfoVo);
        });
    }

    /**
     * 营销优惠券各项检查
     *
     * @param useCheckList      检验项
     * @param couponFilterReq   优惠券是否可用入参
     * @param useConditionsInfo 优惠券限制信息
     * @param couponInfoBo      优惠券详情信息
     */
    private void marketCouponCheckList(List<String> useCheckList, CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {
        // 营销优惠券检查去掉资金方优惠券检查
        useCheckList.remove(CouponUseLimitEnum.ASSET_BANK_COUPON_SUPPORT.getFilterServiceBeanName());
        // 只要有一项不满足就不可用
        for (String useCheckInfo : useCheckList) {
            CouponUseLimitCheck couponUseLimitCheck = SpringContextHelper.getBean(useCheckInfo);
            boolean checkResult;
            try {
                checkResult = couponUseLimitCheck.couponUseCheck(couponFilterReq, useConditionsInfo, couponInfoBo);
            } catch (Exception e) {
                log.error("营销优惠券信息校验异常,uid:{},券信息:{},校验项:{}", couponFilterReq.getUid(), couponInfoBo, useCheckInfo, e);
                couponInfoBo.setEffective(false);
                break;
            }
            if (checkResult) {
                couponInfoBo.setEffective(true);
                couponInfoBo.setDisableMsg(null);
            } else {
                couponInfoBo.setEffective(false);
                log.info("营销优惠券信息校验不通过,uid:{},券信息:{},校验项:{}", couponFilterReq.getUid(), couponInfoBo, useCheckInfo);
                break;
            }
        }
    }

    @Data
    @AllArgsConstructor
    public final class CouponWorker implements Callable<Map<String, Integer>> {
        private CountDownLatch countDownLatch;
        private CouponInfoBo couponInfoBo;
        private CouponFilterReq couponFilterReq;

        @Override
        public Map<String, Integer> call() {
            Map<String, Integer> map = new HashMap<>();
            Integer discountAmount = 0;
            try {
                discountAmount = accountService.loanTrial(couponInfoBo, couponFilterReq).getDiscountAmount();
            } catch (Exception e) {
                log.warn("优惠券ID:{},调用试算接口异常:{},uid:{}", couponInfoBo.getCouponId(), e, couponFilterReq.getUid());
            }
            log.info("用户uid:{},券id:{},折扣金额:{}", couponFilterReq.getUid(), couponInfoBo.getCouponId(), discountAmount);
            map.put(couponInfoBo.getCouponId(), discountAmount);
            countDownLatch.countDown();
            return map;
        }
    }


}
