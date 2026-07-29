package cn.caijiajia.fundcore.service.fundcore.settle;


import org.apache.commons.lang3.StringUtils;

public class SettleAmountUtils {
    public static Boolean isFullService(SettleAmountService settleAmountService, String method, Class... parameterType){
        if(StringUtils.isBlank(method)){
            return false;
        }
        if(settleAmountService instanceof FullSettleAmountService){
            try {
                return settleAmountService.getClass().getDeclaredMethod(method,parameterType)!=null;
            } catch (NoSuchMethodException e) {
                return false;
            }
        }else {
            return false;
        }
    }
}
