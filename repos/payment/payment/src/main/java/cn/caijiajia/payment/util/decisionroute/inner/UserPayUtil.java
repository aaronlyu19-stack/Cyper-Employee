package cn.caijiajia.payment.util.decisionroute.inner;

import cn.caijiajia.loanutil.enums.DecisionRouteEnum;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 *
 * <p>
 * Title:UserPayUtil
 * </p>
 * <p>
 * Description:
 * </p>
 * <p>
 * Company:
 * </p>
 *
 * @author chencheng
 * @date 2016年11月23日下午4:31:00
 */
@Component
public class UserPayUtil extends CompareUtil {

	private static Logger logger = LoggerFactory.getLogger(UserPayUtil.class);

	private final static Integer INTERVAL_SIZE = 2;

	@Override
	public boolean getResult(Map<String, Object> map, JSONObject jsonObject) {
		if (super.getResult(map, jsonObject)) {
			JSONArray intervalList = jsonObject.getJSONArray("intervalList");
			Integer amount = (Integer) map.get("amount");
			for (Object object : intervalList) {
				JSONObject json = (JSONObject) JSONObject.toJSON(object);
				List<Integer> iList = (List<Integer>) json.get("interval");
				if(iList != null && iList.size() == INTERVAL_SIZE){
					if(iList.get(0) <= amount && amount <= iList.get(1)){
						//给节点value赋值
						jsonObject.put(DecisionRouteEnum.VALUE.getValue(), json.get("channels").toString());
						return true;
					}
				}
			}
		}
		return false;
	}

}
