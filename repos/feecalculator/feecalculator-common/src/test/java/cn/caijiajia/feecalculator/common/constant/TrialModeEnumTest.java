package cn.caijiajia.feecalculator.common.constant;

import org.junit.Test;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
/**
 * desc:
 * @author 1+7
 * @date 2024/5/14 10:18 AM
 */public class TrialModeEnumTest {

    @Test
    public void getTrialModeEnum() {
        assertSame(TrialModeEnum.RECHARGE_TRIAL, TrialModeEnum.getTrialModeEnum("RECHARGE_TRIAL"));
        assertNull(TrialModeEnum.getTrialModeEnum(""));
        assertNull(TrialModeEnum.getTrialModeEnum(null));
        assertNull(TrialModeEnum.getTrialModeEnum("123"));
    }
}