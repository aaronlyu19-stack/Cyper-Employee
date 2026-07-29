package cn.caijiajia.fundcore.service.gateway.fundgw.callback.event;

import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 报文网关回调事件
 *
 * @Author wangjingyuan
 * @Date 2019-12-13 18:43
 * @Version 1.0
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FundGwCallbackEvent {

    /**
     * 业务内容
     */
    private String content;

    /**
     * 资方名称
     */
    private BankEnum bank;

    /**
     * 业务类型
     */
    private BizSupportEnum bizSupport;

    /**
     * 回调结果是否不保存redis
     */
    private Boolean notSaveRedis;

    private int code;

    private String message;

    /**
     * 流水号
     */
    private String bizSerial;

    /**
     * 通知结果
     */
    private Boolean notifyCheckResult;
}
