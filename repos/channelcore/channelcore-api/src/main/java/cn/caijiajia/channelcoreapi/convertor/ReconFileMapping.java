package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.contract.ContractScene;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.constants.loan.CertificateType;
import cn.caijiajia.channelcoreapi.repository.po.*;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 对账文件
 *
 * @author shaowei.duan
 * @date 2025-06-11
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE, uses = ReconFileMapping.class)
public interface ReconFileMapping {

    ReconFileMapping INSTANCE = Mappers.getMapper(ReconFileMapping.class);

    /**
     * 将对账文件转成PO对象
     *
     * @param fieldMap 对账文件数据
     * @param fileType 对账文件类型
     * @param batchNo  批次号
     * @param channel  渠道
     * @param lineNo   行号
     * @return PO对象
     */
    default Object convertReconFileMapToPo(Map<String, String> fieldMap, TradeBatchFileType fileType, String batchNo,
                                           String channel, Integer lineNo) {
        if (fileType == TradeBatchFileType.LEND_FILE) {
            return BeanUtil.toBean(fieldMap, LoanLendFile.class).setBatchNo(batchNo).setChannel(channel).setLineNo(lineNo)
                    .setCode(TradeBatchFileStatus.INIT.name());
        }
        if (fileType == TradeBatchFileType.REPAY_FILE) {
            return BeanUtil.toBean(fieldMap, LoanRepayDetailFile.class).setBatchNo(batchNo).setLineNo(lineNo)
                    .setCode(TradeBatchFileStatus.INIT.name());
        }
        if (fileType == TradeBatchFileType.CREDIT_FILE) {
            return BeanUtil.toBean(fieldMap, CreditApplDetail.class).setBatchNo(batchNo).setChannel(channel).setLineNo(lineNo)
                    .setCode(TradeBatchFileStatus.INIT.name());
        }
        if (fileType == TradeBatchFileType.REPAY_PLAN_FILE) {
            return BeanUtil.toBean(fieldMap, LoanTermFile.class).setBatchNo(batchNo).setLineNo(lineNo)
                    .setCode(TradeBatchFileStatus.INIT.name());
        }
        if(fileType == TradeBatchFileType.COMPENSATE_FILE){
            return BeanUtil.toBean(fieldMap, LoanCompensateDetailFile.class).setBatchNo(batchNo).setLineNo(lineNo)
                    .setCode(TradeBatchFileStatus.INIT.name());
        }
        if (fileType == TradeBatchFileType.CONTRACT_FILE) {
            final Object sceneType = fieldMap.get("sceneType");
            fieldMap.remove("sceneType"); // BeanUtil不支持枚举值
            ContractDetailFile contract = BeanUtil.toBean(fieldMap, ContractDetailFile.class).setBatchNo(batchNo).setChannel(channel).setLineNo(lineNo)
                    .setCode(TradeBatchFileStatus.INIT.name());
            if (sceneType != null && sceneType instanceof String) {
                try {
                    contract.setSceneType(ContractScene.valueOf((String) sceneType));
                } catch (Exception e) {
                }
            }
            return contract;
        }
        if(fileType == TradeBatchFileType.CERT_FILE){
            final CertificateDetailFile certificateDetailFile = BeanUtil.toBean(fieldMap, CertificateDetailFile.class).setBatchNo(batchNo).setLineNo(lineNo)
                    .setCode(TradeBatchFileStatus.INIT.name());
            final String sceneType = fieldMap.get("sceneType");
            if (sceneType != null) {
                certificateDetailFile.setCertificateType(CertificateType.getByName(sceneType));
            }
            final String contractPath = fieldMap.get("contractPath");
            if (contractPath != null) {
                certificateDetailFile.setFilePath(contractPath);
            }
            return certificateDetailFile;
        }
        return null;
    }

    /**
     * 借款文件数据转换OSS行数据
     *
     * @param loanLendFile PO对象
     * @return 行数据
     */
    default List<String> convertLendFileToOssLine(List<LoanLendFile> loanLendFile) {
        return loanLendFile.stream().filter(po -> ResponseEnum.SUCCESS.name().equals(po.getCode()))
                .map(po -> {
                    List<Object> lineData = Arrays.asList(po.getBatchNo(), po.getBillNo(), po.getUid(), po.getExBizOrderId(), po.getOutOrderNo(), po.getFundOrderNo()
                            , po.getLendDate(), po.getWithDrawDate(), po.getLoanPrincipal(), po.getLoanTerm(), po.getLendPurpose()
                            , po.getProductCd(), po.getRiskIntRate(), po.getBank(), po.getAssetId(), po.getChannel());
                    return StrUtil.removeAll(CollUtil.join(lineData, ","), StrUtil.NULL);
                }).collect(Collectors.toList());
    }

    /**
     * 还款文件数据转换OSS行数据
     *
     * @param loanRepayDetailFile PO对象
     * @return 行数据
     */
    default List<String> convertRepayFileToOssLine(List<LoanRepayDetailFile> loanRepayDetailFile) {
        return loanRepayDetailFile.stream().filter(po -> ResponseEnum.SUCCESS.name().equals(po.getCode()))
                .map(po -> {
                    List<Object> lineData = Arrays.asList(po.getBatchNo(), po.getRepaySerialNo(), po.getDeductType(), po.getRepayScene(), po.getUid(), po.getBillNo(), po.getRepayTime()
                            , po.getRepayAmount(), po.getTermNo(), po.getRepayPrin(), po.getRepayInt(), po.getRepayGuarfee(), po.getRepayPen(), po.getRepayPreFee(), po.getIsCompensate());

                    return StrUtil.removeAll(CollUtil.join(lineData, ","), StrUtil.NULL);
                }).collect(Collectors.toList());
    }

    /**
     * 分期计划文件数据转换OSS行数据
     *
     * @param loanTermFile PO对象
     * @return 行数据
     */
    default List<String> convertRepayPlanFileToOssLine(List<LoanTermFile> loanTermFile){
        return loanTermFile.stream().filter(po -> ResponseEnum.SUCCESS.name().equals(po.getCode()))
                .map(po -> {
            List<Object> lineData =  Arrays.asList(po.getBatchNo(),po.getBillNo(),po.getUid(),po.getTermNo(),po.getPmtDueDate()
                    ,po.getSchdTotalPrin(),po.getSchdTotalInt(),po.getSchdTotalGuarFee(),po.getSchdTotalPen(),po.getSchdTotalPreFee()
                    ,po.getFileTag()
                    );
            return StrUtil.removeAll(CollUtil.join(lineData, ","), StrUtil.NULL);
        }).collect(Collectors.toList());
    }

    /**
     * 代偿明细文件数据转换OSS行数据
     *
     * @param loanTermFile PO对象
     * @return 行数据
     */
    default List<String> convertCompensateFileToOssLine(List<LoanCompensateDetailFile> loanCompensateDetailFile) {
        return loanCompensateDetailFile.stream().filter(po -> ResponseEnum.SUCCESS.name().equals(po.getCode()))
                .map(po -> {
                    List<Object> lineData = Arrays.asList(po.getBatchNo(), po.getBizKey(), po.getUid(), po.getBillNo()
                            , po.getCompensateType(), po.getTermNo(), po.getCompensateDate(), po.getCompensateAmount()
                            , po.getCompensatePrin(), po.getCompensateInt(), po.getCompensateGuarFee(), po.getCompensatePen()
                    );
                    return StrUtil.removeAll(CollUtil.join(lineData, ","), StrUtil.NULL);
                }).collect(Collectors.toList());
    }
}
