package cn.caijiajia.loancore.springbatch.ext;

public class RemotePartitionUtil {
  private static final String CONCAT_CHAR = "_";
  private static final String PREFIX = "P" + CONCAT_CHAR;
  public static final String PARTITION_KEY = PREFIX + "%d" + CONCAT_CHAR + "%d";
  public static final String POD = "pod";

  public static String partitionKey(int podIndex, int gridIndex) {
    return String.format(PARTITION_KEY, podIndex, gridIndex);
  }

  public static int getPodIndex(String stepName) {
    if(stepName.contains(PREFIX)) {
      String substring = stepName.substring(stepName.indexOf(PREFIX)+PREFIX.length());
      return Integer.parseInt(substring.substring(0, substring.indexOf(CONCAT_CHAR)));
    }
    return -1;
  }

  public static String getStepBeanName(String stepName) {
    if(stepName.contains(PREFIX)) {
      return stepName.substring(0,stepName.indexOf(PREFIX)-1);
    }
    return stepName;
  }

}
