package cn.caijiajia.fundcore.service.standard.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.config.FileTransferConfig;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.FileTransferConfigs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

import static cn.caijiajia.fundcore.util.DateStyle.*;

/**
 * 文件操作入口
 *
 * @author liuchenglong
 * @date 2022/07/21/16:45
 */
@Service
public class FundStandardFileOperateEntranceProcess extends AbstractStandardBizFlowProcess<FileTransferBo> {

    @Autowired
    private Configs configs;
    @Autowired
    protected FileTransferConfigs fileTransferConfigs;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<FileTransferBo> context, FileTransferBo fileTransferBo) {
        String bank = fileTransferBo.getBank();
        String fgTypeName = fileTransferBo.getFileGenType().name().toLowerCase();
        String bankFgType = StringUtils.join(bank, ".", fgTypeName);

        FileTransferConfig.GenAndTransferConfig genAndTransferConfig = getGenAndTransferConfig(bankFgType, fgTypeName);
        if (StringUtils.isNotBlank(genAndTransferConfig.getTransfer())) {
            // 需要文件转移
            // 将生成文件名，添加至需要合并的子文件列表中
            fileTransferBo.setSubFileNames(Collections.singletonList(fileTransferBo.getGeneratedFilename()));
            // 设置传输节点信息
            setFileTransferNode(fileTransferBo);
            context.addFact(DecisionInputConstant.FACT_CHECK_FILE_NEED_MERGE_TRANSFER, YesNoEnum.YES);
        } else {
            context.addFact(DecisionInputConstant.FACT_CHECK_FILE_NEED_MERGE_TRANSFER, YesNoEnum.NO);
        }
        return createSuccessProcessResult();
    }

    /**
     * 先找个性化配置，找不到取默认通用配置
     *
     * @param bankFgType bank.文件类型小写
     * @param fgTypeName 文件类型小写
     * @return 文件生成流和传输流配置
     */
    private FileTransferConfig.GenAndTransferConfig getGenAndTransferConfig(String bankFgType, String fgTypeName) {
        FileTransferConfig.GenAndTransferConfig genAndTransferConfig = fileTransferConfigs.getGenAndTransferConfig().get(bankFgType);
        if (genAndTransferConfig == null || StringUtils.isBlank(genAndTransferConfig.getGen())) {
            // 通用流程
            genAndTransferConfig = fileTransferConfigs.getGenAndTransferConfig().get(fgTypeName);
        }
        return genAndTransferConfig;
    }

    private void setFileTransferNode(FileTransferBo fileTransferBo) {
        String interfaceId = ("u." + fileTransferBo.getBank() + "." + fileTransferBo.getFileGenType()).toLowerCase();
        Date executeDate = fileTransferBo.getExecDate();
        Map<String, Object> ext = Maps.newHashMap();
        ext.put("id", fileTransferBo.getBank());
        ext.put("execDate", DateUtils.dateToString(executeDate, YYYYMMDD));
        ext.put("execMonth", DateUtils.dateToString(executeDate, YYYYMM));
        ext.put("execDatePlusOne", DateUtils.dateToString(DateUtils.addDay(executeDate, 1), YYYYMMDD));
        ext.put("zjrcFileName", DateUtils.dateToString(executeDate, YYYY_MM_DD));
        if (StringUtils.isNotBlank(fileTransferBo.getAssetId())) {
            ext.put("projNo", configs.getFundAssetId().get(fileTransferBo.getAssetId()));
        }
        FileTransferNode node = FileTransferNode.builder()
                .bizSerial(UUID.randomUUID().toString().replaceAll("-", ""))
                .fileName(fileTransferBo.getAfterMergedFilename())
                .interfaceId(interfaceId)
                .ext(ext)
                .build();
        fileTransferBo.setFirst(node);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
