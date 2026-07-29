package cn.caijiajia.channelcore.difference.fql.util;

import com.alibaba.fastjson.serializer.NameFilter;

public class SnakeNameFilter implements NameFilter {

	@Override
	public String process(Object object, String name, Object value) {
		  if (name == null || name.length() == 0) {
	            return name;
	       }

		  String snakeName = translate(name);
	       return snakeName;
	}
	
	
	private static String  translate(String propertyName){
		StringBuilder buf = new StringBuilder();
        for (int i = 0; i < propertyName.length(); ++i) {
            char ch = propertyName.charAt(i);
            if (ch >= 'A' && ch <= 'Z') {
                char ch_ucase = (char) (ch + 32);
                if (i > 0) {
                    buf.append('_');
                }
                buf.append(ch_ucase);
            } else {
                buf.append(ch);
            }
        }
        return buf.toString();
    }
}
