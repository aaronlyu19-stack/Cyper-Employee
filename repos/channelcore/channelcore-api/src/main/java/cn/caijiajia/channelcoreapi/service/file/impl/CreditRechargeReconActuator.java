package cn.caijiajia.channelcoreapi.service.file.impl;

import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.repository.mapper.CreditApplDetailMapper;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplDetail;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import static cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType.*;
import static cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer.*;

/**
 * 授信回灌文件处理器
 * 
 * @author shaowei.duan
 * @date 2025-06-22
 */
@Service
public class CreditRechargeReconActuator extends AbstractReconTradeFileProceActuator{
    
    public static final List<String> DEFAULT_FIELD_FORMAT_CREDIT_APPLY = Arrays.asList("batchNo","creditApplyNo","cuid","creditResult");
    
    @Autowired
    private CreditApplDetailMapper creditApplDetailMapper;

    @Override
    public TradeBatchFileType getFileType() {
        return CREDIT_FILE;
    }

    @Override
    public TradeBatchFileTransfer getFileTransfer() {
        return I;
    }

    @Override
    protected void converPreNormalDataToNormal(RechargeReconFileBO rechargeRecordFileBO, TradeBatchDetailFile sharding, TradeBatchFile tradeBatchFile,
            int startLine, int endLine) {
        
    }
    
    @Override
    protected void uploadReconLoanFileNormalToOss(TradeBatchFile tradeBatchFile, String fileAddress, String fileName) {
        
    }
    
    @SuppressWarnings("unchecked")
    @Override
    protected int insertOrUpd(List<?> buffList) {
        return creditApplDetailMapper.batchInsertonDupkeyUpd((List<CreditApplDetail>) buffList);
    }

}
