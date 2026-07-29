package cn.caijiajia.fundcore.support;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 决策流配置参数
 *
 * @Author wangjingyuan
 * @Date 2019-06-12 10:23
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BfFlowParam {

    /**
     * 决策流Key
     */
    public String bsKey;

    /**
     * 决策流ID
     */
    public String bizSerial;

    /**
     * 输入项
     */
    private Map<String, Object> facts;

    /**
     * 上下文参数
     */
    private Object bo;

}
