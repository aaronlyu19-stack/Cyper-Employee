package cn.caijiajia.payment.util.decisionroute.inner;

import cn.caijiajia.payment.util.decisionroute.DecisionTypeUtil;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Created by jianghaibo on 16/11/21.
 */
@Component
public class DefaultUtil implements DecisionTypeUtil {
    @Override
    public boolean getResult(Map<String, Object> map, JSONObject jsonObject){
        return true;
    }



}
