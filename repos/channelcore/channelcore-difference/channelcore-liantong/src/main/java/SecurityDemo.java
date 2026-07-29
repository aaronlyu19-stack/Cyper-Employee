import cn.caijiajia.channelcore.difference.liantong.web.filter.util.AESUtil;
import cn.caijiajia.channelcore.difference.liantong.web.filter.util.SignUtil;
import com.alibaba.fastjson.JSONObject;

public class SecurityDemo {

    private static String appkey = "0dc826174ba38f66ed90253efd4e7864";
    private static String aesKey = "b195dcd4d962a251";
    private static String signKey = "dfbed1b67400f8fab8c9cb537205d600";
    private static String charset = "UTF-8";

    public static void main(String[] args) {
        // 拼装data的json对象
        JSONObject dataJson = new JSONObject();
        dataJson.put("contactMobile", "16620157838");
        dataJson.put("signMonth", "24");
        dataJson.put("bizType", "1");
        dataJson.put("method", "orderPayInfo");
        dataJson.put("orgOrdNo", "gzlp20191203161020");
        dataJson.put("orderId", "gzlp20191205135118");
        dataJson.put("totalPrice", "2999");
        dataJson.put("goodsId", "goodsId007");
        dataJson.put("mobile", "16620157838");
        dataJson.put("cardType", "1");
        dataJson.put("userName", "lugs");
        dataJson.put("spCode", "spCode007");
        dataJson.put("creditType", "1");
        dataJson.put("methodType", "JDXYGJ");
        dataJson.put("createTime", "20191203161020");
        dataJson.put("cardId", "447123199804124201");
        dataJson.put("goodsTitle", "测试商品007");
        dataJson.put("creditAmount", "999");
        // json字符串AES加密
        System.out.println("dataJson-" + dataJson.toJSONString());
        String dataJsonAES = AESUtil.encryptBase64(dataJson.toJSONString(), aesKey);
        System.out.println("dataJsonAES-" + dataJsonAES);

        // 拼装请求的json对象
//        Request request
//        JSONObject jsonObj = (JSONObject) request.getContext();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("appkey", appkey);
        jsonObject.put("api", "itf.im.pay");
        jsonObject.put("ver", "1.0");
        jsonObject.put("ts", "20191205135116");
        jsonObject.put("transId", "gzlp20191205135116");
        jsonObject.put("type", "1");
        jsonObject.put("data", dataJsonAES);
        jsonObject.put("sign", "xxxxxx");
        if(jsonObject.containsKey("sign")){
            jsonObject.remove("sign");
        }

        System.out.println("req-" + jsonObject.toJSONString());
        // 获取签名
        String sign = SignUtil.getSignString(jsonObject, signKey, charset);
        System.out.println("reqSign-" + sign);

        // AES解密的json字符串
        String dataJsonStr = AESUtil.decryptBase64(dataJsonAES, aesKey);
        System.out.println("dataJsonStr-" + dataJsonStr);
    }
}
