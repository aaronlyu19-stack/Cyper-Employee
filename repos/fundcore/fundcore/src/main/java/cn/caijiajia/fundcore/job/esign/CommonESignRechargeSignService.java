package cn.caijiajia.fundcore.job.esign;

import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.config.FileTransferConfig;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.support.BfFlowParam;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class CommonESignRechargeSignService {
    @Autowired
    protected BizFlowFactory bizFlowFactory;
    @Autowired
    protected BfTaskThreadFactory threadFactory;
    @Autowired
    protected SequenceUtil sequenceUtil;
    @Autowired
    protected CommonConfigs commonConfigs;

    protected static final ThreadLocal<String> DATE_STR = new ThreadLocal<>();

    public void genAndTransfer(Date execDt, String bank, FileGenTypeEnum fgType) {
        if (execDt == null){
            execDt = DateTime.now().plusDays(-1).toDate();
        }
        log.info("genAndTransfer请求参数:{},{},{}", execDt, bank, fgType);
        try {
            String dateStr = DateUtils.dateToString(execDt, DateStyle.YYYYMMDD);
            DATE_STR.set(dateStr);

            // 创建文件生成及上传的决策流
            BfFlowParam param = createGenFlowParam(bank, fgType, execDt);

            bizFlowFactory.runBizFlow(bank, param.getBsKey(), param.getBizSerial(), param.getFacts(), param.getBo());

        } finally {
            DATE_STR.remove();
        }
    }

    public void genAndTransferByOrderList(List<String> orderList, String bank, FileGenTypeEnum fgType) {
        if (CollectionUtils.isEmpty(orderList)){
            log.info("CommonESignRechargeSignService.genAndTransferByOrderList--{}订单号为空",new Object[]{bank});
            return;
        }
        String bsKey = commonConfigs.getContractRechargeBsKey().get(bank);
        if(StringUtils.isBlank(bsKey)){
            bsKey=commonConfigs.getContractRechargeBsKey().get("default");
        }
        String seqNo = sequenceUtil.getSequenceValue();
        String subBizSerial = String.format("FG_%s_%s_%s", bank, fgType, seqNo);
        FileTransferBo fileTransferBo = FileTransferBo.builder().bank(bank).orderList(orderList).build();
        // 创建文件生成及上传的决策流
        bizFlowFactory.runBizFlow(bank, bsKey, subBizSerial, Maps.newHashMap(),fileTransferBo);
    }
    /**
     * 创建生成文件流参数
     *
     * @param bank
     * @param fgType
     * @return
     */
    protected BfFlowParam createGenFlowParam(String bank, FileGenTypeEnum fgType, Date execDate) {
        String dateStr = DATE_STR.get();
        //"FundCoard_contract_recharge";
        String bsKey = commonConfigs.getContractRechargeBsKey().get(bank);
        if(StringUtils.isBlank(bsKey)){
            bsKey=commonConfigs.getContractRechargeBsKey().get("default");
        }
        String seqNo = sequenceUtil.getSequenceValue();
        String subBizSerial = String.format("FG_%s_%s_%s_%s", bank, fgType,dateStr, seqNo);
        FileTransferBo fileTransferBo = FileTransferBo.builder().bank(bank).execDate(execDate).build();
        return BfFlowParam.builder().bsKey(bsKey)
                .bizSerial(subBizSerial)
                .facts(Maps.newHashMap())
                .bo(fileTransferBo).build();
    }

}
