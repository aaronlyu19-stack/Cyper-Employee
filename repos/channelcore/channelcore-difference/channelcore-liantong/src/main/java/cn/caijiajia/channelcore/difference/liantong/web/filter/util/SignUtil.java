package cn.caijiajia.channelcore.difference.liantong.web.filter.util;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class SignUtil {

    /** 签名方式 */
    private static final String ALG_MD5 = "MD5";


    public static String getSignString(JSONObject jsonObject, String key, String charset){
        if(jsonObject.containsKey("sign")){
            jsonObject.remove("sign");
        }
        String signSource = createLinkString(jsonObject);
//        logger.info("signSource:" + signSource);
        String signMsg = HashEncrypt.doEncrypt(signSource + "|key=" + key, ALG_MD5, charset);
//        logger.info("signMsg:" + signMsg);
        return signMsg;
    }

    /**
     * 拼接MD5加密串
     * @param jsonObject
     * @return
     */
    private static String createLinkString(JSONObject jsonObject){
        JSONObject jo = JSONObject.parseObject(jsonObject.toJSONString());
        //拼接字符串
        StringBuilder prestr = new StringBuilder();
        try {
            //value转换成String
            for(Map.Entry<String,Object> entry : jo.entrySet()){
                String key=entry.getKey();
                Object object = entry.getValue();
                if(object instanceof JSONArray){
                    JSONArray ja = (JSONArray)object;
                    StringBuilder ar =new StringBuilder( "[");
                    for(int i=0 ; i < ja.size();i++){
                        if(ja.get(i) instanceof JSONObject){
                            ar.append( "{").append(createLinkString((JSONObject)ja.get(i))).append("}");
                        }else{
                            ar.append(ja.get(i).toString());
                        }
                        if(i< ja.size()-1){
                            ar.append(",");
                        }else{
                            ar.append("]");
                        }
                    }
                    jo.put(key,ar.toString());
                }else if(object instanceof JSONObject){
                    jo.put(key,"{"+createLinkString((JSONObject)object)+"}");
                }
            }
            //key排序
            List<String> keys = new ArrayList<String>(jo.keySet());
            Collections.sort(keys);
            //拼接
            for (int i = 0; i < keys.size(); i++) {
                String key = keys.get(i);
                Object value = jo.get(key);
                //去掉null
                if(value == null || value.toString().trim().length()==0){
                    if (i == keys.size() - 1 && i != 0) {
                        prestr.deleteCharAt(prestr.length()-1);//去掉|
                    }
                    continue;
                }
                if (i == keys.size() - 1) {// 拼接时，不包括最后一个|字符
                    prestr.append(key).append("=").append(value.toString());
                } else {
                    prestr.append(key).append("=").append(value.toString()).append("|");
                }

            }
        } catch (Exception e) {
//            logger.error("拼接MD5加密串异常", e);
            return null;
        }
        return prestr.toString();
    }

}
