package cn.sunline.cls.base.facility.bo;


import com.google.common.collect.Lists;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 还款入账检查配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/9/2
 */
public class RepayIncomeCheckConfig {

    /**
     * 跳过校验入账信息和锁定信息是否一致资方
     */
    private List<String> skipCheckBanks = Lists.newArrayList();
    /**
     * 兼容资方纵向入账跳过锁单校验
     */
    private Map<String, Integer> skipCheckRepayOrder = new HashMap<>();

    public List<String> getSkipCheckBanks() {
        return skipCheckBanks;
    }

    public void setSkipCheckBanks(List<String> skipCheckBanks) {
        this.skipCheckBanks = skipCheckBanks;
    }

    public Map<String, Integer> getSkipCheckRepayOrder() {
        return skipCheckRepayOrder;
    }

    public void setSkipCheckRepayOrder(Map<String, Integer> skipCheckRepayOrder) {
        this.skipCheckRepayOrder = skipCheckRepayOrder;
    }
}
