package cn.sunline.cls.base.surface.impl.five;

import java.net.URLDecoder;
import java.util.Calendar;
import java.util.Date;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.surface.five.EventSurface;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanEvent;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanEvent;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.web.core.query.JPAQueryFetchResponseBuilder;

/** 
 * <p>
 * CLS_LOAN_EVENT Surface 实现类
 * </p>
 * @version 1.0 2019-07-10 修改内容:初版
 */
@Service
public class EventSurfaceImpl implements EventSurface {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	
	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.own.surface.EventSurface#queryEventList(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryEventList(FetchRequest request) throws Exception {
		QClsLoanEvent qClsLoanEvent = QClsLoanEvent.clsLoanEvent;
		QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;
		//如果查询条件为空  默认数据列表为空
		if(KC.string.isBlank(request.getParameter(ClsLoanEvent.P_BILL_NO))&&
				KC.string.isBlank(request.getParameter(ClsLoanEvent.P_LOAN_EVENT_TYPE))&&
				KC.string.isBlank(request.getParameter(ClsLoanEvent.P_SETUP_TIME))&&
				KC.string.isBlank(request.getParameter(ClsLoanEvent.P_OPT_USER_NAME))){
			return new FetchResponse<>();
		}
		BooleanBuilder bb = new BooleanBuilder();
        bb.and(qClsContract.custId.eq(qClsLoanEvent.custId));
		JPAQuery<?> query = new JPAQueryFactory(em).select(qClsLoanEvent,qClsContract)
				.from(qClsLoanEvent,qClsContract).where(bb)
				.orderBy(qClsLoanEvent.setupTime.desc());
		if (KC.string.isNotEmpty(request.getParameter(ClsLoanEvent.P_BILL_NO))) {
			String billNo = URLDecoder.decode(request.getParameter(ClsLoanEvent.P_BILL_NO),"UTF-8");
			query.where(qClsLoanEvent.billNo.eq(billNo));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsLoanEvent.P_LOAN_EVENT_TYPE))) {
			String loanEventType = URLDecoder.decode(request.getParameter(ClsLoanEvent.P_LOAN_EVENT_TYPE),"UTF-8");
			query.where(qClsLoanEvent.loanEventType.eq(loanEventType));		
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsLoanEvent.P_SETUP_TIME))) {
			//Date setupTime = new Date(Long.valueOf(request.getParameter(ClsLoanEvent.P_SETUP_TIME)));		
			//query.where(qClsLoanEvent.setupTime.eq(setupTime));
			 Calendar calendar = Calendar.getInstance();
	            String startStr = request.getParameter(ClsLoanEvent.P_SETUP_TIME);
	            Date startDate = KC.date.parse(startStr, "yyyy-MM-dd");
	            calendar.setTime(KC.date.parse(startStr, "yyyy-MM-dd"));
	            calendar.add(Calendar.DATE, 1);
	            Date endDate = calendar.getTime();
	            if (endDate.after(startDate)) {
	            	query.where(qClsLoanEvent.setupTime.goe(startDate).and(qClsLoanEvent.setupTime.lt(endDate)));
	            } else {
	                throw new ProcessException("起始日期不能大于结束日期！");
	            }
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsLoanEvent.P_OPT_USER_NAME))) {
			String optUserName = URLDecoder.decode(request.getParameter(ClsLoanEvent.P_OPT_USER_NAME),"UTF-8");
			query.where(qClsLoanEvent.optUserName.like("%" + optUserName + "%"));
		}
		return new JPAQueryFetchResponseBuilder(request, query)
				.addFieldMapping(qClsLoanEvent)
				.build();
	}
	
}
