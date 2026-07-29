package cn.caijiajia.payment.util;

import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 字符串处理的共通方法
 */
public class StringUtil {

    /**
     * 验证字符串是否为null或全部由空格组成
     *
     * @param value 要验证的字符串
     * @return 验证结果，字符串为null或由空格组成，返回true，否则返回false
     */
    public static boolean isNullOrWhiteSpace(String value) {
        if (value == null) {
            return true;
        }
        if ("".equals(value.trim())) {
            return true;
        }
        return false;
    }

    /**
     * 验证字符串是否为null或空字符串
     *
     * @param value 要验证的字符串
     * @return 验证结果，字符串为null或空字符串，返回true，否则返回false
     */
    public static boolean isNullOrEmpty(String value) {
        if (value == null) {
            return true;
        }
        if ("".equals(value)) {
            return true;
        }
        return false;
    }

    public static String print(Object obj){
    	if(obj != null){
    		return JSONObject.toJSONString(obj);
    	}
    	return null;
    }

    /**
     * 清理单元格内容，去除特殊字符
     * @param cellContent 单元格内容
     * @return 清理后的字符串
     */
    public static String cleanCellContent(String cellContent) {
        if (StringUtils.isBlank(cellContent)) {
            return null;
        }

        // 去除前后空格
        cellContent = cellContent.trim();
        // 这里可以根据需要去除的特殊字符添加，例如制表符、换行符等
        return cellContent.replaceAll("[\\t\\n\\r]", ""); // 去除制表符、换行和回车
    }

    /**
     * 字符串中是否包含中文字符
     *
     * @param str
     * @return true 包含中文字符，false 不包含中文字符
     */
    public static boolean containsChineseChar(String str) {
        if (StringUtils.isBlank(str)) {
            return false;
        }
        Pattern p = Pattern.compile("[\u4E00-\u9FA5|\\！|\\，|\\。|\\（|\\）|\\《|\\》|\\“|\\”|\\？|\\：|\\；|\\【|\\】]");
        Matcher m = p.matcher(str);
        if (m.find()) {
            return true;
        }
        return false;
    }

}
