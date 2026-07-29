package cn.caijiajia.lendengine.configuration;

import org.junit.Assert;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * @author limingliang
 */
public class LendRouteV4ConfigTest {

    @Test
    public void defaultIfEmpty() {
        LendRouteV4Config lendRouteV4Config = new LendRouteV4Config();
        lendRouteV4Config.defaultIfEmpty();
        Assert.assertNotNull(lendRouteV4Config);
    }
}