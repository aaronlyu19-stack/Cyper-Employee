package cn.sunline.cls.base.facility.util;

public class CardNoUtils {
	
	public static String getCardNo_E4(String cardNo) {
		return cardNo.substring(cardNo.length() -4, cardNo.length());
	}
	
}
