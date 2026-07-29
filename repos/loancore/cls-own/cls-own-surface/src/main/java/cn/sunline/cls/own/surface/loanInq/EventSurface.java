package cn.sunline.cls.own.surface.loanInq;

import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.core.BooleanBuilder;

import cn.sunline.cls.infrastructure.server.repos.RClsLoanEvent;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanEvent;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanEvent;
import cn.sunline.cls.own.surface.api.loanInq.lEventSurface;
import cn.sunline.cls.own.surface.api.loanInq.protocol.EventReq;
import cn.sunline.cls.own.surface.api.loanInq.protocol.EventResp;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.dbs.BaseQueryUtils;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;
import cn.sunline.dbs.querydsl.abs.IResultMapper;

/**
 * <p>事件查询实现</p>
 *
 * @version 1.0 2017年3月6日 Zcoup 修改内容:初版
 */
@Service
@Transactional
public class EventSurface implements lEventSurface {

	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private RClsLoanEvent rClsLoanEvent;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	QClsLoanEvent qClsLoanEvent = QClsLoanEvent.clsLoanEvent;

	/* (non-Javadoc)
	 * @see cn.sunline.cls.own.surface.api.loanInq.lEventSurface#queryClsEventTermBylist(cn.sunline.cls.own.surface.api.loanInq.protocol.EventReq, cn.sunline.base.support.page.PageInfo)
	 */
	@Override
	public PageInfo<EventResp> queryEventPaging(EventReq queryParam, PageInfo<EventResp> pageInfo) throws ParseException {
		logger.debug("获取查询事件列表数据开始执行。。。");

		BooleanBuilder bb = new BooleanBuilder();
		bb.and(qClsLoanEvent.isNotNull());

		// 查询参数
		if (StringUtils.isNotBlank(queryParam.getBillNo()))
			bb.and(qClsLoanEvent.billNo.eq(queryParam.getBillNo().trim()));
		if (StringUtils.isNotBlank(queryParam.getOptUserName()))
			bb.and(qClsLoanEvent.optUserName.likeIgnoreCase(BaseQueryUtils.like(queryParam.getOptUserName().trim())));
		if (StringUtils.isNotBlank(queryParam.getLoanEventType()))
			bb.and(qClsLoanEvent.loanEventType.like(BaseQueryUtils.like(queryParam.getLoanEventType())));
		if (StringUtils.isNotBlank(queryParam.getSetupTime())) {
			Calendar calendar = Calendar.getInstance();
			String[] dates = queryParam.getSetupTime().trim().split("~");
			String startStr = dates[0].trim();
			String endStrZero = dates[1].trim();
			Date startDate = KC.date.parse(startStr, "yyyy-MM-dd");
			calendar.setTime(KC.date.parse(endStrZero, "yyyy-MM-dd"));
			calendar.add(Calendar.DATE, 1);
			Date endDate = calendar.getTime();
			if (endDate.after(startDate)) {
				bb.and(qClsLoanEvent.setupTime.goe(startDate).and(qClsLoanEvent.setupTime.lt(endDate)));
			} else {
				throw new ProcessException("起始日期不能大于结束日期！");
			}
		}

		PageInfo<EventResp> resultPageInfo = QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsLoanEvent).where(bb).order(qClsLoanEvent.createdAt.asc())
				.fetchPage(pageInfo, new IResultMapper<ClsLoanEvent, EventResp>() {

					@Override
					public EventResp mapper(ClsLoanEvent resource) {
						EventResp er = new EventResp();
						er.setClsLoanEvent(resource);
						return er;
					}

				});
		return resultPageInfo;
	}

	@Override
	public ClsLoanEvent getClsLoanEvent(Long id) {
		return rClsLoanEvent.findOne(qClsLoanEvent.id.eq(id)).orElse(null);
	}
}
