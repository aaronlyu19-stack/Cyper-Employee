package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble.base;

import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.util.LeTestUtils;
import cn.caijiajia.lendengine.util.LightUtils;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Test;

/**
 * @author limingliang
 */
@Slf4j
public class BfLendApplyDataAssembleCommonModuleTest {

    static void accountTypeCompare(String assetId, String accountType, BizTypeCode bizType) {
        String comparedAccountType = LightUtils.calAccountType(bizType);
        if (StringUtils.equals(accountType, comparedAccountType)) {
            LELog.info(log, () -> LogPayLoad.of("轻资产账户类型对比结果: 对比结果一致", accountType, comparedAccountType, assetId));
        } else {
            LELog.warn(log, null, () -> LogPayLoad.of("轻资产账户类型对比结果: 对比结果不一致", accountType, comparedAccountType, assetId));
        }
    }

    @Test
    public void testAccountTypeCompare() {
        for (int i = 0; i < 1000; i++) {
            String accountType = LeTestUtils.randomEnumValue(BusinessTypeEnum.class).name();
            BizTypeCode bizType = LeTestUtils.randomEnumValue(BizTypeCode.class);
            LELog.info(log, () -> accountType + " : " + bizType);
            accountTypeCompare("testAssetId", accountType, bizType);
            Assert.assertNotEquals(null, bizType);
        }
    }
}