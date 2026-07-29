package cn.caijiajia.fundcore.service.fundcore.credit;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.CreditSubmitReq;
import cn.caijiajia.bankgateway.common.resp.ContractUrlResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.common.CreditCommonResult;
import cn.caijiajia.fundcore.bo.credit.AgreementInfoResp;
import cn.caijiajia.fundcore.bo.fundcorebo.ApplyCreditInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditPreInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.feign.deviceInfo.bo.DeviceInfoDetailBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.ObtainDataAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.device.DistrictCodeService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.device.ObtainDeviceService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.io.IoUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @Auhtor wuhongwei
 * @Date 2021/11/5
 */
@Slf4j
@Service
public class CommonCreditSubmitService {
    @Autowired
    private CreditAccessService creditAccessService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainDeviceService obtainDeviceService;
    @Autowired
    private ObtainImageInfoService obtainImageInfoService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private S3Service s3Service;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private Configs configs;
    @Autowired
    private BfTaskThreadFactory threadFactory;
    @Autowired
    private ObtainDataAdaptor obtainDataAdaptor;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private DistrictCodeService districtCodeService;
    /**
     * 校验通过
     */
    private static final String PASS = "1";
    /**
     * 校验不通过
     */
    private static final String UNPASS = "0";
    /**
     * 默认文件限制大小
     */
    private static final String DEFAULT_SIZE = "202400";

    private static final String STATIC_AGREEMENT_URL = "staticAgreementUrl";

    private static final String CREDIT_SCENE = "CREDIT_PROTOCOL";

//    private static final String OBTAIN_DIVISION_TMPKEY = "r_fundcore_r_common_divisioncode";

    /**
     * 授信提交流程
     */
    public ContractUrlResp creditFlow(CreditSubmitReq creditSubmitReq){
        log.info("授信数据提交及复核请求数据:{}", JSON.toJSONString(creditSubmitReq));
        String uid = creditSubmitReq.getUid();
        String bank = creditSubmitReq.getBank();
        if(StringUtils.isBlank(bank) || !BankEnum.JDGOLDBAR.name().equals(bank)){
            return ContractUrlResp.builder().url(creditSubmitReq.getContractUrl()).build();
        }
        CreditPreInfo creditAccess = creditAccessService.selectLatestRecord(uid, bank, TransType.CREDIT_ADMISSION.name());
        if (creditAccess == null){
            throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE,"未进行授信准入");
        }
        JSONObject jsonObject = JSONObject.parseObject(creditAccess.getExtFiled());
        String access = jsonObject.getString("access");
        String accountBind = jsonObject.getString("accountBind");
        String userStu = jsonObject.getString("userStu");
        if (UNPASS.equals(access)){
            throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE,"授信准入未通过");
        }else {
            if (UNPASS.equals(accountBind) && UNPASS.equals(userStu) ){
                String url = creditFlowWithSubmit(creditAccess,creditSubmitReq);
                return ContractUrlResp.builder().url(url).build();
            }else if (UNPASS.equals(accountBind) && PASS.equals(userStu)){
                String url = creditFlowWithoutSubmit(creditAccess,creditSubmitReq);
                return ContractUrlResp.builder().url(url).build();
            }else {
                throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE,"账户状态不正常");
            }
        }
    }
    /**
     * 授信流程不走授信数据提交
     * 依据库表进行条件判断
     * @return
     * @param creditAccess
     * @param creditSubmitReq
     */
    public String creditFlowWithoutSubmit(CreditPreInfo creditAccess, CreditSubmitReq creditSubmitReq) {
        //1.调用资方账户关系绑定
        CommonResult commonResult = accountBind(creditSubmitReq.getBank(), creditSubmitReq.getUid(), creditAccess.getApplyNo());
        if (commonResult == null || StatusEnum.SUCCESS != commonResult.getStatus()) {
            throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE,"账户关系绑定失败");
        }
        //2.初始化授信表
        String bizSerial = UUID.randomUUID().toString();
        //3.创建业务流进行额度的同步
        LendTransBo lendTransBo = buildlendTransBo(creditSubmitReq,bizSerial);
        ApplyCreditInfo applyCreditInfo = ApplyCreditInfo.builder()
                .uid(creditSubmitReq.getUid())
                .bank(creditSubmitReq.getBank())
                .assetId(creditSubmitReq.getBank())
                .bizSerial(bizSerial)
                .build();
        creditInfoService.insertOrUpdateCreditInfo(applyCreditInfo);
        createCreditInfoSyncBizFlow(lendTransBo,bizSerial);
        Map<String, Object> properties = configs.getBankProperties().get(creditSubmitReq.getBank());
        if (properties!=null && properties.get(STATIC_AGREEMENT_URL) != null){
            String url = (String) properties.get(STATIC_AGREEMENT_URL);
            return url;
        }else {
            throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE,"静态协议链接未配置");
        }
    }



    private void createCreditInfoSyncBizFlow(LendTransBo lendTransBo, String bizSerial) {
        Map<String, String> creaditProcessBsKey = configs.getCreditInfoSyncKey();
        String bsKey = creaditProcessBsKey.get(lendTransBo.getBank());
        bizFlowFactory.runBizFlow(lendTransBo.getBank(), bsKey, bizSerial, Maps.newHashMap(), lendTransBo);
    }

    /**
     * 授信流程走授信数据提交
     * 依据库表进行条件判断
     * @return
     * @param creditAccess
     * @param creditSubmitReq
     */
    public String creditFlowWithSubmit(CreditPreInfo creditAccess, CreditSubmitReq creditSubmitReq){
        //1.调用资方账户关系绑定
        CommonResult commonResult = accountBind(creditSubmitReq.getBank(),creditSubmitReq.getUid(),creditAccess.getApplyNo());
        if (commonResult==null || StatusEnum.SUCCESS != commonResult.getStatus()){
            throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE,"账户关系绑定失败");
        }
        //2.调用资方授信数据提交
        CreditCommonResult creditCommonResult = submitData(creditSubmitReq,creditAccess);
        if (creditCommonResult==null || StatusEnum.SUCCESS != creditCommonResult.getStatus()){
            throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE,"授信数据提交失败");
        }
        //3.调用资方查询授信协议
        AgreementInfoResp agreementInfoResp = queryContract(creditSubmitReq.getBank(),creditSubmitReq.getUid(), creditAccess.getApplyNo());
        if (agreementInfoResp==null || StatusEnum.SUCCESS != agreementInfoResp.getStatus()){
            throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE,"查询联营金条协议失败");
        }
//        List<JtAgreementVo> collect = agreementInfoResp.getAgreementList().stream().filter(e -> "0".equals(e.getOrder())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(agreementInfoResp.getAgreementList())){
            throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE, "查询联营金条协议失败");
        }
        return agreementInfoResp.getAgreementList().get(0).getUrl();

    }

    /**
     * 账户关系绑定
     * @return
     * @param bank
     * @param uid
     * @param applyNo
     */
    public CommonResult accountBind(String bank, String uid, String applyNo){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(GwParamKeyConstant.UID,uid);
        jsonObject.put(GwParamKeyConstant.APPLY_NO,applyNo);
        return fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.ACCOUNT_BIND, jsonObject.toJSONString(), CommonResult.class);
    }

    /**
     * 授信协议查询
     * @param bank
     * @param uid
     * @param applyNo
     */
    public AgreementInfoResp queryContract(String bank, String uid, String applyNo){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(GwParamKeyConstant.UID,uid);
        jsonObject.put(GwParamKeyConstant.APPLY_NO,applyNo);
        jsonObject.put(GwParamKeyConstant.SCENE,CREDIT_SCENE);
        return fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.QUERY_AGREEMENT, jsonObject.toJSONString(), AgreementInfoResp.class);
    }

    /**
     * 授信数据提交
     * @param creditSubmitReq
     * @param creditAccess
     */
    public CreditCommonResult submitData(CreditSubmitReq creditSubmitReq, CreditPreInfo creditAccess) {
        JSONObject jsonObject = new JSONObject();
        //获取用户基本信息
        UserApplyInfoResp userApplyInfo = obtainUserInfoService.getUserInfo(creditSubmitReq.getUid());
        //获取卡号信息
        CardVo cardInfo = obtainCardService.getCardInfo(creditSubmitReq.getCardNo());
        //获取影像信息
        List<JSONObject> imgList = new ArrayList<>();
        try {
            imgList = obtainImg(imgList,creditSubmitReq,creditAccess);
        } catch (IOException e) {
            e.printStackTrace();
            throw new CjjClientException(ErrorResponse.FILE_ERR_CODE,"影像文件处理异常");
        }
        //获取设备信息
        DeviceInfoDetailBo deviceInfo = obtainDeviceService.getUserLatestDeviceInfo(creditSubmitReq.getUid());

        //获取职业信息
        jsonObject.put(GwParamKeyConstant.JOB_CODE,creditSubmitReq.getOccupationCode());
        jsonObject.put(GwParamKeyConstant.DATA,userApplyInfo);
        jsonObject.put(GwParamKeyConstant.CARD_INFO,cardInfo);
        jsonObject.put(GwParamKeyConstant.OCR_FRONT_IMG,imgList.get(0));
        jsonObject.put(GwParamKeyConstant.OCR_BACK_IMG,imgList.get(1));
        jsonObject.put(GwParamKeyConstant.FACE_IMG,imgList.get(2));
        jsonObject.put(GwParamKeyConstant.DEVICE_INFO,deviceInfo);
        jsonObject.put(GwParamKeyConstant.DIVISION_INFO,districtCodeService.getDivisionInfo(userApplyInfo));
        jsonObject.put(GwParamKeyConstant.APPLY_NO,creditAccess.getApplyNo());
        return fundGatewayAdaptor.sendMsg(creditSubmitReq.getBank(), TransCodeEnum.SUBMIT_AND_CHECK, jsonObject.toJSONString(), CreditCommonResult.class);
    }

    /**
     * 影像信息取数
     * @param imgList
     * @param creditSubmitReq
     * @param creditAccess
     * @return
     */
    private List<JSONObject> obtainImg(List<JSONObject> imgList, CreditSubmitReq creditSubmitReq, CreditPreInfo creditAccess) throws IOException {
        ImageInfoResp imageInfoResp = obtainImageInfoService.getImageInfo(creditSubmitReq.getUid());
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


    /**
     * 构建业务流请求参数
     * @param creditSubmitReq
     * @param bizSerial
     * @return
     */
    private LendTransBo buildlendTransBo(CreditSubmitReq creditSubmitReq, String bizSerial) {
        LendForm lendForm = new LendForm();
        lendForm.setUid(creditSubmitReq.getUid());
        lendForm.setBizSerial(bizSerial);
        lendForm.setBank(creditSubmitReq.getBank());
        JSONObject dataJson = new JSONObject();
        return LendTransBo.builder().bank(creditSubmitReq.getBank()).lendProcess(new LendProcessParam()).lendForm(lendForm).bizSupport(BizSupportEnum.CREDITINFO_SYNC).dataJson(dataJson).build();
    }


}
