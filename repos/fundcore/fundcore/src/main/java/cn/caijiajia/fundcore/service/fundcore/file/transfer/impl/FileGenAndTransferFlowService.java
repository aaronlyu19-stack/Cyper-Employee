package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.config.FileTransferConfig;
import cn.caijiajia.fundcore.configuration.FileTransferConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.IFileGenAndTransferService;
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
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

/**
 * 文件生成和上传实现类-基于决策流
 *
 * @Author wangjingyuan
 * @Date 2019-06-11 17:44
 * @Version 1.0
 **/
@Slf4j
public abstract class FileGenAndTransferFlowService implements IFileGenAndTransferService {

    @Autowired
    protected FileTransferConfigs fileTransferConfigs;
    @Autowired
    protected BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    protected BizFlowFactory bizFlowFactory;
    @Autowired
    protected BfTaskThreadFactory threadFactory;

    protected static final ThreadLocal<String> DATE_STR = new ThreadLocal<>();

    /**
     * 创建文件生成和上传的流程
     *
     * @param execDt
     * @param bank
     * @param fgType
     */
    @Override
    public void genAndTransfer(Date execDt, String bank, FileGenTypeEnum fgType) {
        log.info("genAndTransfer请求参数:{},{},{}", execDt, bank, fgType);
        try {
            String dateStr = DateUtils.dateToString(execDt, DateStyle.YYYYMMDD);
            DATE_STR.set(dateStr);

            // 创建文件生成及上传的决策流
            BfFlowParam param = createGenFlowParam(bank, fgType, execDt);
            // 创建合并决策流
            BfFlowParam ftParam = createMergeFlowParam(bank, fgType, param);
            // 批量插入事务流（同事务）
            bizFlowFactory.createBizFlowBatch(Lists.newArrayList(param, ftParam));
            //去除bank多余的参数
            if (bank.contains(",")) {
                bank = bank.split(",")[0];
            }
            // 执行创建的决策流
            threadFactory.runTask(param.getBizSerial(), param.getBsKey(), bank);
            if (ftParam != null) {
                // 执行创建的决策流(如果无合并的情况则不执行)
                threadFactory.runTask(ftParam.getBizSerial(), ftParam.getBsKey(), bank);
            }
        } finally {
            DATE_STR.remove();
        }
    }

    @Autowired
    protected SequenceUtil sequenceUtil;

    /**
     * 创建生成文件流参数
     *
     * @param bank
     * @param fgType
     * @return
     */
    protected BfFlowParam createGenFlowParam(String bank, FileGenTypeEnum fgType, Date execDate) {
        String fgTypeName = fgType.name().toLowerCase();
        String dateStr = DATE_STR.get();
        /**
         * 文件生成决策流
         */
        log.info("文件配置内容:{},生成类型:{}", JSONObject.toJSONString(fileTransferConfigs.getGenAndTransferConfig()),
                fgTypeName);
        // 资方个性化流程
        String bankFgType = StringUtils.join(bank, ".", fgTypeName);
        FileTransferConfig.GenAndTransferConfig genAndTransferConfig = fileTransferConfigs.getGenAndTransferConfig().get(bankFgType);
        if (genAndTransferConfig == null
                || StringUtils.isBlank(genAndTransferConfig.getGen())) {
            // 通用流程
            genAndTransferConfig = fileTransferConfigs.getGenAndTransferConfig().get(fgTypeName);
        }

        String bsKey = genAndTransferConfig.getGen();

        String seqNo = sequenceUtil.getSequenceValue();

        String subBizSerial;
        String fileName;
        String assetId = "";
        if ((bank.startsWith(BankEnum.XZTRUSTV2.name())|| bank.startsWith(BankEnum.GMTRUST.name())) && !FileGenTypeEnum.CONTRACTRECHARGE.equals(fgType)) {
            String[] split = bank.split(",");
            bank = split[0];
            assetId = split[1];
            if(bank.startsWith(BankEnum.GMTRUST.name()) || bank.startsWith(BankEnum.XZTRUSTV2.name())) {
                seqNo= sequenceUtil.getSequenceValue6L();
            }
            subBizSerial = String.format("FG_%s_%s_%s_%s_%s", bank, assetId, fgType, dateStr, seqNo);
            fileName = new StringBuilder().append(bank).append("/").append(assetId).append("/").append(fgType.getDesc()).append("/")
                    .append(subBizSerial).append(".txt").toString().toLowerCase();
        } else if (bank.equals(BankEnum.ZYXFBANK.name())) {
            subBizSerial = String.format("FG_%s_%s_%s_%s", bank, fgType, dateStr, seqNo);
            String fileNamePrefix = String.format("FG_%s_%s_%s", bank, fgType, dateStr);
            fileName = new StringBuilder().append(bank).append("/").append(fgType.name()).append("/")
                    .append(fileNamePrefix).append(".txt").toString().toLowerCase();
        } else if(bank.equals(BankEnum.ZXBANK.name()) || bank.equals(BankEnum.ZXXWDBANK.name())){
            subBizSerial = String.format("%s_%s_%s", bank.toLowerCase(),fgType.name(), dateStr);
            fileName = new StringBuilder().append("Reconciliation_").append(bank).append("/").append(fgType.name()).append("/")
                    .append(dateStr).append("/").append(subBizSerial).append(".txt").toString().toLowerCase();
        } else {
            subBizSerial = String.format("FG_%s_%s_%s_%s", bank, fgType, dateStr, seqNo);
            fileName = new StringBuilder().append(bank).append("/").append(fgType.getDesc()).append("/")
                    .append(subBizSerial).append(".txt").toString().toLowerCase();
        }

        FileTransferBo fileTransferBo = FileTransferBo.builder()
                .fileName(fileName).contentType("txt").bank(bank).assetId(assetId)
                .fileGenType(fgType).execDate(execDate).build();
        return BfFlowParam.builder().bsKey(bsKey)
                .bizSerial(subBizSerial)
                .facts(Maps.newHashMap())
                .bo(fileTransferBo).build();
    }

    /**
     * 创建合并流参数
     *
     * @param bank
     * @param fgType
     * @return
     */
    private BfFlowParam createMergeFlowParam(String bank, FileGenTypeEnum fgType, BfFlowParam param) {
        String fgTypeName = fgType.name().toLowerCase();

        // 资方个性化流程
        String bankTransType = StringUtils.join(bank, ".", fgTypeName);
        FileTransferConfig.GenAndTransferConfig genAndTransferConfig = fileTransferConfigs.getGenAndTransferConfig().get(bankTransType);
        if (genAndTransferConfig == null
                || StringUtils.isBlank(genAndTransferConfig.getGen())) {
            // 通用流程
            genAndTransferConfig = fileTransferConfigs.getGenAndTransferConfig().get(fgTypeName);
        }
        if (StringUtils.isBlank(genAndTransferConfig.getTransfer())){
            if (BankEnum.LANHAIBANK.name().equals(bank)){
            }else {
                // 通用流程
                genAndTransferConfig = fileTransferConfigs.getGenAndTransferConfig().get(fgTypeName);
            }
        }
        // 文件传输决策流
        String ftBsKey = genAndTransferConfig.getTransfer();
        // 文件生成决策流
        String fgBsKey = genAndTransferConfig.getGen();
        if (Strings.isNullOrEmpty(ftBsKey)) {
            return null;
        }

        String dateStr = DATE_STR.get();
        // 封装文件传输流参数
        String seqNo = sequenceUtil.getSequenceValue();

        String bizSerial;
        String fileName;
        String assetId = "";
        if ((bank.startsWith(BankEnum.XZTRUSTV2.name()) || bank.startsWith(BankEnum.GMTRUST.name())) && !FileGenTypeEnum.CONTRACTRECHARGE.equals(fgType)) {
            String[] split = bank.split(",");
            bank = split[0];
            assetId = split[1];
            if(bank.startsWith(BankEnum.GMTRUST.name()) || bank.startsWith(BankEnum.XZTRUSTV2.name())){
                seqNo= sequenceUtil.getSequenceValue6L();
            }
            bizSerial = String.format("FT_%s_%s_%s_%s_%s", bank, assetId, fgType, dateStr, seqNo);
            fileName = new StringBuilder().append(bank).append("/").append(assetId).append("/").append(fgType.toString()).append("/")
                    .append(bizSerial).append(".txt").toString().toLowerCase();
        } else if (bank.equals(BankEnum.ZYXFBANK.name())) {
            bizSerial = String.format("FT_%s_%s_%s_%s", bank, fgType, dateStr, seqNo);
            String fileNamePrefix = String.format("FG_%s_%s_%s", bank, fgType, dateStr);
            fileName = new StringBuilder().append(bank).append("/").append(fgType.name()).append("/")
                    .append(fileNamePrefix).append(".txt").toString().toLowerCase();
        }else {
            bizSerial = String.format("FT_%s_%s_%s_%s", bank, fgType, dateStr, seqNo);
            fileName = new StringBuilder().append(bank).append("/").append(fgType.toString()).append("/")
                    .append(bizSerial).append(".txt").toString().toLowerCase();
        }
        List<String> fgBizSerials = Lists.newArrayList(param.getBizSerial());
        List<String> subFileNames = Lists.newArrayList(((FileTransferBo) param.getBo()).getFileName());
        // 此处决定了文件网关的interfaceId的值，规则为：u.资方名称.文件生成类型
        FileTransferBo bo = FileTransferBo.builder()
                .bank(bank).fgBsKey(fgBsKey).subFileNames(subFileNames).fileGenType(fgType).assetId(assetId)
                .fileName(fileName).fgBizSerials(fgBizSerials).contentType("txt").execDate(((FileTransferBo) param.getBo()).getExecDate()).build();
        return BfFlowParam.builder().bsKey(ftBsKey).bizSerial(bizSerial).facts(Maps.newHashMap()).bo(bo).build();
    }

    /**
     * 获取文件生成内容
     *
     * @param bank
     * @param execDt
     * @return
     */
    public abstract List<String> getGenInfos(String bank, Date execDt);

    /**
     * 获取文件生成内容
     *
     * @param bank
     * @param execDt
     * @return
     */
    public List<String> getGenInfosByAssetId(String bank, Date execDt, String assetId){
         return null;
     }

    /**
     * 分页查询文件生成内容
     *
     * @param bank
     * @param execDt
     * @param startPage
     * @param numPerPage
     * @return
     */
    public Tuple<Boolean, List<String>> getGenInfos(String bank, Date execDt, int startPage, int numPerPage) {
        throw new CjjClientException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG);
    }

    /**
     * 判断文件生成流程是否已全部完成
     *
     * @param bank
     * @param bsKey
     * @param bizSerials
     * @return
     */
    @Override
    public boolean isFileGenFinished(String bank, String bsKey, List<String> bizSerials) {
        BfFlowInfoExample example = new BfFlowInfoExample();
        example.createCriteria().andBizKeyEqualTo(bsKey).andBizSerialIn(bizSerials);
        List<BfFlowInfo> bfFlowInfos = bfFlowInfoMapper.selectByExample(example);
        boolean isUnSuccessExists = bfFlowInfos.stream()
                .anyMatch(bfFlowInfo -> !bfFlowInfo.getExecStatus().equals(BizFlowStatus.SUCCESS.toString()));
        return !isUnSuccessExists;
    }

}
