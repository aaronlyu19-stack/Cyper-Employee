package cn.caijiajia.repayengine.service.configuration.bo;

import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/07/19 11:03
 */
@Getter
@Setter
public class HBaseQueryConfig {

    /**
     * 还款记录总开关,true-开，false-关闭
     */
    private Boolean repayApplySwitch = false;
    /**
     * 扣款记录总开关,true-开，false-关闭
     */
    private Boolean deductBillSwitch = false;

    /**
     * 还款记录灰度开关,key：repayWay，v：[uid]
     */
    private Map<String, List<String>> repayWayGrayUid = Maps.newHashMap();

}
