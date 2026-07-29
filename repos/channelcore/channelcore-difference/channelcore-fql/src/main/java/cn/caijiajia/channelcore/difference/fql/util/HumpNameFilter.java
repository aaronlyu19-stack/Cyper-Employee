package cn.caijiajia.channelcore.difference.fql.util;

import com.alibaba.fastjson.serializer.NameFilter;

public class HumpNameFilter implements NameFilter {

	 @Override
	 public String process(Object source, String name, Object value) {
	        if (name == null || name.length() == 0) {
	            return name;
	        }

	        String snakeName = translate(name);
	        return snakeName;
	    }
	    
	    private static String  translate(String propertyName){
	    	StringBuilder buf = new StringBuilder();
	        for (int i = 0; i < propertyName.length();) {
	            char ch = propertyName.charAt(i);
	            if(ch == '_'){
	            	char ch1 = (char)(propertyName.charAt(i+1) - 32);
	            	buf.append(ch1);
	            	i += 2;
	            }else{
	            	buf.append(ch);
	            	i++;
	            }
	            
	        }
	        return buf.toString();
	    }

}
