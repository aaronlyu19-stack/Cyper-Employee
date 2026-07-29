package cn.caijiajia.hbloandeal.util.decision;

import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Created by jianghaibo on 16/11/21.
 */
@Component
public class DefaultUtil implements DecisionTypeUtil {
    public boolean getResult(Map<String, Object> map, JSONObject jsonObject) {
        return true;
    }


}
