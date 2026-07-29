package cn.caijiajia.payment.service.common.paychannel.nowpay.util;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.util.PayExceptionUtils;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;

import java.net.URLDecoder;
import java.util.Map;

/**
 * 表单数据转换器
 * User: 表单数据型报文转换器
 * Date: 14-8-13
 * Time: 下午4:13
 * To change this template use File | Settings | File Templates.
 */
public class FormDateReportConverter {

    private FormDateReportConverter() {
    }

    /**
     * 表单类型报文解析成数据映射表
     *
     * @param reportCharset --报文本身字符集
     * @param targetCharset --目标字符集
     */
    public static Map<String, String> safetyParseForm(String reportContent, String reportCharset, String targetCharset) {
        if (reportContent == null || reportContent.length() == 0) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.NOWPAY_FORM_DECODE_ERROR,
                "reportContent:" + reportContent + ", reportCharset:" + reportCharset + ", targetCharset:" + targetCharset);
        }

        String[] domainArray = reportContent.split("&");
        Map<String, String> keyValueMap = Maps.newHashMap();
        for (String domain : domainArray) {
            String[] kvArray = domain.split("=");
            if (kvArray.length != 2 || StringUtils.isBlank(kvArray[1])) {
                continue;
            }
            try {
                String decodeString = URLDecoder.decode(kvArray[1], reportCharset);
                String lastInnerValue = new String(decodeString.getBytes(reportCharset), targetCharset);
                keyValueMap.put(kvArray[0], lastInnerValue);
            } catch (Exception e) {
                throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.NOWPAY_FORM_DECODE_ERROR,
                    "reportContent:" + reportContent + ", reportCharset:" + reportCharset + ", targetCharset:" + targetCharset, e);
            }
        }
        return keyValueMap;
    }

}
