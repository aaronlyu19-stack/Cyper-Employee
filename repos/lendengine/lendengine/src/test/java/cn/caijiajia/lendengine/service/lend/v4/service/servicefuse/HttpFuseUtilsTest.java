package cn.caijiajia.lendengine.service.lend.v4.service.servicefuse;

import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseConfig;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.ServiceFuseInfo;
import org.junit.Assert;
import org.junit.Test;

/**
 * @author limingliang
 */
public class HttpFuseUtilsTest {

    @Test
    public void doPostWithFuse() {
        ServiceFuseInfo serviceFuseInfo = HttpFuseUtils.doPostWithFuse(() -> HttpFuseUtils.buildFuseInfoNormal(),
                HttpFuseConfig.of(100, false));

        HttpFuseUtils.doPostWithFuse(() -> HttpFuseUtils.buildFuseInfoNormal(),
                HttpFuseConfig.of(100, true),
                () -> HttpFuseUtils.buildFuseInfoExceptionDownGrade(new RuntimeException("单元测试用"))
        );

        HttpFuseUtils.doPostWithFuse(() -> {
                    throw new RuntimeException("单元测试用");
                },
                HttpFuseConfig.of(100, true),
                () -> HttpFuseUtils.buildFuseInfoExceptionDownGrade(new RuntimeException("单元测试用"))
        );
        Assert.assertNotNull(serviceFuseInfo);
    }
}