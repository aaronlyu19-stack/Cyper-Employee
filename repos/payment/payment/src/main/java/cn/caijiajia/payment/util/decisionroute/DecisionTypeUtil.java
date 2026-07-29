package cn.caijiajia.payment.util.decisionroute;

import com.alibaba.fastjson.JSONObject;

import java.util.Map;

/**
 * Created by jianghaibo on 16/11/21.
 */
public interface DecisionTypeUtil {
    public boolean getResult(Map<String, Object> map, JSONObject jsonObject);
}
