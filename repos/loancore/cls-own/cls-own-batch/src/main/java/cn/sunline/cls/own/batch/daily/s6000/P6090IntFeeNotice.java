package cn.sunline.cls.own.batch.daily.s6000;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.common.RepayCommonService;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.loan.fee.DataanalysisBody;
import cn.sunline.cls.base.facility.message.MessageCommonUtil;
import cn.sunline.cls.base.facility.message.MessageExcnangeConstant;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermExt;
import cn.sunline.cls.own.batch.common.DataProcUtils;
import cn.sunline.cls.own.batch.utils.IntegerUtil;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.yer.dictionary.enums.AdjustType;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 逾期出息费通知外部系统
 * 
 * @author huyc
 */
@Component
public class P6090IntFeeNotice implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private LedgerCommonUtil standingBookCom;
	@Autowired
	private JointLoanService jointLoanService;
	@Autowired
	private MessageCommonUtil messageCommonUtil;

	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;

    @Autowired
    private RepayCommonService repayCommonService;
	@Autowired
	private P6000EntityUtil p6000EntityUtil;
	
	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		List<Long> billNos = new ArrayList<>();
		List<Long> procBillNos = new ArrayList<>();
		long times = System.currentTimeMillis();
		for (LoanInfo info : infos) {
			try{
				Date bizDate = info.getBizDate();
				if (logger.isDebugEnabled()) {
					logger.debug("出息出费调外部系统处理");
					logger.debug("billNo --------------- " + info.getLoan().getBillNo());
				}
				ClsLoan loan=info.getLoan();
				billNos.add(info.getLoan().getId());

				List<ClsTerm> termList = info.getTermList();
				Map<String, ClsTermExt> clsTermExtMap = info.getTermExtMap();

				if (loan.getOverDueDate() == null) continue;

				termList.parallelStream().forEach(clsTerm -> this.sendCoreMsg(clsTerm, bizDate, loan));

				// 特殊产品放款时调减了利息或担保费，在宽限日日终未还款的，需调增放款时减免的利息或担保费，这时需通知台账调账事件
				// 调台账出息出费交易
				// 1、先判断该笔借据是否需要调台账做出息出费,并记录需要调用的分期
				Boolean ledgerFlag = false;
				Boolean adjustFlag = false;
				List<ClsTerm> changeTermList = new ArrayList<>();
				List<ClsTerm> adjustTermList = new ArrayList<>();
				for (ClsTerm clsTerm : termList) {
					if (TermStatus.O == clsTerm.getTermStatus()) {
						ClsTerm preTerm = info.getPreTermMap().get(clsTerm.getTermNo());
						int compareTo = preTerm.getSchdTotalPen().compareTo(clsTerm.getSchdTotalPen());
						int compareTo2 = preTerm.getSchdTotalInt().compareTo(clsTerm.getSchdTotalInt());// 应还利息
						int compareTo3 = preTerm.getSchdTotalGuarFee().compareTo(clsTerm.getSchdTotalGuarFee());// 应还担保费
						int compareTo4 = 0;
						if(clsTermExtMap != null && clsTermExtMap.get(clsTerm.getTermId()) != null){
							ClsTermExt preTermExt = info.getPreTermExtMap().get(clsTerm.getTermId());
							ClsTermExt termExt = info.getTermExtMap().get(clsTerm.getTermId());
							compareTo4 = IntegerUtil.integerDefaultWithZero(preTermExt.getSchdTotalRebateAmt()).compareTo(IntegerUtil.integerDefaultWithZero(termExt.getSchdTotalRebateAmt()));
						}
						if (compareTo != 0) {
							ledgerFlag = true;
							changeTermList.add(clsTerm);
						}
						if (compareTo2 != 0 || compareTo3 != 0 || compareTo4 !=0) {
							adjustFlag = true;
							adjustTermList.add(clsTerm);
						}

					}
				}

				// 2、先调台账出息出费处理
				if (ledgerFlag) {
					String loanAdjustId = UUID.randomUUID().toString();
					List<Integer> termNos = Lists.newArrayList();
					for (ClsTerm term : changeTermList) {
						// 获取term前值
						ClsTerm preTerm = info.getPreTermMap().get(term.getTermNo());
						// 获取term的后值
						ClsTerm postTerm = new ClsTerm();
						postTerm.fillValueFromBO(term.toBO());
						postTerm.setSchdTotalInt(preTerm.getSchdTotalInt());
						postTerm.setSchdTotalGuarFee(preTerm.getSchdTotalGuarFee());
						postTerm.setUnpaidInt(preTerm.getUnpaidInt());
						postTerm.setUnpaidGuarFee(preTerm.getUnpaidGuarFee());
						postTerm.setAdjInt(preTerm.getAdjInt());
						postTerm.setAdjGuarFee(preTerm.getAdjGuarFee());
						Pair<ClsTermExt, ClsTermExt> pair =  repayCommonService.fetchPreAndAfterClsTermExt(clsTermExtMap, info.getPreTermExtMap(), term.getTermId());
                        //出息时还现相关指标不变动
						standingBookCom.generateTermLog(preTerm, postTerm, AdjustType.INTEREST_AND_LATE_FEE, loanAdjustId,
								null, loanAdjustId, pair.getLeft(), pair.getLeft());
						termNos.add(preTerm.getTermNo());
					}
					standingBookCom.generateLoanLog(info.getPreClsLoan(), info.getLoan(), null,
							AdjustType.INTEREST_AND_LATE_FEE, loanAdjustId, null, loanAdjustId,info,termNos);
					// 联合贷拆分子借据
					jointLoanService.generateJointLoanSubLoan(loanAdjustId, info.getLoan());
				}

				// 3、对于特殊产品调台账的调账接口，进行利息或担保费的调增
				if (adjustFlag) {
					String loanAdjustId = UUID.randomUUID().toString();
					List<Integer> termNos = Lists.newArrayList();
					for (ClsTerm term : adjustTermList) {
						// 获取term前值
						ClsTerm preTerm = new ClsTerm();
						preTerm.fillValueFromBO(info.getPreTermMap().get(term.getTermNo()).toBO());
						// 修改前值
						preTerm.setOrigSchdPen(term.getOrigSchdPen());
						preTerm.setSchdTotalPen(term.getSchdTotalPen());
						preTerm.setUnpaidPen(term.getUnpaidPen());
						preTerm.setOrigSchdLateFee(term.getOrigSchdLateFee());
						preTerm.setSchdTotalLateFee(term.getSchdTotalLateFee());
						preTerm.setUnpaidLateFee(term.getUnpaidLateFee());

						Pair<ClsTermExt, ClsTermExt> pair =  repayCommonService.fetchPreAndAfterClsTermExt(clsTermExtMap, info.getPreTermExtMap(), term.getTermId());
						standingBookCom.generateTermLog(preTerm, term, AdjustType.ADJUST, loanAdjustId, null, loanAdjustId, pair.getLeft(), pair.getRight());
						termNos.add(term.getTermNo());
					}
					standingBookCom.generateLoanLog(info.getPreClsLoan(), info.getLoan(), null, AdjustType.ADJUST,
							loanAdjustId, null, loanAdjustId,info,termNos);
					// 联合贷拆分子借据
					jointLoanService.generateJointLoanSubLoan(loanAdjustId, info.getLoan());
				}
				procBillNos.add(info.getLoan().getId());


			}catch (Exception e) {
				logger.error("逾期出息出费保存termLog异常, 合同号{}, 借据号{}", info.getLoan().getLoanAcctNo(), info.getLoan().getBillNo());
				throw e;
			}
		}
		if(loanCoreAppConfig.getDailyJobCfgBo().isP6090IntFeeNoticeLogSwitch()){
			logger.info("P6090IntFeeNotice数据处理,本次循环全部借据号为:{},处理 的loanId为:{},耗时:[{}]",
					DataProcUtils.append(billNos), DataProcUtils.append(procBillNos), System.currentTimeMillis() - times);
		}
		p6000EntityUtil.P6090IntFeeNoticeFlushEntity();
		return line;
	}
	
	
	/**
	 * @return
	 * @exception
	 * @author zzq
	 * @date 2020/7/13 3:10 下午
	 * <p>
	 *     发送核心消息
	 * </p>
	 */
	private void sendCoreMsg(ClsTerm clsTerm, Date bizDate,ClsLoan loan ) {
        if(TermStatus.O==clsTerm.getTermStatus()){
        	DataanalysisBody body = new DataanalysisBody();
            //用户UID
            body.setUid(loan.getUid());
            //订单号
            body.setOrderNo(loan.getBillNo());
            //资方
            body.setBank(loan.getBank());
            //资方资产编号
            body.setAssetId(loan.getAssetId());
            String calculationMethod="";
            if(RepayMethod.AI == loan.getRepayMethod()){
                calculationMethod="EQUAL_PRINCIPAL_AND_FEE";
            } else if(RepayMethod.OT == loan.getRepayMethod()){
                calculationMethod="EQUAL_PRINCIPAL_AND_FEE_BY_DAY";
            }
            //TODO 算息方式
            body.setCalculationMethod(calculationMethod);
            //TODO 年化费率
            body.setAnnualFeeRate(loan.getRiskIntRate());
            //分期
            body.setStage(clsTerm.getTermNo());
            //分期编号
            body.setStagePlanNo(clsTerm.getTermId());
            //应还款日
            body.setRepaymentDate(clsTerm.getPmtDueDate());
            //本金
            body.setPrincipal(clsTerm.getSchdTotalPrin());
            //利息
            body.setFee(clsTerm.getSchdTotalInt());
            //逾期天数
            body.setExceedDays(clsTerm.getOverdueDays());
            //逾期本金
            body.setExceedPrincipal(clsTerm.getUnpaidPrin());
            //逾期利息
            body.setExceedFee(clsTerm.getUnpaidInt());
            //滞纳金
            body.setLateFee(clsTerm.getUnpaidLateFee());
            //罚息
            body.setInterest(clsTerm.getUnpaidPen());
            //剩余本金
            body.setLeftPrincipal(clsTerm.getUnpaidPrin());
            //剩余利息
            body.setLeftFee(clsTerm.getUnpaidInt());
            //账户类型
            body.setBusinessType(loan.getBusinessType());
//            JSONObject messageBody = (JSONObject) JSONObject.toJSON(body);
            messageCommonUtil.saveGenerateMessageRec(JSON.toJSONString(body),
            		MessageExcnangeConstant.DATAANALYSIS_EXCHANGE_PLANEXCEED, null, loan.getOrg());
        }
    }
}
