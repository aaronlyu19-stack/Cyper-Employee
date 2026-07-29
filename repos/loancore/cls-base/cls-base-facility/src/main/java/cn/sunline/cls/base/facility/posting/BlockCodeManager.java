package cn.sunline.cls.base.facility.posting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import cn.sunline.cls.param.def.BlockCode;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.enums.Indicator;

/**
 * 锁定码处理
 * 
 * @author yuyang
 */
@Service
public class BlockCodeManager {

	private static final String AGE_CD_LIST = "123456789";
	
	@Autowired
	private UnifiedParameterFacility parameterFacility;
	
	
	/**
	 * 获取优先级最高的锁定码参数
	 * 如果输入的锁定码列表在参数中找不到对应的锁定码,返回null
	 * 
	 * @param blockcodes
	 * @return 优先级最高的BlockCode
	 */
	public BlockCode getFirstByPriority(String blockcodes){
		// 判断锁定码列表是否为空
		if (blockcodes == null){
			return null;
		}
		
		// 校验锁定码
		validate(blockcodes);
		
		// 锁定码列表
		List<BlockCode> list = getBlockCodeList(blockcodes);
		
		// 判断列表是否为空
		if (list.isEmpty()){
			// 列表为空，返回null
			return null;
		}else{
			// 有锁定码，排序，返回优先级最高的blockCode
			Collections.sort(list);
			return list.get(0);
		}
	}
	
	
	/**
	 * 解析锁定码，并获取所有锁定码的参数列表
	 * 
	 * @param blockcodes
	 * @return blockcode参数对象列表
	 */
	public List<BlockCode> getBlockCodeList(String blockcodes){
		//	锁定码列表
		List<BlockCode> list = new ArrayList<BlockCode>();
		//	依次解析锁定码
		if (StringUtils.isNotBlank(blockcodes)){
			 Map<String, BlockCode> codes = parameterFacility.retrieveParameterObject(BlockCode.class);
			for (Character c : blockcodes.toCharArray()){
//				BlockCode code = parameterFacility.retrieveParameterObject(c.toString(), BlockCode.class);
				if(codes.containsKey(c.toString())) {
					BlockCode code = codes.get(c.toString());
					list.add(code);
				}
			}
		}
		return list;
	}
	
	
	/**
	 *	获取合并锁定码对象
	 *
	 * @param blockcodes
	 * @return
	 */
	public BlockCode getMergedBlockCode(String blockcodes){
		BlockCode code = new BlockCode();
		
		code.isWithdraw = getWithdrawInd(blockcodes);
		code.isTerminal = getTerminalInd(blockcodes);
		code.isInterestAcru = getInterestAcruInd(blockcodes);
		code.isPenatlyAcru = getPenatlyAcruInd(blockcodes);
		code.isCompoundAcru = getCompoundAcruInd(blockcodes);
		code.isInterestWaive = getInterestWaiveInd(blockcodes);
		code.isPenaltyWaive = getPenaltyWaiveInd(blockcodes);
		code.isCompoundWaive = getCompoundWaiveInd(blockcodes);
		code.isMulctFeeWaive = getMulctFeeWaiveInd(blockcodes);
		code.isLateFeeWaive = getLateFeeWaiveInd(blockcodes);
		code.isServiceFeeWaive = getServiceFeeWaiveInd(blockcodes);
		code.isCollection = getCollectionInd(blockcodes);
		code.stmtInd = getStmtInd(blockcodes);
		
		return code;
	}
	
	
	/**
	 * 获取提款标识
	 * 任意一个锁定码标识为false, 返回false
	 * 所有锁定码标识为true, 返回true
	 * 
	 * @param blockcodes
	 * @return
	 */
	public Indicator getWithdrawInd(String blockcodes) {
		boolean isWithdraw = true;
		List<BlockCode> list = getBlockCodeList(blockcodes);
		if (!CollectionUtils.isEmpty(list)) {
			for (BlockCode code : list){
				if (code != null && code.isTerminal != null) {
					isWithdraw &= code.isWithdraw.getBooleanValue();
				}
			}
		}
		return isWithdraw==true ? Indicator.Y : Indicator.N;
	}
	
	
	/**
	 * 获取逾期终止标识
	 * 任意一个锁定码标识为true, 返回true
	 * 所有锁定码标识为false, 返回false
	 * 
	 * @param blockcodes
	 * @return
	 */
	public Indicator getTerminalInd(String blockcodes){
		boolean isTerminal = false;
		List<BlockCode> list = getBlockCodeList(blockcodes);
		if (!CollectionUtils.isEmpty(list)) {
			for (BlockCode code : list){
				if (code != null && code.isTerminal != null) {
					isTerminal |= code.isTerminal.getBooleanValue();
				}
			}
		}
		return isTerminal==true ? Indicator.Y : Indicator.N;
	}


	/**
	 * 获取利息累计标识
	 * 任意一个锁定码标识为false, 返回false
	 * 所有锁定码标识为true, 返回true
	 * 
	 * @param blockcodes
	 * @return true-累计; false-不累计
	 */
	public Indicator getInterestAcruInd(String blockcodes){
		boolean isInterestAcru = true;
		List<BlockCode> list = getBlockCodeList(blockcodes);
		if (!CollectionUtils.isEmpty(list)) {
			for (BlockCode code : list){
				isInterestAcru &= code.isInterestAcru.getBooleanValue();
			}
		}
		return isInterestAcru==true ? Indicator.Y : Indicator.N;
	}
	
	/**
	 * 获取罚息累计标识
	 * 任意一个锁定码标识为false, 返回false
	 * 所有锁定码标识为true, 返回true
	 * 
	 * @param blockcodes
	 * @return true-累计; false-不累计
	 */
	public Indicator getPenatlyAcruInd(String blockcodes){
		boolean isPenatlyAcru = true;
		List<BlockCode> list = getBlockCodeList(blockcodes);
		if (!CollectionUtils.isEmpty(list)) {
			for (BlockCode code : list){
				if (code != null && code.isTerminal != null) {
					isPenatlyAcru &= code.isPenatlyAcru.getBooleanValue();
				}
			}
		}
		return isPenatlyAcru==true ? Indicator.Y : Indicator.N;
	}
	
	/**
	 * 获取挪用罚息累计标识
	 * 任意一个锁定码标识为false, 返回false
	 * 所有锁定码标识为true, 返回true
	 * 
	 * @param blockcodes
	 * @return true-累计; false-不累计
	 */
	public Indicator getPenatlyPurposeAcruInd(String blockcodes){
		boolean isPenatlyPurposeAcru = true;
		for (BlockCode code : getBlockCodeList(blockcodes)){
			isPenatlyPurposeAcru &= code.isPenatlyPurposeAcru.getBooleanValue();
		}
		return isPenatlyPurposeAcru==true ? Indicator.Y : Indicator.N;
	}
	
	/**
	 * 获取罚息累计标识
	 * 任意一个锁定码标识为false, 返回false
	 * 所有锁定码标识为true, 返回true
	 * 
	 * @param blockcodes
	 * @return true-累计; false-不累计
	 */
	public Indicator getCompoundAcruInd(String blockcodes){
		boolean isCompoundAcru = true;
		List<BlockCode> list = getBlockCodeList(blockcodes);
		if (!CollectionUtils.isEmpty(list)) {
			for (BlockCode code : list){
				isCompoundAcru &= code.isCompoundAcru.getBooleanValue();
			}
		}
		return isCompoundAcru==true ? Indicator.Y : Indicator.N;
	}
	
	/**
	 * 获取利息减免标识
	 * 任意一个锁定码标识为true, 返回true
	 * 所有锁定码标识为false, 返回false
	 * 
	 * @param blockcodes
	 * @return true-免除; false-不免除
	 */
	public Indicator getInterestWaiveInd(String blockcodes){
		boolean isInterestWaive = false;
		for (BlockCode code : getBlockCodeList(blockcodes)){
			isInterestWaive |= code.isInterestWaive.getBooleanValue();
		}
		return isInterestWaive==true ? Indicator.Y : Indicator.N;
	}
	
	/**
	 * 获取罚息免除标识
	 * 任意一个锁定码标识为true, 返回true
	 * 所有锁定码标识为false, 返回false
	 * 
	 * @param blockcodes
	 * @return true-免除; false-不免除
	 */
	public Indicator getPenaltyPurposeWaiveInd(String blockcodes){
		boolean isPenaltyPurposeWaive = false;
		for (BlockCode code : getBlockCodeList(blockcodes)){
			isPenaltyPurposeWaive |= code.isPenaltyPurposeWaive.getBooleanValue();
		}
		return isPenaltyPurposeWaive==true ? Indicator.Y : Indicator.N;
	}
	
	/**
	 * 获取挪用罚息免除标识
	 * 任意一个锁定码标识为true, 返回true
	 * 所有锁定码标识为false, 返回false
	 * 
	 * @param blockcodes
	 * @return true-免除; false-不免除
	 */
	public Indicator getPenaltyWaiveInd(String blockcodes){
		boolean isPenaltyWaive = false;
		for (BlockCode code : getBlockCodeList(blockcodes)){
			isPenaltyWaive |= code.isPenaltyWaive.getBooleanValue();
		}
		return isPenaltyWaive==true ? Indicator.Y : Indicator.N;
	}
	
	/**
	 * 获取复利免除标识
	 * 任意一个锁定码标识为true, 返回true
	 * 所有锁定码标识为false, 返回false
	 * 
	 * @param blockcodes
	 * @return true-免除; false-不免除
	 */
	public Indicator getCompoundWaiveInd(String blockcodes){
		boolean isCompoundWaive = false;
		for (BlockCode code : getBlockCodeList(blockcodes)){
			isCompoundWaive |= code.isCompoundWaive.getBooleanValue();
		}
		return isCompoundWaive==true ? Indicator.Y : Indicator.N;
	}
	
	
	/**
	 * 获取费免除标识
	 * 任意一个锁定码标识为true, 返回true
	 * 所有锁定码标识为false, 返回false
	 * 
	 * @param blockcodes
	 * @return true-免除; false-不免除
	 */
	public Indicator getServiceFeeWaiveInd(String blockcodes){
		boolean isServiceFeeWaive = false;
		for (BlockCode code : getBlockCodeList(blockcodes)){
			isServiceFeeWaive |= code.isServiceFeeWaive.getBooleanValue();
		}
		return isServiceFeeWaive==true ? Indicator.Y : Indicator.N;
	}
	
	/**
	 * 获取罚金免除标识
	 * 任意一个锁定码标识为true, 返回true
	 * 所有锁定码标识为false, 返回false
	 * 
	 * @param blockcodes
	 * @return true-免除; false-不免除
	 */
	public Indicator getMulctFeeWaiveInd(String blockcodes){
		boolean isMulctFeeWaive = false;
		for (BlockCode code : getBlockCodeList(blockcodes)){
			isMulctFeeWaive |= code.isMulctFeeWaive.getBooleanValue();
		}
		return isMulctFeeWaive==true ? Indicator.Y : Indicator.N;
	}
	
	/**
	 * 获取滞纳金免除标识
	 * 任意一个锁定码标识为true, 返回true
	 * 所有锁定码标识为false, 返回false
	 * 
	 * @param blockcodes
	 * @return true-免除; false-不免除
	 */
	public Indicator getLateFeeWaiveInd(String blockcodes){
		boolean isLateFeeWaive = false;
		for (BlockCode code : getBlockCodeList(blockcodes)){
			isLateFeeWaive |= code.isLateFeeWaive.getBooleanValue();
		}
		return isLateFeeWaive==true ? Indicator.Y : Indicator.N;
	}
	
	/**
	 * 获取入催标识
	 * 任意一个锁定码标识为true, 返回true
	 * 所有锁定码标识为false, 返回false
	 * 
	 * @param blockcodes
	 * @return true-入催; false-不入催
	 */
	public Indicator getCollectionInd(String blockcodes){
		boolean isCollection = false;
		for (BlockCode code : getBlockCodeList(blockcodes)){
			isCollection |= code.isCollection.getBooleanValue();
		}
		return isCollection==true ? Indicator.Y : Indicator.N;
	}
	
	/**
	 * 获取输出账单标识
	 * 任意一个锁定码标识为false, 返回false
	 * 所有锁定码标识为true, 返回true
	 * 
	 * @param blockcodes
	 * @return true-出账单; false-不出账单 
	 */
	public Indicator getStmtInd(String blockcodes){
		boolean stmtInd = true;
		for (BlockCode code : getBlockCodeList(blockcodes)){
			stmtInd &= code.stmtInd.getBooleanValue();
		}
		return stmtInd==true ? Indicator.Y : Indicator.N;
	}
	
	
	/**
	 * 在现有的锁定码列表中增加一个锁定码
	 * 对于账龄锁定码，增加一个账龄锁定码会移除其它账龄锁定码
	 * 
	 * @param blockcodes 原锁定码列表
	 * @param newCode 增加的锁定码
	 * @return
	 */
	public String addBlockCode(String blockcodes, String newCode){
		if (newCode == null)
			return blockcodes;
		
		// 校验锁定码
		validate(blockcodes);

		validate(newCode);

		if (blockcodes == null)
			blockcodes = "";
		
		// 判断锁定码列表是否包含新锁定码
		if (StringUtils.containsAny(blockcodes, newCode)){
			// 已包含，直接返回
			return blockcodes;
		}else{
			// 判断锁定码是否是账龄新锁定码
			if (StringUtils.containsAny(AGE_CD_LIST, newCode)){
				// 新锁定码是账龄锁定码
				
				// 移除旧锁定码
				for (int i = 0; i< AGE_CD_LIST.length(); i ++){
					blockcodes = StringUtils.remove(blockcodes, AGE_CD_LIST.charAt(i));
				}
				// 添加新锁定码
				return blockcodes.concat(newCode);
			}else{
				// 新锁定码不是账龄锁定码
				return blockcodes.concat(newCode);
			}
		}
	}
	

	/**
	 * 比较两个blockcode是否相等
	 * 
	 * @param blockcode1
	 * @param blockcode2
	 * @return
	 */
	public boolean isEquals(String blockcode1, String blockcode2){
		// 两个输入值都为null时返回true
		if (blockcode1 == null && blockcode2 == null)
			return true;
		// 两个输入值都不为null时进行比较
		else if (blockcode1 != null && blockcode2 != null ){
			List<String> list1 = new ArrayList<String>();
			for (char c : blockcode1.toCharArray()){
				list1.add(String.valueOf(c));
			}
			Collections.sort(list1);
			
			List<String> list2 = new ArrayList<String>();
			for (char c : blockcode2.toCharArray()){
				list2.add(String.valueOf(c));
			}
			Collections.sort(list2);
			return list1.equals(list2); 
		}
		// 一个值为null 一个值不为null时返回false;
		return false;
	}
	
	/**
	 * 移除一个锁定码
	 * 
	 * @param blockcodes
	 * @param removeCode
	 * @return
	 */
	public String removeBlockCode(String blockcodes, String removeCode){
		// 校验锁定码
		validate(blockcodes);

		validate(removeCode);
		
		if (blockcodes == null){
			return null;
		}
		if (removeCode == null){
			return blockcodes;
		}
		
		String bl = blockcodes;
		for (char c : removeCode.toCharArray()){
			bl = StringUtils.remove(bl, c);
		}
		return bl;
	}
	
	/**
	 * 判断一个锁定码是否存在
	 * 
	 * @param blockcodes
	 * @param code
	 * @return
	 */
	public boolean isExists(String blockcodes, String code){
		// 校验锁定码
		validate(blockcodes);

		validate(code);
		
		return StringUtils.containsAny(blockcodes, code);
	}
	
	
	/**
	 * 验证锁定码是否在参数中已设置
	 * 
	 * @param blockcodes
	 */
	private void validate(String blockcodes){
		if (blockcodes != null)	{
			for (Character c : blockcodes.toCharArray()){
				if (parameterFacility.retrieveParameterObject(c.toString(), BlockCode.class) == null){
					throw new IllegalArgumentException("锁定码:[" + c.toString() + "] 在参数配置中不存在");
				}
			}
		}
	}
	
	
	/**
	 * 合并BlockCode，取2个blockCode的并集
	 * 
	 * @param blockCodes1
	 * @param blockCodes2
	 * @return
	 */
	public String unionBlockCodes(String blockCodes1, String blockCodes2){

		if(blockCodes1 == null) blockCodes1 = "";
		if(blockCodes2 == null) blockCodes2 = "";

		char[] a = blockCodes1.toCharArray();
		char[] b = blockCodes2.toCharArray();
		Set<Character> set = new LinkedHashSet<Character>();
		for(char _a:a){
			set.add(_a);
		}
		for(char _b:b){
			set.add(_b);
		}
		StringBuilder result = new StringBuilder();
		Iterator<Character> iterator = set.iterator();
		while(iterator.hasNext()){
			result.append(iterator.next());
		}
		
		if("".equals(result)){
			return null;
		}else{
			return result.toString();
		}
	}
	
}

