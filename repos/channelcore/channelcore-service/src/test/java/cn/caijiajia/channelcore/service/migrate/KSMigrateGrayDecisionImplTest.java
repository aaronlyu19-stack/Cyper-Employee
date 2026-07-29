package cn.caijiajia.channelcore.service.migrate;

import cn.caijiajia.channelcore.dal.mybatis.model.MigrateUser;
import cn.caijiajia.channelcore.entity.config.ChannelMigrateInterfaceGrayConfig;
import cn.caijiajia.channelcore.enums.InterfaceMigrateScene;
import cn.caijiajia.channelcore.enums.MigrateStatus;
import cn.caijiajia.channelcore.service.migrate.impl.KSMigrateGrayDecisionImpl;
import cn.caijiajia.channelcore.service.user.UserQueryService;
import cn.caijiajia.channelcore.service.util.RandomGrayDecisionUtil;
import com.alibaba.fastjson.JSONPath;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.*;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 快手迁移灰度决策实现测试
 *
 * @author liuchenglong
 * @date 2025-07-02 09:48
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({JSONPath.class})
public class KSMigrateGrayDecisionImplTest {
    @InjectMocks
    private KSMigrateGrayDecisionImpl grayDecision;

    @Mock
    private UserQueryService userQueryService;

    @Mock
    private RandomGrayDecisionUtil randomGrayDecisionUtil;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInGray_InterfaceMapEmpty_ReturnFalse() {
        ChannelMigrateInterfaceGrayConfig config = mock(ChannelMigrateInterfaceGrayConfig.class);
        when(config.getInterfaceMap()).thenReturn(new HashMap<>());

        boolean result = grayDecision.inGray("channel", "code", "{}", config);

        assertFalse(result);
    }

    @Test
    public void testInGray_InterfaceGrayInfoNull_ReturnFalse() {
        ChannelMigrateInterfaceGrayConfig config = mock(ChannelMigrateInterfaceGrayConfig.class);
        Map<String, ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo> interfaceMap = new HashMap<>();
        interfaceMap.put("code", null);
        when(config.getInterfaceMap()).thenReturn(interfaceMap);

        boolean result = grayDecision.inGray("channel", "code", "{}", config);

        assertFalse(result);
    }

    @Test
    public void testInGray_GrayScenesEmpty_ReturnFalse() {
        ChannelMigrateInterfaceGrayConfig config = mock(ChannelMigrateInterfaceGrayConfig.class);
        ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo info = mock(ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo.class);
        when(info.getGrayScenes()).thenReturn(Collections.emptyList());

        Map<String, ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo> interfaceMap = new HashMap<>();
        interfaceMap.put("code", info);
        when(config.getInterfaceMap()).thenReturn(interfaceMap);

        boolean result = grayDecision.inGray("channel", "code", "{}", config);

        assertFalse(result);
    }

    @Test
    public void testInGray_MarkSceneHit_ReturnTrue() {
        PowerMockito.mockStatic(JSONPath.class);
        when(JSONPath.read(anyString(), anyString(), eq(String.class))).thenReturn("expected");

        ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo info = mock(ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo.class);
        when(info.getGrayScenes()).thenReturn(Collections.singletonList(InterfaceMigrateScene.MARK));
        when(info.getMarkExceptedValue()).thenReturn("expected");
        when(info.getMarkPath()).thenReturn("$.mark");

        ChannelMigrateInterfaceGrayConfig config = mock(ChannelMigrateInterfaceGrayConfig.class);
        Map<String, ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo> interfaceMap = new HashMap<>();
        interfaceMap.put("code", info);
        when(config.getInterfaceMap()).thenReturn(interfaceMap);

        boolean result = grayDecision.inGray("channel", "code", "{\"mark\":\"expected\"}", config);

        assertTrue(result);
    }

    @Test
    public void testInGray_NewUserSceneHit_ReturnTrue() {
        PowerMockito.mockStatic(JSONPath.class);
        when(JSONPath.read(anyString(), anyString(), eq(String.class))).thenReturn("expected");
        ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo info = mock(ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo.class);
        when(info.getGrayScenes()).thenReturn(Collections.singletonList(InterfaceMigrateScene.NEW_USER));
        when((userQueryService.getUid(anyString(), anyString(), eq(null)))).thenReturn(Optional.empty());

        ChannelMigrateInterfaceGrayConfig config = mock(ChannelMigrateInterfaceGrayConfig.class);
        Map<String, ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo> interfaceMap = new HashMap<>();
        interfaceMap.put("code", info);
        when(config.getInterfaceMap()).thenReturn(interfaceMap);
        boolean result = grayDecision.inGray("channel", "code", "{\"mark\":\"expected\"}", config);

        assertTrue(result);
    }

    @Test
    public void testInGray_UserSceneHit_ReturnTrue() {
        when(userQueryService.getUid(anyString(), any(), anyString())).thenReturn(Optional.of("uid"));
        MigrateUser migrateUser = new MigrateUser();
        migrateUser.setMigrateStatus(MigrateStatus.MIGRATED.name());
        when(userQueryService.queryMigrateUser(anyString(), anyString())).thenReturn(migrateUser);

        ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo info = mock(ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo.class);
        when(info.getGrayScenes()).thenReturn(Collections.singletonList(InterfaceMigrateScene.USER));

        ChannelMigrateInterfaceGrayConfig config = mock(ChannelMigrateInterfaceGrayConfig.class);
        Map<String, ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo> interfaceMap = new HashMap<>();
        interfaceMap.put("code", info);
        when(config.getInterfaceMap()).thenReturn(interfaceMap);

        boolean result = grayDecision.inGray("channel", "code", "{\"data\":{\"institution_credit_apply_no\":\"123\"}}", config);

        assertTrue(result);
    }

    @Test
    public void testInGray_RandomSceneHit_ReturnTrue() {
        when(randomGrayDecisionUtil.inGray(anyDouble())).thenReturn(true);

        ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo info = mock(ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo.class);
        when(info.getGrayScenes()).thenReturn(Collections.singletonList(InterfaceMigrateScene.RANDOM));
        when(info.getRandomPercent()).thenReturn(1.0);

        ChannelMigrateInterfaceGrayConfig config = mock(ChannelMigrateInterfaceGrayConfig.class);
        Map<String, ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo> interfaceMap = new HashMap<>();
        interfaceMap.put("code", info);
        when(config.getInterfaceMap()).thenReturn(interfaceMap);

        boolean result = grayDecision.inGray("channel", "code", "{}", config);

        assertTrue(result);
    }

    @Test
    public void testInGray_NoSceneHit_ReturnFalse() {
        when(randomGrayDecisionUtil.inGray(anyDouble())).thenReturn(false);

        ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo info = mock(ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo.class);
        when(info.getGrayScenes()).thenReturn(Arrays.asList(InterfaceMigrateScene.MARK, InterfaceMigrateScene.USER, InterfaceMigrateScene.RANDOM));
        when(info.getMarkExceptedValue()).thenReturn("notExpected");
        when(userQueryService.getUid(anyString(), any(), anyString())).thenReturn(Optional.empty());
        when(info.getRandomPercent()).thenReturn(0.0);

        ChannelMigrateInterfaceGrayConfig config = mock(ChannelMigrateInterfaceGrayConfig.class);
        Map<String, ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo> interfaceMap = new HashMap<>();
        interfaceMap.put("code", info);
        when(config.getInterfaceMap()).thenReturn(interfaceMap);

        boolean result = grayDecision.inGray("channel", "code", "{\"mark\":\"wrong\"}", config);

        assertFalse(result);
    }
}
