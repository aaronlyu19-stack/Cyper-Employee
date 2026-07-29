package cn.caijiajia.fundcore.service.pipeline.v2.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.trans.IFundStatusBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.OrderStatusExEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 资方状态变动Process
 *
 * @Author wangjingyuan
 * @Date 2019-09-20 17:18
 * @Version 1.0
 **/
@Slf4j
public class LendFundStatusProcess extends AutoNameProcess<IFundStatusBo> {

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    protected ProcessResult doProcess(ProcessContext<IFundStatusBo> context, IFundStatusBo transBo) {
        try {
            String orderNo = transBo.getStageOrderNo();
            OrderStatusExEnum fundStatus = transBo.getFundStatus();
            StageOrder stageOrderForUpd = new StageOrder();
            if (transBo instanceof LendTransBo && ((LendTransBo) transBo).getLendProcess() != null) {
                stageOrderForUpd.setLoanReceiptNo(((LendTransBo) transBo).getLendProcess().getLoanNo());
                stageOrderForUpd.setTransSerial(((LendTransBo) transBo).getLendProcess().getApplyNo());
            }
            stageOrderForUpd.setFundStatus(fundStatus.name());
            if (transBo.getBizDate() != null) {
                stageOrderForUpd.setBizDate(transBo.getBizDate());
            }
            stageOrderService.uploadStageOrderByStageOrderNo(stageOrderForUpd, orderNo);
            return next();
        } catch (Exception e) {
            String errMsg = new StringBuilder().append(DbKeyThreadlocalStore.getBankThreadLocal())
                    .append("更新订单的资方状态失败")
                    .toString();
            log.warn(errMsg, e);
            return pause(errMsg);
        }
    }
}
