package cn.sunline.cls.own.service.tfc.repay.account;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import cn.sunline.cls.base.facility.arch.ClsTermArchContext;
import cn.sunline.cls.base.facility.query.arch.ClsTermQueryService;
import cn.sunline.cls.base.service.tfc.RepayIncomeService;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.constants.ShuHeBucketConstants;
import cn.sunline.common.StringUtils;
import cn.sunline.feignclient.config.LoanCoreClientConfig;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.google.common.collect.Maps;

import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeBo;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeOrderTrial;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomePlanTrial;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.RepayIncomeReq;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.RepayIncomeResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * @Author: Qin Ling
 * @Description: 还款入账数据加载并检查
 * @Date:Create：in 2020/4/26 11:24
 */
public class TFCRepayLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<RepayIncomeReq, RepayIncomeResp>> {

	private Logger logger = LoggerFactory.getLogger(TFCRepayLoadCheckFilter.class);
	@Autowired
	private LoadService loadService;
	@Autowired
	private ParamManager paramService;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private ClsTermArchContext clsTermArchContext;
	@Autowired
	private LoanCoreClientConfig loanCoreClientConfig;
	@Autowired
	private RepayIncomeService repayIncomeService;

	@Override
	public ExecuteStatus process(ClsTxnContext<RepayIncomeReq, RepayIncomeResp> context) {
		RepayIncomeReq reqInfo = context.getReqInfo();
		Map<String, ClsLoan> loanMap = new HashMap<>();
		Map<String, Map<String, ClsTerm>> mapInfo = new HashMap<>();
		// Map<String, ClsTerm> map = new HashMap<>();
		Map<Integer, ClsTerm> termMap = new HashMap<>();
		Map<String, Map<Integer, ClsTerm>> termsMap = new HashMap<>();
		Map<String, Map<String, ClsLoan>> trialMap = new HashMap<>();
		List<String> billNoList = reqInfo.getBillNoList();
		String stmtNo = reqInfo.getStmtNo();
		String uid = reqInfo.getUid();
		//获取接口分期应还本金
		Map<String, Map<String, BigDecimal>> termPrincipalMap = grayConvertTermAmount(reqInfo.getRepayIncomeBos());
		if (isStmt(billNoList, stmtNo)) {
			Map<String, ClsTerm> map = new HashMap<>();
			// 账单制
			// 通过期供表查借据然后加载产品，用于判断产品是否存在
			List<ClsTerm> clsTermList = loadService.retrieveTermByUidAndStmtNo(context, uid, stmtNo);
			// 加载借据信息
			List<ClsLoan> clsLoans = loadService.retrieveByTermList(context, clsTermList);
			//校验订单与分期应还本金是否一致
			grayCheckBillPrincipal(termPrincipalMap, clsLoans);
			List<String> billNos = new ArrayList<>();
			for (ClsLoan clsLoan : clsLoans) {
				loanMap.put(clsLoan.getBillNo(), clsLoan);
				billNos.add(clsLoan.getBillNo());
			}
			Map<String, ClsTerm> termIdMap = Maps.newLinkedHashMap();
			for (ClsTerm clsTerm : clsTermList) {
				termIdMap.put(clsTerm.getTermId(), clsTerm);
			}
			iterateTerms(context, reqInfo, loanMap, mapInfo, trialMap, termMap, termsMap, termIdMap);
			context.getLoanInfo().setTermsMap(termsMap);
			context.getLoanInfo().setTermList(clsTermList);
			context.getLoanInfo().setBillNos(billNoList);
			// 加载账单信息
			loadService.loadClsStmtByUidAndStmNo(context, uid, stmtNo);
		} else {
			List<ClsLoan> loans = loanInquirer.findLoanByBillNos(billNoList);
			// 增加订单归档校验
			clsTermArchContext.checkLoanArch(loans);
			//校验订单与分期应还本金是否一致
			grayCheckBillPrincipal(termPrincipalMap, loans);
			for (ClsLoan clsLoan : loans) {
				loanMap.put(clsLoan.getBillNo(), clsLoan);
			}

			Map<String, ClsTerm> termIdMap = Maps.newLinkedHashMap();
			List<ClsTerm> allTerms = loanInquirer.findTermByBillNoList(billNoList);
			for (ClsTerm clsTerm : allTerms) {
				termIdMap.put(clsTerm.getTermId(), clsTerm);
			}
			iterateTerms(context, reqInfo, loanMap, mapInfo, trialMap, termMap, termsMap, termIdMap);
			context.getLoanInfo().setTermsMap(termsMap);
			context.getLoanInfo().setTermIdMap(termIdMap);
		}
		context.setMapInfo(mapInfo);
		context.setLoanMap(loanMap);
		context.setTrialMap(trialMap);
		return ExecuteStatus.CONTINUE;
	}

	/**
	 * 判断是否为账单制；
	 *
	 * @param billNoList
	 * @param stmtNo
	 * @return 账单制返回true，订单制返回false
	 */
	private boolean isStmt(List<String> billNoList, String stmtNo) {
		if ((Objects.isNull(billNoList) || billNoList.isEmpty()) && !Objects.isNull(stmtNo)) {
			return true;
		}
		return false;
	}

	private void iterateTerms(ClsTxnContext<RepayIncomeReq, RepayIncomeResp> context, RepayIncomeReq reqInfo,
			Map<String, ClsLoan> loanMap, Map<String, Map<String, ClsTerm>> mapInfo,
			Map<String, Map<String, ClsLoan>> trialMap, Map<Integer, ClsTerm> termMap,
			Map<String, Map<Integer, ClsTerm>> termsMap, Map<String, ClsTerm> termIdMap) {
		// 调台账处理获取原数据
		List<IncomeBo> repayIncomeBos = reqInfo.getRepayIncomeBos();
		// 遍历入账流水
		try {
			for (IncomeBo income : repayIncomeBos) {
				List<IncomeOrderTrial> incomeOrderTrialList = income.getIncomeOrderTrialList();
				// 遍历借据
				for (IncomeOrderTrial order : incomeOrderTrialList) {
					Map<String, ClsTerm> map1 = new HashMap<>();
					ClsLoan loan = new ClsLoan();
					loan.fillValueFromBO(loanMap.get(order.getBillNo()).toBO());
					loanMap.put(order.getBillNo(), loan);
					List<IncomePlanTrial> incomePlanTrialList = order.getIncomePlanTrialList();
					// 遍历分期
					for (IncomePlanTrial plan : incomePlanTrialList) {
						ClsTerm term = new ClsTerm();
						term.fillValueFromBO(termIdMap.get(plan.getTermId()).toBO());
						map1.put(plan.getTermId(), term);
						termMap.put(term.getTermNo(), term);
					}
					mapInfo.put(order.getBillNo(), map1);
					termsMap.put(order.getBillNo(), termMap);
				}
				trialMap.put(income.getExtBizOrderId(), loanMap);
			}
		} catch (Exception e) {
			logger.error("遍历入账流水异常:{}", e);
		}
	}

	/**
	 * 灰度转换
	 * @param repayIncomeBos
	 * @return
	 */
	private Map<String, Map<String, BigDecimal>> grayConvertTermAmount(List<IncomeBo> repayIncomeBos){
		if (!loanCoreClientConfig.getRepayIncomeGrayConfig().getAmountGraySwitch()){
			try {
				return convertTermAmount(repayIncomeBos);
			}catch (Exception ex){
				logger.warn("grayConvertTermAmount ex:{}", ex.getMessage());
			}
		}else {
			return convertTermAmount(repayIncomeBos);
		}
		return Collections.emptyMap();
	}

	/**
	 * 获取入账明细应收金额
	 * @param repayIncomeBos
	 * @return
	 */
	private Map<String, Map<String, BigDecimal>> convertTermAmount(List<IncomeBo> repayIncomeBos){
		List<List<IncomeOrderTrial>> list = new ArrayList<>();
		for (IncomeBo incomeBo : repayIncomeBos) {
			if (CollectionUtils.isEmpty(incomeBo.getIncomeOrderTrialList())){
				RespCode.E_001.exception("入账明细不能为空");
			}
			list.add(incomeBo.getIncomeOrderTrialList());
		}
		//获取入账明细分期应还本金
		return repayIncomeService.convertTermAmount(list, BucketConstants.PRINCIPAL);
	}

	/**
	 * 灰度校验
	 * @param map
	 * @param clsLoans
	 */
	private void grayCheckBillPrincipal(Map<String, Map<String, BigDecimal>> map, List<ClsLoan> clsLoans){
		logger.info("principalMap:{}， clsLoans:{}", map, clsLoans);
		if (!loanCoreClientConfig.getRepayIncomeGrayConfig().getAmountGraySwitch()){
			try {
				repayIncomeService.checkBillPrincipal(map, clsLoans);
			}catch (Exception ex){
				logger.warn("checkBillPrincipal ex:{}", ex.getMessage());
			}
		}else {
			repayIncomeService.checkBillPrincipal(map, clsLoans);
		}
	}

}
