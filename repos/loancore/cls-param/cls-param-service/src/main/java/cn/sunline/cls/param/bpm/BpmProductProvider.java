package cn.sunline.cls.param.bpm;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import cn.sunline.cls.base.surface.api.code.CodeSurface;
import cn.sunline.cls.param.bpm.entity.BpmProduct;
import cn.sunline.cls.param.def.HierarchyTable;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.AcctingMode;
import cn.sunline.cls.param.enums.AdjustmentRules;
import cn.sunline.cls.param.enums.AgingType;
import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.CycleAdjType;
import cn.sunline.cls.param.enums.CycleIntervalType;
import cn.sunline.cls.param.enums.CycleType;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.cls.param.enums.RefundDirectionType;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.cls.param.enums.SetupMode;
import cn.sunline.cls.param.enums.TerminateInd;
import cn.sunline.cls.param.infrastructure.shared.enums.OptTypeDef;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.web.infrastructure.model.bo.BKwCode;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * @author zzq
 * @date 2020/6/20
 *
 */
@Component
public class BpmProductProvider implements BpmProvider<Product,BpmProduct> {

	@Autowired
	private CodeSurface codeSurface;
	@Autowired
	private ParameterFacility parameterFacility;
    @Override
    public Object filterValidFiled(Product product) throws  Exception{
        if(product == null ) {
            return null;
        }
        Map<String, Field> productMap = Arrays.asList(
                Product.class.getDeclaredFields()
        ).stream().collect(
                Collectors.toMap(Field::getName, filed -> filed)
        );

        BpmProduct bpmProduct =new  BpmProduct();


        List<Field> bpmProductFields = Arrays.asList(
                BpmProduct.class.getDeclaredFields()
        );

        for( Field f  : bpmProductFields) {
            Field field = productMap.get(f.getName());
            if (field != null){
            	field.setAccessible(true);
            	f.setAccessible(true);
                f.set(bpmProduct,
                        field.get(product)
                );
            }
        }
        return bpmProduct ;
    }

    @Override
    public String translate(BpmProduct object, OptTypeDef optTypeDef) throws Exception {
    	if(object==null) {
    		return "";
    	}
    	Map<String, Object> map = new HashMap<>();
    	if(StringUtils.isNotBlank(object.getProductCd())) map.put("productCd", object.getProductCd());
    	if(StringUtils.isNotBlank(object.getProductName())) map.put("productName", object.getProductName());
    	if(StringUtils.isNotBlank(object.getDescription())) map.put("description", object.getDescription());
    	ProductGroupType productGroupType=null;
    	if(StringUtils.isNotBlank(object.getProductGroupCd())) {
    		map.put("productGroupCd", object.getProductGroupCd());
    		productGroupType = parameterFacility.retrieveParameterObject(object.getProductGroupCd(),ProductGroup.class).productGroupType;
    	}
    	List<RepayMethod> repayMethods = object.getRepayMethod();
    	//list枚举值以,号隔开
    	if(!CollectionUtils.isEmpty(repayMethods)) {
    		StringBuffer repayMethodstr = new StringBuffer();
    		for (RepayMethod repayMethod : repayMethods) {
    			if(repayMethod==RepayMethod.AI) repayMethodstr.append(RepayMethod.AI.getDescription()+",");
    			if(repayMethod==RepayMethod.AP) repayMethodstr.append(RepayMethod.AP.getDescription()+",");
    			if(repayMethod==RepayMethod.AT) repayMethodstr.append(RepayMethod.AT.getDescription()+",");
    			if(repayMethod==RepayMethod.IF) repayMethodstr.append(RepayMethod.IF.getDescription()+",");
    			if(repayMethod==RepayMethod.OT) repayMethodstr.append(RepayMethod.OT.getDescription()+",");
    			if(repayMethod==RepayMethod.PP) repayMethodstr.append(RepayMethod.PP.getDescription()+",");
    			if(repayMethod==RepayMethod.XF) repayMethodstr.append(RepayMethod.XF.getDescription()+",");
			}
    		String str = repayMethodstr.toString().substring(0, repayMethodstr.length()-1);
//    		String RepayMethods = null;
//    		for(int i=0; i<object.getRepayMethod().size(); i++) {
//    			if(i==0) {
//	    			if(object.getRepayMethod().get(i).equals(RepayMethod.AI)) RepayMethods="等额本息";
//	    			if(object.getRepayMethod().get(i).equals(RepayMethod.AP)) RepayMethods="等额本金";
//	    			if(object.getRepayMethod().get(i).equals(RepayMethod.AT)) RepayMethods="随借随还账单制";
//	    			if(object.getRepayMethod().get(i).equals(RepayMethod.IF)) RepayMethods="分期还本";
//	    			if(object.getRepayMethod().get(i).equals(RepayMethod.OT)) RepayMethods="一次性还本付息";
//	    			if(object.getRepayMethod().get(i).equals(RepayMethod.PP)) RepayMethods="先息后本";
//	    			if(object.getRepayMethod().get(i).equals(RepayMethod.XF)) RepayMethods="等本等费";
//    			}else {
//    				if(object.getRepayMethod().get(i).equals(RepayMethod.AI)) RepayMethods=RepayMethods + ",等额本息";
//	    			if(object.getRepayMethod().get(i).equals(RepayMethod.AP)) RepayMethods=RepayMethods + ",等额本金";
//	    			if(object.getRepayMethod().get(i).equals(RepayMethod.AT)) RepayMethods=RepayMethods + ",随借随还账单制";
//	    			if(object.getRepayMethod().get(i).equals(RepayMethod.IF)) RepayMethods=RepayMethods + ",分期还本";
//	    			if(object.getRepayMethod().get(i).equals(RepayMethod.OT)) RepayMethods=RepayMethods + ",一次性还本付息";
//	    			if(object.getRepayMethod().get(i).equals(RepayMethod.PP)) RepayMethods=RepayMethods + ",先息后本";
//	    			if(object.getRepayMethod().get(i).equals(RepayMethod.XF)) RepayMethods=RepayMethods + ",等本等费";
//    			}
//    		}
    		map.put("repayMethod", str);
    	}
    	String repayMethodstr = (String) map.get("repayMethod");
    	List<String> repayMethod = Arrays.asList(repayMethodstr.split(","));
    	if(object.getAcctingMode()!=null) {
    		if(object.getAcctingMode()==AcctingMode.I){
    			map.put("acctingMode", AcctingMode.I.getDescription());
    		}
    		if(object.getAcctingMode()==AcctingMode.P){
    			map.put("acctingMode", AcctingMode.P.getDescription());
    		}
    	}
    	if(object.getAdjustmentRules()!=null) {
    		if(productGroupType!=null){
    			if(ProductGroupType.Z==productGroupType&&repayMethod.contains(RepayMethod.AI.getDescription())) {
    				if(object.getAdjustmentRules()==AdjustmentRules.A) map.put("adjustmentRules", AdjustmentRules.A.getDescription());
    			}
    		}
         }
    	if(object.getCycleAdjType()!=null) {
    		if(productGroupType!=null){
	    		if(object.getCycleAdjType()==CycleAdjType.A) map.put("cycleAdjType", CycleAdjType.A.getDescription());
	    		if(object.getCycleAdjType()==CycleAdjType.D) map.put("cycleAdjType", CycleAdjType.D.getDescription());
	    		if(object.getCycleAdjType()==CycleAdjType.N) map.put("cycleAdjType", CycleAdjType.N.getDescription());
	    		if(object.getCycleAdjType()==CycleAdjType.S) map.put("cycleAdjType", CycleAdjType.S.getDescription());
	    		if(object.getCycleAdjType()==CycleAdjType.T) map.put("cycleAdjType", CycleAdjType.T.getDescription());
    		}
    	}
    	if(object.getCycleAdjValue()!=null) map.put("cycleAdjValue", object.getCycleAdjValue());
    	//map枚举值
    	if(object.getCycleTypeMap()!=null && !object.getCycleTypeMap().isEmpty()) {
    		String RepayMethods = null;
    		String CycleTypes = null;
    		Iterator<Map.Entry<RepayMethod, CycleType>> entries = object.getCycleTypeMap().entrySet().iterator();
    		HashMap<Object, Object> map2 = new HashMap<>();
    		while (entries.hasNext()) {
    			RepayMethod key = entries.next().getKey();
    			CycleType value = object.getCycleTypeMap().get(key);
    			if(repayMethod.contains(key.getDescription())){
	                if(key==RepayMethod.AI) RepayMethods=RepayMethod.AI.getDescription();
	                if(key==RepayMethod.AP) RepayMethods=RepayMethod.AP.getDescription();
	                if(key==RepayMethod.AT) RepayMethods=RepayMethod.AT.getDescription();
	                if(key==RepayMethod.IF) RepayMethods=RepayMethod.IF.getDescription();
	                if(key==RepayMethod.OT) RepayMethods=RepayMethod.OT.getDescription();
	                if(key==RepayMethod.PP) RepayMethods=RepayMethod.PP.getDescription();
	                if(key==RepayMethod.XF) RepayMethods=RepayMethod.XF.getDescription();
	                if(value==CycleType.D) CycleTypes="天";
	                if(value==CycleType.M) CycleTypes="月";
	                if(value==CycleType.Y) CycleTypes="年";
	                map2.put(RepayMethods, CycleTypes);
    			}
            }
    		map.put("cycleTypeMap", map2);
    	}
    	if(object.getCycleIntervalType()!=null && !object.getCycleIntervalType().isEmpty()) {
    		String RepayMethods = null;
    		String CycleIntervalTypes = null;
    		Iterator<Map.Entry<RepayMethod, CycleIntervalType>> entries = object.getCycleIntervalType().entrySet().iterator();
    		HashMap<Object, Object> map2 = new HashMap<>();
    		while (entries.hasNext()) {
    			RepayMethod key = entries.next().getKey();
    			CycleIntervalType value = object.getCycleIntervalType().get(key);
    			if(repayMethod.contains(key.getDescription())){
	                if(key==RepayMethod.AI) RepayMethods=RepayMethod.AI.getDescription();
	                if(key==RepayMethod.AP) RepayMethods=RepayMethod.AP.getDescription();
	                if(key==RepayMethod.AT) RepayMethods=RepayMethod.AT.getDescription();
	                if(key==RepayMethod.IF) RepayMethods=RepayMethod.IF.getDescription();
	                if(key==RepayMethod.OT) RepayMethods=RepayMethod.OT.getDescription();
	                if(key==RepayMethod.PP) RepayMethods=RepayMethod.PP.getDescription();
	                if(key==RepayMethod.XF) RepayMethods=RepayMethod.XF.getDescription();
	                if(value==CycleIntervalType.I) CycleIntervalTypes=CycleIntervalType.I.getDescription();
	                if(value==CycleIntervalType.R) CycleIntervalTypes=CycleIntervalType.R.getDescription();
	                map2.put(RepayMethods, CycleIntervalTypes);
    			}
            }
    		if(map2.size()>0){
    			map.put("cycleIntervalType", map2);
    		}
    	}
    	if(object.getCycleIntervalMap()!=null && !object.getCycleIntervalMap().isEmpty()) {
    		String RepayMethods = null;
    		Iterator<Map.Entry<RepayMethod, Integer>> entries = object.getCycleIntervalMap().entrySet().iterator();
    		HashMap<Object, Object> map2 = new HashMap<>();
    		while (entries.hasNext()) {
    			RepayMethod key = entries.next().getKey();
    			Integer value = object.getCycleIntervalMap().get(key);
    			if(repayMethod.contains(key.getDescription())){
	                if(key==RepayMethod.AI) RepayMethods=RepayMethod.AI.getDescription();
	                if(key==RepayMethod.AP) RepayMethods=RepayMethod.AP.getDescription();
	                if(key==RepayMethod.AT) RepayMethods=RepayMethod.AT.getDescription();
	                if(key==RepayMethod.IF) RepayMethods=RepayMethod.IF.getDescription();
	                if(key==RepayMethod.OT) RepayMethods=RepayMethod.OT.getDescription();
	                if(key==RepayMethod.PP) RepayMethods=RepayMethod.PP.getDescription();
	                if(key==RepayMethod.XF) RepayMethods=RepayMethod.XF.getDescription();
	                map2.put(RepayMethods, value);
    			}
            }
    		if(map2.size()>0){
    			map.put("cycleIntervalMap", map2);
    		}
    	}
    	if(object.getIsActualDaysInterestMap()!=null && !object.getIsActualDaysInterestMap().isEmpty()) {
    		String RepayMethods = null;
    		String Indicators = null;
    		Iterator<Map.Entry<RepayMethod, Indicator>> entries = object.getIsActualDaysInterestMap().entrySet().iterator();
    		HashMap<Object, Object> map2 = new HashMap<>();
    		if(repayMethod.contains(RepayMethod.OT.getDescription())){
    			while (entries.hasNext()) {
    				RepayMethod key = entries.next().getKey();
    				Indicator value = object.getIsActualDaysInterestMap().get(key);
    				if(repayMethod.contains(key.getDescription())){
    					if(key==RepayMethod.AI) RepayMethods=RepayMethod.AI.getDescription();
    					if(key==RepayMethod.AP) RepayMethods=RepayMethod.AP.getDescription();
    					if(key==RepayMethod.AT) RepayMethods=RepayMethod.AT.getDescription();
    					if(key==RepayMethod.IF) RepayMethods=RepayMethod.IF.getDescription();
    					if(key==RepayMethod.OT) RepayMethods=RepayMethod.OT.getDescription();
    					if(key==RepayMethod.PP) RepayMethods=RepayMethod.PP.getDescription();
    					if(key==RepayMethod.XF) RepayMethods=RepayMethod.XF.getDescription();
    					if(value.equals(Indicator.N)) Indicators="否";
    					if(value.equals(Indicator.Y)) Indicators="是";
    					map2.put(RepayMethods, Indicators);
    				}
    			}
    			if(map2.size()>0){
    				map.put("isActualDaysInterestMap", map2);
    			}
    		}
    	}
    	List<String> cycleAdj = new ArrayList<>();
    	if(ProductGroupType.Z!=productGroupType) {
    	if(object.getCycleAdjTypeMap()!=null && !object.getCycleAdjTypeMap().isEmpty()) {
    		String RepayMethods = null;
    		String CycleAdjTypes = null;
    		Iterator<Map.Entry<RepayMethod, CycleAdjType>> entries = object.getCycleAdjTypeMap().entrySet().iterator();
    		HashMap<Object, Object> map2 = new HashMap<>();
    		while (entries.hasNext()) {
    			RepayMethod key = entries.next().getKey();
    			CycleAdjType value = object.getCycleAdjTypeMap().get(key);
    			if(repayMethod.contains(key.getDescription())){
	                if(key==RepayMethod.AI) RepayMethods=RepayMethod.AI.getDescription();
	                if(key==RepayMethod.AP) RepayMethods=RepayMethod.AP.getDescription();
	                if(key==RepayMethod.AT) RepayMethods=RepayMethod.AT.getDescription();
	                if(key==RepayMethod.IF) RepayMethods=RepayMethod.IF.getDescription();
	                if(key==RepayMethod.OT) RepayMethods=RepayMethod.OT.getDescription();
	                if(key==RepayMethod.PP) RepayMethods=RepayMethod.PP.getDescription();
	                if(key==RepayMethod.XF) RepayMethods=RepayMethod.XF.getDescription();
	                if(value==CycleAdjType.A) CycleAdjTypes=CycleAdjType.A.getDescription();
	                if(value==CycleAdjType.D) CycleAdjTypes=CycleAdjType.D.getDescription();
	                if(value==CycleAdjType.N) CycleAdjTypes=CycleAdjType.N.getDescription();
	                if(value==CycleAdjType.S) CycleAdjTypes=CycleAdjType.S.getDescription();
	                if(value==CycleAdjType.T) {
	                	CycleAdjTypes=CycleAdjType.T.getDescription();
	                	cycleAdj.add(RepayMethods);
	                }
	                map2.put(RepayMethods, CycleAdjTypes);
    			}
    		}
    		if(map2.size()>0){
    			map.put("cycleAdjTypeMap", map2);
    		}
    	}
    	}
    	if(ProductGroupType.Z!=productGroupType) {
    		if(object.getCycleAdjValueMap()!=null && !object.getCycleAdjValueMap().isEmpty()) {
    				String RepayMethods = null;
    				Iterator<Map.Entry<RepayMethod, Integer>> entries = object.getCycleAdjValueMap().entrySet().iterator();
    				HashMap<Object, Object> map2 = new HashMap<>();
    				while (entries.hasNext()) {
    					RepayMethod key = entries.next().getKey();
    					Integer value = object.getCycleAdjValueMap().get(key);
    					if(cycleAdj.contains(key.getDescription())){
    						continue;
    					}
    					if(repayMethod.contains(key.getDescription())){
    						if(key==RepayMethod.AI) RepayMethods=RepayMethod.AI.getDescription();
    						if(key==RepayMethod.AP) RepayMethods=RepayMethod.AP.getDescription();
    						if(key==RepayMethod.AT) RepayMethods=RepayMethod.AT.getDescription();
    						if(key==RepayMethod.IF) RepayMethods=RepayMethod.IF.getDescription();
    						if(key==RepayMethod.OT) RepayMethods=RepayMethod.OT.getDescription();
    						if(key==RepayMethod.PP) RepayMethods=RepayMethod.PP.getDescription();
    						if(key==RepayMethod.XF) RepayMethods=RepayMethod.XF.getDescription();
    						map2.put(RepayMethods, value);
    					}
    				}
    				if(map2.size()>0){
    					map.put("cycleAdjValueMap", map2);
    				}
    		}
    	}
    	if(StringUtils.isNotBlank(object.getQuotaAccount())) {
    		List<BKwCode> bKwCode = codeSurface.findByCodeType("quotaAccount");
            Map<String, String> collect = bKwCode.stream().collect(Collectors.toMap(BKwCode::getCode, BKwCode::getNameCn));
            if(collect.containsKey(object.getQuotaAccount())){
                map.put("quotaAccount", collect.get(object.getQuotaAccount()));
            }else {
                throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"数据字典没有该字典值");
            }
    	}
    	if(object.getIsAcruDelayInt()!=null) {
    		if(object.getIsAcruDelayInt()==Indicator.N) map.put("isAcruDelayInt", "否");
    		if(object.getIsAcruDelayInt()==Indicator.Y) map.put("isAcruDelayInt", "是");
    	}
    	if(object.getPenaltyRadix()!=null) {
    		if(object.getPenaltyRadix().equals(BucketRadix.CTD_PRIN)) map.put("penaltyRadix", "当期未还本金");
    		if(object.getPenaltyRadix().equals(BucketRadix.CTD_PRIN_INT)) map.put("penaltyRadix", "当期未还本息");
    		if(object.getPenaltyRadix().equals(BucketRadix.CTD_PRIN_INT_FEE)) map.put("penaltyRadix", "当期未还本息费");
    		if(object.getPenaltyRadix().equals(BucketRadix.INIT_PRIN)) map.put("penaltyRadix", "总本金");
    		if(object.getPenaltyRadix().equals(BucketRadix.LENDING_AMT)) map.put("penaltyRadix", "放款金额");
    		if(object.getPenaltyRadix().equals(BucketRadix.OVER_DUE_PRIN)) map.put("penaltyRadix", "逾期本金");
    		if(object.getPenaltyRadix().equals(BucketRadix.REMAIN_PRIN)) map.put("penaltyRadix", "未到期本金");
    		if(object.getPenaltyRadix().equals(BucketRadix.REMAIN_PRIN_INT)) map.put("penaltyRadix", "未到期本息");
    		if(object.getPenaltyRadix().equals(BucketRadix.SCHD_PRIN)) map.put("penaltyRadix", "当期应还本金");
    		if(object.getPenaltyRadix().equals(BucketRadix.SCHD_PRIN_INT)) map.put("penaltyRadix", "当期应还本息");
    		if(object.getPenaltyRadix().equals(BucketRadix.UNPAID_PRIN)) map.put("penaltyRadix", "未还总本金");
    		if(object.getPenaltyRadix().equals(BucketRadix.WITHDRAW_AMT)) map.put("penaltyRadix", "提款金额");
    		if(object.getPenaltyRadix().equals(BucketRadix.ZERO)) map.put("penaltyRadix", "无");
    	}
    	if(object.getPenaltyRatePeriod()!=null) {
    		if(object.getPenaltyRatePeriod().equals(RatePeriod.D)) map.put("penaltyRatePeriod", "日");
    		if(object.getPenaltyRatePeriod().equals(RatePeriod.M)) map.put("penaltyRatePeriod", "月");
    		if(object.getPenaltyRatePeriod().equals(RatePeriod.Y)) map.put("penaltyRatePeriod", "年");
    	}
    	if(object.getSetupMode()!=null) {
    		if(object.getSetupMode().equals(SetupMode.C)) map.put("setupMode", SetupMode.C.getDesc());
    		if(object.getSetupMode().equals(SetupMode.L)) map.put("setupMode", SetupMode.L.getDesc());
    	}
    	if(object.getIsLateFee()!=null) {
    		if(object.getIsLateFee()==Indicator.N) map.put("isLateFee", "否");
    		if(object.getIsLateFee()==Indicator.Y) map.put("isLateFee", "是");
    	}
    	if(object.getHierarchyTableMap()!=null && !object.getHierarchyTableMap().isEmpty()) {
            LinkedHashMap<String, String> newMap = new LinkedHashMap<>();
    		for (Entry<String, String> vo : object.getHierarchyTableMap().entrySet()) {
    			if(!"C".equals(vo.getKey())) {
    				newMap.put(vo.getKey(), parameterFacility.retrieveParameterObject(vo.getValue(), HierarchyTable.class).hierarchyTableName);
    			}
			}
    		if(newMap.size()>0){
    			map.put("hierarchyTableMap", newMap);
    		}
    	}
    	if(object.getPmtMinAmt()!=null) map.put("pmtMinAmt", object.getPmtMinAmt());
    	if(object.getGraceDays()!=null) map.put("graceDays", object.getGraceDays());
    	if(object.getAgingType()!=null) {
    		if(object.getAgingType().equals(AgingType.C)) map.put("agingType", AgingType.C.getDesc());
    		if(object.getAgingType().equals(AgingType.G)) map.put("agingType", AgingType.G.getDesc());
    		if(object.getAgingType().equals(AgingType.P)) map.put("agingType", AgingType.P.getDesc());
    	}
    	if(object.getTerminateInd()!=null) {
    		if(object.getTerminateInd().equals(TerminateInd.A)) map.put("terminateInd", TerminateInd.A.getDesc());
    		if(object.getTerminateInd().equals(TerminateInd.D)) map.put("terminateInd", TerminateInd.D.getDesc());
    		if(object.getTerminateInd().equals(TerminateInd.N)) map.put("terminateInd", TerminateInd.N.getDesc());
    	}
    	if(object.getTerminateValue()!=null) map.put("terminateValue", object.getTerminateValue());
    	if(object.getReturnInd()!=null) {
    		if(object.getReturnInd().equals(Indicator.N)) map.put("returnInd", "否");
    		if(object.getReturnInd().equals(Indicator.Y)) map.put("returnInd", "是");
    	}else {
            map.put("returnInd", "否");
        }
    	if(object.getRefundDirectionType()!=null) {
    		if(object.getRefundDirectionType().equals(RefundDirectionType.RF)) map.put("refundDirectionType", RefundDirectionType.RF.getDesc());
    		if(object.getRefundDirectionType().equals(RefundDirectionType.RY)) map.put("refundDirectionType", RefundDirectionType.RY.getDesc());
    	}
    	if(object.getProductStatus()!=null) {
    	    map.put("productStatus", object.getProductStatus().equals(Indicator.Y)? "是":"否");
        }
    	if(object.getAdvSettleInd()!=null) {
    	    map.put("advSettleInd", object.getAdvSettleInd().equals(Indicator.Y)? "是":"否");
        }
        return KC.json.serializerNoType(map);
    }



}
