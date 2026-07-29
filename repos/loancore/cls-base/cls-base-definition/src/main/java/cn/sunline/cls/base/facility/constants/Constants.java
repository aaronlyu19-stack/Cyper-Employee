package cn.sunline.cls.base.facility.constants;

import cn.sunline.cls.param.enums.AcctingMode;
import cn.sunline.common.enums.Indicator;
import com.google.common.collect.ImmutableMap;

import java.math.RoundingMode;
import java.util.Map;

/**
 * 常量定义
 * 
 * @author yuyang
 */
public class Constants {
	
	/**
	 * 期数-费用代码分隔符
	 */
	public static final String TERM_FEE_SPLIT = "|";
	
	/**
	 * 参数key产品代码分隔符
	 */
	public static final String PRODUCT_CD_SPLIT = "|";
	/**
	 * 参数周期间隔分隔符
	 */
	public static final String PRODUCT_CYCLE_INTERVAL = ",";

	public static final String SPLIT = "_";
	/**
	 * 取资金配置中心分隔符
	 */
	public static final String FUND_SPLIT = "-";
	
	public static final int RESULT_SCALE = 2;

	public static final int RESULT_SCALE_ZERO = 0;

	public static final int MID_SCALE = 8;
	public static final int CALC_SCALE = 20;
	
	public static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

	public static final Indicator isBackdate = Indicator.Y;
	
	public static final Indicator isDailyAccting = Indicator.Y;
	
	public static final String CLS_DAILY_JOB = "clsDailyJob";
	
	public static final String FILTER_AGECD = "0123456789";  //锁定码页面不操作账龄相关锁定码

	public static final String AGENT_PARTNER_CD_OWN = "own_";

	public static final String TERMINAL_TYPE_CLS = "CLS";

	public static final String SYSTEM = "cn.sunline.cls";
	public static final String SYSTEM_OWN = "cn.sunline.cls.own";
	public static final String SYSTEM_TRUST = "cn.sunline.cls.trust";

	public static final String API_ASSET_MEITUAN = "MEITUAN";

	//Cls_Loan_Monitor扩展Key
	public static final String REFUND_AMOUNT = "refundAmount";

	public static final String SYSTEM_STATUS_CACHE_KEY = "SYSTEM_STATUS_CATCH_KEY";


	public static final Map<AcctingMode, String> payCallbackSystemMap = ImmutableMap.of(
			AcctingMode.I, Constants.SYSTEM_OWN
			, AcctingMode.P, Constants.SYSTEM_TRUST);
	/**
	 * 根据核算方式获取 支付回调系统
	 * @param acctingMode
	 * @return
	 */
	public static String getPayCallbackSystem(AcctingMode acctingMode){
		return payCallbackSystemMap.get(acctingMode);
	}

}
