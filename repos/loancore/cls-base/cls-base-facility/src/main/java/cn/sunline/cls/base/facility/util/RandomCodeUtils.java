package cn.sunline.cls.base.facility.util;

import java.util.Random;

import org.apache.commons.lang3.RandomStringUtils;

/**
 * 随机码生成工具
 * 目前只支持数字 或 字母数字混合 随机码
 * 
 * @author lrl
 */
public class RandomCodeUtils {
	
	/**
	 * 默认随机码长度 6
	 */
	public static final int DEFAULT_LENGTH = 6;
	
	/**
	 * 默认全部数字
	 */
	public static final boolean NUM_FLAG = true;
	
	/**
	 * 默认规则生成 随机码
	 * @return
	 */
	public static String genCode(){
		return genRandomStringCode(NUM_FLAG, DEFAULT_LENGTH);
	}
	
	/**
	 * 生成默认长度的 指定是否全数字 随机码
	 * 
	 * @param isAllNum
	 * @return
	 */
	public static String genCode(boolean isAllNum){
		return genRandomStringCode(isAllNum, DEFAULT_LENGTH);
	}
	
	/**
	 * 生成指定长度的 随机码
	 * 
	 * @param length
	 * @return
	 */
	public static String genCode(int length){
		return genRandomStringCode(NUM_FLAG, length);
	}
	
	/**
	 * 生成指定长度 指定是否全数字 随机码
	 * 
	 * @param isAllNum
	 * @param length
	 * @return
	 */
	public static String genCode(boolean isAllNum, int length){
		Random random = new Random();
		StringBuilder result = new StringBuilder(length);
		if (isAllNum){//全数字随机码
			return String.valueOf(random.nextDouble()).substring(2,2 + length);
		} else {//数字字符随机码
			for(int i = 0; i < length; i++) {  
				boolean letterFlag = random.nextInt(2) % 2 == 0 ? true : false; // 输出字母还是数字  
				if (letterFlag) {//字母
					int choice = random.nextInt(2) % 2 == 0 ? 65 : 97; //取得大写字母还是小写字母 
					result.append(choice + random.nextInt(26));
				} else {
					result.append(random.nextInt(10));
				}
			}
		}
		return result.toString();
	}
	
	/**
	 * 通过RandomStringUtil生成随机码
	 * 
	 * @param isAllNum
	 * @param length
	 * @return
	 */
	public static String genRandomStringCode(boolean isAllNum, int length){
		String result = "";
		if (isAllNum){//全数字随机码
			result = RandomStringUtils.randomNumeric(length);
			
		} else {//数字字符随机码
			result = RandomStringUtils.randomAlphanumeric(length);
		}
		return result;
	}
}
