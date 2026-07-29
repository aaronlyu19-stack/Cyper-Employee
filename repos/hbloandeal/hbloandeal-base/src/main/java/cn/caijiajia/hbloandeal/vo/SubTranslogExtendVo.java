package cn.caijiajia.hbloandeal.vo;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class SubTranslogExtendVo {

    private String orderNo;
    private String status;
    private String stageRepaymentInfo;
    private String deductType;
    private String transType;

    public static SubTranslogExtendVo obtainFromExtend(String extendStr) {

        if (StringUtils.isBlank(extendStr)
                || !extendStr.trim().startsWith("{")
                || !extendStr.trim().endsWith("}")) {
            return new SubTranslogExtendVo();
        }

        // 如果tradeOrder在外层包了一个tradeOrderSubExtend，将其拆开；
        JSONObject jsonObject = JSON.parseObject(extendStr);
        if (jsonObject.containsKey("tradeOrderSubExtend")) {
            jsonObject = jsonObject.getJSONObject("tradeOrderSubExtend");
        }

        // 在extend中只包含下面的扩展字段，并且key可能为驼峰式，也可能为下划线式；
        SubTranslogExtendVo subTranslogExtendVo = SubTranslogExtendVo.builder()
                .orderNo(getNotEmpty(jsonObject.getString("order_no"), jsonObject.getString("orderNo")))
                .status(jsonObject.getString("status"))
                .stageRepaymentInfo(jsonObject.getString("stageRepaymentInfo"))
                .deductType(getNotEmpty(jsonObject.getString("deduct_type"), jsonObject.getString("deductType")))
                .deductType(getNotEmpty(jsonObject.getString("trans_type"), jsonObject.getString("transType")))
                .build();

        log.info("从拓展字段中获取到的TransLogExtendVo:{}", JSON.toJSONString(subTranslogExtendVo));
        return subTranslogExtendVo;
    }

    private static <T> T getNotEmpty(T t1, T t2) {
        if (t1 != null) {
            if (t1 instanceof String && StringUtils.isNotBlank((String) t1)) {
                return t1;
            } else if (!(t1 instanceof String)) {
                return t1;
            }
        }
        return t2;
    }
}
