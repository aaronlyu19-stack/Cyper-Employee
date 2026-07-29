package cn.caijiajia.fundcore.service.fundcore.file.filegwcallback.zyxjbank;

import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.filegw.common.resp.RespCode;
import cn.caijiajia.fundcore.configuration.FileTransferConfigs;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FoundConfigGwCallBackService;
import cn.caijiajia.fundcore.support.BfFlowParam;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class ZyxjbankFileGwCallBackService extends FoundConfigGwCallBackService {

    private static final String D_CONTRACT_FILE = "d.zyxjbank.contract.01";

    @Autowired
    private BizFlowFactory bizFlowFactory;
    private static final ThreadLocal<String> DATE_STR = new ThreadLocal<>();
    @Autowired
    private FileTransferConfigs fileTransferConfigs;
    @Autowired
    private SequenceUtil sequenceUtil;

    @Override
    public RespCode service(FileGwNotifyReq fileGwNotifyReq) {
        log.info("zyxjbank文件网关回灌处理：{}", fileGwNotifyReq.getInterfaceId());

        try {
            DbKeyThreadlocalStore.setBankThreadLocal(getBank());
            String interfaceId = fileGwNotifyReq.getInterfaceId();
            switch (interfaceId) {
                case D_CONTRACT_FILE:
                    handleContractFile(fileGwNotifyReq);
                    break;
                default:
            }
        } catch (Exception e) {
            log.warn("中原分润文件解析失败", e);
            return RespCode.EXCEPT;
        }
        return RespCode.SUCCESS;
    }

    private void handleContractFile(FileGwNotifyReq fileGwNotifyReq) {
        genAndTransfer(getBank(), FileGenTypeEnum.CALLBACKCONTRACTRECHARGE, fileGwNotifyReq);
    }

    public void genAndTransfer(String bank, FileGenTypeEnum fgType, FileGwNotifyReq fileGwNotifyReq) {
        try {
            Date execDt = new Date();
            String dateStr = DateUtils.dateToString(execDt, DateStyle.YYYYMMDD);
            DATE_STR.set(dateStr);
            Map<String, Object> extField = fileGwNotifyReq.getExtField();
            if (extField != null) {
                extField.put("bank", getBank());
            } else {
                extField = new HashMap<>();
                extField.put("bank", getBank());
                fileGwNotifyReq.setExtField(extField);
            }
            // 创建文件生成决策流
            BfFlowParam param = createGenFlowParam(bank, fgType, fileGwNotifyReq);
            // 批量插入事务流（同事务）
            bizFlowFactory.runBizFlow(bank, param.getBsKey(), param.getBizSerial(), param.getFacts(), param.getBo());
        } finally {
            DATE_STR.remove();
        }
    }

    /**
     * 创建生成文件流参数
     *
     * @param bank
     * @param fgType
     * @return
     */
    private BfFlowParam createGenFlowParam(String bank, FileGenTypeEnum fgType, FileGwNotifyReq fileGwNotifyReq) {
        String fgTypeName = fgType.name().toLowerCase();
        /**
         * 文件生成决策流
         */
        log.info("文件配置内容:{},生成类型:{}", JSONObject.toJSONString(fileTransferConfigs.getGenAndTransferConfig()),
                fgTypeName);
        String bsKey = fileTransferConfigs.getGenAndTransferConfig().get(fgTypeName).getGen();
        String seqNo = sequenceUtil.getSequenceValue();
        String subBizSerial = String.format("FG_%s_%s", fgType, seqNo);
        log.info("文件配置内容subBizSerial:{}", subBizSerial);
        return BfFlowParam.builder().bsKey(bsKey)
                .bizSerial(subBizSerial)
                .facts(Maps.newHashMap())
                .bo(fileGwNotifyReq).build();
    }

    @Override
    protected String getBank() {
        return BankEnum.ZYXJBANK.name();
    }
}
