package cn.sunline.cls.base.facility.fmp;


import cn.sunline.cls.param.enums.*;
import cn.sunline.yer.dictionary.enums.CertType;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 转换资管字典工具
 */
public class FmpCodeUtil {

	public static String toFmpRateUnit(RatePeriod ratePeriod){
		switch (ratePeriod){
			case Y :
		    	return "01";
			case M :
				return "02";
			case D :
				return "03";
		    default:
		    	RespCode.E_001.exception("不支持的利率计量单位");
		    	return null;
		}
	}

	public static String toFmpRepayMethod(RepayMethod repayMethod){
		switch (repayMethod){
			case AI:
				return "01";
			case AP:
				return "02";
			case OT:
				return "03";
			case IF:
				return "04"; // TODO 先息后本 按日计息区分
			default:
				RespCode.E_001.exception("不支持的还款方式");
				return null;
		}
	}


	public static String toFmpCycleInt(CycleType cycleType){
		switch (cycleType){
			case Y:
				return "Y";
			case M:
				return "M";
			case D:
				return "D";
			default:
				RespCode.E_001.exception("不支持的还款周期类型");
				return null;
		}
	}

	public static String toFmpLoanStatus(LoanStatus loanStatus){
		switch (loanStatus){
			case N:
				return "0";
			case O:
				return "1";
			case C:
				return "5";
			case T:
				return "1";
			case W:
				return "5";
			case S:
				return "2";
			default:
				RespCode.E_001.exception("不支持的贷款状态类型");
				return null;
		}
	}

	public static String toFmpTermStatus(TermStatus termStatus){
		switch (termStatus){
			case O:
				return "2";
			case C:
				return "1";
			case S:
				return "1";
			case U:
				return "1";
			default:
				RespCode.E_001.exception("不支持的期供状态类型");
				return null;
		}
	}

	public static String toFmpBusinessStatus(LoanStatus loanStatus){
		switch (loanStatus){
			case N:
			case O:
				return "0";
			case C:
				return "2";
			case T:
				return "0";
			case W:
				return "1";
			case S:
				return "0";
			default:
				RespCode.E_001.exception("不支持的贷款形态");
				return null;
		}
	}

	public static String toFmpCertType(CertType certType){
		switch (certType){
			case I:
				return "I";
			case T:
				return "C";
			case S:
				return "";
			case P:
				return "0"; // 无法区分军人/武警 军官/士兵
			case L:
				return "J";
			case O:
				return "13";
			case R:
				return "6";
			case H:
				return "10"; // 系统是港澳居民往内地通行证
			case W:
				return "10";
			case F:
				return "11";
			case G:
				return "13";
			case C:
				return "4";
			default:
				RespCode.E_001.exception("不支持的贷款状态类型");
				return null;
		}
	}

	public static String toFmpOrderType(OrderType orderType) {
		switch (orderType) {
			case LENDING:
				return "1001";
			case ADV_SETTLE:
				return "2002";
			case REPAY_CURR:
			case REPAY_DEPOSIT:
			case REPAY_ALL:
				return "2001";
			//TODO
			default:
				RespCode.E_001.exception("不支持的交易类型");
				return null;
		}
	}


	public static String toFmpTransType(OrderType orderType){
		switch (orderType){
			//放款
			case LENDING:
			case WITHDRAW:
				return "LOAN_DD";
			//冲放款
			case RETURN:
				return "LOAN_RD";
			//备付金划转--放到资管做

			//还款
			case REPAY_DEPOSIT:
			case REPAY_CURR:
			case REPAY_ALL:
			case DD_REPAY:
			case OVER_DUE_REPAY:
			case ADV_SETTLE:
			case SHRINK:
				return "LOAN_RE";
			//过渡户分润
				//TODO
			//备付金冲账
				//TODO
			default:
				return null;
		}
	}

	/**
	 * 只处理 教育和装修
	 * @param purpose
	 * @return
	 */
	public static String toFmpPurpose(String purpose){
		switch (purpose){
			case "PL03":
			case "PL04":
				return "6";
			case "PL05":
				return "5";
			default:
				return "11";
		}
	}


}
