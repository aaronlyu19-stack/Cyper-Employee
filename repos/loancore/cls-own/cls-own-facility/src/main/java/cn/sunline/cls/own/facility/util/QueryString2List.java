/**
 * 
 */
package cn.sunline.cls.own.facility.util;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import cn.sunline.cls.param.enums.RepayType;

/** 
 * 查询接口分隔符拼接工具
 * 
 * @author Lisy
 * <p>传参示例</p>
 * <table border>
 * <tr><th>分隔符</th><th>请求字符串</th><th>枚举类型</th><th>
 * <tr><td>|</td><td>P|M|D</td><td>RepayType</td></td>
 * <p>返回的List可直接用于JPAQuery</p>
 * <p>竖线等分隔符请转义</p>
 */
@Component
@SuppressWarnings({ "unchecked", "rawtypes" })
public class QueryString2List {
	public <P extends Enum> List<P> combine(Class<P> paramClass,String value,String split){
		List<P> strList = new ArrayList<P>();
		
		String[] v2 = value.split(split);
		for(String str:v2){
				P str1 = (P) Enum.valueOf(paramClass, str);
				strList.add(str1);
			}
		return strList;
	}
	
	public static void main(String[] args) {
		QueryString2List f = new QueryString2List();
		List<RepayType> l = f.combine(RepayType.class, "P|M|D", "\\|");
		for(RepayType r : l){
			System.out.println(r);
		}
	}
}

