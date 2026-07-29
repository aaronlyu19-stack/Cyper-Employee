package cn.caijiajia.lendengine.lendcommonservice.util;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.SimpleBankInfo;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogOption;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;

/**
 * @author limingliang
 */
@Slf4j
public class LELogTest {

    @Test
    public void testLELog() {
        RuntimeException e = new RuntimeException("单元测试用");
        SimpleBankInfo bank = new SimpleBankInfo();
        bank.setBank("bank");
        bank.setAssetId("assetId");

        LELog.debug(log, e, () -> LogPayLoad.of("测试用日志", bank), LogOption.of(SerializerFeature.WriteMapNullValue));
        LELog.debug(log, null, () -> LogPayLoad.of("测试用日志", bank), LogOption.of(SerializerFeature.WriteMapNullValue));
        LELog.debug(log, e, () -> LogPayLoad.of("测试用日志", bank), null);
        LELog.debug(log, null, () -> LogPayLoad.of("测试用日志", bank), null);
        LELog.debug(log, () -> LogPayLoad.of("测试用日志", bank));

        LELog.info(log, e, () -> LogPayLoad.of("测试用日志", bank), LogOption.of(SerializerFeature.WriteMapNullValue));
        LELog.info(log, null, () -> LogPayLoad.of("测试用日志", bank), LogOption.of(SerializerFeature.WriteMapNullValue));
        LELog.info(log, e, () -> LogPayLoad.of("测试用日志", bank), null);
        LELog.info(log, null, () -> LogPayLoad.of("测试用日志", bank), null);
        LELog.info(log, () -> LogPayLoad.of("测试用日志", bank));

        LELog.warn(log, e, () -> LogPayLoad.of("测试用日志", bank));
        LELog.warn(log, null, () -> LogPayLoad.of("测试用日志", bank));

        LELog.error(log, e, () -> LogPayLoad.of("测试用日志", bank));
        LELog.error(log, null, () -> LogPayLoad.of("测试用日志", bank));
        Assert.assertNotEquals(null, e);
    }
}
