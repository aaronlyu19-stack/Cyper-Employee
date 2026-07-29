package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 还款是否发送验证请求
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaySendSmsBo {

    /**
     * 支持的资方类型
     */
    private String bank;

    /**
     * 申请号
     */
    private String applyNo;

    /**
     * 借据号
     */
    private String loanNo;

    /**
     * 体系化取数结果
     */
    private JSONObject dataJson;
    /**
     * 绑卡请求
     */
    private TryBindCardReq tryBindCardReq;
}
