package cn.caijiajia.loancore.utils;

import org.apache.commons.lang3.StringUtils;

public class DefaultUtil {
  public static final String DS_NAME_PROP_KEY = "loan.dal.dsNames";
  public static final String EMPTY = "";
  public static final String COMMA = ",";

  public static final String UNDERLINE = "_";

  public static String nullToEmpty(String val){
    return  val == null ? EMPTY : val;
  }


  // DP中null值
  public static final String DP_NULL = "\\N";

  /**
   * dp中int数据处理，null值处理
   * @param   val
   * @return  转换后结果
   */
  public static Integer strToInteger(String val) {
    return StringUtils.isBlank(val)|| val.equals(DP_NULL) ? null : Integer.valueOf(val);
  }

  /**
   * dp数据处理，null值处理
   * @param val 待转换值
   * @return 转换后结果
   */
  public static Object nullStr(Object val) {
    return val.equals(DP_NULL) ? null : val;
  }

  public static <T> T nullToDefault(T val, T defaultVal){
    return  val == null ? defaultVal : val;
  }
}
