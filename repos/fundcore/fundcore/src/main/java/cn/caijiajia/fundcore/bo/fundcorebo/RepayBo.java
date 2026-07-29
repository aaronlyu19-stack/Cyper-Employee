package cn.caijiajia.fundcore.bo.fundcorebo;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.common.CreditRepayResult;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayBo {
    /**
     * 还款请求参数
     */
    private RepayReq repayReq;
    /**
     * 还款结果
     */
    private CreditRepayResult creditRepayResult;

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}