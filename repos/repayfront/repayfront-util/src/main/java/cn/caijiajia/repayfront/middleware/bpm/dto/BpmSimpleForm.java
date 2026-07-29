package cn.caijiajia.repayfront.middleware.bpm.dto;

import com.google.common.collect.Maps;
import lombok.Getter;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/3/5
 */
public class BpmSimpleForm {

    /**
     * 表单字段名
     */
    @Getter
    private Map<String, String> keyName = Maps.newLinkedHashMap();

    /**
     * 表单字段值
     */
    @Getter
    private Map<String, String> keyValue = Maps.newLinkedHashMap();

    /**
     * 表单条目数
     */
    private int entryCount = 0;

    private BpmSimpleForm() {
    }

    public static BpmSimpleForm create() {
        return new BpmSimpleForm();
    }

    public void put(String name, String value) {
        entryCount++;
        keyName.put("param" + entryCount, name);
        keyValue.put("param" + entryCount, value);
    }

    public void putHighlight(String name, String value) {
        name = "(高亮)" + name;
        put(name, value);
    }
}
