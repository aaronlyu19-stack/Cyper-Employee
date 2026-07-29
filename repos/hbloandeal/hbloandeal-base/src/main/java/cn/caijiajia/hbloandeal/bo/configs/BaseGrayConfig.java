package cn.caijiajia.hbloandeal.bo.configs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
public abstract class BaseGrayConfig {

    public Map<String, SimpleGray> grayMap;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SimpleGray {

        // 是否开启灰度
        private boolean switchGray = false;

        // 是否全量
        private boolean fullDose = false;

        // 是否前缀匹配
        private String startWithIn;

        // 是否包含匹配
        private String withIn;
    }
}
