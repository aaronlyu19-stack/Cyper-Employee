package cn.caijiajia.accountingoperation.common.constants;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.junit.Ignore;
import org.junit.Test;

import java.util.HashMap;
import java.util.Set;

/**
 * Name: RepayReverseAuditStatusEnumTest<br>
 * Date: 2018/5/21<br>
 * Time: 下午3:55<br>
 *
 * @author yaocheng
 */
@Ignore
public class RepayReverseAuditStatusEnumTest {
    private Set<RepayReverseAuditStatusEnum> ignoreValues =
            Sets.newHashSet(
                    RepayReverseAuditStatusEnum.INIT
//            ,RepayReverseAuditStatusEnum.ADJUST_SUCCESS
            );

    @Test
    public void testSafeValueOf() {
        System.out.println("所有可能值:");
        final HashMap<String, String> map = Maps.newHashMap();
        for (RepayReverseAuditStatusEnum auditStatusEnum : RepayReverseAuditStatusEnum.values()) {
            if (!ignoreValues.contains(auditStatusEnum)) {
                final String name = auditStatusEnum.name();
                System.out.println(auditStatusEnum.getDesc() + ": " + name);
                map.put(name, name);
            }
        }
        System.out.println(JSON.toJSONString(map));
    }
}

