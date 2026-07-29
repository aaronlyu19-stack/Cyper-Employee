package cn.sunline.cls.base.service.tnq.product;
/** 
 * @author Lisy
 * @date 2017年4月26日
 * @version 1.0 
 */
public class TNQProductConstants {
	//查询范围，仅产品
	protected static final String RANGE_P ="P";
	//查询范围，产品+子产品
	protected static final String RANGE_S ="S";
	
	//字段范围限定
	protected static final String ALL_RANGE = new StringBuilder().append(RANGE_P).append(RANGE_S).toString();
}
