package cn.sunline.cls.base.service.tnq.product;

import static cn.sunline.cls.base.facility.constants.Constants.PRODUCT_CD_SPLIT;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.api.comm.param.proto.ChargeFeeDefItem;
import cn.sunline.cls.base.service.api.comm.param.proto.LateFeeDef;
import cn.sunline.cls.base.service.api.comm.param.proto.MulctDef;
import cn.sunline.cls.base.service.api.comm.param.proto.ServiceFeeDefItem;
import cn.sunline.cls.base.service.api.tnq.proto.TNQProductReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQProductResp;
import cn.sunline.cls.base.service.api.tnq.proto.TNQProductRespSubProduct;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.def.loan.fee.ChargeFeeDef;
import cn.sunline.cls.param.def.loan.fee.MulctTable;
import cn.sunline.cls.param.def.loan.fee.ServiceFeeDef;
import cn.sunline.cls.param.enums.PenaltyUpType;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/** 
 * 产品查询-业务处理
 * 
 * @author Lisy
 * @date 2017年3月15日
 * @version 1.0 
 */
public class TNQProductProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNQProductReq, TNQProductResp>>{

	@Autowired
	public UnifiedParameterFacility unifiedParameterFacility;
	
	@Autowired
	private ParamManager paramService;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNQProductReq, TNQProductResp> context) {
		TNQProductResp resp = context.getRespInfo();
		List<ProductSub> productSubs = new ArrayList<ProductSub>();
		//加载数据
		this.loadProdParam(context,productSubs);
		
		//产品基本信息
		this.setProductInfo(resp,context.getLoanInfo().getProduct());
		
		//收取费用列表
		this.setFeeList(resp,context.getLoanInfo().getProduct());
		
		//支持服务列表
		this.setServiceList(resp,context.getLoanInfo().getProduct());
		
		//子产品信息
		this.setProdSubInfo(resp,context.getLoanInfo().getProduct(),productSubs);
		
		return ExecuteStatus.CONTINUE;
	}

	private void loadProdParam(ClsTxnContext<TNQProductReq, TNQProductResp> context, List<ProductSub> productSubs) {
		TNQProductReq req = context.getReqInfo();
		// 加载产品
		paramService.loadProduct(req.getProductCd(), context.getLoanInfo());
		// 如果只查询产品，则置空子产品
		if(TNQProductConstants.RANGE_P.equals(req.getRange())){
			return;
		}
		
		// 如有子产品编号, 则直接加载子产品
		if(StringUtils.isNotBlank(req.getProductSubCd())){
			paramService.loadProductSub(req.getProductCd()+PRODUCT_CD_SPLIT+req.getProductSubCd(),  context.getLoanInfo());
			productSubs.add(context.getLoanInfo().getProductSub());
			ProductSub productSub = context.getLoanInfo().getProductSub();
			if ((null != req.getRepayMethod() && productSub.repayMethod != req.getRepayMethod()) || 
			        (StringUtils.isNotBlank(req.getTag()) && !productSub.tag.equals(req.getTag())) || 
			        (null != req.getLoanTerm() && productSub.cycleCnt != req.getLoanTerm()) || 
			        (null != req.getLoanAmt() && productSub.minAmt.compareTo(req.getLoanAmt()) <= 0 && productSub.maxAmt.compareTo(req.getLoanAmt()) >= 0)) {
			    RespCode.E_001.exception("参数异常，子产品productSubCd与repayMethod、loanTerm、loanAmt、tag不匹配");
			}
		}else{
			//否则根据还款方式+期数+金额+标签查找子产品
			paramService.getAllProductSub(productSubs,req.getProductCd());
			//根据条件筛选子产品
			paramService.productSubFilterByRepayMethod(productSubs, req.getRepayMethod());
			paramService.productSubFilterByTag(productSubs, req.getTag());
			paramService.productSubFilterByTerm(productSubs, req.getLoanTerm());
			paramService.productSubFilterByAmt(productSubs, req.getLoanAmt());
			
		}
	}

	/**
	 * @param resp
	 * @param product
	 */
	private void setProductInfo(TNQProductResp resp, Product product) {
		resp.setProductCd(product.productCd);
		resp.setProductName(product.productName);
		resp.setDescription(product.description);
		resp.setProductStatus(product.productStatus);
		resp.setSetupMode(product.setupMode);
		resp.setProductGroupCd(product.productGroupCd);
//		resp.setFundsPlanCd(product.fundsPlanCd);
//		resp.setAcctingMode(product.acctingMode);
//		resp.setIsJointLoan(product.isJointLoan);
	}

	/**
	 * 产品支持服务列表
	 * 
	 * @param resp
	 * @param product
	 */
	private void setServiceList(TNQProductResp resp, Product product) {
		List<String> serviceList = new ArrayList<String>();
		if(null != product.isCycleDayChange && product.isCycleDayChange.getBooleanValue()){
			serviceList.add("CYCLE_DAY_CHANGE");
		}
		if(null != product.isExtend && product.isExtend.getBooleanValue()){
			serviceList.add("EXTEND");
		}
		if(null != product.isShorten && product.isShorten.getBooleanValue()){
			serviceList.add("SHORTEN");
		}
		if(null != product.isShrink && product.isShrink.getBooleanValue()){
			serviceList.add("SHRINK");
		}
		if(null != product.returnInd && product.returnInd.getBooleanValue()){
			serviceList.add("RETURN");
		}
		if(null != product.advSettleInd && product.advSettleInd.getBooleanValue()){
			serviceList.add("ADV_SETTLE");
		}
		resp.setSupportServList(serviceList);
	}

	/**
	 * 收取费用列表
	 * 
	 * @param resp
	 * @param product
	 */
	private void setFeeList(TNQProductResp resp, Product product) {
		List<String> feeList = new ArrayList<String>();
		if(null != product.isLoanServFee && product.isMulctFee.getBooleanValue()){
			feeList.add(BucketConstants.MULCT_FEE);
		}
//		if(product.isGuaranteeFee.getBooleanValue()){
//			feeList.add(BucketConstants.GUARANTEE_FEE);
//		}
		if(null != product.isLoanServFee && product.isLoanServFee.getBooleanValue()){
			feeList.add(BucketConstants.LOAN_SERV_FEE);
		}
		if(null != product.isLateFee && product.isLateFee.getBooleanValue()){
			feeList.add(BucketConstants.LATE_FEE); 
		}
		if(null != product.isWithdrawFee && product.isWithdrawFee.getBooleanValue()){
			feeList.add("WITHDRAW_FEE"); 
		}
		if(null != product.isTermServFee && product.isTermServFee.getBooleanValue()){
			feeList.add(BucketConstants.TERM_SERV_FEE);
		}
		if(product.serviceFeeDeclare != null && !product.serviceFeeDeclare.isEmpty()){
			feeList.addAll(product.serviceFeeDeclare.keySet());
		}
		
		resp.setFeeList(feeList);
	}

	private void setProdSubInfo(TNQProductResp resp,Product product, List<ProductSub> productSubs){
		List<TNQProductRespSubProduct> prodSubList = new ArrayList<TNQProductRespSubProduct>();
		
		for(ProductSub productSub : productSubs){
			TNQProductRespSubProduct respProdSub = new TNQProductRespSubProduct();
			
			//子产品基本信息
			respProdSub.setProductSubCd(productSub.productSubCd.substring(productSub.productSubCd.indexOf(PRODUCT_CD_SPLIT)+1));
			respProdSub.setDescription(productSub.description);
			respProdSub.setRepayMethod(productSub.repayMethod);
			respProdSub.setCycleCnt(productSub.cycleCnt);
			respProdSub.setMaxAmt(productSub.maxAmt);
			respProdSub.setMinAmt(productSub.minAmt);
			respProdSub.setTag(productSub.tag);
			respProdSub.setCycleType(product.cycleTypeMap.get(productSub.repayMethod));
			respProdSub.setCycleInterval(product.cycleIntervalMap.get(productSub.repayMethod));
			respProdSub.setCycleIntervalMin(productSub.cycleIntervalMin);
			respProdSub.setCycleIntervalMax(productSub.cycleIntervalMax);
			respProdSub.setInterestRatePeriod(productSub.interestRatePeriod);
			respProdSub.setInterestRate(productSub.interestRate);
			if(PenaltyUpType.N != product.penaltyUpType){
				respProdSub.setIsPenaltyUp(Indicator.Y);
				respProdSub.setPenaltyUpRate(productSub.penaltyUpRate);
			}else{
				respProdSub.setIsPenaltyUp(Indicator.N);
			}
			respProdSub.setPenaltyRatePeriod(product.penaltyRatePeriod);
			respProdSub.setPenaltyRate(productSub.penaltyRate);
			respProdSub.setPenaltyUpType(product.penaltyUpType);
			respProdSub.setPenaltyUpValue(product.penaltyUpVal);
			respProdSub.setPenaltyUpRate(productSub.penaltyUpRate);
			respProdSub.setPenaltyPurposeRate(productSub.penaltyPurposeRate);
			respProdSub.setCompoundRatePeriod(product.compoundRatePeriod);
			respProdSub.setCompoundRate(productSub.compoundRate);
			
			//罚金信息
			if(product.isMulctFee != null && product.isMulctFee.getBooleanValue()){
				MulctDef mulctDef = new MulctDef();
				
				try{
					MulctTable mulctTable = unifiedParameterFacility.retrieveParameterObject(productSub.mulctTableCd, MulctTable.class);
					
					mulctDef.setDescription(mulctTable.description);
					mulctDef.setMulctFeeMethod(mulctTable.mulctFeeMethod);
					mulctDef.setMulctFeeRadix(mulctTable.mulctFeeRadix);
					mulctDef.setMulctTableName(mulctTable.mulctTableName);
					
//					List<MulctFeeDef> mulctFeeDefList =  new ArrayList<MulctFeeDef>();
//					
//					for(Integer mulctFeedefKey : mulctTable.mulctFeeDefMap.keySet()){
//						MulctFeeDef mulctFeeDef = new MulctFeeDef();
//						MulctFeeDef entry = mulctTable.mulctFeeDefMap.get(mulctFeedefKey);
//						mulctFeeDef.setDays(mulctFeedefKey);
//						mulctFeeDef.setMulctFeeRate(entry.mulctFeeRate);
//						mulctFeeDef.setMulctFeeVal(entry.mulctFeeVal);
//						mulctFeeDefList.add(mulctFeeDef);
//					}
//					mulctDef.setMulctFeeDef(mulctFeeDefList);
					
					respProdSub.setMulctFeeDef(mulctDef);
					
				}catch(Exception e){
					throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+",获取不到罚金参数，罚金表ID["+ productSub.mulctTableCd +"]");
				}
			}
			
			//滞纳金信息
			if(product.isLateFee != null && product.isLateFee.getBooleanValue()){
				LateFeeDef lateFeeDef = new LateFeeDef();
				lateFeeDef.setLateFeeRadix(productSub.lateFeeDef.lateFeeRadix);
				lateFeeDef.setLateFeeRate(productSub.lateFeeDef.lateFeeRate);
				lateFeeDef.setLateFeeVal(productSub.lateFeeDef.lateFeeVal);
				lateFeeDef.setMaxAmt(productSub.lateFeeDef.maxAmt);
				lateFeeDef.setMinAmt(productSub.lateFeeDef.minAmt);
				respProdSub.setLateFeeDef(lateFeeDef);
			}
			
			if(product.isWithdrawFee != null && product.isWithdrawFee.getBooleanValue()){
				ChargeFeeDefItem withdrawFeeDef = new ChargeFeeDefItem();
				this.setChargeFeeInfo(withdrawFeeDef,productSub.withdrawFeeDef);
				withdrawFeeDef.setChargeFeeCd("WITHDRAW_FEE");
				respProdSub.setWithdrawFeeDef(withdrawFeeDef);
			}
			
			if(product.isCycleDayChange != null && product.isCycleDayChange.getBooleanValue()){
				ChargeFeeDefItem cycleDayChangeFeeDef = new ChargeFeeDefItem();
				this.setChargeFeeInfo(cycleDayChangeFeeDef,productSub.cycleDayChangeFeeDef);
				cycleDayChangeFeeDef.setChargeFeeCd("CYCLE_DAY_CHANGE_FEE");
				respProdSub.setCycleDayChangeFeeDef(cycleDayChangeFeeDef);
			}
			
			if(product.isExtend != null && product.isExtend.getBooleanValue()){
				ChargeFeeDefItem extendFeeDef = new ChargeFeeDefItem();
				this.setChargeFeeInfo(extendFeeDef,productSub.extendFeeDef);
				extendFeeDef.setChargeFeeCd("EXTEND_FEE");
				respProdSub.setExtendFeeDef(extendFeeDef);
			}
			
			if(product.isShorten != null && product.isShorten.getBooleanValue()){
				ChargeFeeDefItem shortenFeeDef = new ChargeFeeDefItem();
				this.setChargeFeeInfo(shortenFeeDef,productSub.shortenFeeDef);
				shortenFeeDef.setChargeFeeCd("SHORTEN_FEE");
				respProdSub.setShortenFeeDef(shortenFeeDef);
			}
			
			if(product.isShrink != null && product.isShrink.getBooleanValue()){
				ChargeFeeDefItem shrinkFeeDef = new ChargeFeeDefItem();
				this.setChargeFeeInfo(shrinkFeeDef,productSub.shrinkFeeDef);
				shrinkFeeDef.setChargeFeeCd("SHRINK_FEE");
				respProdSub.setShrinkFeeDef(shrinkFeeDef);
			}
			
			//手续费定价信息
			if(product.advSettleInd != null && product.advSettleInd.getBooleanValue()){
				ChargeFeeDefItem advSettleFeeDef = new ChargeFeeDefItem();
				this.setChargeFeeInfo(advSettleFeeDef,productSub.advSettleFeeDef);
				advSettleFeeDef.setChargeFeeCd("ADV_SETTLE_FEE");
				respProdSub.setAdvSettleFeeDef(advSettleFeeDef);
			}
			
			
			if(product.returnInd != null && product.returnInd.getBooleanValue()){
				ChargeFeeDefItem returnFeeDef = new ChargeFeeDefItem();
				this.setChargeFeeInfo(returnFeeDef,productSub.returnFeeDef);
				returnFeeDef.setChargeFeeCd("RETURN_FEE");
				respProdSub.setReturnFeeDef(returnFeeDef);
			}
			
			if(product.isLoanServFee != null && product.isLoanServFee.getBooleanValue()){
				ServiceFeeDefItem loanServFeeDef = new ServiceFeeDefItem();
				this.setServiceFeeInfo(loanServFeeDef, productSub.loanServFeeDef);
				loanServFeeDef.setServiceFeeCd("LOAN_SERV_FEE");
				respProdSub.setLoanServFeeDef(loanServFeeDef);
			}
			
			//服务费定义
			if(product.isTermServFee != null && product.isTermServFee.getBooleanValue()){
				ServiceFeeDefItem termServFeeDef = new ServiceFeeDefItem();
				this.setServiceFeeInfo(termServFeeDef, productSub.termServFeeDef);
				termServFeeDef.setServiceFeeCd("TERM_SERV_FEE");
				respProdSub.setTermServFeeDef(termServFeeDef);
			}
			
			
			
			if(product.isStampTax != null && product.isStampTax.getBooleanValue()){
				ServiceFeeDefItem stampTaxDef = new ServiceFeeDefItem();
				this.setServiceFeeInfo(stampTaxDef, productSub.stampTaxDef);
				stampTaxDef.setServiceFeeCd("STAMP_TAX");
				respProdSub.setStampTaxDef(stampTaxDef);
			}
			
			if(product.isValueAddTax != null && product.isValueAddTax.getBooleanValue()){
				ServiceFeeDefItem valueAddTaxDef = new ServiceFeeDefItem();
				this.setServiceFeeInfo(valueAddTaxDef, productSub.valueAddTaxDef);
				valueAddTaxDef.setServiceFeeCd("VALUE_ADD_TAX");
				respProdSub.setValueAddTaxDef(valueAddTaxDef);
			}
			
			//自定义费用
			List<ServiceFeeDefItem> costomFeeDefList = new ArrayList<ServiceFeeDefItem>();
			if (!CollectionUtils.isEmpty(productSub.serviceFeeList)) {
				for(ServiceFeeDef costomFeeDefParam : productSub.serviceFeeList){
					ServiceFeeDefItem costomFeeDef = new ServiceFeeDefItem();
					this.setServiceFeeInfo(costomFeeDef, costomFeeDefParam);
					costomFeeDefList.add(costomFeeDef);
				}
			}
			respProdSub.setCustomFeeDefList(costomFeeDefList);
			
			prodSubList.add(respProdSub);
		}
		
		resp.setProductSubList(prodSubList);
	}
	
	private void setServiceFeeInfo(ServiceFeeDefItem serviceFeeDef,ServiceFeeDef serviceFeeDefParam){
		serviceFeeDef.setServiceFeeMethod(serviceFeeDefParam.serviceFeeMethod);
		serviceFeeDef.setServiceFeeRadix(serviceFeeDefParam.serviceFeeRadix);
		serviceFeeDef.setServiceFeeRate(serviceFeeDefParam.serviceFeeRate);
		serviceFeeDef.setServiceFeeVal(serviceFeeDefParam.serviceFeeVal);
		serviceFeeDef.setServiceFeeName(serviceFeeDefParam.serviceFeeName);
		serviceFeeDef.setServiceFeeCd(serviceFeeDefParam.serviceFeeCd);
		serviceFeeDef.setServiceFeeDescription(serviceFeeDefParam.description);
	}
	
	private void setChargeFeeInfo(ChargeFeeDefItem chargeFeeDef,ChargeFeeDef chargeFeeDefParam){
		chargeFeeDef.setChargeFeeMethod(chargeFeeDefParam.chargeFeeMethod);
		chargeFeeDef.setChargeFeeRadix(chargeFeeDefParam.chargeFeeRadix);
		chargeFeeDef.setChargeFeeRate(chargeFeeDefParam.chargeFeeRate);
		chargeFeeDef.setChargeFeeVal(chargeFeeDefParam.chargeFeeVal);
	}
}
