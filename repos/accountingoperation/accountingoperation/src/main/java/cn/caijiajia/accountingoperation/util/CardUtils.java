package cn.caijiajia.accountingoperation.util;

/**
 * 卡工具类
 *
 * @author GengZhuozhuo
 * @date 2019-05-07
 */
public class CardUtils {

    /**
     * 获取卡尾号
     * @param cardNo	尾号
     * @param size	尾号长度
     * @return
     */
    public static String getCardTailNumber(String cardNo,int size){
        if(cardNo != null && !"".equals(cardNo) && cardNo.length() >= size){
            return cardNo.substring(cardNo.length()-size);
        }
        return null;
    }

}
