package cn.sunline.cls.own.surface.trade;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.Tuple;

import cn.sunline.cls.base.facility.attach.WithdrawItem;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.cls.own.service.api.tfc.adv.proto.TFCRetryReturnReq;
import cn.sunline.cls.own.service.api.tfc.adv.proto.TFCRetryReturnResp;
import cn.sunline.cls.own.surface.api.trade.IRetryReturnSurface;
import cn.sunline.cls.own.surface.api.trade.protocol.TradeLoanManagerReq;
import cn.sunline.cls.own.surface.api.trade.protocol.TradeLoanManagerResp;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.dbs.BaseQueryUtils;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;
import cn.sunline.dbs.querydsl.abs.IResultMapper;
import cn.sunline.rpc.common.txn.process.RPCHandler;

/**
 * <p>
 * TODO 完善类描述：交易管理-----退货管理service
 * </p>
 *
 * @version 1.0 2017/4/17 yangwq 修改内容:初版
 */
@Service
@Transactional
public class retryReturnSurface implements IRetryReturnSurface {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Value("#{env['tfcQueueAddr']}")
	private String tfcQueueAddr;

	@Value("#{env['tfcRetryReturn']}")
	private String tfcRetryReturn;

	@Autowired
	private RPCHandler rpcHandler;


	@PersistenceContext(unitName = "default")
	private EntityManager em;

	private QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;
	private QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;

	/**
	 * 查询列表数据
	 *
	 * @param param
	 * @param pageInfo
	 * @return
	 */
	@Override
	public PageInfo<TradeLoanManagerResp> queryRetryReturnListData(TradeLoanManagerReq param, PageInfo<TradeLoanManagerResp> pageInfo) {
		logger.debug("开始查询退货管理数据:param={}", param);
		PageInfo<TradeLoanManagerResp> respPageInfo = QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsContract, qClsLoanReg).where(getBooleanBuilder(param)).fetchPage(pageInfo, new IResultMapper<Tuple, TradeLoanManagerResp>() {
			@Override
			public TradeLoanManagerResp mapper(Tuple tuple) {
				TradeLoanManagerResp resp = new TradeLoanManagerResp();
				resp.setLoanRegId(tuple.get(qClsLoanReg).getLoanRegId());
				resp.setContrNo(tuple.get(qClsLoanReg).getLoanAcctNo());
				resp.setOrderId(tuple.get(qClsLoanReg).getOrderId());
				resp.setCustId(tuple.get(qClsContract).getCustId());
				resp.setProductCd(tuple.get(qClsLoanReg).getProductCd());
				resp.setBillNo(tuple.get(qClsLoanReg).getBillNo());
				resp.setLoanPrin(tuple.get(qClsLoanReg).getLoanPrin());
				resp.setLoanTerm(KC.json.reSerializerNoNull(tuple.get(qClsLoanReg).getAttachInfo(), WithdrawItem.class).getLoanTerm());
				resp.setLoanRegStatus(tuple.get(qClsLoanReg).getLoanRegStatus());
				resp.setRepayMethod(tuple.get(qClsLoanReg).getRepayMethod());
				resp.setTxnFeeAmt(tuple.get(qClsLoanReg).getTxnFeeAmt());
				resp.setSetupDate(tuple.get(qClsLoanReg).getSetupDate());
				return resp;
			}
		});
		return respPageInfo;
	}

	private BooleanBuilder getBooleanBuilder(TradeLoanManagerReq param) {
		BooleanBuilder bb = new BooleanBuilder();

		bb.and(qClsLoanReg.custId.eq(qClsContract.custId));
		bb.and(qClsLoanReg.loanAction.eq(LoanAction.R));
		bb.and(qClsLoanReg.loanRegStatus.eq(LoanRegStatus.F));

		if (StringUtils.isNotBlank(param.getOrderId()))
			bb.and(qClsLoanReg.orderId.like(BaseQueryUtils.like(param.getOrderId())));
		if (StringUtils.isNotBlank(param.getContrNo()))
			bb.and(qClsLoanReg.loanAcctNo.like(BaseQueryUtils.like(param.getContrNo())));
		if (StringUtils.isNotBlank(param.getSetupDate())) {
			String date = param.getSetupDate();
			String[] dates = date.split("~");
			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
			try {
				Date date1 = dateFormat.parse(dates[0].trim());
				Date date2 = dateFormat.parse(dates[1].trim());
				bb.and(qClsLoanReg.setupDate.between(date1, date2));
			} catch (ParseException e) {
				throw new ProcessException("日期转化异常" + e.getMessage());
			}
		}

		return bb;
	}

	/**
	 * 批量退货重提
	 */
	@Override
	public void retryReturn(List<String> regIds) {
		TFCRetryReturnReq req = new TFCRetryReturnReq();
		req.setRegIds(regIds);
		rpcHandler.handler(tfcQueueAddr, tfcRetryReturn, req, TFCRetryReturnResp.class);
	}

}
