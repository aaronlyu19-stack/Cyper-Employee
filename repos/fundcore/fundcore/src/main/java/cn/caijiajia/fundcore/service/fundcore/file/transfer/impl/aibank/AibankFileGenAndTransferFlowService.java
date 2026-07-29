package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.aibank;

import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.support.BfFlowParam;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 百信协议回灌
 * 
 * @author GengZhuozhuo
 * @date 2019-07-29
 */
@Slf4j
@Service
public class AibankFileGenAndTransferFlowService extends FileGenAndTransferFlowService {

    /**
     * 创建生成文件流参数
     *
     * @param bank
     * @param fgType
     * @return
     */
    @Override
    protected BfFlowParam createGenFlowParam(String bank, FileGenTypeEnum fgType, Date execDate) {
        String fgTypeName = fgType.name().toLowerCase();
        String dateStr = DATE_STR.get();
        /**
         * 文件生成决策流
         */
        log.info("文件配置内容:{},生成类型:{}", JSONObject.toJSONString(fileTransferConfigs.getGenAndTransferConfig()),
                fgTypeName);

        String seqNo = sequenceUtil.getSequenceValue();
        String subBizSerial = String.format("FG_%s_%s_%s_%s", bank, fgType, dateStr, seqNo);
        String fileName = new StringBuilder().append(bank).append("/").append(fgType.getDesc()).append("/")
                .append(subBizSerial).append(".txt").toString().toLowerCase();
        FileTransferBo fileTransferBo = FileTransferBo.builder()
                .fileName(fileName).contentType("txt").bank(bank)
                .fileGenType(fgType).execDate(execDate).build();
        return BfFlowParam.builder().bsKey("fundcore_aibank_contract_recharge")
                .bizSerial(subBizSerial)
                .facts(Maps.newHashMap())
                .bo(fileTransferBo).build();
    }

    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        return null;
    }
}
