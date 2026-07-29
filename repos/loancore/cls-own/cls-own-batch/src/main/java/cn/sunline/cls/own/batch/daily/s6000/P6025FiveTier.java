package cn.sunline.cls.own.batch.daily.s6000;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.infrastructure.shared.model.ClsFiveCategories;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsFiveCategories;
import cn.sunline.cls.own.batch.common.DataProcUtils;
import cn.sunline.cls.own.batch.threadLocal.BatchThreadLocal;
import cn.sunline.cls.param.enums.FiveTier;
import cn.sunline.common.KC;

/**
 * 五级分类作业
 * 
 * 零售贷款
 * 五级分类按《中国银行资产风险分类工作指引》（中银险统[2002]317号）中第二部分第二节第一点的“批发贷款”五级分类标准进行逐笔认定
 * 还款付息正常没有逾期的贷款整笔归为正常类;
 * 逾期1-90天的贷款整笔归为关注类;
 * 逾期91-180天的贷款整笔归为次级类;
 * 逾期181-360天的贷款整笔归为可疑类;
 * 逾期361天以上的贷款整笔归为损失类;
 * 特别注意的是: 进行批量认定分类时各类贷款必须整笔进行认定, 不得拆分
 * 
 * 以下暂不实现, 视项目情况而定
 * 对于曾经有拖欠还款记录的贷款, 在正常还款12个月后方可放入正常类, 否则分类时应最高放入关注类
 * 对于已认定为不良贷款（后三类）的个人贷款, 必须将所欠逾期贷款本息全部还清, 方可由不良贷款（后三类）认定为关注类贷款
 * 
 * @author yuyang
 */
@Component
public class P6025FiveTier implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;
	@Autowired
	private P6000EntityUtil p6000EntityUtil;
	
	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		List<Long> billNos = new ArrayList<>();
		for (LoanInfo info : infos) {
			if(logger.isDebugEnabled()) {
				logger.debug("五级分类处理, billNo[{}]", info.getLoan().getBillNo());
			}
			
			try {
				ClsLoan loan = info.getLoan();
				
				FiveTier origFiveTier = loan.getFiveTier();
				if(logger.isDebugEnabled()) logger.debug("fiveTierOrig --------- " + origFiveTier);
				
				FiveTier fiveTier = checkOverDueDays(loan, info.getProcessDate());
				fiveTier = checkLoanStatus(loan, fiveTier);
				if(logger.isDebugEnabled()) logger.debug("fiveTierAuto --------- " + fiveTier);
				
				/**
				 * 个人挪用贷款
				 * 凡借款人未按借款合同规定用途使用的贷款, 无论是善意还是恶意, 均属挪用贷款
				 * 如属银行明知借款人肯定会挪用仍发放的贷款则属违规贷款
				 * 凡属挪用贷款, 即使从目前看贷款的偿还有充分保证, 也应分为关注类或关注类以下
				 */
				// 关注挪用贷款
//				if(info.getAcct().getPurposeConfirmResult()!=null 
//						&& info.getAcct().getPurposeConfirmResult()==ConfirmResult.F
//						&& fiveTier.compareTo(FiveTier.B) <0){
//					
//					fiveTier = FiveTier.B;
//					logger.debug("挪用贷款, 关注");
//					logger.debug("fiveTierAuto --------- " + fiveTier);
//				}
				
				loan.setFiveTierAuto(fiveTier);
				
				if(loan.getFiveTierManual().compareTo(loan.getFiveTierAuto()) >0){
					loan.setFiveTier(loan.getFiveTierManual());
				}else{
					loan.setFiveTier(loan.getFiveTierAuto());
				}
				if(logger.isDebugEnabled())  logger.debug("fiveTierManual ------- " + loan.getFiveTierManual());
				if(logger.isDebugEnabled())  logger.debug("fiveTier ------------- " + loan.getFiveTier());
				
				// 五级分类变更总账流水
				
				billNos.add(info.getLoan().getId());
			} catch (Exception e) {
				logger.error("五级分类作业作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
				throw e;
			}
		}
		if(loanCoreAppConfig.getDailyJobCfgBo().isP6025FiveTierLogSwitch()){
			logger.info("P6025FiveTier数据处理,loanId为:{}", DataProcUtils.append(billNos));
		}
		p6000EntityUtil.flushEntity();
		return line;
	}


	/**
	 * 贷款状态映射五级分类
	 * 
	 * @param loan
	 * @param fiveTier
	 * @return
	 */
	private FiveTier checkLoanStatus(ClsLoan loan, FiveTier fiveTier) {
		switch(loan.getLoanStatus()){
//		case T: return FiveTier.D;
		case W: return FiveTier.E;
		default: return fiveTier;
		}
	}


	/**
	 * 根据逾期天数换算五级分类等级
	 * 
	 * @param loan
	 * @return
	 */
	private FiveTier checkOverDueDays(ClsLoan loan, Date processDate) {
		if(loan.getOverDueDate() == null){
			return FiveTier.A;
		}
		
		// 可以根据cpdDays或dpdDays
		int days = KC.date.daysBetween(loan.getOverDueDate(), processDate) +1;// 批量日期+1
		// 根据产品编码取页面配置的五级分类 
		ClsFiveCategories categories = this.loadFiveTriesByProductCd(loan);
		if (categories != null) {
			if(0 <= days && days <= categories.getNormal()){
				return FiveTier.A;
			}else if(categories.getFocus() >= days){
				return FiveTier.B;
			}else if(categories.getSecondary() >= days){
				return FiveTier.C;
			}else if(categories.getSuspicious() >= days){
				return FiveTier.D;
			}else{
				return FiveTier.E;
			}
		}else {
			if(days == 0){
				return FiveTier.A;
			}else if(days <= 90){
				return FiveTier.B;
			}else if(days <= 180){
				return FiveTier.C;
			}else if(days <= 360){
				return FiveTier.D;
			}else{
				return FiveTier.E;
			}
		}
	}

	/**
	 * 根据产品编码获取五级分类配置
	 * @param loan
	 * @return
	 */
	private ClsFiveCategories loadFiveTriesByProductCd(ClsLoan loan) {
//		QClsFiveCategories qClsFiveCategories = QClsFiveCategories.clsFiveCategories;
//		ClsFiveCategories categories = new JPAQueryFactory(em).selectFrom(qClsFiveCategories)
//				.where(qClsFiveCategories.productCd.eq(loan.getProductCd()))
//				.orderBy(qClsFiveCategories.updatedAt.desc())
//				.fetchFirst();
//		return categories;
		if(BatchThreadLocal.hasFiveCategories() == null || !BatchThreadLocal.hasFiveCategories()) {
			QClsFiveCategories qClsFiveCategories = QClsFiveCategories.clsFiveCategories;
			List<ClsFiveCategories> fiveCategories = new JPAQueryFactory(em).selectFrom(qClsFiveCategories)
					.orderBy(qClsFiveCategories.updatedAt.desc()).fetch();
			BatchThreadLocal.setFiveCategories(fiveCategories);
		}
		return BatchThreadLocal.getFiveCategory(loan.getProductCd());
	}
	
}
