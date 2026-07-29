package cn.sunline.cls.own.batch.ledgers;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import cn.caijiajia.standingbook.common.req.PushSelfStageOrderReq;
import cn.caijiajia.standingbook.common.req.SelfStageOrder;
import cn.caijiajia.standingbook.common.resp.Response;
import cn.caijiajia.standingbook.feignclient.StandingBookFeignClient;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanLog;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanLog;
import cn.sunline.cls.own.batch.ledger.PledgerBusiness;
import cn.sunline.cls.own.batch.ledger.RespCodeConstants;

@Component
public class WledgersBusiness implements ItemWriter<LedgersReqItem> {
	private final Logger logger = LoggerFactory.getLogger(PledgerBusiness.class);

	@Autowired
	private StandingBookFeignClient standingBookFeignClient;

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private RClsLoanLog rClsLoanLog;

	@Value("${antic.flag:false} ")
	private Boolean anticEnable;

	@Override
	public void write(List<? extends LedgersReqItem> items) throws Exception {

		System.out.println("数据长度：" + items.size());
		List<SelfStageOrder> unList = new ArrayList<>();
		// 处理未调用台账数据
		for (LedgersReqItem list : items) {
			System.out.println(list.toString());
			List<SelfStageOrder> unSelfStageOrdersList = list.getUnSelfStageOrdersList();
			if (null != unSelfStageOrdersList) {
				unList.addAll(unSelfStageOrdersList);
			}
		}
		if (unList.size() > 0) {
			PushSelfStageOrderReq req = doRec(unList);
			logger.info("台账请求参数对象{}:", req);

			try {
				logger.debug("==========================台账请求报文{}：", req);
				Response resp = standingBookFeignClient.receiveOrderEvent(req);
				logger.debug("==========================台账返回报文{}：", req);
				for (LedgersReqItem list : items) {
					List<ClsLoanLog> unLedgerList = list.getUnLedgerList();
					for (ClsLoanLog unLedger : unLedgerList) {
						// 根据返回报文，更新台账记录表状态
						if (!anticEnable) {
							if (RespCodeConstants.isSuccess(resp.getCode())) {
								unLedger.setAdjustStatus("S");
								rClsLoanLog.save(unLedger);
							} else {
								unLedger.setAdjustStatus("F");
								rClsLoanLog.save(unLedger);
							}
						} else {
							unLedger.setAdjustStatus("S");
							rClsLoanLog.save(unLedger);
						}
					}
				}
			} catch (Exception e) {
				for (LedgersReqItem list : items) {
					List<ClsLoanLog> unLedgerList = list.getUnLedgerList();
					for (ClsLoanLog unLedger : unLedgerList) {
						// 根据返回报文，更新台账记录表状态
						unLedger.setAdjustStatus("F");
						rClsLoanLog.save(unLedger);
					}
				}
				logger.error("调用 台账接口请求失败,批量执行步骤将此类异常catch住，不抛出异常，日志打印异常原因，批量程序继续往下执行,e{}", e.getMessage());
			}
		}
		// 处理调用台账失败数据
		for (LedgersReqItem list : items) {
			List<FailLedgerItem> failLedgerItemList = list.getFailLedgerItemList();
			for (FailLedgerItem failLedgerItem : failLedgerItemList) {
				List<SelfStageOrder> failSelfStageOrdersList = failLedgerItem.getFailSelfStageOrdersList();
				ClsLoanLog failLoanLog = failLedgerItem.getFailLoanLog();
				if (failSelfStageOrdersList.size() > 0) {
					for (SelfStageOrder failOrder : failSelfStageOrdersList) {
						unList.add(failOrder);
						PushSelfStageOrderReq req1 = doRec(unList);
						logger.info("台账请求参数对象{}:", req1);
						try {
							logger.debug("==========================台账请求报文{}：", req1);
							Response resp = standingBookFeignClient.receiveOrderEvent(req1);
							logger.debug("==========================台账返回报文{}：", req1);
							// 根据返回报文，更新台账记录表状态
							if (!anticEnable) {
								if (RespCodeConstants.isSuccess(resp.getCode())) {
									failLoanLog.setAdjustStatus("S");
								} else {
									failLoanLog.setAdjustStatus("F");
								}
							} else {
								failLoanLog.setAdjustStatus("S");
							}

							rClsLoanLog.save(failLoanLog);
						} catch (Exception e) {
							failLoanLog.setAdjustStatus("F");
							rClsLoanLog.save(failLoanLog);
							logger.error("调用 台账接口请求失败,批量执行步骤将此类异常catch住，不抛出异常，日志打印异常原因，批量程序继续往下执行,e{}", e.getMessage());
						}

					}
				}
			}
		}
	}

	// 拼装台账请求报文
	public PushSelfStageOrderReq doRec(List<SelfStageOrder> selfStageOrders) {
		String requestSerial = UUID.randomUUID().toString();
		PushSelfStageOrderReq req = new PushSelfStageOrderReq();
		req.setRequestSerial(requestSerial);
		req.setSelfStageOrders(selfStageOrders);
		return req;
	}

}
