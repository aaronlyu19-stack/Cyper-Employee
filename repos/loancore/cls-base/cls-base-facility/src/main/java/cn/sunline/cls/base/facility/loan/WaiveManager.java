package cn.sunline.cls.base.facility.loan;

import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Map.Entry;

import static cn.sunline.cls.param.constants.BucketConstants.*;

@Service
public class WaiveManager {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BnpManager bnpManager;
	@Autowired
	private TxnManager txnManager;


	public void waive(LoanInfo info, Map<String, BigDecimal> waivedMap) {
		if (waivedMap == null) return;
		for (Entry<String, BigDecimal> entry : waivedMap.entrySet()) {
			String bnpType = entry.getKey();
			BigDecimal remainAmt = entry.getValue();
			for (ClsTerm term : info.getTermList()) {
				if (remainAmt.compareTo(BigDecimal.ZERO) < 0) {
					break;
				}
				remainAmt = this.postWaive(info, term, remainAmt, bnpType);

				if (remainAmt.compareTo(BigDecimal.ZERO) < 0) {
					break;
				}

				// 处理INTEREST_DELAY、PENALTY_PURPOSE
				String delayBnpType = this.getDelayBnpTypeInGroup(bnpType);
				if (StringUtils.isNotBlank(delayBnpType)) {
					remainAmt = this.postWaive(info, term, remainAmt, delayBnpType);
				}

			}
		}
	}

	private String getDelayBnpTypeInGroup(String bnpType) {
		if (StringUtils.equals(bnpType, INTEREST)) {
			return INTEREST_DELAY;
		} else if (StringUtils.equals(bnpType, PENALTY)) {
			return PENALTY_PURPOSE;
		}
		return null;
	}

	public BigDecimal postWaive(LoanInfo info, ClsTerm term, BigDecimal remainAmt, String bnpType) {
		TxnCode txnCode = this.getWaiveTxnCode(bnpType);
		BigDecimal postAmt = BigDecimal.ZERO;
		BigDecimal dueAmt = bnpManager.getDueBnpTypeBalWithAcru(term, info.getTermFeeMap(), bnpType);
		BigDecimal transitAmt = bnpManager.getTransitBnpTypeBals(term, bnpType);
		BigDecimal bnpAmt = dueAmt.subtract(transitAmt).setScale(Constants.RESULT_SCALE, Constants.ROUNDING_MODE);

		logger.debug("借据[{}]第[{}]期[{}]逾期金额[{}]，在途金额[{}]，回溯后金额[{}]", info.getLoan().getBillNo(), term.getTermNo(), bnpType, dueAmt, transitAmt, bnpAmt);

		if (remainAmt.compareTo(bnpAmt) > 0) {
			postAmt = bnpAmt;
			remainAmt = remainAmt.subtract(bnpAmt);
		} else {
			postAmt = remainAmt;
			remainAmt = BigDecimal.ZERO;
		}
		logger.debug("借据[{}]第[{}]期[{}]减免金额[{}]剩余金额[{}]", info.getLoan().getBillNo(), term.getTermNo(), bnpType, postAmt, remainAmt);
		//减免入账
		txnManager.postingTxn(info, info.getOrder(), term, txnCode, postAmt);
		return remainAmt;
	}

	/**
	 * 根据bnpType获取减免交易码
	 *
	 * @param bnpType
	 * @return
	 */
	public TxnCode getWaiveTxnCode(String bnpType) {
		TxnCode txnCd = null;
		switch (bnpType) {
			case PENALTY:
				return TxnCode.G229;
			case PENALTY_PURPOSE:
				return TxnCode.G239;
			case COMPOUND:
				return TxnCode.G249;
			case MULCT_FEE:
				return TxnCode.G309;
			case LATE_FEE:
				return TxnCode.G319;
			default:
				RespCode.E_001.exception("获取减免交易码失败");
				break;
		}
		return txnCd;
	}
}
