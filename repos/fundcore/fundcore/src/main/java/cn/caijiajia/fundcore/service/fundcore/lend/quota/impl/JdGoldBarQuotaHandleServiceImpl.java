package cn.caijiajia.fundcore.service.fundcore.lend.quota.impl;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.CreditSubmitReq;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.QuotaHandleInfoBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.CustomerLevelBo;
import cn.caijiajia.fundcore.bo.customerinfo.CustomerLevelDto;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditPreInfo;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.BankSupportEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.credit.CommonCreditSubmitService;
import cn.caijiajia.fundcore.service.fundcore.credit.CustomerLevelServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.fundcore.lend.quota.IQuotaHandleService;
import cn.caijiajia.fundcore.service.gateway.fundgw.AssetInfoThreadLocal;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.fundcore.util.BankSupportEnumUtils;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.io.IoUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 通用额度支用Service
 *
 * @Author wangjingyuan
 * @Date 2019-05-12 15:40
 * @Version 1.0
 **/
@Slf4j
@Service
public class JdGoldBarQuotaHandleServiceImpl implements IQuotaHandleService {

    @Autowired
    private Configs configs;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private CustomerLevelServiceFactory customerLevelServiceFactory;
    @Autowired
    private ObtainImageInfoService obtainImageInfoService;
    @Autowired
    private CreditAccessService creditAccessService;
    @Autowired
    private S3Service s3Service;
    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private CommonCreditSubmitService commonCreditSubmitService;

    private static final String DEFAULT_SIZE = "202400";


    /**
     * 支持京东金条
     *
     * @param bank 资方
     * @return true：支持资方；false：不支持资方
     */
    @Override
    public boolean supportBank(String bank) {
        return BankSupportEnum.JDGOLDBAR == BankSupportEnumUtils.getBankSupportEnum(bank);
    }

    /**
     * 通用额度支用
     *
     * @param lendForm          额度支用请求参数
     * @param quotaHandleInfoBo 额度支用参数
     * @return
     */
    @Override
    public QuotaHandleResult handleQuota(LendForm lendForm, QuotaHandleInfoBo quotaHandleInfoBo) {
        JSONObject quotaInfos = quotaHandleInfoBo.getDataJson();
        String bank = quotaHandleInfoBo.getBank();
        JSONObject dataJson = new JSONObject();
        //京东金条设置
        CreditPreInfo creditPreInfo = creditAccessService.selectLatestRecord(lendForm.getUid(), lendForm.getBank(), TransType.LEND_ADMISSION.name());
        dataJson.put(GwParamKeyConstant.APPLY_NO,creditPreInfo.getApplyNo());
        dataJson.put(GwParamKeyConstant.LINKED_TRANSFER_SEQ,creditPreInfo.getLoanTrailNo());
        dataJson.put(GwParamKeyConstant.UID, lendForm.getUid());
        //设置借款试算号
        quotaHandleInfoBo.setTransferReq(creditPreInfo.getLoanTrailNo());
        ValidationLog vlog = validationLogService.querySuccessValidationLog(lendForm);
        dataJson.put(GwParamKeyConstant.VALIDATION_LOG,vlog);
        dataJson.put(GwParamKeyConstant.DATA, quotaInfos);
        dataJson.put(GwParamKeyConstant.LEND_FORM, JSONObject.toJSON(lendForm));
        dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, quotaHandleInfoBo.getLendProcessParam());

        //获取影像信息
        List<JSONObject> imgList = new ArrayList<>();
        try {
            imgList = obtainImg(imgList, lendForm.getUid(), creditPreInfo);
        } catch (IOException e) {
            e.printStackTrace();
            throw new CjjClientException(ErrorResponse.FILE_ERR_CODE,"影像文件处理异常");
        }
        dataJson.put(GwParamKeyConstant.OCR_FRONT_IMG,imgList.get(0));
        dataJson.put(GwParamKeyConstant.OCR_BACK_IMG,imgList.get(1));
        dataJson.put(GwParamKeyConstant.FACE_IMG,imgList.get(2));
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(lendForm.getUid()).bank(lendForm.getBank())
                .assetId(lendForm.getAssetId()).build());
        List<String> onceCreditApply = configs.getOnceCreditApply();
        if (CollectionUtils.isEmpty(onceCreditApply)
                || !onceCreditApply.contains(bank)) {
            // 笔笔授信

            if (StringUtils.isNotEmpty(quotaHandleInfoBo.getCreditNo())) {
                creditInfo.setCreditNo(quotaHandleInfoBo.getCreditNo());
            }
        }

        if (creditInfo != null) {
            dataJson.put(GwParamKeyConstant.CREDIT_INFO, JSONObject.toJSON(creditInfo));
        }

        // 查询客户等级
        CustomerLevelBo customerLevelBo = CustomerLevelBo.build().setUid(lendForm.getUid()).setBank(bank);
        CustomerLevelDto customerLevelDto = customerLevelServiceFactory.getCustomerLevelService(bank).getCustomerLevel(customerLevelBo);
        if (Objects.nonNull(customerLevelDto) && StringUtils.isNotBlank(customerLevelDto.getCustomerLevel())) {
            dataJson.put(GwParamKeyConstant.CUSTOMER_LEVEL, customerLevelDto.getCustomerLevel());
        }

        try {
            AssetInfoThreadLocal.setAssetIdThreadLocal(lendForm.getAssetId());
            // 网关调用
            return fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.QUOTA_HANDLE,
                    JSONObject.toJSONString(dataJson), QuotaHandleResult.class);
        } finally {
            AssetInfoThreadLocal.clearAssetIdThreadLocal();
        }
    }

    /**
     * 影像信息取数
     * @param imgList
     * @param uid
     * @param creditAccess
     * @return
     */
    private List<JSONObject> obtainImg(List<JSONObject> imgList, String uid, CreditPreInfo creditAccess) throws IOException {
        ImageInfoResp imageInfoResp = obtainImageInfoService.getImageInfo(uid);
        //获取文件路径
        String bucketName = imageInfoResp.getBucketName();
        String idCardFont = imageInfoResp.getIdCardBo().getIdCardFont();
        String idCardBack = imageInfoResp.getIdCardBo().getIdCardBack();
        String livePhoto = imageInfoResp.getLivePhotos().get(0);
        //下载文件流
        InputStream stream = null;
        try{
            log.info("下载影像文件参数bucketName:{},bucketKey:{}",bucketName,idCardFont);
            stream = s3Service.downloadFile(bucketName, idCardFont);
            idCardFont = compressAndcoverntBase64String(stream,creditAccess,"IDCARDFRONT");
            JSONObject img = new JSONObject();
            img.put("imgData",idCardFont);
            img.put("applyTime",imageInfoResp.getBizDate());
            imgList.add(img);
            log.info("下载影像文件参数bucketName:{},bucketKey:{}",bucketName,idCardBack);
            stream = s3Service.downloadFile(bucketName, idCardBack);
            idCardBack = compressAndcoverntBase64String(stream,creditAccess,"IDCARDBACK");
            img = new JSONObject();
            img.put("imgData",idCardBack);
            img.put("applyTime",imageInfoResp.getBizDate());
            imgList.add(img);
            log.info("下载影像文件参数bucketName:{},bucketKey:{}",bucketName,livePhoto);
            stream = s3Service.downloadFile(bucketName, livePhoto);
            livePhoto = compressAndcoverntBase64String(stream,creditAccess,"LIVEPHOTO");
            img = new JSONObject();
            img.put("imgData",livePhoto);
            img.put("applyTime",imageInfoResp.getBizDate());
            imgList.add(img);
            return imgList;
        }catch (Exception e){
            log.warn("影像文件处理异常："+e.getMessage());
            throw new CjjClientException(ErrorResponse.FILE_ERR_CODE,"影像文件处理异常");
        }finally {
            try {
                if (stream != null) {
                    stream.close();
                }
            } catch (Exception e) {
                log.warn("影像文件处理异常："+e.getMessage());
            }
        }
    }

    /**
     * 压缩转换Base64字符串
     * @param inputStream
     * @param creditAccess
     * @return
     */
    public String compressAndcoverntBase64String(InputStream inputStream,CreditPreInfo creditAccess,String type) throws IOException {
        BigDecimal len = new BigDecimal(DEFAULT_SIZE);
        switch (type){
            case "IDCARDFRONT":
                len = new BigDecimal(creditAccess.getOcrFrontImgSize());
                break;
            case "IDCARDBACK":
                len = new BigDecimal(creditAccess.getOcrBackImgSize());
                break;
            case "LIVEPHOTO":
                len = new BigDecimal(creditAccess.getFaceImgSize());
                break;
            default:
                throw new CjjClientException(ErrorResponse.NOT_SUPPORT_OPERATE_CODE,"影像文件类型错误");
        }
        //先在此处判断图片的大小是否大于，准入接口返回的指定大小，当前图片大于指定大小，进行压缩，否则不进行压缩
        OutputStream outputStream = null;
        try{
            BigDecimal nowLen = new BigDecimal(inputStream.available()+"");
            if (nowLen.compareTo(len) <= 0){
                outputStream = new ByteArrayOutputStream();
                IoUtil.copy(inputStream,outputStream);
                byte[] data = ((ByteArrayOutputStream) outputStream).toByteArray();
                return Base64.encode(data);
            }
            BigDecimal divide = len.divide(nowLen,2, BigDecimal.ROUND_HALF_UP);
            double sqrt = Math.sqrt(divide.doubleValue());
            //处理后的图片数据流（使用方根据需要转成自己的outputStream）
            outputStream = new ByteArrayOutputStream();
            Thumbnails.of(inputStream).scale(sqrt).toOutputStream(outputStream);
            byte[] data = ((ByteArrayOutputStream) outputStream).toByteArray();
            return Base64.encode(data);
        }catch (Exception e){
            log.warn("影像文件处理异常："+e.getMessage());
        }finally {
            try {
                if (outputStream != null) {
                    outputStream.close();
                }
            } catch (Exception e) {
                log.warn("影像文件处理异常："+e.getMessage());
            }
        }
        return null;
    }

}
