package cn.sunline.cls.base.facility.monitor;

import cn.sunline.cls.infrastructure.server.repos.RClsLoanTermErrorRecord;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanTermErrorRecord;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanTermErrorRecord;
import cn.sunline.cls.param.constants.ShuHeCommonConstans;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.TermStatus;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.hibernate.event.spi.PreInsertEvent;
import org.hibernate.event.spi.PreInsertEventListener;
import org.hibernate.event.spi.PreUpdateEvent;
import org.hibernate.event.spi.PreUpdateEventListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClsPreUpdateEventListener implements PreInsertEventListener, PreUpdateEventListener {
  private Logger logger = LoggerFactory.getLogger(getClass());
  private static final List<TermStatus> END_STATUS = Arrays.stream(TermStatus.values()).filter(it -> it.isEnd()).collect(Collectors.toList());
  @Autowired
  private MonitorAppConf monitorAppConf;
  @Autowired
  private RClsLoanTermErrorRecord rClsLoanTermErrorRecord;


  @Override
  public boolean onPreInsert(PreInsertEvent preInsertEvent) {
    monitorClsTerm(preInsertEvent.getEntity());
    return false;
  }

  @Override
  public boolean onPreUpdate(PreUpdateEvent preUpdateEvent) {
    monitorClsTerm(preUpdateEvent.getEntity());
    return false;
  }

  private void monitorClsTerm(Object entity) {
    try {
      if (entity instanceof ClsTerm) {
        validateClsTerm((ClsTerm) entity);
      }
    } catch (Exception ex) {
      logger.warn("Monitor cls term error", ex);
    }
  }

  private void validateClsTerm(ClsTerm ct) {
    if (toL(ct.getSchdTotalPrin()) != toL(ct.getUnpaidPrin()) + toL(ct.getPaidPrin()) + toL(ct.getRefundPrin()) - toL(ct.getReturnDepositBal())) {
      saveErrorData(ct, MonitorErrType.BAL_NONE_EQ);
      return;
    }
    if (toL(ct.getSchdTotalInt()) != toL(ct.getUnpaidInt()) + toL(ct.getPaidInt()) + toL(ct.getRefundInt())) {
      saveErrorData(ct, MonitorErrType.BAL_NONE_EQ);
      return;
    }
    if (toL(ct.getSchdTotalGuarFee()) != toL(ct.getUnpaidGuarFee()) + toL(ct.getPaidGuaranteeFee()) + toL(ct.getRefundGuarFee())) {
      saveErrorData(ct, MonitorErrType.BAL_NONE_EQ);
      return;
    }
    if (toL(ct.getSchdTotalPen()) != toL(ct.getUnpaidPen()) + toL(ct.getPaidPen())) {
      saveErrorData(ct, MonitorErrType.BAL_NONE_EQ);
      return;
    }
    if (toL(ct.getSchdTotalLateFee()) != toL(ct.getUnpaidLateFee()) + toL(ct.getPaidLateFee())) {
      saveErrorData(ct, MonitorErrType.BAL_NONE_EQ);
      return;
    }

    if (toL(ct.getUnpaidPrin()) + toL(ct.getUnpaidInt()) + toL(ct.getUnpaidGuarFee()) + toL(ct.getUnpaidPen())
        + toL(ct.getUnpaidLateFee()) + toL(ct.getUnpaidPreFee()) == 0
        && !END_STATUS.contains(ct.getTermStatus())) {
      saveErrorData(ct, MonitorErrType.STATUS_NOT_MATCH_UNPAID);
      return;
    }

  }

  private void saveErrorData(ClsTerm ct, MonitorErrType errType) {
    ClsLoanTermErrorRecord record = new ClsLoanTermErrorRecord();
    record.setBillNo(ct.getBillNo());
    record.setTermId(ct.getTermId());
    record.setErrorType(errType.name());
    record.setHandleStaus(MonitorErrStatus.INIT.name());
    record.setCreatedAt(new Date());
    record.setUpdatedAt(new Date());
    record.setUpdatedBy("SYS_AUTO");
    record.setCreatedBy("SYS_AUTO");
    rClsLoanTermErrorRecord.save(record);

  }

  private long toL(BigDecimal val) {
    if (val == null) {
      return 0;
    }
    return val.longValue();
  }


}
