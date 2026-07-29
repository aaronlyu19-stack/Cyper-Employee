package cn.caijiajia.hbloandeal.util;

public class EncryptionUtils {

    /**
     * 姓名2个字的，第二个字加密；超过2个字的，首尾不加密，其他都加密
     */
    public static String nameEncryption(String name) {
        if(StringUtil.isNullOrEmpty(name)){
            return "";
        }
        StringBuilder sb = new StringBuilder();
        if (name.length()>2){
            sb.append(name.substring(0,1));
            String a =  name.substring(1,name.length()-1);
            for (int i = 0; i < a.length(); i++) {
                sb.append("*");
            }
            sb.append(name.substring(name.length()-1,name.length()));
        }else if(name.length()==2){
            sb.append(name.substring(0,1));
            sb.append("*");
        }else {
            sb.append("*");
        }
        return  sb.toString();
    }

    /**
     * 账号显示前四后三，中间标加密
     */
    public static String cardNoEncryption(String cardNo) {
        if(StringUtil.isNullOrEmpty(cardNo)){
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(cardNo.substring(0,4));
        String a =  cardNo.substring(4,cardNo.length()-3);
        for (int i = 0; i < a.length(); i++) {
            sb.append("*");
        }
        sb.append(cardNo.substring(cardNo.length()-3,cardNo.length()));

        return  sb.toString();
    }
}
