package cn.sunline.cls.base.facility.rpccall;

import static cn.sunline.cls.base.facility.constants.Constants.PRODUCT_CD_SPLIT;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.google.common.collect.Maps;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import cn.sunline.cls.param.def.BillingDate;
import cn.sunline.cls.param.def.HierarchyTable;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 参数校验公用服务
 * @author liruilin
 *
 */
@Component
public class ParamManager {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private UnifiedParameterFacility unifiedParameterFacility;
	
	/**
	 * 获取产品参数
	 * 
	 * @param productCd
	 * @param productSubCd
	 * @param info
	 */
	public void loadProdParam(String productCd, String productSubCd, LoanInfo info) {
		this.loadProduct(productCd, info);
		this.loadProductSub(productSubCd, info);
	}
	
	/**
	 * 获取产品参数并验证产品有效性
	 * @param productCd
	 * @param productSubCd
	 * @param processDate
	 * @param info
	 */
	public void loadCheckProdParam(String productCd, String productSubCd, Date processDate, LoanInfo info){
		this.loadProdParam(productCd, productSubCd, info);
		this.checkProduct(processDate, info);
		this.checkProductSub(processDate, info);
	}
	
	/**
	 * 验证产品有效性
	 * @param processDate
	 * @param info
	 */
	public void checkProduct(Date processDate, LoanInfo info){
		Product product = info.getProduct();
		if(!product.productStatus.getBooleanValue()){
			RespCode.E_001.exception("产品"+ product.productCd +"未启用");
		}
	}
	
	/**
	 * 验证子产品有效性
	 * @param processDate
	 * @param info
	 */
	public void checkProductSub(Date processDate, LoanInfo info){
		ProductSub productSub = info.getProductSub();
		if(!productSub.status.getBooleanValue()){
			RespCode.E_001.exception("子产品"+ productSub.productSubCd +"未启用");
		}

		if(productSub.repayMethod == RepayMethod.PP){
			if(productSub.cyclePrinRateMap == null || !productSub.cycleCnt.equals(productSub.cyclePrinRateMap.size())){
				RespCode.E_002.exception("分期还本子产品" + productSub.productSubCd + "分期期数和本金分解期数不一致");
			} else {
				BigDecimal totPrinRate = BigDecimal.ZERO;
				for (Entry<Integer, BigDecimal> rate : productSub.cyclePrinRateMap.entrySet()) {
					totPrinRate = totPrinRate.add(rate.getValue());
				}
				if(totPrinRate.compareTo(BigDecimal.ONE) != 0){
					RespCode.E_002.exception("分期还本子产品" + productSub.productSubCd + "本金分解比例和不为100%");
				}
			}
		}
//		if(!KC.date.containsBetween(processDate, productSub.startDate, productSub.endDate)){
//			RespCode.E_001.exception("业务日期["+ KC.date.format(processDate, KC.datetimePattern.DATE_LINE) +"]，子产品"+ productSub.productSubCd +"不在启用时间范围[" + KC.date.format(productSub.startDate, KC.datetimePattern.DATE_LINE) + "," + KC.date.format(productSub.endDate, KC.datetimePattern.DATE_LINE) + "]");
//		}
	}

	/**
	 * 根据产品代码加载产品
	 * 
	 * @param productCd
	 * @param info
	 */
	public Product loadProduct(String productCd, LoanInfo info){
		if (logger.isDebugEnabled()){
			logger.debug("获取产品[{}]", productCd);
		}
		Product product = unifiedParameterFacility.retrieveParameterObject(productCd, Product.class);
		if(product!=null){
			info.setProduct(product);
		}else{
			RespCode.E_003.exception("参数异常，产品代码:[" + productCd + "]不存在");
		}
		return product;
	}
	
	/**
	 * 根据产品代码加载产品
	 * @param productCd
	 * @return
	 */
	public Product loadProduct(String productCd){
		if (logger.isDebugEnabled()){
			logger.debug("获取产品[{}]", productCd);
		}
		Product product = unifiedParameterFacility.retrieveParameterObject(productCd, Product.class);
		if(product == null){
			RespCode.E_003.exception("参数异常，产品代码:[" + productCd + "]不存在");
		}
		return product;
	}
	
	/**
	 * 加载产品集合
	 * @param productCd
	 * @return
	 */
	public List<Product> loadAllProduct(){
		Map<String,Product> productAll =unifiedParameterFacility.retrieveParameterObject(Product.class);
		Product product = null;
		Set<Entry<String, Product>> entrySet = productAll.entrySet();
		List<Product> productCollections= new ArrayList<Product>();
		for (Entry<String, Product> mapz :entrySet) {
			product = mapz.getValue();
			productCollections.add(product);
		}
		return productCollections;
	}

	/**
	 * 根据子产品代码加载子产品
	 * @param productSubCd
	 * @return
	 */
	public ProductSub loadProductSub(String productSubCd){
		if (logger.isDebugEnabled()){
			logger.debug("获取子产品[{}]", productSubCd);
		}
		ProductSub productSub = unifiedParameterFacility.retrieveParameterObject(productSubCd, ProductSub.class);
		if(productSub == null){
			RespCode.E_003.exception("参数异常，获取不到子产品[" +productSubCd + "]");
		}
		return productSub;
	}
	
	/**
	 * 根据子产品代码加载子产品
	 * 
	 * @param productSubCd
	 * @param info
	 */
	public ProductSub loadProductSub(String productSubCd, LoanInfo info){
		ProductSub productSub = this.loadProductSub(productSubCd);
		info.setProductSub(productSub);
		return productSub;
	}
	
	/**
	 * 根据期数+金额+标签加载子产品
	 * 一次性还本付息还需要周期间隔
	 * @param terms
	 * @param amt
	 * @param tag
	 * @param cycleInterval
	 * @param info
	 */
	public void loadProductSub(RepayMethod repayMethod, Integer terms, BigDecimal amt, String tag, Integer cycleInterval, LoanInfo info){
		if(repayMethod == RepayMethod.OT){
			if(info.getProduct().cycleIntervalType==null || info.getProduct().cycleIntervalType.get(repayMethod)==null){
				RespCode.E_001.exception("没有匹配的子产品, 产品代码["+info.getProduct().productCd+"], 还款方式["+repayMethod+"]+期数["+terms+"]+金额["+amt+"]+标签["+tag+"]");
			}
			switch (info.getProduct().cycleIntervalType.get(repayMethod)) {
			case I:
				cycleInterval = info.getProduct().cycleIntervalMap.get(repayMethod);
				if(cycleInterval == null){
					RespCode.E_001.exception("该产品一次性还本付息还款方式, 未指定统一周期间隔");
				}
				logger.debug("产品代码[{}], 根据还款方式[{}]+期数[{}]+金额[{}]+标签[{}]+统一周期间隔[{}], 查找子产品", info.getProduct().productCd, repayMethod, terms, amt, tag, cycleInterval);
				break;
			case R:
				if(cycleInterval == null){
					RespCode.E_001.exception("该产品一次性还本付息还款方式, 需上送周期间隔");
				}
				logger.debug("产品代码[{}], 根据还款方式[{}]+期数[{}]+金额[{}]+标签[{}]+上送周期间隔[{}], 查找子产品", info.getProduct().productCd, repayMethod, terms, amt, tag, cycleInterval);
				break;
			default:
				RespCode.E_001.exception("该产品一次性还本付息还款方式, 周期间隔类型不存在["+info.getProduct().cycleIntervalType.get(repayMethod)+"]");
			}
		} else{
			logger.debug("产品代码[{}], 根据根据还款方式[{}]+期数[{}]+金额[{}]+标签[{}], 查找子产品", info.getProduct().productCd, repayMethod, terms, amt, tag);
		}
		
		Map<String, ProductSub> productSubMap = Maps.newHashMap();
		try{
			productSubMap = unifiedParameterFacility.startWithRetrieveParameters(info.getProduct().productCd+PRODUCT_CD_SPLIT, ProductSub.class);
		} catch (Exception e) {
			logger.error("获取子产品参数异常", e);
			RespCode.E_001.exception("获取子产品参数异常");
		}
			
		for(ProductSub productSub : productSubMap.values()){
			if(repayMethod == productSub.repayMethod
					&& terms.intValue()==productSub.cycleCnt.intValue() 
					&& KcNumberUtils.inRange(amt, productSub.minAmt, productSub.maxAmt)
					&& (KC.string.isBlank(tag) || tag.equals(productSub.tag))
					&& productSub.status.equals(Indicator.Y)){
				
				if(repayMethod == RepayMethod.OT){
					// 一次性还本付息，需要匹配周期间隔
					if(productSub.cycleIntervalMin == null || productSub.cycleIntervalMax == null || KcNumberUtils.inRange(cycleInterval, productSub.cycleIntervalMin, productSub.cycleIntervalMax)) {
						info.setProductSub(productSub);
						return;
					}
				} else {
					info.setProductSub(productSub);
					return;
				}
			}
		}
		RespCode.E_001.exception("没有匹配的子产品, 产品代码["+info.getProduct().productCd+"],还款方式["+repayMethod+"]+期数["+terms+"]+金额["+amt+"]+标签["+tag+"]");
	}
	
	/**
	 * 参数key拼接productCd前缀
	 *  用于获取参数key:
	 *   {@link ProductSub}
	 *   {@link HierarchyTable}
	 * 
	 * @param productCd
	 * @param paramKey
	 * @return
	 */
	public String getParamKeyStartWithProductCd(String productCd, String paramKey) {
		return productCd+PRODUCT_CD_SPLIT+paramKey;
	}
	
	/**
	 * 获取所有子产品
	 */
	public void getAllProductSub(List<ProductSub> productSubs,String productCd){
		if(productSubs==null){
			return;
		}
		productSubs.addAll(unifiedParameterFacility.startWithRetrieveParameters(productCd+PRODUCT_CD_SPLIT,ProductSub.class).values());
	}
	
	/**
	 * 根据还款方式筛选子产品
	 */
	public void productSubFilterByRepayMethod(List<ProductSub> productSubs,RepayMethod repayMethod){
		logger.info("根据还款方式[{}]筛选子产品",repayMethod);
		//条件为空则不筛选
		if(repayMethod==null||productSubs==null){
			return;
		}
		for(Iterator<ProductSub> it = productSubs.iterator();it.hasNext();){
			ProductSub sub = it.next();
			if(!sub.repayMethod.equals(repayMethod)){
				it.remove();
			}
		}
	}
	
	/**
	 * 根据期数筛选子产品
	 */
	public void productSubFilterByTerm(List<ProductSub> productSubs,Integer terms){
		logger.info("根据期数[{}]筛选子产品",terms);
		//条件为空则不筛选
		if(terms==null||productSubs==null){
			return;
		}
		for(Iterator<ProductSub> it = productSubs.iterator();it.hasNext();){
			ProductSub sub = it.next();
			if(sub.cycleCnt.compareTo(terms)!=0){
				it.remove();
			}
		}
	}
	
	/**
	 * 根据金额筛选子产品
	 */
	public void productSubFilterByAmt(List<ProductSub> productSubs,BigDecimal amt){
		logger.info("根据金额[{}]筛选子产品",amt);
		//条件为空则不筛选
		if(amt==null||productSubs==null){
			return;
		}
		for(Iterator<ProductSub> it = productSubs.iterator();it.hasNext();){
			ProductSub sub = it.next();
			if(sub.maxAmt.compareTo(amt)<0||sub.minAmt.compareTo(amt)>0){
				it.remove();
			}
		}
	}
	
	/**
	 * 根据金额筛选子产品
	 */
	public void productSubFilterByTag(List<ProductSub> productSubs,String tag){
		logger.info("根据标签[{}]筛选子产品",tag);
		//条件为空则不筛选
		if(KC.string.isBlank(tag)||productSubs==null){
			return;
		}
		for(Iterator<ProductSub> it = productSubs.iterator();it.hasNext();){
			ProductSub sub = it.next();
			if(!KC.string.contains(sub.tag, tag)){
				it.remove();
			}
		}
	}
	
	/**
	 * 根据产品组代码加载产品组
	 * @param productGroupCd
	 * @return
	 */
	public ProductGroup loadProductGroup(String productGroupCd, LoanInfo info){
		if (logger.isDebugEnabled()){
			logger.debug("获取产品组[{}]", productGroupCd);
		}
		ProductGroup productGroup = unifiedParameterFacility.retrieveParameterObject(productGroupCd, ProductGroup.class);
		if(productGroup == null){
			RespCode.E_003.exception("参数异常，产品组代码:[" + productGroup + "]不存在");
		}
		info.setProductGroup(productGroup);
		return productGroup;
	}
	/**
	 * 根据产品代码加载产品
	 * @param productGroupCd
	 * @return
	 */
	public ProductGroup loadProductGroup(String productGroupCd){
		if (logger.isDebugEnabled()){
			logger.debug("获取产品组[{}]", productGroupCd);
		}
		ProductGroup productGroup = unifiedParameterFacility.retrieveParameterObject(productGroupCd, ProductGroup.class);
		if(productGroup == null){
			RespCode.E_003.exception("参数异常，产品组:[" + productGroup + "]不存在");
		}
		return productGroup;
	}
	/**
	 * 根据UID首位加载账单日
	 * @param productCd
	 * @return
	 */
	public Map<String, BillingDate> loadAllBillDate(String firstUid){
		if (logger.isDebugEnabled()){
			logger.debug("获取账单日参数[{}]", firstUid);
		}
		return unifiedParameterFacility.retrieveParameterObject(BillingDate.class);
	}
	
	/**
	 * 根据UID首位加载账单日
	 * @param productCd
	 * @return
	 */
	public BillingDate loadBillDate(String firstUid){
		if (logger.isDebugEnabled()){
			logger.debug("获取账单日参数[{}]", firstUid);
		}
		return unifiedParameterFacility.retrieveParameterObject(firstUid, BillingDate.class);
	}
}
