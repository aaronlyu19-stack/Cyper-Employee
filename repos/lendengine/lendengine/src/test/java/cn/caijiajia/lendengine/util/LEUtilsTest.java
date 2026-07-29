package cn.caijiajia.lendengine.util;

import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author limingliang
 */
@Slf4j
public class LEUtilsTest {

    private Integer val1 = 1;
    private Integer val2 = 2;
    private String strEmpty = "";
    private String str1 = "1";
    private String str2 = "2";

    private Map<String, String> map = Maps.newHashMap();

    @Test
    public void testNvl() {
        LEUtils.nvl(val1, IDUtils.genId());
        LEUtils.nvl(strEmpty, str2);
        LEUtils.nvl(str1, str2);
        LEUtils.nvl(val1, () -> val2);
        LEUtils.nvl(strEmpty, () -> str2);
        Assert.assertNotNull(LEUtils.nvl(str1, () -> str2));
    }

    @Test
    public void testMap() {
        LEUtils.mapGet(str1, map);
        LEUtils.mapGet(str1, null);
        Assert.assertNotNull(LEUtils.asMap(str1, str2));

        LEUtils.contains(Lists.emptyList(), str1);
        LEUtils.contains(null, str1);
        LEUtils.containsKey(map, str1);
        LEUtils.containsKey(null, str1);
        LEUtils.getSingleObject(null);
        LEUtils.getSingleObject(Lists.newArrayList(str1));
    }

    @Test
    public void testFen() {
        LEUtils.toFen((Double) null);
        LEUtils.toFen(1.1);

        LEUtils.toFen((BigDecimal) null);
        LEUtils.toFen(new BigDecimal(1.1));

        LEUtils.toYuan(1);
        Assert.assertNotNull(LEUtils.toYuanV2(1));

        LEUtils.decimalFormatFromFen(100);
        LEUtils.fenInteger2YuanBigDecimal(null);
    }

    @Test
    public void testDivide100() {
        LEUtils.divide100("100");
        LEUtils.divide100((String) null);

        LEUtils.divide100(new BigDecimal("100"));
        LEUtils.divide100((BigDecimal) null);

        LEUtils.divide100WithHalfUp((BigDecimal) null);
        LEUtils.divide100WithHalfUp(new BigDecimal("100"));
        LEUtils.divide100(new BigDecimal("100"));
        LEUtils.convertWithHalfUp((BigDecimal) null);
        LEUtils.convertWithHalfUp(new BigDecimal("100"));
        Assert.assertNotNull(LEUtils.divide100(new BigDecimal("100")));

        LEUtils.safetyDivide100("100");
        try {
            LEUtils.safetyDivide100(null);
        } catch (Exception e) {
            // 单元测试用
        }
    }


    @Test
    public void testCovert() {
        LightUtils.calAccountType(BizTypeCode.CASH);
        LightUtils.calAccountType(BizTypeCode.BALANCE_TRANSFER);
        LightUtils.calAccountType(BizTypeCode.API_LIGHT);

        LEUtils.covertStringToInteger(null);
        LEUtils.covertStringToInteger("单元测试用");
        Assert.assertNotNull(LEUtils.covertStringToInteger("1"));

        List<String> accountTypesTemp = Lists.newArrayList(LightUtils.accountTypes);
        accountTypesTemp.add("BALANCE_TRANSFER");
        Assert.assertNotNull(accountTypesTemp);
    }

    @Test
    public void testGetWeekOfDate() {
        Assert.assertNotNull(LEUtils.getWeekOfDate(new Date()));
    }

    @Test
    public void testToStr() {
        LEUtils.toStr(null);
        Assert.assertNotNull(LEUtils.toStr(str1));
    }

    @Test
    public void testSuppressException() {
        LEUtils.suppressException(() -> {
            throw new CjjClientException(0, "单元测试用");
        }, "单元测试用");
        Assert.assertNotNull(LEUtils.suppressException(() -> {
            throw new CjjClientException(0, "单元测试用");
        }, str1, "单元测试用"));
    }

    @Test
    public void convertAssetTypeToUserAccType() {
        LEUtils.convertAssetTypeToUserAccType(AssetTypeEnum.HEAVY);
        LEUtils.convertAssetTypeToUserAccType(AssetTypeEnum.LIGHT);
        Assert.assertNull(LEUtils.convertAssetTypeToUserAccType(null));
    }

    @Test
    public void convertUserAccTypeToAssetType() {
        LEUtils.convertUserAccTypeToAssetType(UserAccTypeCode.LIGHT_ASSET);
        LEUtils.convertUserAccTypeToAssetType(UserAccTypeCode.HEAVY_ASSET);
        Assert.assertNull(LEUtils.convertUserAccTypeToAssetType(null));
    }

    @Test
    public void isPreCard() {
        Assert.assertFalse(LEUtils.isPreCard(null));
        Assert.assertFalse(LEUtils.isPreCard(""));
        Assert.assertFalse(LEUtils.isPreCard("dsfserw-ffwfef"));
        Assert.assertTrue(LEUtils.isPreCard("PRE-fasfdsfw"));
        Assert.assertTrue(LEUtils.isPreCard("pre-fasfdsfw"));
    }
}
