package cn.caijiajia.payment.service.common.paychannel.nowpay.util;

import cn.caijiajia.framework.global.GlobalConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.util.MD5;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Map;
import java.util.TreeMap;

/**
 * MD5Facade  ---  汇集多类型MD5签名逻辑
 * User: 韩彦伟
 * Date: 14-8-6
 * Time: 下午7:52
 * To change this template use File | Settings | File Templates.
 *
 * @author limingliang
 */
public class Md5Facade {

    private Md5Facade() {
    }

    /**
     * 针对NowPay目前统一的MD5签名方式：key1=value1&key2=value2....keyn=valuen&securityKeySignature  进行MD5
     *
     * @param dataMap     --需要参与MD5签名的数据
     * @param securityKey --密钥
     */
    public static boolean validateFormDataParamMd5(Map<String, String> dataMap, String securityKey, String currentSignature) {
        if (dataMap == null) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.NOWPAY_MD5_VERIFY_SIGN_ERROR, "入参为空");
        }
        StringBuilder builder = assembleToForm(dataMap);

        try {
            builder.append(MD5.md5(securityKey, GlobalConstants.UTF_8));
            String actualSignature = MD5.md5(builder.toString(), GlobalConstants.UTF_8);
            return StringUtils.equals(actualSignature, currentSignature);
        } catch (Exception e) {
            throw ExceptionUtils.newServerException(ErrorRspCodeEnum.NOWPAY_MD5_SIGN_ERROR, e);
        }
    }

    /**
     * 针对NowPay目前统一的MD5签名方式：key1=value1&key2=value2....keyn=valuen&securityKeySignature  进行MD5
     * <p>要先对Key进行按字典升序排序
     *
     * @param dataMap     -- 数据
     * @param securityKey --密钥
     */
    public static String getFormDataParamMd5(Map<String, String> dataMap, String securityKey, String charset) {
        if (dataMap == null) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.NOWPAY_FORM_ENCODE_ERROR, "入参为空");
        }

        StringBuilder builder = assembleToForm(dataMap);

        try {
            builder.append(MD5.md5(securityKey, charset));
            return MD5.md5(builder.toString(), charset);
        } catch (Exception e) {
            throw ExceptionUtils.newServerException(ErrorRspCodeEnum.NOWPAY_MD5_SIGN_ERROR, e);
        }
    }

    public static StringBuilder assembleToForm(Map<String, String> dataMap) {
        TreeMap<String, String> treeMap = Maps.newTreeMap(String::compareTo);
        treeMap.putAll(dataMap);
        StringBuilder builder = new StringBuilder();
        treeMap.forEach((key, value) -> {
            if (StringUtils.isNotBlank(value)) {
                builder.append(key).append("=").append(value).append("&");
            }
        });
        return builder;
    }

    public static String assembleToFormEncode(Map<String, String> dataMap) {
        TreeMap<String, String> treeMap = Maps.newTreeMap(String::compareTo);
        treeMap.putAll(dataMap);
        StringBuilder builder = new StringBuilder();
        treeMap.forEach((key, value) -> {
            if (StringUtils.isNotBlank(value)) {
                try {
                    builder.append(key).append("=").append(URLEncoder.encode(value, "UTF-8")).append("&");
                } catch (UnsupportedEncodingException e) {
                    throw ExceptionUtils.newServerException(ErrorRspCodeEnum.NOWPAY_FORM_ENCODE_ERROR, e);
                }
            }
        });
        return builder.toString();
    }
}
