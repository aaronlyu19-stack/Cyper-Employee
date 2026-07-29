package cn.caijiajia.lendengine.lendapply.service.routecache.service;

import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;
import java.util.Set;

/**
 * @author limingliang
 */
public class LendRouteCacheOperationImplTest {

    @Test
    public void calcCacheKey() {
        LendRouteV3Bo lendRouteV3Bo = new LendRouteV3Bo();
        LendRouteCacheOperationImpl.calcCacheKey(lendRouteV3Bo);

        Set<BizTypeTagCode> bizTypeTagCodeSet = Sets.newHashSet();
        bizTypeTagCodeSet.add(BizTypeTagCode.QUICK_LEND);
        bizTypeTagCodeSet.add(BizTypeTagCode.TIMED_LEND);
        lendRouteV3Bo.setBizTypeTagCodeSet(bizTypeTagCodeSet);
        String key1_1 = LendRouteCacheOperationImpl.calcCacheKey(lendRouteV3Bo);

        bizTypeTagCodeSet.add(null);
        String key1_2 = LendRouteCacheOperationImpl.calcCacheKey(lendRouteV3Bo);

        List<String> bankList = Lists.newArrayList();
        bankList.add(BankEnum.ZAFR.name());
        bankList.add(BankEnum.FOCUS_LOAN.name());
        lendRouteV3Bo.setExcludeBanks(bankList);
        String key2_1 = LendRouteCacheOperationImpl.calcCacheKey(lendRouteV3Bo);

        bankList.add(null);
        String key2_2 = LendRouteCacheOperationImpl.calcCacheKey(lendRouteV3Bo);

        Assert.assertEquals(key1_1, key1_2);
        Assert.assertEquals(key2_1, key2_2);
        Assert.assertNotEquals(key1_1, key2_1);
    }
}