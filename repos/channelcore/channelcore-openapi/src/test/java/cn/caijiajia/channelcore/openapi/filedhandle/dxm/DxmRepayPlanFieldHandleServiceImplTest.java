package cn.caijiajia.channelcore.openapi.filedhandle.dxm;

import cn.caijiajia.channelcore.config.service.handle.item.RepayPlanFieldHandleVo;
import cn.sunline.cls.param.enums.TermStatus;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @author wuxiaoxing
 * @date 2024/3/13 10:20
 */
@RunWith(PowerMockRunner.class)
public class DxmRepayPlanFieldHandleServiceImplTest {

    @InjectMocks
    private DxmRepayPlanFieldHandleServiceImpl dxmRepayPlanFieldHandleServiceImpl;

    @Test
    public void convertPlanStatus() {
        RepayPlanFieldHandleVo repayPlanFieldHandleVo = new RepayPlanFieldHandleVo();
        repayPlanFieldHandleVo.setStatus(TermStatus.U.name());
        repayPlanFieldHandleVo.setExceedStatus("M1");
        dxmRepayPlanFieldHandleServiceImpl.convertPlanStatus(repayPlanFieldHandleVo);

        repayPlanFieldHandleVo.setStatus(TermStatus.S.name());
        repayPlanFieldHandleVo.setExceedStatus("M0");
        dxmRepayPlanFieldHandleServiceImpl.convertPlanStatus(repayPlanFieldHandleVo);
    }
}