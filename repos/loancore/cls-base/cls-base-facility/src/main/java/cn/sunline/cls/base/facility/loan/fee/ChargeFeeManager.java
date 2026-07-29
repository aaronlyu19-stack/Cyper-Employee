package cn.sunline.cls.base.facility.loan.fee;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;

import java.math.BigDecimal;

import cn.sunline.cls.base.facility.constants.ReadMe;
import org.springframework.stereotype.Component;

import cn.sunline.cls.base.facility.util.RadixUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.def.loan.fee.ChargeFeeDef;

/**
 * 手续费管理者
 * 
 * @see {@link ReadMe}
 * @author liruilin
 */
@Component
public class ChargeFeeManager {
	
	
	
	/**
	 * 计算当前条件下 费用金额
	 * @param chargeFeeDef 待计算的费用
	 * @param loan 借据
	 * @param term 合同
	 * @return
	 */
	public BigDecimal calcChargeFeeAmt(ChargeFeeDef chargeFeeDef, ClsLoan loan, ClsTerm term){
		BigDecimal radixAmt = RadixUtils.getRadixAmt(chargeFeeDef.chargeFeeRadix, loan, term);
		BigDecimal rate = chargeFeeDef.chargeFeeRate;
		BigDecimal val = chargeFeeDef.chargeFeeVal;
		return radixAmt.multiply(rate).add(val).setScale(RESULT_SCALE, ROUNDING_MODE);
	}
	
	/**
	 * 计算提款手续费金额
	 * 
	 * @param chargeFeeDef
	 * @param withdrawAmt
	 * @return
	 */
	public BigDecimal calcWithdrawFee(ChargeFeeDef chargeFeeDef, BigDecimal withdrawAmt){
		return withdrawAmt.multiply(chargeFeeDef.chargeFeeRate).add(chargeFeeDef.chargeFeeVal).setScale(RESULT_SCALE, ROUNDING_MODE);
	}

}
