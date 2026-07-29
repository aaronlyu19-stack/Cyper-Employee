package cn.caijiajia.fundcore.service.fundcore.contract.notify.impl;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.ContractNotifyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.trans.IFileNotifyTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.contract.notify.IContractNotifyService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.IoUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;

/**
 * @Auhtor wuhongwei
 * @Date 2022/4/17
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.LANHAIBANK)
public class LanHaiContractNotifyService implements IContractNotifyService {

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private S3Service s3Service;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    private static final String fileNameCreditPrefix = "CREDITBOB";

    private static final String fileNameLoanPrefix = "LOANBOB";

    @Override
    public ContractNotifyResult notify(LendTransBo lendTransBo, String contractName) {
        return null;
    }

    @Override
    public ContractNotifyResult notify(LendTransBo lendTransBo, List<String> contractNames) {
        // 放款后改为sftp传输 无需通知资方
        if (BizSupportEnum.LEND == lendTransBo.getBizSupport() && lendTransBo.getLendProcess().getLendResult() != null) {
            return ContractNotifyResult.builder()
                    .status(StatusEnum.SUCCESS)
                    .build();
        }
        //oss下载文件
        String idNo = lendTransBo.getLendForm().getIdNo();
        String contractName = StringUtils.EMPTY;
        String fileNamePrefix = StringUtils.EMPTY;
        String dateFormatStr = DateUtil.format(new Date(),"yyyyMMdd");
        if (BizSupportEnum.CREDIT == lendTransBo.getBizSupport()){
            String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
            String contractPath = String.join("_",creditApplyNo,idNo);
            contractName = "CreditFile_LANHAIBANK"+"/"+contractPath+".tar";
            fileNamePrefix = fileNameCreditPrefix;
        }else if (BizSupportEnum.LEND == lendTransBo.getBizSupport()){
            String lendApplyNo = lendTransBo.getLendProcess().getApplyNo();
            String contractPath = String.join("_",lendApplyNo,idNo);
            contractName = "LendFile_LANHAIBANK"+"/"+contractPath+".tar";
            dateFormatStr = DateUtil.format(new Date(),"yyyyMMddHHmmss");
            fileNamePrefix = fileNameLoanPrefix;
        }
        //设置是否借款标识
//        List<StageOrder> orders = stageOrderService.queryStageOrderByUid(lendTransBo.getLendForm().getUid());
//        Optional<StageOrder> order = orders.stream().filter(o -> LOAN_TERMIN_STATUS.contains(o.getFundStatus())).findFirst();
//        if (order.isPresent()){
//            lendTransBo.getDataJson().put("isFirstLoan","0");
//        }else {
//            lendTransBo.getDataJson().put("isFirstLoan","1");
//        }
        InputStream inputStream = null;
        try{
            inputStream = s3Service.downloadFile(bucketName, contractName);
            byte[] bytes = IoUtil.readBytes(inputStream);
            String uploadStr = Base64.encode(bytes);
            JSONObject uploadData = new JSONObject();
            String uploadNo = fileNamePrefix+dateFormatStr+idNo+".tar";
            uploadData.put("uploadStr",uploadStr);
            uploadData.put("uploadNo",uploadNo);
            lendTransBo.getDataJson().put("uploadNo",uploadNo);
            lendTransBo.setUploadData(uploadData);
            //资方文件上传接口
            ContractNotifyResult notifyResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.UPLOAD_FILE,
                    JSONObject.toJSONString(lendTransBo), ContractNotifyResult.class);
            if (notifyResult == null) {
                log.warn("蓝海银行上传文件异常");
                // 文件上传接口应该为可重试接口，故设置为fail
                notifyResult = ContractNotifyResult.builder().status(StatusEnum.FAIL).retCode(Integer.toString(ErrorResponse.RESPONSE_BLANK_CODE))
                        .retMsg("蓝海银行上传文件异常").build();
                return notifyResult;
            }
            if (notifyResult.getStatus() == StatusEnum.SUCCESS){
                s3Service.delete(bucketName,contractName);
            }
            return notifyResult;
        }catch (Exception e){
            log.warn("蓝海银行上传文件异常:{}",contractName);
        }finally {
            lendTransBo.setUploadData(null);
            try {
                if (inputStream != null){
                    inputStream.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    @Override
    public ContractNotifyResult notifyQuery(LendTransBo lendTransBo) {
        return null;
    }

    @Override
    public ContractNotifyResult notify(IFileNotifyTransBo lendTransBo) {
        return null;
    }
}
