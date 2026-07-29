package cn.caijiajia.repayengine.service.test.mock.confplus;

import cn.caijiajia.confplus.starter.feignclient.AppConfigClient;
import cn.caijiajia.confplus.starter.vo.AppEnableConfVo;
import cn.caijiajia.confplus.starter.vo.ConfVo;
import cn.caijiajia.repayengine.service.test.creator.ConfplusRuleCreator;
import cn.caijiajia.repayengine.service.test.entity.TestConfplusItem;
import cn.caijiajia.repayengine.service.test.utils.ConfplusReader;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.mockito.Mockito;
import org.springframework.context.ApplicationContext;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/7/21
 */
public class ConfplusMock {

    public static void stab(AppConfigClient appConfigClient, ApplicationContext applicationContext) {

        Mockito.when(appConfigClient.getEnabledAppConfigs(Mockito.any(), Mockito.any(), Mockito.any())).thenAnswer(mock -> {
            AppEnableConfVo vo = new AppEnableConfVo();
            List<TestConfplusItem> itemList = ConfplusReader.readConfplusLocal(applicationContext);
            Map<String, Map<Integer, Object>> appEnabledConfigsMap = itemList.stream().collect(Collectors.toMap(TestConfplusItem::getConfigName, item -> {
                Map<Integer, Object> map = Maps.newHashMap();
                map.put(1, item.getConfigValue());
                return map;

            }));
            vo.setModifyTime(System.currentTimeMillis());
            vo.setRefreshFlag(true);
            vo.setAppEnabledConfigsMap(appEnabledConfigsMap);
            return vo;
        });

        Mockito.when(appConfigClient.getEnabledAppRules(Mockito.any())).thenAnswer(mock -> {
            String rule = JSON.toJSONString(ConfplusRuleCreator.createDefaultRule());
            return ConfplusReader.statConfplusInfo(applicationContext).stream()
                    .collect(Collectors.toMap(TestConfplusItem::getConfigName, item -> rule));
        });

        Mockito.when(appConfigClient.relateAppConfig(Mockito.any())).thenAnswer(mock -> ConfVo.builder()
                .rule(JSON.toJSONString(ConfplusRuleCreator.createDefaultRule()))
                .confVersionVos(Lists.newArrayList())
                .build());
    }
}
