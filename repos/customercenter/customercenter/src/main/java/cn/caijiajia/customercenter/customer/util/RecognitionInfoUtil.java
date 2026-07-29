package cn.caijiajia.customercenter.customer.util;

import cn.caijiajia.customercenter.base.enums.DataRecognitionType;
import com.alibaba.fastjson.JSONObject;
import lombok.experimental.UtilityClass;

/**
 * 识别信息工具类
 *
 * @author 付晓飞
 * @date 2024/7/1 下午5:03
 */
@UtilityClass
public class RecognitionInfoUtil {

    /**
     * 地址识别JSON构建
     * @param addressRecognitionType     地址识别类型
     * @param addressRecognitionSerial   地址识别流水
     * @return  地址识别JSON
     */
    public String addressRecognitionJson(DataRecognitionType addressRecognitionType, String addressRecognitionSerial) {
        return allRecognitionJson(null, null, addressRecognitionType, addressRecognitionSerial);
    }

    /**
     * 证件识别JSON构建
     * @param certificateRecognitionType        证件识别类型
     * @param certificateRecognitionSerial      证件识别流水
     * @return  证件识别JSON
     */
    public String certificateRecognitionJson(DataRecognitionType certificateRecognitionType, String certificateRecognitionSerial) {
        return allRecognitionJson(certificateRecognitionType, certificateRecognitionSerial, null, null);
    }

    /**
     * 识别JSON构建
     * @param addressRecognitionType     地址识别类型
     * @param addressRecognitionSerial   地址识别流水
     * @param certificateRecognitionType        证件识别类型
     * @param certificateRecognitionSerial      证件识别流水
     * @return  识别JSON
     */
    public String allRecognitionJson(DataRecognitionType certificateRecognitionType, String certificateRecognitionSerial,
                                     DataRecognitionType addressRecognitionType, String addressRecognitionSerial) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("certificateRecognitionType", certificateRecognitionType);
        jsonObject.put("certificateRecognitionSerial", certificateRecognitionSerial);
        jsonObject.put("addressRecognitionType", addressRecognitionType);
        jsonObject.put("addressRecognitionSerial", addressRecognitionSerial);
        return jsonObject.toJSONString();
    }


}
