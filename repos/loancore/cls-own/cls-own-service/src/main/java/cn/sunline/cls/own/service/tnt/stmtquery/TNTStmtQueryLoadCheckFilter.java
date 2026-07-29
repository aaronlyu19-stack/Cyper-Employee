package cn.sunline.cls.own.service.tnt.stmtquery;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.facility.query.TnqStmtDetailQueryService;
import cn.sunline.cls.own.facility.query.bo.TnqStmtDetailInfo;
import cn.sunline.cls.param.enums.RepayStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import cn.sunline.cls.base.facility.stmt.StmtParam;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.own.service.api.tnt.proto.TNTStmtQueryReq;
import cn.sunline.cls.own.service.api.tnt.proto.TNTStmtQueryResp;
import cn.sunline.common.StringUtils;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 账单查询校验
 * 
 * @author gaomeiling
 */
public class TNTStmtQueryLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TNTStmtQueryReq, TNTStmtQueryResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private LoadService loadService;
	
	@Autowired
	private TnqStmtDetailQueryService tnqStmtDetailQueryService;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNTStmtQueryReq, TNTStmtQueryResp> context) {
		TNTStmtQueryResp resp = context.getRespInfo();
		TNTStmtQueryReq req = context.getReqInfo();
		final String contrNo = req.getContrNo();
		logger.info("账单查询进行合同校验,合同号：", contrNo);
		
		StmtParam stmtParam = new StmtParam();
		stmtParam.setContrNo(contrNo);
		if(!CollectionUtils.isEmpty(req.getStmtNoList())){
			stmtParam.setStmtNoList(req.getStmtNoList());
		}
		// 未结清状态可能会被转成结清
		// 按未结清查时会被后续逻辑过滤,不用关心底层数据,增加查询条件查询性能更好
		// 按结清查会被底层数据过滤,要先查出全部再按逻辑过滤,不能先被底层数据过滤
		if(StringUtils.isNotBlank(req.getRepayStatus()) && RepayStatus.U.name().equals(req.getRepayStatus())){
			stmtParam.setRepayStatus(req.getRepayStatus());
		}
		List<ClsStmt> clsStmts = loadService.findStmtByContract(stmtParam);
		if(clsStmts.size()<=0){
			logger.warn("该合同["+ contrNo +"],账单状态下不存在账单");
			resp.setContrNo(contrNo);
			resp.setRespDesc("该合同["+ contrNo +"],还款状态["+req.getRepayStatus()+"]下不存在账单");
			context.setRespInfo(resp);
			return ExecuteStatus.STOP;
		}
		
		Map<String, ClsStmt> stmtMap = new HashMap<>();
		for (ClsStmt clsStmt : clsStmts) {
			stmtMap.put(clsStmt.getStmtNo(), clsStmt);
		}

		String uid = loadService.retrieveContr(null, contrNo).getUid();
		final List<String> repayStatusList = clsStmts.stream().map(ClsStmt::getRepayStatus).distinct().collect(Collectors.toList());
		final TnqStmtDetailInfo detailInfo = tnqStmtDetailQueryService.queryTnqStmtDetailInfo(uid, contrNo, repayStatusList, req.getQueryArch(), req.getStmtNoList());
		if (detailInfo == null) {
			logger.warn("该合同["+ contrNo +"],账单状态下不存在分期");
			resp.setContrNo(contrNo);
			resp.setRespDesc("该合同["+ contrNo +"],还款状态["+req.getRepayStatus()+"]下不存在分期");
			context.setRespInfo(resp);
			return ExecuteStatus.STOP;
		}
		List<ClsTerm> clsTermList = detailInfo.getClsTermList();
		List<ClsLoan> clsLoans = detailInfo.getClsLoanList();
		Map<String, ClsLoan> loanMap = new HashMap<>();
		for (ClsLoan clsLoan : clsLoans) {
			loanMap.put(clsLoan.getBillNo(), clsLoan);
		}

		if (!CollectionUtils.isEmpty(clsTermList)) {
			clsTermList.sort(Comparator.comparing(ClsTerm::getTermNo));
			// 查询分期标签
			final List<ClsTermTag> clsTermTagList = detailInfo.getClsTermTagList();
			context.setClsTermTags(clsTermTagList);
			// 查询分期扩展信息
			final List<ClsTermExt> clsTermExtList = detailInfo.getClsTermExtList();
			context.setClsTermExtList(clsTermExtList);
		}
		
		context.setLoanMap(loanMap);
		context.setClsTermList(clsTermList);
		context.setClsStmtList(clsStmts);
		context.getLoanInfo().setStmtNoMap(stmtMap);
		return ExecuteStatus.CONTINUE;
	}
}