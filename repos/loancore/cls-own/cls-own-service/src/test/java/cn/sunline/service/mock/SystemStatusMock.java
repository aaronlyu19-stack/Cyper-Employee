package cn.sunline.service.mock;

import cn.sunline.common.service.SystemStatusService;
import cn.sunline.common.service.structure.SystemStatus;
import org.mockito.Mockito;
import org.springframework.stereotype.Component;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2021/12/10.
 */
@Component
public class SystemStatusMock {

    public void getSystemStatus(SystemStatusService systemStatusMock, SystemStatus systemStatus) {
        Mockito.when(systemStatusMock.getSystemStatus())
                .thenReturn(systemStatus);
    }
}
