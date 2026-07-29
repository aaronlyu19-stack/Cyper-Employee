package cn.caijiajia.payment.service.paychannel.baidupay;

import cn.caijiajia.payment.bo.baidupay.BaiduRequestBo;
import cn.caijiajia.payment.common.resp.BaiFuBaoCancelOrderResp;
import cn.caijiajia.payment.service.paychannel.baidupay.client.IBaiduPayClient;
import cn.caijiajia.payment.util.MD5;
import cn.caijiajia.payment.service.paychannel.baidupay.client.util.AESUtils;
import cn.caijiajia.payment.service.paychannel.baidupay.client.util.BaiduSignMethodEnum;
import cn.caijiajia.payment.service.paychannel.baidupay.client.util.SHA1;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author YantaoSha
 * @date Created in 上午9:35 2018/3/23
 */
@Service
@Slf4j
public class BaiduPayService {

    @Autowired
    private IBaiduPayClient baiduPayClient;

    String payWithFullCard(BaiduRequestBo baiduRequestBo) {
        SortedMap<String, String> map = getParams(baiduRequestBo);
        return baiduPayClient.fullCardPaySubmit(map);
    }

    String queryPayResult(String orderNo, String spNo, String key) {
        SortedMap<String, String> queryParams = getQueryParams(orderNo, spNo);
        // make sign
        String signStr = httpBuildQuery(queryParams);
        String sign = MD5.md5Digest(signStr + "&key=" + key);
        LinkedHashMap<String, String> body = Maps.newLinkedHashMap(queryParams);
        body.put("sign", sign);
        return baiduPayClient.fullCardPayResult(body);
    }

    BaiFuBaoCancelOrderResp cancelOrder(String orderNo, String spNo, String key) {
        Map<String, String> cancelOrderParam = getCancelOrderParam(orderNo, spNo);
        // make sign
        String signStr = httpBuildQuery(cancelOrderParam);
        String sign = MD5.md5Digest(signStr + "&key=" + key);
        //签名结果
        LinkedHashMap<String, String> body = Maps.newLinkedHashMap(cancelOrderParam);
        body.put("sign", sign);
        String result = baiduPayClient.cancelOrder(body);
        return JSON.parseObject(result, BaiFuBaoCancelOrderResp.class);
    }

    private SortedMap<String, String> getCancelOrderParam(String orderNo, String spNo) {
        SortedMap<String, String> params = new TreeMap<>();
        params.put("sp_no", spNo);
        params.put("order_no", orderNo);
        //1:xml 2:json
        params.put("output_type", "2");
        params.put("output_charset", "1");
        params.put("sign_method", "1");
        return params;
    }


    private SortedMap<String, String> getQueryParams(String orderNo, String spNo) {
        // TreeMap保证参数按key的升序排列
        SortedMap<String, String> params = new TreeMap<>();
        //按订单号查询支付结果
        params.put("service_code", "11");
        params.put("sp_no", spNo);
        params.put("order_no", orderNo);
        //响应数据的格式为 XML
        params.put("output_type", "1");
        //响应数据的编码是 GBK
        params.put("output_charset", "1");
        params.put("version", "5");
        //签名算法为 MD5
        params.put("sign_method", "1");

        return params;
    }

    /**
     * 获取请求参数
     *
     * @return 密文参数
     */
    private SortedMap<String, String> getParams(BaiduRequestBo baiduRequestBo) {

        // TreeMap保证参数按key的升序排列
        SortedMap<String, String> params = new TreeMap<>();

        // get normal params
        params.put("input_charset", "1");
        params.put("version", "1");
        // 1代表签名方式为MD5
        params.put("sign_method", "1");
        params.put("encrypt_method", "1");
        params.put("goods_desc", "");
        params.put("goods_url", "");
        params.put("goods_name", "数禾代扣");
        params.put("currency", "1");
        params.put("extra", "");
        //业务参数
        params.put("certificate_type", "1");
        params.put("card_type", "2");
        params.putAll(baiduRequestBo.getBaseParamMap());


        String signKey = baiduRequestBo.getSignKey();
        // encrypt params
        for (Map.Entry<String, String> entry : baiduRequestBo.getCreditParamMap().entrySet()) {
            params.put(entry.getKey(),
                    AESUtils.encrypt(entry.getValue(), signKey));
        }

        // make sign
        String signStr = httpBuildQuery(params);
        params.put("sign", MD5.md5Digest(signStr + "&key=" + signKey));

        return params;
    }

    /**
     * 将数组转换成httpQuery的格式，即形成akey=avalue&bkey=bvalue&ckey=cvalue的字符串
     *
     * @param params     key=value形式的二位数组
     */
    private String httpBuildQuery(Map<String, String> params) {
        StringBuilder reString = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            reString.append(key).append("=").append(value).append("&");
        }
        if ("".equals(reString.toString())) {
            return reString.toString();
        }
        reString = new StringBuilder(reString.substring(0, reString.length() - 1));
        return reString.toString();
    }

    boolean validationCheck(String result, String signKey) {
        if (StringUtils.isBlank(result)) {
            return false;
        }

        String[] paramList = result.split("&");

        if (paramList.length == 0) {
            return false;
        } else {

            String signMethod = BaiduSignMethodEnum.MD5.getCode();
            int size = paramList.length;
            String signStr = paramList[size - 1];
            String sign = signStr.substring(signStr.indexOf("=") + 1);
            paramList = ArrayUtils.remove(paramList, size - 1);
            Arrays.sort(paramList, String.CASE_INSENSITIVE_ORDER);
            StringBuilder sb = new StringBuilder();
            for (String param : paramList) {
                sb.append(param).append("&");
            }

            sb.append("key=");
            sb.append(signKey);
            String ourSign;
            if (StringUtils.equals(signMethod, BaiduSignMethodEnum.MD5.getCode())) {
                ourSign = MD5.md5Digest(sb.toString());
            } else {
                ourSign = new SHA1().Digest(sb.toString(), "gbk").toLowerCase();
            }
            return StringUtils.equals(sign, ourSign);
        }
    }

}
