package cn.sunline.cls.base.facility.manager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.config.StmtSetupConfig;
import cn.sunline.cls.base.facility.config.StmtSetupConfig.DayConfig;
import cn.sunline.cls.base.facility.util.UidGrayUtil;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.constants.ReadMe;
import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.param.def.BillingDate;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.common.KC;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 合同管理员
 * 
 * @see {@link ReadMe}
 * @author pengjingbei
 */
@Component
public class ContractManager {
	public Logger logger = LoggerFactory.getLogger(getClass());
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Autowired
	private ContrInquirer contrInquirer;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private OrderInquirer orderInquirer;
	
	private QClsLoanAcct qClsLoanAcct = QClsLoanAcct.clsLoanAcct;
	@Autowired
	private RClsLoanAcct rClsLoanAcct;
	
	@Autowired
	private ParamManager paramService;
	@Autowired
	private SystemStatusService statusService;
	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;

	private static int DEFAULT_STMT_DAY = 1;
	private static int DEFAULT_PMT_DAY = 5;
	
	/**
	 * 根据进件编号校验是否已存在合同
	 * @param applyNo
	 */
	public void checkDuplicateContr(String applyNo){
		if(contrInquirer.findContrByApplyNo(applyNo) != null){
			RespCode.E_011.exception("已存在进件编号为［"+ applyNo + "］的合同");
		}
	}

	/**
	 * 更新账单日和还款日
	 * @param contract
	 * @return
	 */
	public ClsLoanAcct updateContract(ClsLoanAcct contract) {
		return rClsLoanAcct.save(contract);
	}

	
	/**
	 * 根据合同号查询合同表数据
	 * @param contrNo
	 * @return
	 */
	public ClsLoanAcct findContrByContrNo(String contrNo){
		ClsLoanAcct contract = new JPAQueryFactory(em).selectFrom(qClsLoanAcct)
				.where(qClsLoanAcct.loanAcctNo.eq(contrNo))
				.fetchFirst();
		return contract;
	}
	/**
	 * 更新合同表中的账单日和还款日
	 * @param contr
	 * @param productGroupType
	 * @param uid
	 */
	public Map<String, Integer> updateContrStmtDay(ClsLoanAcct contr, ProductGroupType productGroupType, String uid) {
		Map<String, Integer> map = new HashMap<>();
		if (KC.string.isNotBlank(uid)) {
			Date bizDate = statusService.getSystemStatus().getBizDate();
			String firstUid = uid.substring(0,1);
			if (productGroupType == ProductGroupType.Z) {
				int stmtDay = DEFAULT_STMT_DAY;
				int pmtDay = DEFAULT_PMT_DAY;
				boolean updateInd = true;// 更新账单日标识
				if (contr != null) {
					Long startTime = System.currentTimeMillis();
					logger.info("uid={},账单日查询统计开始时间:{}",uid, startTime);
					// 借据为空时查询是否存在在途的放款订单
					Long ordersCount = orderInquirer.countOrders(contr.getLoanAcctNo());
					if (ordersCount > 0) {
						updateInd = false;
					}else {
						// 根据loan上的贷款到期日判断是否有交易
						List<ClsLoan> loans = loanInquirer.findLoansByContrNo(contr.getLoanAcctNo());
						if (!CollectionUtils.isEmpty(loans)) {
							for (ClsLoan clsLoan : loans) {
								// 20201113 按照业务要求，修改为不判断是否结清，只要所有借据最大的账期所在月小于当前所在月，即可修改账期
								// 借据最大账期所在月等于借据到期日所在月，按照借据到期日所在月判断
									Date expireDate = clsLoan.getExpireDate();
									logger.info("uid={},业务日期年月:{},有效期年月：{}",
											uid, DateUtils.formatToInt(bizDate, DateUtils.YYYYMM),
											DateUtils.formatToInt(expireDate, DateUtils.YYYYMM));
									if (DateUtils.formatToInt(bizDate, DateUtils.YYYYMM) <= DateUtils.formatToInt(expireDate, DateUtils.YYYYMM)){
										updateInd = false;
										logger.info("合同号:{},借据号:{},业务日期:{},到期日:{},存在账单,不更新账单日和还款日",
												contr.getLoanAcctNo(),clsLoan.getBillNo(),DateUtils.format(bizDate, DateUtils.YYYYMMDD),DateUtils.format(expireDate, DateUtils.YYYYMMDD));
										break;
									}
							}
						}
					}
					Long endTime = System.currentTimeMillis();
					logger.info("uid={},账单日查询统计结束时间:{},耗时:[{}]",uid, endTime, endTime-startTime);
				}
				if (updateInd) {
					BillingDate billingDate = paramService.loadBillDate(firstUid);
					if (billingDate != null) {
						stmtDay = billingDate.getBillingDate();
						pmtDay = billingDate.getRepayDate();
						logger.info("根据uid:{}取到的账单日:{},还款日:{}",uid,stmtDay,pmtDay);
					}
					// 走新逻辑获取账单日和还款日
					final Pair<Integer, Integer> stmtDayPair = this.getStmtDayPair(contr, stmtDay, pmtDay);
					if (stmtDayPair != null) {
						stmtDay = stmtDayPair.getValue();
						pmtDay = stmtDayPair.getKey();
						logger.info("通过账单新逻辑获取,根据uid:{}取到的账单日:{},还款日:{}",uid,stmtDay,pmtDay);
					}
					if (contr != null) {
						contr.setStmtDay(stmtDay);
						contr.setPmtDay(pmtDay);
					}
					map.put(ClsLoanAcct.P_STMT_DAY, stmtDay);
					map.put(ClsLoanAcct.P_PMT_DAY, pmtDay);
				}else {
					if (contr != null) {
						map.put(ClsLoanAcct.P_STMT_DAY, contr.getStmtDay());
						map.put(ClsLoanAcct.P_PMT_DAY, contr.getPmtDay());
					}
				}
			}
			logger.info("uid:{}取到的最终账单日:{},最终还款日:{}",uid,map.get(ClsLoanAcct.P_STMT_DAY),map.get(ClsLoanAcct.P_PMT_DAY));
		}
		return map;
	}

	/**
	 * 更新合同表中的账单日和还款日
	 *
	 * @param contr
	 * @param uid
	 */
	public Map<String, Integer> updateContrStmtDay(ClsLoanAcct contr, ProductGroupType productGroupType, String uid, boolean updateFlag) {
		Map<String, Integer> map = new HashMap<>();
		if (KC.string.isNotBlank(uid)) {
			Date bizDate = statusService.getSystemStatus().getBizDate();
			String firstUid = uid.substring(0, 1);
			if (productGroupType == ProductGroupType.Z) {
				int stmtDay = DEFAULT_STMT_DAY;
				int pmtDay = DEFAULT_PMT_DAY;
				boolean updateInd = true;// 更新账单日标识
				if (contr != null) {
					Long startTime = System.currentTimeMillis();
					logger.info("uid={},账单日查询统计开始时间:{}", uid, startTime);
					// 借据为空时查询是否存在在途的放款订单
					Long ordersCount = orderInquirer.countOrders(contr.getLoanAcctNo());
					if (ordersCount > 0) {
						updateInd = false;
					} else {
						// 根据loan上的贷款到期日判断是否有交易
						List<ClsLoan> loans = loanInquirer.findLoansByContrNo(contr.getLoanAcctNo());
						if (!CollectionUtils.isEmpty(loans)) {
							for (ClsLoan clsLoan : loans) {
								// 20201113 按照业务要求，修改为不判断是否结清，只要所有借据最大的账期所在月小于当前所在月，即可修改账期
								// 借据最大账期所在月等于借据到期日所在月，按照借据到期日所在月判断
								Date expireDate = clsLoan.getExpireDate();
								logger.info("uid={},业务日期年月:{},有效期年月：{}",
										uid, DateUtils.formatToInt(bizDate, DateUtils.YYYYMM),
										DateUtils.formatToInt(expireDate, DateUtils.YYYYMM));
								if (DateUtils.formatToInt(bizDate, DateUtils.YYYYMM) <= DateUtils.formatToInt(expireDate, DateUtils.YYYYMM)) {
									updateInd = false;
									logger.info("合同号:{},借据号:{},业务日期:{},到期日:{},存在账单,不更新账单日和还款日",
											contr.getLoanAcctNo(), clsLoan.getBillNo(), DateUtils.format(bizDate, DateUtils.YYYYMMDD), DateUtils.format(expireDate, DateUtils.YYYYMMDD));
									break;
								}
							}
						}
					}
					Long endTime = System.currentTimeMillis();
					logger.info("uid={},账单日查询统计结束时间:{},耗时:[{}]", uid, endTime, endTime - startTime);
					stmtDay = contr.getStmtDay();
					pmtDay = contr.getPmtDay();
				}
				if (updateInd && updateFlag) {
					BillingDate billingDate = paramService.loadBillDate(firstUid);
					if (billingDate != null) {
						stmtDay = billingDate.getBillingDate();
						pmtDay = billingDate.getRepayDate();
						logger.info("根据uid:{}取到的账单日:{},还款日:{}", uid, stmtDay, pmtDay);
					}
					// 走新逻辑获取账单日和还款日
					final Pair<Integer, Integer> stmtDayPair = this.getStmtDayPair(contr, stmtDay, pmtDay);
					if (stmtDayPair != null) {
						stmtDay = stmtDayPair.getValue();
						pmtDay = stmtDayPair.getKey();
						logger.info("通过账单新逻辑获取,根据uid:{}取到的账单日:{},还款日:{}",uid,stmtDay,pmtDay);
					}
					if (contr != null) {
						contr.setStmtDay(stmtDay);
						contr.setPmtDay(pmtDay);
					}

				}
				map.put(ClsLoanAcct.P_STMT_DAY, stmtDay);
				map.put(ClsLoanAcct.P_PMT_DAY, pmtDay);
			}
			logger.info("uid:{}取到的最终账单日:{},最终还款日:{}", uid, map.get(ClsLoanAcct.P_STMT_DAY), map.get(ClsLoanAcct.P_PMT_DAY));
		}
		return map;
	}

	/**
	 * 获取还款日和账单日的键值对
	 * 1.根据产品组配置判断是否走新模式更新账单日
	 * 2.新模式下新增时应还日为当前时间,更新时不变
	 * 3.月末需要根据配置特殊兼容
	 * 4.新模式下还款日为应还日-账单日天数
	 *
	 * @param contr
	 * @return
	 */
	public Pair<Integer, Integer> getStmtDayPair(ClsLoanAcct contr, Integer stmtDay, Integer pmtDay) {
		final List<StmtSetupConfig> stmtSetupConfigs = loanCoreAppConfig.getStmtSetupConfigs();
		if (!CollectionUtils.isEmpty(stmtSetupConfigs) && contr != null) {
			final StmtSetupConfig stmtSetupConfig = stmtSetupConfigs.stream()
					.filter(config -> config.getProductGroupCd().equals(contr.getProductGroupCd()))
					.findFirst()
					.orElse(null);
			// 账单日新模式
			if (stmtSetupConfig != null && Boolean.TRUE.equals(stmtSetupConfig.isPmtDueDayRuleNew())) {
				pmtDay = contr.getPmtDay();
				final LocalDateTime bizDateTime = LocalDateTime.ofInstant(statusService.getSystemStatus().getBizDate().toInstant(), ZoneId.systemDefault());
				LocalDate pmtDate = LocalDateTime.ofInstant(statusService.getSystemStatus().getBizDate().toInstant(), ZoneId.systemDefault()).toLocalDate();
				if (pmtDay == null) {
					// 还款日为当前时间
					pmtDay = pmtDate.getDayOfMonth();
				} else {
					// 还款日不变
					pmtDate = LocalDate.of(bizDateTime.getYear(), bizDateTime.getMonth(), pmtDay);
				}
				// 运营配置
				final List<DayConfig> operateConfigs = stmtSetupConfig.getOperateConfigs();
				for (DayConfig operateConfig : operateConfigs) {
					if (operateConfig.getPreDay().equals(pmtDay)) {
						pmtDay = operateConfig.getPostDay();
						pmtDate = LocalDate.of(pmtDate.plusMonths(1).getYear(), pmtDate.plusMonths(1).getMonth(), pmtDay);
					}
				}
				// 月末配置
				if (pmtDay > StmtSetupConfig.END_OF_MONTH) {
					final List<StmtSetupConfig.MonthEndConfig> monthEndConfigs = ObjectUtils.defaultIfNull(stmtSetupConfig.getMonthEndConfigs(), Lists.newArrayList());
					pmtDay = monthEndConfigs.stream()
							.filter(config -> UidGrayUtil.grayV2(config.getUidPrefix(), contr.getUid()))
							.map(StmtSetupConfig.MonthEndConfig::getPmtDueDay)
							.filter(day -> day >= StmtSetupConfig.MIN_PMT_DAY && day <= StmtSetupConfig.MAX_PMT_DAY)
							.findFirst()
							.orElse(StmtSetupConfig.DEFAULT_PMT_DAY);
					// 还款日更新为下个月
					pmtDate = LocalDate.of(pmtDate.plusMonths(1).getYear(), pmtDate.plusMonths(1).getMonth(), pmtDay);
				}
				// 计算账单日
				Integer stmtDayDiff = stmtSetupConfig.getStmtDay();
				if (stmtDayDiff == null || stmtDayDiff < StmtSetupConfig.MIN_STMT_DAY || stmtDayDiff > StmtSetupConfig.MAX_STMT_DAY) {
					stmtDayDiff = StmtSetupConfig.MAX_STMT_DAY;
				}
				LocalDate stmtDate = pmtDate.minusDays(stmtDayDiff);
				stmtDay = stmtDate.getDayOfMonth();
				// 账单日兜底
				if (stmtDay > StmtSetupConfig.END_OF_MONTH) {
					final List<DayConfig> stmtMonthEndConfigs = stmtSetupConfig.getStmtMonthEndConfigs();
					for (DayConfig stmtMonthEndConfig : stmtMonthEndConfigs) {
						if (stmtMonthEndConfig.getPreDay().equals(stmtDay)) {
							stmtDay = stmtMonthEndConfig.getPostDay();
						}
					}
				}
			}
		}
		if (pmtDay != null && stmtDay != null) {
			return Pair.of(pmtDay, stmtDay);
		}
		return null;
	}
}
