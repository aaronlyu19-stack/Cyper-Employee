package cn.caijiajia.accountingoperation.bizflow.offlinerepay;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveBuilderService;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcessExample;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Ignore
public class OfflineRepayApplyProcessTest extends BaseTest {
  @Autowired
  private OfflineRepayApplyProcess offlineRepayApplyProcess;
  @Autowired
  private OfflineRepayDockingProcess dockingProcess;
  @Autowired
  private OfflineRepayResultProcess offlineRepayResultProcess;
  @Autowired
  private OfflineRepayReserveProcessMapper processMapper;
  @Autowired
  private OfflineRepayReserveBuilderService builderService;

  private OfflineRepayReserveContext buildContext(){
    ParameterThreadLocal.setUid(YYZ);
    ParameterThreadLocal.setEnterprise(Constants.SHUHE);
    OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
    example.createCriteria().andReserveNoEqualTo("HKYY2021071400016");
    List<OfflineRepayReserveProcess> data = processMapper.selectByExample(example);
    OfflineRepayReserveProcess process =data.get(0);
    OfflineRepayReserveContext context = builderService.build(process, false);
    return context;
  }
  @Test
  public void testApply(){
    OfflineRepayReserveContext context = buildContext();
    offlineRepayApplyProcess.process(null,context);

  }

  @Test
  public void testDocking(){
    OfflineRepayReserveContext context = buildContext();
    dockingProcess.process(null,context);
  }

  @Test
  public void testApplyResult(){
    OfflineRepayReserveContext context = buildContext();
    offlineRepayResultProcess.process(null,context);
  }


}
