package cn.caijiajia.channelcore.components.service.repay;


import cn.caijiajia.channelcore.components.domain.common.RepayOrderInfoBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayResultBo;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.repository.entity.RepayOrder;
import cn.caijiajia.channelcore.repository.settlerule.RepayOrderRepo;
import cn.caijiajia.channelcore.utils.Checker;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


/**
 * 还款动作-数据库操作相关服务
 */
@Service
public class RepayDbService {

    @Autowired
    private RepayOrderRepo repayOrderRepo;

    @Autowired
    private RepayApplyBoConvert repayApplyBoConvert;

    /**
     * 根据业务流水号查询交易记录
     *
     * @param channel
     * @param serial
     * @return
     */
    public List<RepayOrder> listByChannelSerial(String channel, String serial) {
        return repayOrderRepo.listByChannelSerial(channel, serial);
    }

    /**
     * 还款提交申请
     *
     * @param repayApplyBo
     * @return
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public int repaySubmit(RepayApplyBo repayApplyBo) {

        List<RepayOrderInfoBo> repayOrderInfoBoList = repayApplyBo.getRepayOrderInfoBoList();
        List<RepayOrder> repayOrderList = repayApplyBoConvert.db2RepayOrderList(repayApplyBo, repayOrderInfoBoList);

        int saveResult = repayOrderRepo.saveAll(repayOrderList);

        Checker.checkTrueThrowSeverException(saveResult == repayOrderInfoBoList.size(), ChannelBusinessErrorEnum.REPAY_ORDER_DATA_SAVE_ERROR);
        return saveResult;
    }

    /**
     * 还款申请
     * 交易状态流转：CREATED --> PROCESSING
     *
     * @param repayApplyBo
     * @return
     */
    public int repayApply(RepayApplyBo repayApplyBo) {

        RepayOrder recordUpdate = new RepayOrder();
        recordUpdate.setStatus(RepayOrderStatusEnum.PROCESSING.name());

        String bizSerial = repayApplyBo.getBizSerial();
        String channel = repayApplyBo.getChannel();
        List<String> repayOrderNoList = repayApplyBo.listRepayOrderNo();

        return repayOrderRepo.updateByChannelOrderNoListSerial(bizSerial, repayOrderNoList, channel, RepayOrderStatusEnum.CREATED.name(), recordUpdate);
    }

    /**
     * 还款结果处理
     * 交易状态流转：PROCESSING --> REPAY_SUCCESS/REPAY_FAIL
     *
     * @param repayResultBo
     * @return
     */
    public int repayResult(RepayResultBo repayResultBo) {
        RepayOrderStatusEnum repayOrderStatusEnum = repayResultBo.getRepayOrderStatusEnum();
        if (!RepayOrderStatusEnum.isFinalStatus(repayOrderStatusEnum)) {
            return 0;
        }

        RepayOrder recordUpdate = new RepayOrder();
        recordUpdate.setStatus(repayOrderStatusEnum.name());
        recordUpdate.setMessage(repayResultBo.getRepayErrorMessage());
        recordUpdate.setResultInfo(JSONObject.toJSONString(repayResultBo));

        String bizSerial = repayResultBo.getBizSerial();
        String channel = repayResultBo.getChannel();
        List<String> repayOrderNoList = repayResultBo.getRepayOrderNoList();

        return repayOrderRepo.updateByChannelOrderNoListSerial(bizSerial, repayOrderNoList, channel, RepayOrderStatusEnum.PROCESSING.name(), recordUpdate);
    }

    /**
     * 还款提交失败
     *
     * @param repayApplyBo
     * @return
     */
    public int repaySubmitFailed(RepayApplyBo repayApplyBo) {
        RepayOrder recordUpdate = new RepayOrder();
        recordUpdate.setStatus(RepayOrderStatusEnum.SUBMIT_FAIL.name());

        String bizSerial = repayApplyBo.getBizSerial();
        String channel = repayApplyBo.getChannel();
        List<String> repayOrderNoList = repayApplyBo.listRepayOrderNo();

        return repayOrderRepo.updateByChannelOrderNoListSerial(bizSerial, repayOrderNoList, channel, RepayOrderStatusEnum.CREATED.name(), recordUpdate);
    }

}
