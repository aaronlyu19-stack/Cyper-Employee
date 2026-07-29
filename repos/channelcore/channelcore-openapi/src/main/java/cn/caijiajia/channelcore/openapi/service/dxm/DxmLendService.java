package cn.caijiajia.channelcore.openapi.service.dxm;

import cn.caijiajia.channelcore.constants.SystemConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 度小满借款服务
 * @author wuxiaoxing
 * @date 2024/5/17 13:55
 */
@Service
public class DxmLendService {

    @Autowired
    private DxmdLendResultServiceImpl dxmdLendResultService;



    /**
     * 还款结果通知
     * @param serial 借款流水
     */
    public void lendResultNotify(String serial){
        //还款结果通知
        dxmdLendResultService.lendAuditResultNotify(serial, SystemConstant.DXM_ROUTENAME);
    }

}
