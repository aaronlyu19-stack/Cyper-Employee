package cn.caijiajia.accountingoperation.util;

import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang.StringUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/07/02 19:31
 */
public class AccountingOperationUtil {
    public static final String ZHIHE = "zhihe";
    public static final String SHUHE = "shuhe";
    public static final String JXD_PRE = "jxd-";

    private static Pattern NUM_PATTERN = Pattern.compile("^(([1-9]{1}\\d*)|([0]{1}))(\\.(\\d){0,2})?$");

    public static String getUserCompanyCode(String uid){
        if(StringUtils.isEmpty(uid)){
            return null;
        }
        if (uid.startsWith(JXD_PRE)){
            return ZHIHE;
        }else {
            return SHUHE;
        }
    }

    public static boolean isJXDUser(String uid){
        return ZHIHE.equals(getUserCompanyCode(uid));

    }

    public static String createSeqNo(){
        return IDUtils.genUUID();

    }

    public static String hideMobile(String mobile) {
        if (org.springframework.util.StringUtils.isEmpty(mobile) || mobile.length() < 11) {
            return mobile;
        }

        return mobile.replaceAll("(\\d{3})\\d{4}(\\d{4})","$1****$2");
    }
    /**
     * 判断小数点后2位的数字的正则表达式
      */
    public static boolean isNumber(String str) {
        Matcher match = NUM_PATTERN.matcher(str);
        return match.matches();
    }

    public static Integer getLimit(String json) {
        if (org.apache.commons.lang3.StringUtils.isNotBlank(json)) {
            JSONObject jsonObject = JSONObject.parseObject(json);
            if (jsonObject != null && jsonObject.containsKey(Constants.KEY_LIMIT)) {
                return jsonObject.getInteger(Constants.KEY_LIMIT);
            }
        }
        return 1000;
    }

    public static String reflect(Object e) throws Exception{
        Class cls = e.getClass();
        Field[] fields = cls.getDeclaredFields();
        StringBuffer sb = new StringBuffer();
        for(int i=0; i<fields.length; i++){
            Field f = fields[i];
            f.setAccessible(true);
            sb.append(f.get(e) == null?"": f.get(e));
            if(i != fields.length-1){
                sb.append("~@~");
            }
        }
        return sb.toString();
    }

    public static String null2Empty(String text) {
        return text == null ? "" : text;
    }

    public static String concatError(String left, String right) {
        return null2Empty(left) + " " + null2Empty(right);
    }

    /**
     * 获取指定成分的金额
     * @param componentsMap
     * @param bnpTypeEnum
     * @return
     */
    public static Integer getComponentAmount(Map<BnpTypeEnum, Integer> componentsMap, BnpTypeEnum bnpTypeEnum) {
        return Optional.ofNullable(componentsMap.get(bnpTypeEnum)).orElse(0);
    }

}
