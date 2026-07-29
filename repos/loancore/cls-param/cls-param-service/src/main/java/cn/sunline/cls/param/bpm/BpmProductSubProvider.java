package cn.sunline.cls.param.bpm;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import cn.sunline.cls.param.bpm.entity.BpmChargeFeeDef;
import cn.sunline.cls.param.bpm.entity.BpmProductSub;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.ChargeFeeMethod;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.cls.param.infrastructure.shared.enums.OptTypeDef;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;

/**
 * @author zzq
 * @date 2020/6/20
 */
@Component
public class BpmProductSubProvider implements BpmProvider<ProductSub,BpmProductSub>{


    @Override
    public Object filterValidFiled(ProductSub productSub) throws Exception {
        Map<String, Field> productSubMap = Arrays.asList(
                ProductSub.class.getDeclaredFields()
        ).stream().collect(
                Collectors.toMap(Field::getName, filed -> filed)
        );

        BpmProductSub bpmProductSub =new  BpmProductSub();


        List<Field> bpmProductSubFields = Arrays.asList(
                BpmProductSub.class.getDeclaredFields()
        );

        for( Field f  : bpmProductSubFields) {
            Field field = productSubMap.get(f.getName());
            if (field != null){
            	field.setAccessible(true);
            	f.setAccessible(true);
                if( "advSettleFeeDef".equals(field.getName()) ){
                    BpmChargeFeeDef bpmChargeFeeDef = new BpmChargeFeeDef();
                    if(productSub.advSettleFeeDef !=null) {
                        bpmChargeFeeDef.setChargeFeeMethod(productSub.advSettleFeeDef.getChargeFeeMethod());
                        bpmChargeFeeDef.setChargeFeeRadix(productSub.advSettleFeeDef.getChargeFeeRadix());
                        bpmChargeFeeDef.setChargeFeeRate(productSub.advSettleFeeDef.getChargeFeeRate());
                        bpmChargeFeeDef.setChargeFeeIRRInd(productSub.advSettleFeeDef.getChargeFeeIRRInd());
                    }
                    f.set(bpmProductSub, bpmChargeFeeDef );
                }else {
                    f.set(bpmProductSub, productSub ==null ? "" : field.get(productSub) );
                }
            }
        }
        return bpmProductSub ;
    }

    @Override
    public String translate(BpmProductSub bpmProductSub,  OptTypeDef optTypeDef) throws Exception {
    	if (bpmProductSub==null) {
			return "";
		}
//    	DecimalFormat format= new DecimalFormat("##.##%");
    	Map<String, Object> map = new HashMap<>();
    	if(StringUtils.isNotBlank(bpmProductSub.getProductSubCd())) {
    		int xb = bpmProductSub.getProductSubCd().indexOf("|");
    		map.put("productSubCd", bpmProductSub.getProductSubCd().substring(xb+1));
    	}
    	if(StringUtils.isNotBlank(bpmProductSub.getProductSubName())) map.put("productSubName", bpmProductSub.getProductSubName());
    	if(StringUtils.isNotBlank(bpmProductSub.getDescription())) map.put("description", bpmProductSub.getDescription());
    	if(bpmProductSub.getRepayMethod()!=null) {
    		if(bpmProductSub.getRepayMethod().equals(RepayMethod.AI)) map.put("repayMethod", "等额本息");
			if(bpmProductSub.getRepayMethod().equals(RepayMethod.AP)) map.put("repayMethod", "等额本金");
			if(bpmProductSub.getRepayMethod().equals(RepayMethod.AT)) map.put("repayMethod", "随借随还账单制");
			if(bpmProductSub.getRepayMethod().equals(RepayMethod.IF)) map.put("repayMethod", "分期还本");
			if(bpmProductSub.getRepayMethod().equals(RepayMethod.OT)) map.put("repayMethod", "一次性还本付息");
			if(bpmProductSub.getRepayMethod().equals(RepayMethod.PP)) map.put("repayMethod", "先息后本");
			if(bpmProductSub.getRepayMethod().equals(RepayMethod.XF)) map.put("repayMethod", "等本等费");
    	}
    	if(bpmProductSub.getCycleCnt()!=null) map.put("cycleCnt", bpmProductSub.getCycleCnt());
    	if(bpmProductSub.getMaxAmt()!=null) {
    		map.put("maxAmt", bpmProductSub.getMaxAmt().divide(new BigDecimal(100)).stripTrailingZeros().toPlainString()+"元");
    	}
    	if(bpmProductSub.getMinAmt()!=null) {
    		map.put("minAmt", bpmProductSub.getMinAmt().divide(new BigDecimal(100)).stripTrailingZeros().toPlainString()+"元");
    	}
    	if(bpmProductSub.getInterestRatePeriod()!=null) {
    		if(bpmProductSub.getInterestRatePeriod().equals(RatePeriod.D)) map.put("interestRatePeriod", "日");
    		if(bpmProductSub.getInterestRatePeriod().equals(RatePeriod.M)) map.put("interestRatePeriod", "月");
    		if(bpmProductSub.getInterestRatePeriod().equals(RatePeriod.Y)) map.put("interestRatePeriod", "年");
    	}
    	if(bpmProductSub.getInterestRate()!=null) {
    		map.put("interestRate", bpmProductSub.getInterestRate().multiply(new BigDecimal("100")).stripTrailingZeros().toString()+"%");
    	}
    	if(bpmProductSub.getPenaltyRate()!=null) {
    		map.put("penaltyRate", bpmProductSub.getPenaltyRate().multiply(new BigDecimal("100")).stripTrailingZeros().toString()+"%");
    	}
    	//实体类字段
    	if(bpmProductSub.getAdvSettleFeeDef()!=null) {
    		if(bpmProductSub.getAdvSettleFeeDef().getChargeFeeMethod()!=null) {
    			if (bpmProductSub.getAdvSettleFeeDef().getChargeFeeMethod().equals(ChargeFeeMethod.S)) map.put("chargeFeeMethod", "生效时收取");
    		}
    		if(bpmProductSub.getAdvSettleFeeDef_capCharge()!=null) {
	    		if("true".equals(bpmProductSub.getAdvSettleFeeDef_capCharge())) {
	    			map.put("chargeFeeIRRInd", "是");
	    			//如果为新增，不传值
	    			if(!(OptTypeDef.C).equals(optTypeDef)) {
		    			map.put("chargeFeeRadix", "");
		    			map.put("chargeFeeRate", "");
	    			}
	    		}else {
	    			map.put("chargeFeeIRRInd", "否");
	    			if(bpmProductSub.getAdvSettleFeeDef().getChargeFeeRadix()!=null) {
	    				if(bpmProductSub.getAdvSettleFeeDef().getChargeFeeRadix().equals(BucketRadix.CTD_PRIN)) map.put("chargeFeeRadix", "当期未还本金");
	    				if(bpmProductSub.getAdvSettleFeeDef().getChargeFeeRadix().equals(BucketRadix.CTD_PRIN_INT)) map.put("chargeFeeRadix", "当期未还本息");
	    				if(bpmProductSub.getAdvSettleFeeDef().getChargeFeeRadix().equals(BucketRadix.CTD_PRIN_INT_FEE)) map.put("chargeFeeRadix", "当期未还本息费");
	    				if(bpmProductSub.getAdvSettleFeeDef().getChargeFeeRadix().equals(BucketRadix.INIT_PRIN)) map.put("chargeFeeRadix", "总本金");
	    				if(bpmProductSub.getAdvSettleFeeDef().getChargeFeeRadix().equals(BucketRadix.LENDING_AMT)) map.put("chargeFeeRadix", "放款金额");
	    				if(bpmProductSub.getAdvSettleFeeDef().getChargeFeeRadix().equals(BucketRadix.OVER_DUE_PRIN)) map.put("chargeFeeRadix", "逾期本金");
	    				if(bpmProductSub.getAdvSettleFeeDef().getChargeFeeRadix().equals(BucketRadix.REMAIN_PRIN)) map.put("chargeFeeRadix", "未到期本金(所有未结转的本金)");
	    				if(bpmProductSub.getAdvSettleFeeDef().getChargeFeeRadix().equals(BucketRadix.REMAIN_PRIN_INT)) map.put("chargeFeeRadix", "未到期本息(所有未结转的本金+利息)");
	    				if(bpmProductSub.getAdvSettleFeeDef().getChargeFeeRadix().equals(BucketRadix.SCHD_PRIN)) map.put("chargeFeeRadix", "当期应还本金");
	    				if(bpmProductSub.getAdvSettleFeeDef().getChargeFeeRadix().equals(BucketRadix.SCHD_PRIN_INT)) map.put("chargeFeeRadix", "当期应还本息");
	    				if(bpmProductSub.getAdvSettleFeeDef().getChargeFeeRadix().equals(BucketRadix.UNPAID_PRIN)) map.put("chargeFeeRadix", "未还总本金(未到期本金+逾期本金 = 总本金 - 已还本金)");
	    				if(bpmProductSub.getAdvSettleFeeDef().getChargeFeeRadix().equals(BucketRadix.WITHDRAW_AMT)) map.put("chargeFeeRadix", "提款金额");
	    				if(bpmProductSub.getAdvSettleFeeDef().getChargeFeeRadix().equals(BucketRadix.ZERO)) map.put("chargeFeeRadix", "无");
	    			} else {
	    				map.put("chargeFeeRadix", "");
	    			}
	    			if(bpmProductSub.getAdvSettleFeeDef().getChargeFeeRate()!=null) {
	    				map.put("chargeFeeRate", bpmProductSub.getAdvSettleFeeDef().getChargeFeeRate().multiply(new BigDecimal("100")).stripTrailingZeros().toString() + "%");
	    			} else {
	    				map.put("chargeFeeRate", "");
	    			}
	    		}
    		}	
    	}
        if(bpmProductSub.getStatus()!=null) {
            map.put("status", bpmProductSub.getStatus().equals(Indicator.Y)? "是":"否");
        }
        if(bpmProductSub.getRepayFreeIntInd()!=null) {
        	map.put("repayFreeIntInd", bpmProductSub.getRepayFreeIntInd().equals(Indicator.Y)? "是":"否");
        }
        if(bpmProductSub.getStartDate()!=null) {
        	map.put("startDate", KC.date.format(bpmProductSub.getStartDate(), "yyyy-MM-dd"));
        }
        if(bpmProductSub.getEndDate()!=null) {
        	map.put("endDate", KC.date.format(bpmProductSub.getEndDate(), "yyyy-MM-dd"));
        }
        return KC.json.serializerNoType(map);
    }




}
