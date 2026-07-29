package cn.caijiajia.fundcore.bo.callback;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 回调必备参数
 *
 * @Author wangjingyuan
 * @Date 2019-08-15 15:04
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallBackBo {

    /**
     * 回调业务流的bsKey
     */
    private String bizKey;

    /**
     * 回调业务流的bizSerial
     */
    private String bizSerial;

    /**
     * 回调业务流的Param类型，class名称
     */
    private String bizReqType;

    /**
     * 回调业务流的参数
     */
    private Object callbackParam;
}
