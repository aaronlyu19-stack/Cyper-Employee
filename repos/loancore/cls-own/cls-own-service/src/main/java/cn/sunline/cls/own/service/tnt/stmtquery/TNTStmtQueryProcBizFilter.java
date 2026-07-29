package cn.sunline.cls.own.service.tnt.stmtquery;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import cn.sunline.cls.base.facility.util.ClsCollectionUtil;
import cn.sunline.cls.base.facility.util.MapUtil;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.param.enums.RepayStatus;
import cn.sunline.cls.param.enums.TagType;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.api.pp.protocol.Coupon;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.own.service.api.tnt.proto.TNTStmtQueryReq;
import cn.sunline.cls.own.service.api.tnt.proto.TNTStmtQueryResp;
import cn.sunline.cls.own.service.api.tnt.proto.stmt.StmtList;
import cn.sunline.cls.own.service.api.tnt.proto.stmt.TermList;
import cn.sunline.common.KC;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 账单查询业务逻辑
 * 
 * @author gaomeiling
 */
@Service
public class TNTStmtQueryProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNTStmtQueryReq, TNTStmtQueryResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private LoadService loadService;

	@Override
	public ExecuteStatus process(ClsTxnContext<TNTStmtQueryReq, TNTStmtQueryResp> context) {
		TNTStmtQueryResp resp = context.getRespInfo();
		List<ClsStmt> clsStmtList = context.getClsStmtList();
		Map<String, ClsStmt> stmtMap = context.getLoanInfo().getStmtNoMap();
		Map<String, ClsLoan> loanMap = context.getLoanMap();
		Map<String, String> loanCoupTypeMap = this.parseLoanCoupTypeMap(loanMap);
		List<ClsTerm> clsTermList = context.getClsTermList();
		List<ClsTermTag> clsTermTags = ObjectUtils.defaultIfNull(context.getClsTermTags(), Lists.newArrayList());
		Map<String, List<ClsTermTag>> termTagGroup = clsTermTags.stream().collect(Collectors.groupingBy(ClsTermTag::getTermId));

		// 合同号
		String contrNo = context.getReqInfo().getContrNo();
		// 客户UID
		String uid = loadService.retrieveContr(null, contrNo).getUid();
		logger.info("账单查询,合同号：{}，用户ID：{}", contrNo, uid);
		// 获取分期扩展数据
		List<ClsTermExt> termExts = Lists.newArrayList();
		termExts.addAll(context.getClsTermExtList());
		Map<String, ClsTermExt> termExtMap = ClsCollectionUtil.toMap(termExts, ClsTermExt::getTermId, clsTermExt -> clsTermExt);
		// 交易金额汇总
		BigDecimal payingAmt = loadService.payingAmt(uid);
		// 账期集合
		List<StmtList> stmtList = new ArrayList<>();
		if(!CollectionUtils.isEmpty(clsStmtList)){
			for (ClsStmt clsStmt : clsStmtList) {
				StmtList stmt = new StmtList();
				String stmtNo = clsStmt.getStmtNo();
				Date date = KC.date.parse(stmtNo,"yyyyMM");
				String stmtNoStr = KC.date.format(KC.date.addMonths(date, -1), "yyyyMM");
				// 账期号
				stmt.setStmtNo(stmtNo);
				// 账单日
				stmt.setStmtDate(clsStmt.getStmtDate());
				// 到期还款日
				stmt.setPmtDueDate(clsStmt.getPmtDueDate());
				// 账单状态
				stmt.setStmtStatus(clsStmt.getStmtStatus());
				// 还款状态
				stmt.setRepayStatus(clsStmt.getRepayStatus());
				// 上一个账单状态
				if (stmtMap.containsKey(stmtNoStr)) {
					stmt.setLastStmtStatus(stmtMap.get(stmtNoStr).getStmtStatus());
				}
				// 分期列表
				List<TermList> termList = new ArrayList<>();
				// 账单应还本金
				BigDecimal stmtSchdTotalPrin = BigDecimal.ZERO;
				// 账单已还本金
				BigDecimal stmtPaidPrin = BigDecimal.ZERO;
				// 账单应还利息
				BigDecimal stmtSchdTotalInt = BigDecimal.ZERO;
				// 账单已还利息
				BigDecimal stmtPaidInt = BigDecimal.ZERO;
				// 账单应还担保费
				BigDecimal stmtSchdTotalGuaranteeFee = BigDecimal.ZERO;
				// 账单已还担保费
				BigDecimal stmtPaidGuaranteeFee = BigDecimal.ZERO;
				// 账单应还滞纳金
				BigDecimal stmtSchdTotalLateFee = BigDecimal.ZERO;
				// 账单已还滞纳金
				BigDecimal stmtPaidLateFee = BigDecimal.ZERO;
				// 账单应还罚息
				BigDecimal stmtSchdTotalPen = BigDecimal.ZERO;
				// 账单已还罚息
				BigDecimal stmtPaidPen = BigDecimal.ZERO;
				// 账单应还提前结清手续费
				BigDecimal stmtSchdTotalPreFee = BigDecimal.ZERO;
				// 账单已还提前结清手续费
				BigDecimal stmtPaidPreFee = BigDecimal.ZERO;
				// 账单退货
				BigDecimal stmtReturn = BigDecimal.ZERO;
				// 账单未还罚息
				BigDecimal stmtLeftPen = BigDecimal.ZERO;
				// 账单未还本金
				BigDecimal stmtLeftPrin = BigDecimal.ZERO;
				// 账单未还滞纳金
				BigDecimal stmtLeftLateFee = BigDecimal.ZERO;
				// 账单未还利息
				BigDecimal stmtLeftInt = BigDecimal.ZERO;
				// 账单未还担保费
				BigDecimal stmtLeftGuaranteeFee = BigDecimal.ZERO;
				// 账单未还提前结清手续费
				BigDecimal stmtLeftPreFee = BigDecimal.ZERO;
				// 账单应还复利
				BigDecimal stmtSchdTotalComp = BigDecimal.ZERO;
				// 账单已还复利
				BigDecimal stmtPaidComp = BigDecimal.ZERO;
				// 账单未还复利
				BigDecimal stmtLeftComp = BigDecimal.ZERO;
				// 账单优惠券减免金额
				BigDecimal stmtCoup = BigDecimal.ZERO;
				// 账单优惠券应返现金额
				BigDecimal stmtRebate = BigDecimal.ZERO;
				// 账单优惠券已返现金额
				BigDecimal stmtRebated = BigDecimal.ZERO;
				// 账单优惠券待返现金额
				BigDecimal stmtLeftRebate = BigDecimal.ZERO;
				for (ClsTerm clsTerm : clsTermList) {
					if (TermStatus.R.equals(clsTerm.getTermStatus())) {
						continue;
					}
					if (stmtNo.equals(clsTerm.getStmtNo())) {
						TermList terms = new TermList();
						final boolean termSold = this.checkTermSold(clsTerm.getTermId(), termTagGroup);
						if (!termSold) {
							stmtSchdTotalPrin=stmtSchdTotalPrin.add(isNull(clsTerm.getSchdTotalPrin()));
							stmtPaidPrin=stmtPaidPrin.add(isNull(clsTerm.getPaidPrin()));
							stmtSchdTotalInt=stmtSchdTotalInt.add(isNull(clsTerm.getSchdTotalInt()));
							stmtPaidInt=stmtPaidInt.add(isNull(clsTerm.getPaidInt()));
							stmtSchdTotalGuaranteeFee = stmtSchdTotalGuaranteeFee.add(isNull(clsTerm.getSchdTotalGuarFee()));// 账单应还担保费
							stmtPaidGuaranteeFee = stmtPaidGuaranteeFee.add(isNull(clsTerm.getPaidGuaranteeFee()));// 账单已还担保费
							stmtSchdTotalLateFee=stmtSchdTotalLateFee.add(isNull(clsTerm.getSchdTotalLateFee()));
							stmtPaidLateFee=stmtPaidLateFee.add(isNull(clsTerm.getPaidLateFee()));
							stmtSchdTotalPen=stmtSchdTotalPen.add(isNull(clsTerm.getSchdTotalPen()));
							stmtPaidPen=stmtPaidPen.add(isNull(clsTerm.getPaidPen()));
							stmtSchdTotalPreFee = stmtSchdTotalPreFee.add(isNull(clsTerm.getSchdTotalPreFee()));//账单应还提前结清手续费
							stmtPaidPreFee = stmtPaidPreFee.add(isNull(clsTerm.getPaidPreFee()));//账单已还提前结清手续费
							stmtLeftPen = stmtLeftPen.add(isNull(clsTerm.getUnpaidPen()));
							stmtLeftPrin = stmtLeftPrin.add(isNull(clsTerm.getUnpaidPrin()));
							stmtLeftLateFee = stmtLeftLateFee.add(isNull(clsTerm.getUnpaidLateFee()));
							stmtLeftInt = stmtLeftInt.add(isNull(clsTerm.getUnpaidInt()));
							stmtLeftGuaranteeFee = stmtLeftGuaranteeFee.add(isNull(clsTerm.getUnpaidGuarFee()));
							stmtLeftPreFee = stmtLeftPreFee.add(isNull(clsTerm.getUnpaidPreFee()));
							stmtReturn = stmtReturn.add(isNull(clsTerm.getRefundPrin())
									.add(isNull(clsTerm.getRefundInt()))
									.add(isNull(clsTerm.getRefundGuarFee())));
							// 复利
							stmtSchdTotalComp = stmtSchdTotalComp.add(isNull(clsTerm.getSchdTotalComp()));
							stmtPaidComp = stmtPaidComp.add(isNull(clsTerm.getPaidComp()));
							stmtLeftComp = stmtLeftComp.add(isNull(clsTerm.getUnpaidComp()));
							// 优惠金额
							stmtCoup = stmtCoup.add(isNull(clsTerm.getCoupAmt()));
							// 应返现金额
							ClsTermExt clsTermExt = termExtMap.get(clsTerm.getTermId());
							if (clsTermExt != null) {
								stmtRebate = new BigDecimal(MathUtil.add(MathUtil.intValue(stmtRebate), clsTermExt.getSchdTotalRebateAmt()));
								stmtRebated = new BigDecimal(MathUtil.add(MathUtil.intValue(stmtRebated), clsTermExt.getRebatedAmt()));
								stmtLeftRebate = MathUtil.subtract(stmtRebate, stmtRebated);
							}
						}

						// 借据号
						terms.setBillNo(clsTerm.getBillNo());
						// 分期号
						terms.setTermId(clsTerm.getTermId());
                        terms.setTermNo(clsTerm.getTermNo());
						terms.setCoupType(loanCoupTypeMap.get(clsTerm.getBillNo()));
						terms.setTagType(this.getTermTag(clsTerm.getTermId(), termTagGroup));
						// 逾期天数
						terms.setOverdueDays(clsTerm.getOverdueDays());
						// 支付中
						terms.setThirdPaying(Indicator.Y.name().equals(clsTerm.getPayFlag()));
						terms.setBusinessType(MapUtil.getOptional(clsTerm.getBillNo(), loanMap).map(ClsLoan::getBusinessType).orElse(null));
						terms.setProductCd(MapUtil.getOptional(clsTerm.getBillNo(), loanMap).map(ClsLoan::getProductCd).orElse(null));
						terms.setBank(MapUtil.getOptional(clsTerm.getBillNo(), loanMap).map(ClsLoan::getBank).orElse(null));
						terms.setAssetId(MapUtil.getOptional(clsTerm.getBillNo(), loanMap).map(ClsLoan::getAssetId).orElse(null));
						termList.add(terms);
					}
				}
				stmt.setTermList(termList);
				// 账单已还总金额
				BigDecimal stmtPaidAmt = stmtPaidPen.add(stmtPaidPrin).add(stmtPaidLateFee).add(stmtPaidInt).add(stmtPaidPreFee).add(stmtPaidGuaranteeFee).add(stmtPaidComp);
				// 账单应还总金额
				BigDecimal stmtSchdTotalAmt = stmtSchdTotalPen.add(stmtSchdTotalPrin).add(stmtSchdTotalLateFee).add(stmtSchdTotalInt).add(stmtSchdTotalPreFee).add(stmtSchdTotalGuaranteeFee).add(stmtSchdTotalComp);
				// 账单待还总金额
				BigDecimal stmtLeftAmt = stmtLeftPen.add(stmtLeftPrin).add(stmtLeftLateFee).add(stmtLeftInt).add(stmtLeftPreFee).add(stmtLeftGuaranteeFee).add(stmtLeftComp);
				stmt.setStmtSchdAmt(stmtSchdTotalAmt);
				stmt.setStmtPaidAmt(stmtPaidAmt);
				stmt.setStmtLeftAmt(stmtLeftAmt);
				stmt.setStmtSchdPrin(stmtSchdTotalPrin);
				stmt.setStmtLeftInt(stmtLeftInt);
				stmt.setStmtLeftLateFee(stmtLeftLateFee);
				stmt.setStmtLeftPrin(stmtLeftPrin);
				stmt.setStmtLeftPen(stmtLeftPen);
				stmt.setStmtPaidInt(stmtPaidInt);
				stmt.setStmtPaidPrin(stmtPaidPrin);
				stmt.setStmtPaidPen(stmtPaidPen);
				stmt.setStmtPaidLateFee(stmtPaidLateFee);
				stmt.setStmtSchdInt(stmtSchdTotalInt);
				stmt.setStmtSchdPen(stmtSchdTotalPen);
				stmt.setStmtSchdLateFee(stmtSchdTotalLateFee);
				
				stmt.setStmtSchdGuaranteeFee(stmtSchdTotalGuaranteeFee);
				stmt.setStmtPaidGuaranteeFee(stmtPaidGuaranteeFee);
				stmt.setStmtLeftGuaranteeFee(stmtLeftGuaranteeFee);
				stmt.setStmtSchdPreFee(stmtSchdTotalPreFee);
				stmt.setStmtPaidPreFee(stmtPaidPreFee);
				stmt.setStmtLeftPreFee(stmtLeftPreFee);
				
				stmt.setStmtReturn(stmtReturn);

				stmt.setStmtSchdComp(stmtSchdTotalComp);
				stmt.setStmtPaidComp(stmtPaidComp);
				stmt.setStmtLeftComp(stmtLeftComp);

				stmt.setStmtCoup(stmtCoup);
				stmt.setStmtRebate(stmtRebate);
				stmt.setStmtRebated(stmtRebated);
				stmt.setStmtLeftRebate(stmtLeftRebate);

				// 兼容出让等其他场景导致账单实际没有剩余待还但状态未结清
				if (RepayStatus.U.name().equals(stmt.getRepayStatus()) && stmt.getStmtLeftAmt().compareTo(BigDecimal.ZERO) <= 0) {
					stmt.setRepayStatus(RepayStatus.S.name());
				}
				// 逾期天数
				final Integer overdueDays = termList.stream().filter(term -> term.getOverdueDays() != null)
						.max(Comparator.comparing(TermList::getOverdueDays)).map(TermList::getOverdueDays).orElse(0);
				stmt.setOverdueDays(overdueDays);
				// 支付中
				stmt.setThirdPaying(termList.stream().anyMatch(TermList::getThirdPaying));
				stmtList.add(stmt);
			}
			
		}
		resp.setContrNo(contrNo);
		resp.setPayingAmt(payingAmt);
		resp.setStmtList(stmtList);
		resp.setUid(uid);
		context.setRespInfo(resp);
		return ExecuteStatus.CONTINUE;
	}

	/**
	 * 解析订单的券类型
	 *
	 * @param loanMap
	 * @return
	 */
	private Map<String, String> parseLoanCoupTypeMap(Map<String, ClsLoan> loanMap) {
		Map<String, String> loanCoupTypeMap = Maps.newHashMap();
		if (loanMap != null && !loanMap.isEmpty()) {
			for (Map.Entry<String, ClsLoan> entry : loanMap.entrySet()) {
				String coupInfo = entry.getValue().getCoupInfo();
				if (StringUtils.isNotBlank(coupInfo)) {
					Coupon coupon = JSONObject.parseObject(coupInfo, Coupon.class);
					if (coupon != null && coupon.getCouponTypeEnum() != null) {
						loanCoupTypeMap.put(entry.getKey(), coupon.getCouponTypeEnum().name());
					}
				}
			}
		}
		return loanCoupTypeMap;
	}

	/**
	 * 获取分期标签
	 *
	 * @param termId
	 * @param termTagGroup
	 * @return
	 */
	private String getTermTag(String termId, Map<String, List<ClsTermTag>> termTagGroup) {
		if (!CollectionUtils.isEmpty(termTagGroup) && termTagGroup.containsKey(termId)) {
			final List<ClsTermTag> clsTermTags = termTagGroup.get(termId);
			return clsTermTags.stream()
					.map(clsTermTag -> StringUtils.defaultIfBlank(clsTermTag.getHandleTagType(), clsTermTag.getProcessTagType()))
					.findFirst()
					.orElse(null);
		}
		return null;
	}

	/**
	 * 判断分期是否打了出让标和预出让标
	 *
	 * @param termId
	 * @param termTagGroup
	 * @return
	 */
	private boolean checkTermSold(String termId, Map<String, List<ClsTermTag>> termTagGroup) {
		if (!CollectionUtils.isEmpty(termTagGroup) && termTagGroup.containsKey(termId)) {
			final List<ClsTermTag> clsTermTags = termTagGroup.get(termId);
			return clsTermTags.stream()
					.anyMatch(clsTermTag -> TagType.PRE_SOLD.name().equals(clsTermTag.getProcessTagType()) || TagType.SOLD.name().equals(clsTermTag.getHandleTagType()));
		}
		return false;
	}

	public BigDecimal isNull(BigDecimal num){
		BigDecimal result = BigDecimal.ZERO;
		if(num!=null){
			result=num;
		}
		return result;
	}
}
