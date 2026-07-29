package cn.caijiajia.lendengine.configuration;

import lombok.Data;

/**
 * @author zengxiaojie
 * LE 时间配置
 */
@Data
public class LETimeConfig {

    /**
     * 调用docking  notFound持续时间
     * 单位：分钟
     */
    private Integer bgwNotFoundMinutes = 60;


    private Integer notFoundTimes = 3;


}
