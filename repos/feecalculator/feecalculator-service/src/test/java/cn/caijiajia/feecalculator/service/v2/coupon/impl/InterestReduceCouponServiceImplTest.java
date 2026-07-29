package cn.caijiajia.feecalculator.service.v2.coupon.impl;

import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

public class InterestReduceCouponServiceImplTest {

    @Test
    public void getCouponPlans() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {

        List<TrialStagePlan> trialStagePlans = Lists.newArrayList();
        TrialStagePlan t1 = TrialStagePlan.builder()
                .stageNo(1)
                .interest(100)
                .build();

        TrialStagePlan t2 = TrialStagePlan.builder()
                .stageNo(2)
                .interest(200)
                .build();

        TrialStagePlan t3 = TrialStagePlan.builder()
                .stageNo(3)
                .interest(300)
                .build();
        trialStagePlans.add(t1);
        trialStagePlans.add(t2);
        trialStagePlans.add(t3);

        InterestReduceCouponServiceImpl calculate = new InterestReduceCouponServiceImpl();
//        Method method = InterestReduceCouponServiceImpl.class.getDeclaredMethod("interestDiscountByVal", List.class, int.class, int.class, Integer.class);
//        method.setAccessible(true);
//        Object obj = method.invoke(calculate, trialStagePlans, 3, 2, 110);
//        System.out.println(JSONObject.toJSONString(obj));
//        obj = method.invoke(calculate, trialStagePlans, 3, 2, 90);
//        System.out.println(JSONObject.toJSONString(obj));
//        obj =  method.invoke(calculate, trialStagePlans,3,1,3900);
//        System.out.println(JSONObject.toJSONString(obj));
    }

}