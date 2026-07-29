package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmBindCardResult implements IBaseResult {

    /**
     * 绑卡申请流水号
     */
    private String requestNo;

    /**
     * 绑卡申请成功与否
     */
    private StatusEnum status;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;

    private ValidationLog validationLog;

    /**
     * 银行卡编码
     */
    private Integer cardIndex;

    /**
     * 绑卡id 京东金条用
     */
    private String cardId;

    /**
     * 银行编码
     * @return
     */
    private String bankCode;

    /**
     * 是否同步资方的协议号
     * YES/NO
     * @return
     */
    private String needSyncFundContractNo;

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }

}
