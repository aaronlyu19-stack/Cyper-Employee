package cn.caijiajia.fundcore.bo.fundcorebo;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompensatoryNotifyResult implements IBaseResult {
    /**
     * 还款状态
     */
    private StatusEnum status;

    /**
     * 返回状态码
     */
    private String retCode;

    /**
     * 返回状态描述
     */
    private String retMsg;


    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}
