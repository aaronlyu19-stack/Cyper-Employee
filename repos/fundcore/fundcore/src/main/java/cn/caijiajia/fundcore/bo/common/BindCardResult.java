package cn.caijiajia.fundcore.bo.common;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 绑卡返回结果
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 11:53
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
public class BindCardResult {

    /**
     * 绑卡状态
     */
    private Boolean success;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;

}
