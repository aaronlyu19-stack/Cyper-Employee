package cn.sunline.cls.base.facility.manager;

import cn.sunline.cls.base.facility.logmonitor.LogMonitorUtils;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.StmtInquirer;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.infrastructure.server.repos.RClsStmt;
import cn.sunline.cls.infrastructure.shared.model.ClsStmt;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermTag;
import cn.sunline.cls.infrastructure.shared.model.QClsStmt;
import cn.sunline.cls.param.enums.LogMonitorKey;
import cn.sunline.cls.param.enums.RepayStatus;
import cn.sunline.cls.param.enums.StmtStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.DateUtils;
import cn.sunline.common.StringUtils;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 账单管理员
 */
@Component
public class StmtManager{
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	private QClsStmt qClsStmt = QClsStmt.clsStmt;

	@Autowired
	private LoanInquirer loanInquirer;

	@Autowired
	private StmtInquirer stmtInquirer;

	@Autowired
	private RClsStmt rClsStmt;
	@Autowired
	private LogMonitorUtils logMonitorUtils;
	@Autowired
	private SystemStatusService globalManagementService;

	/**
	 * 保存账单
	 * @param org
	 * @param custId
	 * @param uid
	 * @param contrNo
	 * @param pmtDueDate
	 * @param stmtDay 账单日
	 * @return
	 */
	public ClsStmt mergeClsStmt(String org, String custId, String uid, String contrNo,
			Date pmtDueDate, Integer stmtDay, Date bizDate, boolean overRebuildInd){
		String stmtNo = DateUtils.format(pmtDueDate, DateUtils.YYYYMM);
		ClsStmt stmt = this.findStmtByStmtNo(contrNo, uid, stmtNo);
		if (stmt == null) {
			stmt = new ClsStmt();
			stmt.setStmtId(SimpleUUIDUtils.generator());
			stmt.setOrg(org);
			stmt.setCustId(custId);
			stmt.setUid(uid);
			stmt.setLoanAcctNo(contrNo);
			stmt.setStmtNo(stmtNo);
			stmt.setPmtDueDate(pmtDueDate);
			DateTime pmtDateTime = new DateTime(pmtDueDate);
			DateTime stmtDateTime = buildStmtDate(stmtDay,bizDate,pmtDateTime);
			stmt.setStmtDate(stmtDateTime.toDate());
			stmt.setStmtStatus(StmtStatus.U);
			stmt.setRepayStatus(RepayStatus.U.name());
			// 超放补建账单处理
			this.overRebuildStmtProc(pmtDueDate, bizDate, overRebuildInd, stmt);
		}else {
			// 更新账单状态
			if (RepayStatus.S.name().equals(stmt.getRepayStatus())
					&& stmt.getStmtDate().compareTo(bizDate) > 0) {
				stmt.setStmtStatus(StmtStatus.U);
			}
			stmt.setRepayStatus(RepayStatus.U.name());
		}
		return stmt;
		
	}

	/**
	 * 根据配置出账日,业务时间和还款日计算出账日
	 * 1. 根据还款日的月和配置出账日计算出账日
	 * 2. 如果出账日大于还款日,出账日提前一个月
	 * 3. 如果出账日大于还款日或小于业务时间,抛异常
	 * @param stmtDay 出账日
	 * @param bizDate 业务日期
	 * @param pmtDateTime 还款日
	 * @return 出账日期
	 */
	private DateTime buildStmtDate(Integer stmtDay, Date bizDate, DateTime pmtDateTime){
		DateTime stmtDateTime = pmtDateTime.dayOfMonth().setCopy(stmtDay);
		if (stmtDateTime.isAfter(pmtDateTime)) {
			stmtDateTime = stmtDateTime.minusMonths(1);
		}
		DateTime bizDateTime = new DateTime(bizDate);
		if (stmtDateTime.isBefore(bizDateTime) || stmtDateTime.isAfter(pmtDateTime)) {
			logMonitorUtils.logMonitor(LogMonitorKey.STMT_DAY_CALCULATE_ERROR, "账单出账日计算错误");
			RespCode.E_001.exception(String.format("出账日计算错误,stmtDateTime:%s,pmtDateTime:%s,bizDateTime:%s", stmtDateTime, pmtDateTime, bizDateTime));
		}
		return stmtDateTime;
	}

	/**
	 * 超放补建时首次创建账单时更新账单状态
	 * @param pmtDueDate
	 * @param bizDate
	 * @param overRebuildInd
	 * @param stmt
	 */
	private void overRebuildStmtProc(Date pmtDueDate, Date bizDate, boolean overRebuildInd, ClsStmt stmt) {
		if (overRebuildInd) {
			if (bizDate.compareTo(pmtDueDate) > 0) {
				stmt.setStmtStatus(StmtStatus.D);
			}else if(bizDate.compareTo(stmt.getStmtDate()) >= 0 && bizDate.compareTo(pmtDueDate) <= 0){
				stmt.setStmtStatus(StmtStatus.N);
			}
		}
	}
	
	/**
	 * 更新账单的账单状态
	 * @param term
	 */
	public void updateStmtStatus(ClsStmt stmt, ClsTerm term) {
		if (stmt != null && term.getPmtDueDate().equals(stmt.getPmtDueDate())) {
			if (term.getTermStatus().isOverDue()) {
				stmt.setStmtStatus(StmtStatus.D);
			}
		}
	}
	
	/**
	 * 根据账期查询账单表
	 * @param contrNo
	 * @param uid
	 * @param stmtNo
	 * @return
	 */
	public ClsStmt findStmtByStmtNo(String contrNo, String uid, String stmtNo){
		ClsStmt clsStmt = new JPAQueryFactory(em).selectFrom(qClsStmt)
				.where(qClsStmt.loanAcctNo.eq(contrNo),qClsStmt.stmtNo.eq(stmtNo))
				.fetchFirst();

		return clsStmt;
	}

	/**
	 * 根据账单下的期供信息状态更新账单的还款状态
	 * @param clsTerm
	 */
	public void updateClsStmtRepayStatus(ClsTerm clsTerm){
		if(!Objects.isNull(clsTerm)){
			String stmtNo = clsTerm.getStmtNo();
			//stmtNo不为空才为订单制产品，才去加载数据，修改信息
			if(StringUtils.isNotBlank(stmtNo)){
				String uid = clsTerm.getUid();
				//加载该term的所属账期的所有term
				List<ClsTerm> clsTermList = loanInquirer.findTermByUidAndStmtNo(uid, stmtNo);
				if(clsTermList.isEmpty()){
					RespCode.E_001.exception("加载期供信息失败，找不到uid为["+ uid +"]，账期为[" +stmtNo+"的期供信息");
				}
				//加载账单
				ClsStmt clsStmt = stmtInquirer.findClsStmtByUidAndStmNo(uid, stmtNo);
				if(Objects.isNull(clsStmt)){
					RespCode.E_001.exception("加载账单失败，找不到客户号为["+ uid +"],'账期为["+ stmtNo +"]的账单");
				}
				List<String> termIds = clsTermList.stream().map(ClsTerm::getTermId).distinct().collect(Collectors.toList());
				List<String> uids = clsTermList.stream().map(ClsTerm::getUid).distinct().collect(Collectors.toList());
				List<ClsTermTag> clsTermTags = loanInquirer.findClsTermTagByTermIds(uids, termIds);
				Map<String, List<ClsTermTag>> termTagGroup = clsTermTags.stream().collect(Collectors.groupingBy(ClsTermTag::getTermId));
				boolean isEnd = true;
				for (ClsTerm clsTermStmt : clsTermList) {
					if(!clsTermStmt.getTermStatus().isEnd() && !loanInquirer.checkTermSold(clsTerm.getTermId(), termTagGroup)){
						isEnd = false;
						break;
					}
				}
				if(isEnd){
					String repayStatus = clsStmt.getRepayStatus();
					if(!RepayStatus.S.name().equals(repayStatus)){
						clsStmt.setRepayStatus(RepayStatus.S.name());
						rClsStmt.save(clsStmt);
					}
				}else {
					String repayStatus = clsStmt.getRepayStatus();
					if(!RepayStatus.U.name().equals(repayStatus)){
						clsStmt.setRepayStatus(RepayStatus.U.name());
						rClsStmt.save(clsStmt);
					}
				}

			}
		}

	}

	/**
	 * 更新账期状态
	 * @param uid
	 * @param clsStmts
	 */
	public void updateClsStmtRepayStatus(String uid,List<ClsStmt> clsStmts) {
		if (CollectionUtils.isNotEmpty(clsStmts)) {
			for (ClsStmt clsStmt : clsStmts) {
				List<ClsTerm> clsTerms = loanInquirer.findTermByUidAndStmtNo(uid, clsStmt.getStmtNo());
				if (CollectionUtils.isNotEmpty(clsTerms)) {
					// 账单状态更新
					boolean overDue = clsTerms.stream().anyMatch(clsTerm -> TermStatus.O.equals(clsTerm.getTermStatus()));
					if (overDue) {
						clsStmt.setStmtStatus(StmtStatus.D);
						stmtInquirer.saveClsStmt(clsStmt);
					}
					// 账单还款状态更新
					List<String> termIds = clsTerms.stream().map(ClsTerm::getTermId).distinct().collect(Collectors.toList());
					List<String> uids = clsTerms.stream().map(ClsTerm::getUid).distinct().collect(Collectors.toList());
					List<ClsTermTag> clsTermTags = loanInquirer.findClsTermTagByTermIds(uids, termIds);
					Map<String, List<ClsTermTag>> termTagGroup = clsTermTags.stream().collect(Collectors.groupingBy(ClsTermTag::getTermId));
					boolean unSettle = clsTerms.stream().anyMatch(clsTerm -> !clsTerm.getTermStatus().isEnd() && !loanInquirer.checkTermSold(clsTerm.getTermId(), termTagGroup));
					if (!unSettle) {
						clsStmt.setRepayStatus(RepayStatus.S.name());
						stmtInquirer.saveClsStmt(clsStmt);
					} else {
						clsStmt.setRepayStatus(RepayStatus.U.name());
						stmtInquirer.saveClsStmt(clsStmt);
					}
				}
			}
		}
	}

}

