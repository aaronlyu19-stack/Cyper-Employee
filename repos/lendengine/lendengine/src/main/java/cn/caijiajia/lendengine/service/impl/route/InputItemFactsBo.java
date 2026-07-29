package cn.caijiajia.lendengine.service.impl.route;

import lombok.Data;

import java.util.Map;

@Data
public class InputItemFactsBo {

    private Map<String, Object> result;

    private String itemKey;
    /**
     * 异步参数
     */
    private Map<String, Object> extrasMap;
}
