import cn.caijiajia.channelcore.difference.eleme.web.filter.util.AesUtil;
import cn.caijiajia.channelcore.difference.eleme.web.filter.util.RsaUtil;
import com.alibaba.fastjson.JSONObject;

public class SecurityDemo {

    private static  String privateKey = "MIIEvwIBADANBgkqhkiG9w0BAQEFAASCBKkwggSlAgEAAoIBAQCc6EO1buA8G9cJJrrIWBrsfqOe5xwyLwLfDQZbsmGZ8RqRb2smeFeOrPAFvl7IyY_zSv8HwiX3Zy9KOR8N093XQL8yGUjc08tRz8plQY5aAFJxsPgdHs23IEVowLd97kJSZq_5sCCpLLJ-QEOrocGxIGBpukJSJpO43clGhFGg2CkTXKDN2phWduuEITW6cZwzQBmmh5ukGgTT-ngm6_b94X0j_mF60i62lC0LqcLFqvQ4JBw28LP0lVpMhAh59rwYE3wkbM7yXfYGxPhlZhxByGIiMiWsF_UcvLEBhizfCRLbsu_if6jLYwN6rSwNp2EaGIhhEFO-0Xl-jNcjsc5pAgMBAAECggEBAIBKxHnHc16SYMshuJzwtOrjTMMzMfGyUIWxr54wBu-InHGHiTPGN8j3i7UWh4dijumdS1K7orFb0-W7OLHkpkFGtk2vMM0l-tskq9cIt-zM0JwW13dv5UGzCC1zTVSRB_c58O6V3M6WNkdWIj5mHunFkC9CVNG4qxX_eX_H1rpMW3sVv1l__0jPi8DboBSWIrKsWlKi2HSlTUBGnGenrw8RgvV5Hkw2xmY1DDettPkt2TpvZpDfQl-Y3SjCeOjVWFDGx4gNNYReurHuIhx5PjYTEqa5a42jMpirIJ5SmuhQtbodLADXxj9mzaXgLnsr8Qygp41QnBt9R9f7ZhfAuQECgYEA0qUMM4bx6e9znbgHmWhp1PZhSqSNR3xNy0bfMakLe75TYDB2fbLjCaoFDwLXF-mswjsrbtwMEesVe21xcMaFQCbIs58TQU340w4QyYZ7axXq12Olp28xfglS0MToLaDL5TBo0W5B2oELhEGCoodd21f0hPVvPjF-6q2vz3d0SCECgYEAvrEni0msZArN1Pf74-75O_17mZiHbjMmcCGBKmsIv0kDAzXexhBJ09UXNLbgJXMNXJtDvs5IqYO3GpsQATlUjlIir0NnLj94WenzrhinyQm6p0zXGLd3kxFNoo_8zL7r7ZDndFG4eKsA-hxObbQoh0BAqu2A7NQaen8AImWtnUkCgYEAhhMLqxhvjkkdO_xQyfJNuoF_97S5QBD8qzBXDBLe_kpsY0M1iFh-bj5LrfxO0CeqEI783DkvbZBGQiOtGu0hD24gPUQ5S03H3P6M7NiuYcC3k5UXcXUy-VgR4FQUvEYmwaCIdxVI0T1mCS5xaeXjdaOMPbzCq8FxWQpoZxNPbkECgYAgIPUKsNUM3g0kDswv8Tmo8-J5VIus841MYzjCDtqgcArD5bWtJV1rBYItbYqChMoBil91rIftl7WoE-w0aJZojEovwWmHD0aVz6cw9BKA-tSqD3ZGQdMxwj6UXzI2xQw3MKzumj48hoNZoJ9OOIaDkz3SDsYkIPB9Jxy8ruj7kQKBgQCyORIuMdiAnk6uMHgYZZ9hhtEqsuky7SWwVUwP_euqWTqPFBvx4ns_AN67PRZ5NxZR2iEumsrCvXFbSOQLmcT0TfCdCnm4kF7L_H40P2BIWkabbJr4uPv-biwqDSIUdx37CDyv-1s98Zl6T8E1HsEeRDS2nQuxZNjrEHu5bUvNvQ";
    private static  String publicKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAnOhDtW7gPBvXCSa6yFga7H6jnuccMi8C3w0GW7JhmfEakW9rJnhXjqzwBb5eyMmP80r_B8Il92cvSjkfDdPd10C_MhlI3NPLUc_KZUGOWgBScbD4HR7NtyBFaMC3fe5CUmav-bAgqSyyfkBDq6HBsSBgabpCUiaTuN3JRoRRoNgpE1ygzdqYVnbrhCE1unGcM0AZpoebpBoE0_p4Juv2_eF9I_5hetIutpQtC6nCxar0OCQcNvCz9JVaTIQIefa8GBN8JGzO8l32BsT4ZWYcQchiIjIlrBf1HLyxAYYs3wkS27Lv4n-oy2MDeq0sDadhGhiIYRBTvtF5fozXI7HOaQIDAQAB";

    public static void main(String[] args) {
        try {
            // 拼装data的json对象
            JSONObject dataJson = new JSONObject();
//            dataJson.put("mobile", "16620157838");
            dataJson.put("name", "饿了么张三");
            dataJson.put("certNo", "447123199804124201");
            dataJson.put("method", "orderPayInfo");
            dataJson.put("applicationId", "userNo00000000001");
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
            String secretKey = AesUtil.randomSecretKey();
            String dataJsonAES = AesUtil.encrypt(dataJson.toJSONString(), secretKey);
            System.out.println("dataJsonAES-" + dataJsonAES);

            // 拼装请求的json对象
//        Request request
//        JSONObject jsonObj = (JSONObject) request.getContext();
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("data", dataJsonAES);
            jsonObject.put("requestId", "4216187D-DF8F-4D4C-AEBB-A243395969EC");
            jsonObject.put("productId", "eleme");
            jsonObject.put("channelId", "ELMAPI");
            jsonObject.put("secretKey", secretKey);

            System.out.println("req-" + jsonObject.toJSONString());
            // 获取签名
            String sign = RsaUtil.rsaSign(privateKey,jsonObject);
            jsonObject.put("sign", sign);
            System.out.println("reqSign-" + sign);
            System.out.println("请求密文" + jsonObject.toJSONString());

            //验签
            boolean rsaSignVerify=RsaUtil.rsaSignVerify(publicKey,jsonObject);
            System.out.println("rsaSignVerify-" + rsaSignVerify);
            // AES解密的json字符串
            String dataJsonStr = AesUtil.decrypt(dataJsonAES, secretKey);
            System.out.println("dataJsonStr-" + dataJsonStr);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
