package cn.caijiajia.fundcore.service.fundcore.common;


import cn.caijiajia.fundcore.bo.req.SupplementaryFileReq;
import cn.caijiajia.fundcore.job.esign.CommonESignRechargeSignJob;
import cn.caijiajia.fundcore.job.fix.CommonContractAndImageUploadJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Objects;


/**
 * @author huchen
 */
@Slf4j
@Service
public class OperationFileService {


    @Autowired
    private CommonContractAndImageUploadJob commonContractAndImageUploadJob;

    @Autowired
    @Qualifier("commonESignRechargeSignJob")
    private CommonESignRechargeSignJob commonEsignRechargeSignJob;

    private static final String UPLOAD = "UPLOAD";
    private static final String RECHARGE = "RECHARGE";

    private static final String SEPARATOR = ",";

    public void supplementaryFile(SupplementaryFileReq fileReq) {
        String operation = fileReq.getOperation();
        if (Objects.equals(operation, UPLOAD)) {
            String uploadExecuteData = buildUploadExecuteData(fileReq);
            commonContractAndImageUploadJob.execute(uploadExecuteData);
        } else if (Objects.equals(operation, RECHARGE)) {
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(fileReq.getBank());
                String downloadExecuteData = buildDownloadExecuteData(fileReq);
                commonEsignRechargeSignJob.executeInternal(downloadExecuteData);
            } finally {
                DbKeyThreadlocalStore.clearBankThreadLocal();
            }
        }
    }

    private String buildDownloadExecuteData(SupplementaryFileReq fileReq) {
        StringBuilder sb = new StringBuilder();
        if (Boolean.TRUE.equals(fileReq.isMultiOperation())) {
            sb.append("OSS").append(SEPARATOR);
            sb.append(fileReq.getOssPath());
        } else {
            sb.append("ORDER").append(SEPARATOR);
        }
        if (CollectionUtils.isNotEmpty(fileReq.getOrderList())) {
            for (String orderNo : fileReq.getOrderList()) {
                sb.append(orderNo).append(SEPARATOR);
            }
        }
        log.info("回灌组装后数据：-{}", sb);
        return sb.toString();
    }

    private String buildUploadExecuteData(SupplementaryFileReq fileReq) {
        log.info("补传协议组装后数据：-{}", fileReq.toString());
        return JSON.toJSONString(fileReq);
    }
}
