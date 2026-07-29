package cn.caijiajia.lendengine.common.req;

import lombok.Data;

import java.util.Map;

@Data
public class LendStrategyReq extends LendBaseReq {

    /**
     * 请求流水号
     */
    private String bizSerial;

    /**
     * 请求流水号
     */
    private String scene;

    /**
     * 请求流水号
     */
    private Map<String, Object> extMap;

}
