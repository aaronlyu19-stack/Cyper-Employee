package cn.caijiajia.fundcore.service.fundcore.common.impl.dxalbank;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.Date;

/**
 * 大兴安岭放款完成个性化处理逻辑
 * 说明：大兴安岭没有授信流程，所以需要在放款成功后更新授信终态
 */
@Service
@Slf4j
public class DxalBankOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private S3Service s3Service;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;


    @Override
    public String getBank() {
        return BankEnum.DXALBANK.name();
    }

    @Override
    public void doAfterLendSuccess(ProcessContext context) {
        //绑卡协议支付同步
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        String bank = lendTransBo.getLendForm().getBank();
        JSONObject data = lendTransBo.getDataJson();
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.APPLY_NO,lendTransBo.getLendProcess().getApplyNo());
        dataJson.put(GwParamKeyConstant.DATA,data);
        try{
            CommonResult commonResult = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.CONTRACT_NO_SYNC,
                    JSONObject.toJSONString(dataJson), CommonResult.class);
            if (commonResult != null && commonResult.getStatus() == StatusEnum.SUCCESS){
                return;
            }
            throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE,"大兴安岭绑卡协议支付同步失败");
        }catch (Exception e){
            throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE,"大兴安岭绑卡协议支付同步失败");
        }
    }

    @Override
    public void doAfterLendFinish(ProcessContext context) {
        //更新授信表
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        if (StatusEnum.SUCCESS == lendResult.getStatus()){
            CreditInfoWithBLOBs updCreditInfo = new CreditInfoWithBLOBs();
            updCreditInfo.setId(creditInfo.getId());
            updCreditInfo.setCreditStatus(CreditStatusEnum.SUCCESS.toString());
            updCreditInfo.setCreditLimit(lendTransBo.getLendForm().getAmount());
            updCreditInfo.setCreditAvailableLimit(lendTransBo.getLendForm().getAmount());
            updCreditInfo.setCreditAt(new Date());
            updCreditInfo.setCreditNo(lendTransBo.getLendForm().getStageOrderNo());
            creditInfoService.updateByPrimaryKeySelective(updCreditInfo);
        }else if (StatusEnum.FAIL == lendResult.getStatus()){
            CreditInfoWithBLOBs updCreditInfo = new CreditInfoWithBLOBs();
            updCreditInfo.setId(creditInfo.getId());
            updCreditInfo.setCreditStatus(CreditStatusEnum.DENIED.toString());
            updCreditInfo.setCreditNo(lendTransBo.getLendForm().getStageOrderNo());
            creditInfoService.updateByPrimaryKeySelective(updCreditInfo);
        }
        //下载协议文件
        String fileName = String.join("_",lendResult.getApplyNo(),"JKHT.pdf");
        String folderName = "EsignRecharge_"+lendTransBo.getLendForm().getBank();
        File file = null;
        if (StringUtils.isNotBlank(lendResult.getContractDownloadUrl())){
            try {
                String fileFolder = "temp";
                String filePath = fileFolder+File.separator+fileName;
                file = new File(filePath);
                HttpUtil.downloadFile(lendResult.getContractDownloadUrl(),file);
                s3Service.uploadFile(bucketName,folderName,file);
            } catch (Exception e){
                log.warn("大兴安岭上传借款合同到oss失败", e);
                throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE,"大兴安岭上传借款合同到oss失败");
            }finally {
                FileUtil.del(file);
            }
        }
    }
}
