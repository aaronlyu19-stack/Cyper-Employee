package cn.sunline.cls.own.service.tfm.repayPlans;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.server.repos.RClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.server.repos.RClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;
import cn.sunline.cls.own.service.api.tfm.proto.TFMRepayPlansReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMRepayPlansResp;
import cn.sunline.cls.param.enums.ClearStatus;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 还款锁分期业务处理
 *
 * @author tanghaitao
 */
@Transactional
public class TFMRepayPlansProcBizFilter
		extends AbstractProcessFilter<ClsTxnContext<TFMRepayPlansReq,TFMRepayPlansResp>> {
	Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private RClsOrder rClsOrder;

	@Autowired
	private TermManager termManager;

	@Autowired
	private LoadService loadService;

	@Autowired
	private LoanInquirer loanInquirer;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Override
	public ExecuteStatus process(ClsTxnContext<TFMRepayPlansReq,TFMRepayPlansResp> context) {
		logger.debug("**********开始进行还款锁分期业务处理**********");
		TFMRepayPlansReq req = context.getReqInfo();
		TFMRepayPlansResp resp = context.getRespInfo();
		logger.debug("还款流水号：",req.getOrigExtBizOrderId());
		ProductGroupType productGroupType = req.getProductGroupType();
		List<String> billNoList = null;
		QClsTerm qClsTerm = QClsTerm.clsTerm;
		//判断是否为账单制
		if(ProductGroupType.Z == productGroupType){
			String stmtNo = req.getStmtNo();
			if(Objects.isNull(stmtNo) || "".equals(stmtNo)){
				resp.setRespCode("8920");
				resp.setRespDesc("账单制产品上锁[stmtNo]字段不能为空或空字符串");
				context.setRespInfo(resp);
				return ExecuteStatus.STOP;
			}
			billNoList = new JPAQueryFactory(em).select(qClsTerm.billNo).from(qClsTerm)
					.where(qClsTerm.uid.eq(req.getUid()).and(qClsTerm.stmtNo.eq(req.getStmtNo()))).fetch();
			if(billNoList.isEmpty()){
				resp.setRespCode("8920");
				resp.setRespDesc("没有查询到用户Id为："+req.getUid()+",账期为："+req.getStmtNo()+"对应的期供信息");
				context.setRespInfo(resp);
				return ExecuteStatus.STOP;
			}
		}else{
			List<String> billNoList1 = req.getBillNoList();
			if(Objects.isNull(billNoList1) || billNoList1.size() == 0){
				resp.setRespCode("8920");
				resp.setRespDesc("订单制产品上锁[billNoList]字段不能为空或size不能为0");
				context.setRespInfo(resp);
				return ExecuteStatus.STOP;
			}
			String stmtNo = req.getStmtNo();
			if(!Objects.isNull(stmtNo)){
				resp.setRespCode("8920");
				resp.setRespDesc("订单制产品上锁[stmtNo]字段必须为空");
				context.setRespInfo(resp);
				return ExecuteStatus.STOP;
			}
			billNoList = req.getBillNoList();
		}

		for (String billNo:billNoList) {
			ClsLoan clsLoan = loanInquirer.findLoanByBillNo(billNo);
			if(Objects.isNull(clsLoan)){
				resp.setRespCode("8920");
				resp.setRespDesc("加载期供信息失败，找不到billNo为["+ billNo +"]的借据表信息");
				context.setRespInfo(resp);
				return ExecuteStatus.STOP;
			}

			if(LoanStatus.E.equals(clsLoan.getLoanStatus())) {
				resp.setRespCode("8920");
				resp.setRespDesc("借据号"+billNo+"资金已出让，不可还款");
				context.setRespInfo(resp);
				return ExecuteStatus.STOP;

			}

			ClsOrder order = new ClsOrder();
			order.setOrg(KC.threadLocal.getCurrentOrg());
			//账单制保存合同号，订单制不保存
			if(ProductGroupType.Z == productGroupType){
				order.setLoanAcctNo(req.getContrNo());
			}
			order.setOrderId(SimpleUUIDUtils.generator());
			order.setCustId(req.getUid());
			order.setProductCd(clsLoan.getProductCd());
			order.setOrderType(OrderType.valueOf(req.getDeductType().toString()));
			order.setWorkOrderType(req.getWorkOrder());
			order.setOrderAmt(req.getLockAmount());
			order.setDealAmt(BigDecimal.ZERO);
			order.setOrderStatus(OrderStatus.J);
			order.setClearStatus(ClearStatus.U);
			order.setPostingFlag(PostingFlag.FFF);
			order.setSetupDate(context.getLoanInfo().getProcessDate());
			order.setSendTime(context.getLoanInfo().getProcessDate());
			order.setRespTime(context.getLoanInfo().getProcessDate());
			order.setPostDate(null);
			order.setIsOnline(Indicator.Y);
			order.setOrigOrderId(req.getOrigExtBizOrderId());
			order.setUid(req.getUid());
			order.setStmtNo(req.getStmtNo());
			order.setBillNo(billNo);
			order.setExtOrderType(req.getWorkOrder());
			order.setLockTermDetails(req.getLockTermDetails());
			rClsOrder.save(order);
		}
		//保存父订单
		ClsOrder order = new ClsOrder();
		order.setOrg(KC.threadLocal.getCurrentOrg());
		//账单制保存合同号，订单制不保存
		if(ProductGroupType.Z == productGroupType){
			order.setLoanAcctNo(req.getContrNo());
		}
		order.setOrderId(SimpleUUIDUtils.generator());
		order.setCustId(req.getUid());
		order.setProductCd("");
		order.setOrderType(OrderType.valueOf(req.getDeductType().toString()));
		order.setWorkOrderType(req.getWorkOrder());
		order.setOrderAmt(req.getLockAmount());
		order.setDealAmt(BigDecimal.ZERO);
		order.setOrderStatus(OrderStatus.J);
		order.setClearStatus(ClearStatus.U);
		order.setPostingFlag(PostingFlag.FFF);
		order.setSetupDate(context.getLoanInfo().getProcessDate());
		order.setSendTime(context.getLoanInfo().getProcessDate());
		order.setRespTime(context.getLoanInfo().getProcessDate());
		order.setPostDate(null);
		order.setIsOnline(Indicator.Y);
		order.setOrigOrderId(req.getOrigExtBizOrderId());
		order.setUid(req.getUid());
		order.setStmtNo(req.getStmtNo());
		order.setExtOrderType(req.getWorkOrder());
		order.setLockTermDetails(req.getLockTermDetails());
		rClsOrder.save(order);

		termManager.changeTermPayFlag(req.getProductGroupType(),Indicator.Y,context.getClsTermList());

		resp.setStmtNo(req.getStmtNo());
		resp.setBillNoList(billNoList);
		context.setRespInfo(resp);
		return ExecuteStatus.STOP;
	}

}
