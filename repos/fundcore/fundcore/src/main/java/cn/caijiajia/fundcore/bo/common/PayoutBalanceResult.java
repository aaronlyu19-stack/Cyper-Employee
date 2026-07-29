package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayoutBalanceResult implements IBaseResult{

    private List<PayoutBalanceBo> detailList;

    private String productCode;

    private String endDate;

    private String productBalance;

    private StatusEnum status;

    private String retCode;

    private String retMsg;

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}
