package cn.caijiajia.fundcore.service.pipeline.v2.wipeout;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.trans.IDarkCheckTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 抹账黑暗期
 *
 * @Author wangjingyuan
 * @Date 2019-09-23 11:22
 * @Version 1.0
 **/
@Slf4j
public class WipeOutDarknessProcess extends AutoNameProcess<IDarkCheckTransBo> {

    @Autowired
    private CommonService commonService;

    @Override
    protected ProcessResult doProcess(ProcessContext<IDarkCheckTransBo> context, IDarkCheckTransBo transBo) {

        String bank = transBo.getBank();
        if (commonService.isDarkness(bank, BizSupportEnum.WIPEOUT.name())) {
            return createPausedProcessResult(bank + "资方黑暗期，暂停业务");
        }
        return createSuccessProcessResult();
    }
}
