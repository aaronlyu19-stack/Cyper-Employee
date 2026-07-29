package cn.sunline.cls.base.service.deposit;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.cls.base.facility.deposit.OpenDepositAccount;
import cn.sunline.cls.base.facility.helper.BillNoGenerate;
import cn.sunline.cls.infrastructure.shared.model.ClsAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsAcctFlow;
import cn.sunline.cls.param.enums.AcctFlowStatus;
import cn.sunline.cls.param.enums.AcctType;
import cn.sunline.cls.param.enums.DbCrInd;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 溢缴款账户操作
 * @author gaomeiling
 *
 */
@Component
public class DepositAccount {
	public Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private OpenDepositAccount openAccount;
	@Autowired
	private BillNoGenerate billNoGenerate;
	@Autowired
	private SystemStatusService systemStatusService;

	/**
	 * 根据uid、D(账户类型)查询ClsAcct表，若不存在则新增，若存在则return
	 * 
	 * @param uid
	 *            客户uid
	 */
	public String openDepositAccount(String uid) {
		// 开户成功
		String resp = "S";
		try {
			logger.info("uid={}", uid);
			Date bizDate = systemStatusService.getSystemStatus().getBizDate();
			if (StringUtils.isBlank(uid)) {
				RespCode.E_999.exception("用户信息uid不能为空");
			} else {
				ClsAcct clsAcct = openAccount.findClsAcct(uid);
				if (null == clsAcct) {
					ClsAcct addClsAcct = new ClsAcct();
					// 客户ID
					addClsAcct.setUid(uid);
					// 溢缴款账户类型
					addClsAcct.setAcctType(AcctType.D);
					// 账号
					String acctNo = billNoGenerate.genClsAcctNo(AcctType.D);
					addClsAcct.setAcctNo(acctNo);
					// 初始化当前余额为0
					addClsAcct.setCurrBal(BigDecimal.ZERO);
					// 初始化上日日终余额0
					addClsAcct.setLastEndBal(BigDecimal.ZERO);
					// 初始化在途余额0
					addClsAcct.setTransitAmt(BigDecimal.ZERO);
					// 当前时间
					addClsAcct.setSetupDate(bizDate);
					addClsAcct.setOrg(KC.threadLocal.getCurrentOrg());
					openAccount.saveClsAcct(addClsAcct);
					logger.info("溢缴款账户开户成功");
				} else {
					logger.info("溢缴款账户无需开户");
				}
			}
		} catch (Exception e) {
			// 无需开户
			resp = "F";
			RespCode.E_999.exception("溢缴款账户开户失败");
			e.printStackTrace();
		}
		return resp;
	}

	/**
	 * 溢缴款转入
	 * 
	 * @param uid
	 *            客户ID
	 * @param depositAmt
	 *            溢缴款增加金额
	 * @param ordId
	 *            支付订单编号
	 */
	public String intoDepositAccount(String uid, BigDecimal depositAmt, String ordId) {
		// 溢缴款转入成功
		String resp = "S";
		try {
			Date bizDate = systemStatusService.getSystemStatus().getBizDate();
			logger.info("uid={},depositAmt={},ordId={}", uid, depositAmt, ordId);
			if (StringUtils.isBlank(uid)) {
				RespCode.E_999.exception("用户信息uid不能为空");
			} else {
				ClsAcct clsAcct = openAccount.findClsAcct(uid);
				if (null != clsAcct) {
					// 将溢缴款增加金额加到当前余额
					clsAcct.setCurrBal(clsAcct.getCurrBal().add(depositAmt));
					openAccount.updateClsAcct(clsAcct);
					logger.info("溢缴款转入成功");
					// 新增账户流水表
					ClsAcctFlow clsAcctFlow = new ClsAcctFlow();
					//账户号
					clsAcctFlow.setAcctNo(clsAcct.getAcctNo());
					//用户ID
					clsAcctFlow.setUid(clsAcct.getUid());
					//账户类型
					clsAcctFlow.setAcctType(clsAcct.getAcctType());
					// 借贷标识
					clsAcctFlow.setDbCrInd(DbCrInd.D);
					// 交易码
					clsAcctFlow.setTxnCode(TxnCode.G902);
					// 交易描述
					clsAcctFlow.setTxnDesc(TxnCode.G902.getDesc());
					String acctFlowNo = UUID.randomUUID().toString();
					// 账户流水号
					clsAcctFlow.setAcctFlowNo(acctFlowNo);
					// 入账日期
					clsAcctFlow.setPostDate(bizDate);
					// 入账金额
					clsAcctFlow.setPostAmt(depositAmt);
					// 交易金额
					clsAcctFlow.setTxnAmt(depositAmt);
					// 交易日期
					clsAcctFlow.setTxnDate(bizDate);
					// 交易时间
					clsAcctFlow.setTxnTime(new Date());
					// 账户流水状态
					clsAcctFlow.setAcctFlowStatus(AcctFlowStatus.S);
					// 订单编号
					clsAcctFlow.setOrderId(ordId);
					openAccount.saveClsAcctFlow(clsAcctFlow);
					logger.info("溢缴款流水入账成功");
				} else {
					// 转入失败
					resp = "F";
					logger.info("溢缴款未开户，转入失败");
				}
			}
		} catch (Exception e) {
			// 转入失败
			resp = "F";
			RespCode.E_999.exception("溢缴款转入失败");
			e.printStackTrace();
		}

		return resp;
	}

	/**
	 * 溢缴款转出
	 * @param exTxnSeq
	 * @param uid
	 * @param depositAmt
	 * @return
	 */
	public String outDepositAccount(String exTxnSeq, String uid, BigDecimal depositAmt) {
		String result="S";
		try {
			Date bizDate = systemStatusService.getSystemStatus().getBizDate();
			logger.info("uid={},depositAmt={},ordId={}", uid, depositAmt, exTxnSeq);
			/**
			 * 更新账户表
			 */
			ClsAcct clsAcct = openAccount.findClsAcct(uid);
			// 新增账户流水表
			ClsAcctFlow clsAcctFlow = new ClsAcctFlow();
			//账户号
			clsAcctFlow.setAcctNo(clsAcct.getAcctNo());
			//用户ID
			clsAcctFlow.setUid(clsAcct.getUid());
			//账户类型
			clsAcctFlow.setAcctType(clsAcct.getAcctType());
			// 借贷标识
			clsAcctFlow.setDbCrInd(DbCrInd.C);
			String acctFlowNo = UUID.randomUUID().toString();
			// 账户流水号
			clsAcctFlow.setAcctFlowNo(acctFlowNo);
			// 交易金额
			clsAcctFlow.setTxnAmt(depositAmt);
			// 交易日期
			clsAcctFlow.setTxnDate(bizDate);
			// 交易时间
			clsAcctFlow.setTxnTime(new Date());
			// 账户流水状态
			clsAcctFlow.setAcctFlowStatus(AcctFlowStatus.J);
			// 订单编号
			clsAcctFlow.setOrderId(exTxnSeq);
			openAccount.saveClsAcctFlow(clsAcctFlow);
			// 在途金额
			clsAcct.setTransitAmt(clsAcct.getTransitAmt().add(depositAmt));
			// 当前余额
			clsAcct.setCurrBal(clsAcct.getCurrBal().subtract(depositAmt));
			openAccount.updateClsAcct(clsAcct);
			logger.info("溢缴款转出成功");
		} catch (Exception e) {
			result="F";
			RespCode.E_999.exception("溢缴款转出失败");
			e.printStackTrace();
		}
		return result;
	}

	/**
	 * 溢缴款查询
	 * @param paramMap
	 * @return
	 */
	public ClsAcct selectClsAcct(Map<String, String> paramMap) {
		return openAccount.selectClsAcct(paramMap);
	}

	/**
	 * 确认转出
	 * @param clsAcct
	 * @param clsAcctFlow
	 * @param depositAmt 
	 */
	public String confirmOut(ClsAcct clsAcct, ClsAcctFlow clsAcctFlow, BigDecimal depositAmt) {
		String result="S";
		try {
			Date bizDate = systemStatusService.getSystemStatus().getBizDate();
			logger.info("uid={},depositAmt={},ordId={}", clsAcct.getUid(), depositAmt, clsAcctFlow.getOrderId());
			//入账金额
			clsAcctFlow.setPostAmt(depositAmt);
			//入账日期
			clsAcctFlow.setPostDate(bizDate);
			// 交易码
			clsAcctFlow.setTxnCode(TxnCode.G901);
			// 交易描述
			clsAcctFlow.setTxnDesc(TxnCode.G901.getDesc());
			//账户流水状态
			clsAcctFlow.setAcctFlowStatus(AcctFlowStatus.S);
			//更新账户流水表
			openAccount.saveClsAcctFlow(clsAcctFlow);
			
			//在途金额
			clsAcct.setTransitAmt(clsAcct.getTransitAmt().subtract(depositAmt));
			//更新账户表
			openAccount.saveClsAcct(clsAcct);
			logger.info("溢缴款确认转出成功");
		} catch (Exception e) {
			result="F";
			RespCode.E_999.exception("溢缴款确认转出失败");
			e.printStackTrace();
		}
		return result;
	}

	/**
	 * 撤销转出
	 * 
	 * @param clsAcct
	 * @param clsAcctFlow
	 * @param depositAmt 
	 */
	public String backOut(ClsAcct clsAcct, ClsAcctFlow clsAcctFlow, BigDecimal depositAmt) {
		String result="S";
		try {
			logger.info("uid={},depositAmt={},ordId={}", clsAcct.getUid(), depositAmt, clsAcctFlow.getOrderId());
			//账户流水状态
			clsAcctFlow.setAcctFlowStatus(AcctFlowStatus.F);
			//更新账户流水表
			openAccount.saveClsAcctFlow(clsAcctFlow);
			//在途金额
			clsAcct.setTransitAmt(clsAcct.getTransitAmt().subtract(depositAmt));
			//当前余额
			clsAcct.setCurrBal(clsAcct.getCurrBal().add(depositAmt));
			openAccount.saveClsAcct(clsAcct);
			logger.info("溢缴款转出撤销成功");
		} catch (Exception e) {
			result="F";
			RespCode.E_999.exception("溢缴款转出撤销失败");
			e.printStackTrace();
		}
		return result;
	}

}
