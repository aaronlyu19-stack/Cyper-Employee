package cn.caijiajia.accountingoperation.bizflow.offlinerepay;

import cn.caijiajia.accountingoperation.base.BaseUnitTest;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveBuilderService;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.bizflow.accountadjust.AccountAdjustApplyProcess;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcessExample;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Ignore
public class AccountAdjustApplyProcessTest extends BaseUnitTest {
  @Autowired
  private AccountAdjustApplyProcess accountAdjustApplyProcess;
  @Autowired
  private OfflineRepayResultProcess offlineRepayResultProcess;
  @Autowired
  private OfflineRepayReserveProcessMapper processMapper;
  @Autowired
  private OfflineRepayReserveBuilderService builderService;


  private OfflineRepayReserveContext buildContext(){
    OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
    example.createCriteria().andReserveNoEqualTo("HKYY2023091200006");
    List<OfflineRepayReserveProcess> data = processMapper.selectByExample(example);
    OfflineRepayReserveProcess process =data.get(0);
    OfflineRepayReserveContext context = builderService.build(process, false);
    return context;
  }
  @Test
  public void testApply(){
    OfflineRepayReserveContext context = buildContext();
    accountAdjustApplyProcess.process(null,context);

  }

}
