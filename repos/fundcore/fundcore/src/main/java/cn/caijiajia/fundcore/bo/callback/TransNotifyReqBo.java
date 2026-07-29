package cn.caijiajia.fundcore.bo.callback;

import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransNotifyReqBo {

    /**
     * 资方字段
     */
    private BankEnum bank;

    /**
     * 业务类型
     */
    private BizSupportEnum fundcoreBizType;

    /**
     * 通知结果
     */
    private String notifyReq;

    /**
     * 是否不保存结果到redis
     */
    private Boolean notSaveRedis;
}
