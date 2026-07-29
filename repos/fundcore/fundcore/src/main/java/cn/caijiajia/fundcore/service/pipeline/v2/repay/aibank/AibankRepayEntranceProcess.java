package cn.caijiajia.fundcore.service.pipeline.v2.repay.aibank;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * 百信还款入口process
 *
 * @Author wangjingyuan
 * @Date 2019-06-05 10:23
 * @Version 1.0
 **/
@Slf4j
@Service
public class AibankRepayEntranceProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;

    @Autowired
    private ObtainCardService obtainCardService;

    /**
     * 百信还款入口
     *
     * @param processContext
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        RepayReq req = repayTransBo.getRepayReq();
        List<Integer> stageNoList = repayTransBo.getStageNoList();
        stageNoList.sort(Comparator.comparing(Integer::intValue));

        //解决线上流水号重复问题,增加一次序列号获取
        String repayNo;
        TransLog repetition;

        do {
            repayNo = sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY);
            repetition = this.transLogService.queryTransLogBySerialNo(repayNo);

        } while (null != repetition && StringUtils.isNotBlank(repetition.getStageOrderNo()));


        // 拼接transLog表的还款bizSerial
        String bizSerial = repayTransBo.getOrderNo() + stageNoList.get(stageNoList.size() - 1) + "-" + stageNoList.get(stageNoList.size() - 1);
        if (StringUtils.isNotBlank(repayNo)) {
            TransLog uploadLog = new TransLog();
            uploadLog.setSerialNo(repayNo);
            transLogService.updateTransLogByBizSerial(uploadLog, bizSerial);
        }

        // 构建repayTransBo
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(req.getStagePlans().get(0).getStageOrderNo());
        repayTransBo.setRepayApplyNo(repayNo);
        repayTransBo.setLoanNo(stageOrder.getLoanReceiptNo());
        repayTransBo.setOrderNo(stageOrder.getStageOrderNo());
        repayTransBo.setUid(stageOrder.getUid());

        CardVo cardVo = Optional.ofNullable(stageOrder.getLendCardNo())
                .map(cardNo -> obtainCardService.getCardInfo(stageOrder.getLendCardNo()))
                .orElse(null);

        JSONObject dataJson = Optional.ofNullable(repayTransBo.getDataJson()).orElseGet(JSONObject::new);
        // 取放款卡作为还款银行卡信息
        dataJson.put("repayCardInfo", cardVo);
        repayTransBo.setDataJson(dataJson);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
