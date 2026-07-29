package cn.caijiajia.fundcore.job.buyback.notify;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.ContractNotifyResult;
import cn.caijiajia.fundcore.bo.common.FilePersonalizationResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.standard.FundStandardFilePersonalizationService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.substitutor.DateFormatUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Slf4j
@SupportBank(value= BankEnum.ZXBANK,supportBanks = {BankEnum.ZXXWDBANK})
@FileGenType(value = FileGenTypeEnum.BUYBACKFILE)
@Service
public class ZxBankBuyBackFileNotifyServiceImpl implements FundStandardFilePersonalizationService {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    /**
     * 调用fileGw传输后的个性操作
     *
     * @param fileTransferBo 文件传输信息
     * @return 个性化处理结果
     */
    @Override
    public FilePersonalizationResult afterFileGwTransfer(FileTransferBo fileTransferBo) {
        handleBuyBackFile(fileTransferBo);
        return FilePersonalizationResult.builder().status(StatusEnum.SUCCESS).build();
    }
    /**
     * 文件通知
     * @param fileTransferBo
     */
    private void handleBuyBackFile(FileTransferBo fileTransferBo) {

        if (MapUtils.isEmpty(fileTransferBo.getFilePath())) {
            return;
        }
        log.info("handleBuyBackFile振兴回购文件通知，文件:{}", JSONObject.toJSONString(fileTransferBo));
        JSONObject dataJson = new JSONObject();
        String fileName =fileTransferBo.getFilePath().get(fileTransferBo.getAfterMergedFilename());
        dataJson.put("applyNo",fileTransferBo.getFileGenType().name().toLowerCase() + DateFormatUtil.formatDateTime("yyyyMMdd",new Date()));
//                fileName.substring(fileName.lastIndexOf(fileTransferBo.getBank().toLowerCase()),fileName.lastIndexOf(".")));
        dataJson.put("contractNames",fileName.substring(fileName.lastIndexOf("/")+1));
        dataJson.put("transType", "5");
        dataJson.put("dstPath", fileName);
        ContractNotifyResult notifyResult = fundGatewayAdaptor.sendMsg(DbKeyThreadlocalStore.getBankThreadLocal(), TransCodeEnum.UPLOAD_FILE,
                JSONObject.toJSONString(dataJson), ContractNotifyResult.class);
        if (notifyResult == null) {
            log.warn("合同通知返回为空");
            // 合同通知类接口应该为可重试接口，故设置为fail
            throw new CjjClientException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, ErrorResponse.CONTRACT_UPLOAD_ERR_MSG);
        }
    }
}
