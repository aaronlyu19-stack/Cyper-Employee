package cn.sunline.cls.own.service.tfc.repay.stmtonline;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsStmt;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfc.repay.proto.CustRepayStmtReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayStmtResp;
import cn.sunline.cls.param.enums.RepayStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 在线还账单还款 业务处理
 * @author qinling
 *
 */
public class TFCRepayStmtOnlineLoadFilter extends AbstractProcessFilter<ClsTxnContext<CustRepayStmtReq, RepayStmtResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private ParamManager paramService;
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private LoadService loadService;

	@Override
	public ExecuteStatus process(ClsTxnContext<CustRepayStmtReq, RepayStmtResp> context) {
        CustRepayStmtReq req = context.getReqInfo();
        //合同号
        String contrNo = req.getContrNo();
        //账期
        String stmtNo = req.getStmtNo();

		//根据合同号和账期加载账单信息并判断是否已结清
        ClsStmt clsStmt = loadService.retrieveClsStmt(context.getLoanInfo(), contrNo,stmtNo);
        if(RepayStatus.S.name().equals(clsStmt.getRepayStatus())){
            logger.warn("在线还账单还款，合同号为[{}]账期为[{}]的账单已结清，不需要进行在线账单还款", contrNo, stmtNo);
            return ExecuteStatus.STOP;
        }
        //根据合同号和账期查询所有借据期供；并判断是否全部结清
        List<ClsTerm> clsTerms = loadService.retrieveTermByContrNoAndStmtNo(contrNo, stmtNo);
        Boolean isS = true;
        for (ClsTerm clsTerm: clsTerms ) {
            TermStatus termStatus = clsTerm.getTermStatus();
            if (!termStatus.isEnd()){
                isS = false;
                break;
            }
        }
        if (isS){
            logger.warn("在线还账单还款，合同号为[{}]账期为[{}]的借据期供全部已结清，不需要进行在线账单还款", contrNo, stmtNo);
            return ExecuteStatus.STOP;
        }

        // 通过期供表查借据然后加载产品，用于判断产品是否存在
        for (ClsTerm clsTerm: clsTerms) {
            String billNo = clsTerm.getBillNo();
            ClsLoan clsLoan = loadService.loadLoan(context, billNo);
            paramService.loadProdParam(clsLoan.getProductCd(), clsLoan.getProductSubCd(), context.getLoanInfo());
        }


	    //判断账单下是否有在途订单
        orderManager.checkJourneyStmt(contrNo);


		// 加载term、termFee
//		loadService.retrieveTermAndTermFee(context, loan.getBillNo());

		return ExecuteStatus.CONTINUE;
	}
}
