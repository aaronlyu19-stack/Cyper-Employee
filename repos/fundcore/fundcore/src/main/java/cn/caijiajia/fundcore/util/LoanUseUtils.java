package cn.caijiajia.fundcore.util;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

/**
 * 借款用途
 *
 * @Author wangjingyuan
 * @Date 2019-10-12 11:56
 * @Version 1.0
 **/
public abstract class LoanUseUtils {


    private static final String LOAN_USE = "[{\"key\":\"1\",\"label\":\"装修\"},{\"key\":\"2\",\"label\":\"婚庆\"},{\"key\":\"3\",\"label\":\"旅游\"},{\"key\":\"4\",\"label\":\"教育\"},{\"key\":\"5\",\"label\":\"租房\"},{\"key\":\"6\",\"label\":\"汽车周边\"},{\"key\":\"7\",\"label\":\"电子数码产品\"},{\"key\":\"8\",\"label\":\"医疗\"}]";
    private static final JSONArray jsonArray = JSONArray.parseArray(LOAN_USE);

    /**
     * 转换借款用途
     *
     * @param code
     * @return
     */
    public static String getLoanUse(String code) {
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            if (jsonObject.get("key").equals(code)) {
                return (String) jsonObject.get("label");
            }
        }
        return "个人消费";
    }
}
