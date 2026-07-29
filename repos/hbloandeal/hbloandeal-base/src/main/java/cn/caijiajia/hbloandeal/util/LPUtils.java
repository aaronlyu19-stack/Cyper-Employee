package cn.caijiajia.hbloandeal.util;

import cn.caijiajia.tradeorder.common.resp.view.dom.AmountComp;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author houjun
 * @Date: 2018/7/25 22:24
 * @Description:
 */
public class LPUtils {

    public static <T> T nvl(T t1, T t2) {
            if (t1 instanceof String) {
                return (T) StringUtils.defaultIfEmpty((String) t1, (String) t2);
            } else {
                return t1 != null ? t1 : t2;
            }

    }

    public static <T> List copyList(List<T> list, Class clz) {
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList();
        }
        return JSON.parseArray(JSON.toJSONString(list), clz);
    }


    /**
     * 安全获取 AmountComp 的总金额，避免 NPE
     *
     * @param amountComp 金额组成对象
     * @return 总金额，如果为 null 则返回 0
     */
    public static int safeGetTotalAmount(AmountComp amountComp) {
        if (Objects.isNull(amountComp)) {
            return 0;
        }
        Integer amount = amountComp.totalAmount();
        return nvl(amount, 0);
    }
}
