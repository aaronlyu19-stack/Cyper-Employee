package cn.sunline.cls.own.service.comm;

import java.util.*;
import java.util.stream.Collectors;

import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.sunline.cls.base.facility.message.CutMessageItem;
import cn.sunline.cls.base.facility.message.MessageCommonUtil;
import cn.sunline.cls.base.facility.message.MessageExcnangeConstant;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.param.constants.ShuHeCommonConstans;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayResp;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayStmtReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayStmtResp;
import cn.sunline.cls.own.service.api.tfc.repay.proto.TermRepayReq;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

@Component
public class LoadServiceOwn {
	@Autowired
	private LoanInquirer loanInquirer;

	/**
	 * 加载未还的期数，最大到maxTermNo
	 * @param maxTermNo 最大期数
	 * @param context
	 * @return
	 */
	public List<ClsTerm> loadUnpaidTermList(int maxTermNo, ClsTxnContext<TermRepayReq, RepayResp> context) {
		List<ClsTerm> terms = loanInquirer.findTermUnpaid(context.getReqInfo().getBillNo(), maxTermNo);
		context.getLoanInfo().setTermList(terms);
		return terms;
	}
	
	/**
	 * 加载未还的期数，最大到maxTermNo
	 * @param maxTermNo 最大期数
	 * @param context
	 * @return
	 */
	public List<ClsTerm> loadUnpaidStmtList(String maxTermNo, ClsTxnContext<RepayStmtReq, RepayStmtResp> context) {
		List<ClsTerm> terms = loanInquirer.findTermByContrNoAndStmtNo(context.getReqInfo().getContrNo(), maxTermNo);
		context.getLoanInfo().setTermList(terms);
		return terms;
	}

}
