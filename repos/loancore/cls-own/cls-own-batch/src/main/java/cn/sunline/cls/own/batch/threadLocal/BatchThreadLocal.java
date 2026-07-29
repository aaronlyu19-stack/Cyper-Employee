package cn.sunline.cls.own.batch.threadLocal;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import cn.sunline.cls.infrastructure.shared.model.ClsFiveCategories;


public class BatchThreadLocal {
	
	private final static String  flagStr= "cacheFlag";
	
	/**
	 * 5级分类表线程级缓存
	 */
	private static ThreadLocal<Map<String, ClsFiveCategories>> fiveCategories = new ThreadLocal<Map<String, ClsFiveCategories>>(){
		
		@Override
		protected Map<String, ClsFiveCategories> initialValue() {
			return new ConcurrentHashMap<String, ClsFiveCategories>();
		}
		
	};
	
	private static ThreadLocal<Map<String,Boolean>> cacheFlag = new ThreadLocal<Map<String,Boolean>>(){
		
		@Override
		protected Map<String,Boolean>  initialValue() {
			return new ConcurrentHashMap<String, Boolean>();
		}
		
	};
	
    public static void clear() {
    	fiveCategories.remove();
    	cacheFlag.remove();
    }
    
    public static ClsFiveCategories getFiveCategory(String productCd) {
    	return fiveCategories.get().get(productCd);
    }

    public static void setFiveCategories(List<ClsFiveCategories> items) {
    	for(ClsFiveCategories item : items) {
    		fiveCategories.get().put(item.getProductCd(), item);
    	}
    	cacheFlag.get().put(flagStr, true);
    }
    
    public static Boolean hasFiveCategories() {
    	return cacheFlag.get().get(flagStr);
    }
    
}
