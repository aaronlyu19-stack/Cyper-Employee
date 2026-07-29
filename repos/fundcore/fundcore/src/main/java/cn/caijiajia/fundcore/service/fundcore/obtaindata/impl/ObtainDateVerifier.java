package cn.caijiajia.fundcore.service.fundcore.obtaindata.impl;

import cn.caijiajia.fundcore.util.ObtaionNullDataException;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

public interface ObtainDateVerifier {
    /**
     * 给予验证表达式 验证数据是否符合响应的规范
     * @param value 数据
     * @return 返回响应的错误理由 无异常返回null
     */
    String verifyNotThrowException(JSONObject value);

    default void verify(JSONObject jsonObject) throws ObtaionNullDataException{
        String s = verifyNotThrowException(jsonObject);
        if(StringUtils.isNotBlank(s)){
            throw new ObtaionNullDataException(s,s);
        }

    };

    ObtainDateVerifier exchangeVerifier(JSONObject verifier);

}
