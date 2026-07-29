package cn.sunline.cls.own.facility.util;

import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.param.enums.ClearStatus;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * javabean转换工具类
 * @author create by liucs on 2017年5月24日 下午2:52:33  
 * @version V1.0
 */
public class BeanConverterUtils {
	
	/**
	 * javaBean 转 Map
	 * @param object
	 *            需要转换的javabean
	 * @return 转换结果map
	 * @throws Exception
	 */
	@SuppressWarnings("rawtypes")
	public static Map<String, String> beanToMap(Object object) throws Exception {
		Map<String, String> map = new HashMap<String, String>();

		Class cls = object.getClass();
		Field[] fields = cls.getDeclaredFields();
		for (Field field : fields) {
			field.setAccessible(true);
			map.put(field.getName(), field.get(object) == null ? "":field.get(object).toString());
		}
		return map;
	}

	/**
	 *
	 * @param map
	 *            需要转换的map
	 * @param cls
	 *            目标javaBean的类对象
	 * @return 目标类object
	 * @throws Exception
	 */
	@SuppressWarnings("rawtypes")
	public static Object mapToBean(Map<String, Object> map, Class cls)
			throws Exception {
		Object object = cls.newInstance();
		for (String key : map.keySet()) {
			Field temFiels = cls.getDeclaredField(key);
			temFiels.setAccessible(true);
			temFiels.set(object, map.get(key));
		}
		return object;
	}

	/**
	 *
	 * @param clsOrder
	 * @param newClsOrder
	 * @return
	 */
	public static ClsOrder orderToNewOrder(ClsOrder clsOrder,ClsOrder newClsOrder){
		String org = clsOrder.getOrg();
		String custId = clsOrder.getCustId();
		String uid = clsOrder.getUid();
		String productCd = clsOrder.getProductCd();
		String loanAcctNo = clsOrder.getLoanAcctNo();
		String billNo = clsOrder.getBillNo();
		String stmtNo = clsOrder.getStmtNo();
		String payChannel = clsOrder.getPayChannel();
		OrderType orderType = clsOrder.getOrderType();
		BigDecimal orderAmt = clsOrder.getOrderAmt();
		OrderStatus orderStatus = clsOrder.getOrderStatus();
		BigDecimal dealAmt = clsOrder.getDealAmt();
		Date setupDate = clsOrder.getSetupDate();
		Date postDate = clsOrder.getPostDate();
		String workOrderType = clsOrder.getWorkOrderType();
		PostingFlag postingFlag = clsOrder.getPostingFlag();
		Date sendTime = clsOrder.getSendTime();
		Date respTime = clsOrder.getRespTime();
		ClearStatus clearStatus = clsOrder.getClearStatus();
		Indicator isOnline = clsOrder.getIsOnline();
		String origOrderId = clsOrder.getOrigOrderId();
		String lockTermDetails = clsOrder.getLockTermDetails();
		newClsOrder.setOrg(org);
		newClsOrder.setOrderId(SimpleUUIDUtils.generator());
		newClsOrder.setCustId(custId);
		newClsOrder.setUid(uid);
		newClsOrder.setProductCd(productCd);
		newClsOrder.setLoanAcctNo(loanAcctNo);
		newClsOrder.setBillNo(billNo);
		newClsOrder.setStmtNo(stmtNo);
		newClsOrder.setPayChannel(payChannel);
		newClsOrder.setOrderType(orderType);
		newClsOrder.setOrderAmt(orderAmt);
		newClsOrder.setOrderStatus(orderStatus);
		newClsOrder.setDealAmt(dealAmt);
		newClsOrder.setSetupDate(setupDate);
		newClsOrder.setPostDate(postDate);
		newClsOrder.setPostingFlag(postingFlag);
		newClsOrder.setSendTime(sendTime);
		newClsOrder.setRespTime(respTime);
		newClsOrder.setClearStatus(clearStatus);
		newClsOrder.setIsOnline(isOnline);
		newClsOrder.setOrigOrderId(origOrderId);
		newClsOrder.setLockTermDetails(lockTermDetails);
		newClsOrder.setWorkOrderType(workOrderType);
		return newClsOrder;
	}
}
