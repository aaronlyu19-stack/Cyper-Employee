package cn.caijiajia.fundcore.service.fundcore.file.filegwcallback;

import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.filegw.common.resp.RespCode;
import cn.caijiajia.fundcore.configuration.FileTransferConfigs;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FoundConfigGwCallBackService;
import cn.caijiajia.fundcore.support.BfFlowParam;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Slf4j
@Service
public class ZyxjFileGwCallbackBizFlowService extends FoundConfigGwCallBackService {

    @Autowired
    private BfTaskThreadFactory threadFactory;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    private static final ThreadLocal<String> DATE_STR = new ThreadLocal<>();
    @Autowired
    private FileTransferConfigs fileTransferConfigs;
    @Autowired
    private SequenceUtil sequenceUtil;

    public void genAndTransfer(String bank, FileGenTypeEnum fgType, FileGwNotifyReq fileGwNotifyReq) {
        try {
            Date execDt = new Date();
            String dateStr = DateUtils.dateToString(execDt, DateStyle.YYYYMMDD);
            DATE_STR.set(dateStr);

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
        String dateStr = DATE_STR.get();
        /**
         * 文件生成决策流
         */
        log.info("文件配置内容:{},生成类型:{}", JSONObject.toJSONString(fileTransferConfigs.getGenAndTransferConfig()),
                fgTypeName);
        String bsKey = fileTransferConfigs.getGenAndTransferConfig().get(fgTypeName).getGen();
        String seqNo = sequenceUtil.getSequenceValue();
        String subBizSerial = String.format("FG_%s_%s_%s_%s", bank, fgType, dateStr, seqNo);
        return BfFlowParam.builder().bsKey(bsKey)
                .bizSerial(subBizSerial)
                .facts(Maps.newHashMap())
                .bo(fileGwNotifyReq).build();
    }

    @Override
    protected String getBank() {
        return BankEnum.ZYXJ.name();
    }

    @Override
    public RespCode service(FileGwNotifyReq fileGwNotifyReq) {
        log.info("文件网关回灌处理：{}",fileGwNotifyReq.getInterfaceId());
        if (fileGwNotifyReq.getInterfaceId().equals(configs.getFilegwInterfaceId())) {
            DbKeyThreadlocalStore.setBankThreadLocal(getBank());
            genAndTransfer(BankEnum.ZYXJ.name(), FileGenTypeEnum.CALLBACKCONTRACTRECHARGE, fileGwNotifyReq);
        }
        return RespCode.SUCCESS;
    }
}
