package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.common.bo.TemplateFileBo;
import cn.caijiajia.accountingoperation.common.bo.kuaiyu.KuaiyuFeeRepayBo;
import cn.caijiajia.accountingoperation.common.bo.querycard.FeatureTag;
import cn.caijiajia.accountingoperation.common.constants.TuominEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.msg.FlowplusWorkOrderMsg;
import cn.caijiajia.accountingoperation.common.req.CallbackFlowplusReq;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.BankInfoResp;
import cn.caijiajia.accountingoperation.common.resp.recreate.RecreateQueryAssetIdResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.CompanyEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.FeatureHubProxy;
import cn.caijiajia.accountingoperation.util.PhoneNumUtil;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.magicquery.constant.CallerStatusEnum;
import cn.caijiajia.magicquery.constant.CallerTypeEnum;
import cn.caijiajia.magicquery.pojo.CallerInfoReq;
import cn.caijiajia.magicquery.pojo.ComputeInsideValueBo;
import cn.caijiajia.magicquery.pojo.FetchFeatureReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureResultResp;
import cn.caijiajia.magicquery.response.CommonResponseV2;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * date 2019/7/15
 * time 下午3:21
 *
 * @author lilongsheng
 */
@Service
@Slf4j
public class WorkOrderCommonService {

    @Autowired
    private Configs configs;

    @Autowired
    private PersonasFeignClient personasFeignClient;

    @Autowired
    private MagicQueryApiService magicQueryApiService;


    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.loan}")
    private String bucketName;

    @Autowired
    private FeatureHubProxy featureHubProxy;

    private static final String JXD = "jxd";
    private static final String SHUHE_PAYMENT = "SHUHE_PAYMENT";
    private static final String ZHIHE_PAYMENT = "ZHIHE_PAYMENT";
    private static final String BIZ_NAME = "BIZ_NAME";
    private static final String JXZHIHE_OTHER = "JXZHIHE_OTHER";
    private static final String SHUHE_OTHER = "SHUHE_OTHER";
    private static final String KUAIYU_MAGIC_QUERY_KEY = "r_cncharge_r_hasDeductFee_API";
    private static final String KUAIYU_REPAY = "KUAIYU_REPAY";
    private static final String TUOMIN = "TUOMIN";

    public CallbackFlowplusReq transToCallbackFlowplusReq(FlowplusWorkOrderMsg flowplusWorkOrderMsg) {
        CallbackFlowplusReq req = new CallbackFlowplusReq();
        BeanUtils.copyProperties(flowplusWorkOrderMsg, req);
        req.setTaskNo(flowplusWorkOrderMsg.getOrderNo());
        return req;
    }

    public WorkOrderStatusEnum transToWorkOrderStatus(String flowplusStatus) {
        WorkOrderStatusEnum workOrderStatusEnum = null;
        if (StringUtils.equals(Constants.STATUS_APPROVED, flowplusStatus)) {
            workOrderStatusEnum = WorkOrderStatusEnum.SUCCESS;
        }
        if (StringUtils.equals(Constants.STATUS_REJECTED, flowplusStatus)) {
            workOrderStatusEnum = WorkOrderStatusEnum.REJECTED;
        }
        if (StringUtils.equals(Constants.STATUS_EXPIRED, flowplusStatus)) {
            workOrderStatusEnum = WorkOrderStatusEnum.EXPIRED;
        }
        if (StringUtils.equals(Constants.STATUS_APPROVING, flowplusStatus)) {
            workOrderStatusEnum = WorkOrderStatusEnum.APPROVING;
        }

        return workOrderStatusEnum;
    }

    public JSONObject getWorkOrderDetail() {
        return configs.getCommonWorkOrder();
    }

    public void checkDifferentCompany(String uid) {
        List<String> enterpriseValues = ParameterThreadLocal.getEnterpriseValues();
        log.info("登录用户{},机构:{}", ParameterThreadLocal.getName(), enterpriseValues);
        log.info("用户uid{}", uid);
        checkEnterprise(uid, enterpriseValues);
    }

    private void checkEnterprise(String uid, List<String> enterpriseValues) {
        if (CollectionUtils.isEmpty(enterpriseValues)) {
            log.warn("{}用户没有p_e,请核对", ParameterThreadLocal.getName());
            throw new CjjClientException(12001, "用户没有p_e，请核对");
        }
        if (enterpriseValues.contains(CompanyEnum.SHUHE.getBizName()) && enterpriseValues.contains(CompanyEnum.ZHIHE.getBizName())) {
            log.warn("特殊用户{}登录,拥有两种不同机构{}", ParameterThreadLocal.getName(), ParameterThreadLocal.getEnterpriseValues());
        } else if (enterpriseValues.contains(CompanyEnum.SHUHE.getBizName())) {
            if (uid.startsWith("jxd")) {
                log.warn("{}用户拥有p_e{},请核对", ParameterThreadLocal.getName(), ParameterThreadLocal.getEnterprise());
                throw new CjjClientException(12001, "请核对您所属的p_e（机构）");
            }
        } else if (enterpriseValues.contains(CompanyEnum.ZHIHE.getBizName())) {
            if (!uid.startsWith("jxd")) {
                log.warn("{}用户拥有p_e{},请核对", ParameterThreadLocal.getName(), ParameterThreadLocal.getEnterprise());
                throw new CjjClientException(12001, "请核对您所属的p_e（机构）");
            }
        } else {
            log.warn("{}用户非法拥有p_e{},请核对", ParameterThreadLocal.getName(), ParameterThreadLocal.getEnterprise());
            throw new CjjClientException(12001, "请正确添加您所属的p_e（机构）后，再来操作");
        }
    }

    /**
     * 下载模板
     *
     * @return DownloadTemplateResp
     */
    public void downloadTemplate(HttpServletResponse response, String templateType) {
        Map<String, TemplateFileBo> templateFileBos = configs.getFileTemplateConfig();
        if (MapUtils.isNotEmpty(templateFileBos)) {
            TemplateFileBo templateFileBo = templateFileBos.get(templateType);
            dealDownFile(response, templateFileBo, templateType);

        }


    }

    public void dealDownFile(HttpServletResponse response,TemplateFileBo templateFileBo, String templateType){
        if (templateFileBo == null) {
            log.warn("模版配置不存在:" + templateType);
            return;
        }
        String folderName = templateFileBo.getFolderName();
        String keyName = templateFileBo.getKeyName();
        log.info("bucketName:{},folderName:{},keyName:{}", bucketName, folderName, keyName);
        InputStream in = s3Service.downloadFile(bucketName, folderName, keyName);
        String fileName = buildFileName(templateFileBo.getFileName());
        tryDownload(response, in, fileName);
    }

    public String buildFileName(String preName) {
        StringBuilder fileName = new StringBuilder();
        fileName.append(preName);
        Calendar calendar = Calendar.getInstance();
        // 月份加一，国际通用
        int month = calendar.get(Calendar.MONTH) + 1;
        String monthStr = month < 10 ? "0" + month : month + "";
        int date = calendar.get(Calendar.DATE);
        fileName.append(monthStr);
        fileName.append(date);
        return fileName.toString();
    }

    public void tryDownload(HttpServletResponse response, InputStream in, String fileName) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + URLEncoder.encode(fileName, "UTF-8") + "\"");
            ServletOutputStream outputStream = response.getOutputStream();
            IOUtils.copy(in, outputStream);
        } catch (IOException e) {
            log.error("IOException", e);
        }
    }

    private void checkEnterPrise(List<String> enterpriseValues) {
        if (CollectionUtils.isEmpty(enterpriseValues)) {
            log.warn("{}用户没有p_e,请核对", ParameterThreadLocal.getName());
            throw new CjjClientException(12001, "用户没有p_e，请核对");
        }
    }

    public String getUidWithPersonas(UserApplyInfoReq userApplyInfoReq) {
        String uid = null;
        List<String> enterpriseValues = ParameterThreadLocal.getEnterpriseValues();
        checkEnterPrise(enterpriseValues);
        List<UserApplyInfoResp> userApplyInfo = personasFeignClientProxy.getUserApplyInfo(userApplyInfoReq);

        if (CollectionUtils.isNotEmpty(userApplyInfo)) {
            if (enterpriseValues.contains(CompanyEnum.SHUHE.getBizName())) {
                userApplyInfo.removeIf(v -> v.getUid().startsWith("jxd"));
            } else {
                userApplyInfo.removeIf(v -> !v.getUid().startsWith("jxd"));
            }
        }

        // 取第一个uid
        if (CollectionUtils.isNotEmpty(userApplyInfo)) {
            uid = userApplyInfo.get(0).getUid();
        }
        return uid;
    }

    public String getCorrectName(String name) {
        if (StringUtils.isNotBlank(name)) {
            if (name.contains("_")) {
                String[] split = name.split("_");
                name = split[1];
            }
        }
        return name;
    }

    public String buildChannel(String uid, String merchId, String sourceChannel, String enterprise) {
        checkEnterprise(uid, Lists.newArrayList(enterprise));
        JSONObject jsonObject = JSONObject.parseObject(configs.getChargeConfigsV2().toString());

        //根据payment.trans_log表的merch_id在还款渠道中可模糊搜索到的，就取对应的还款渠道挂账；
        if (uid.startsWith(JXD)) {
            String channel = getChannelByMerchId(jsonObject, merchId, CompanyEnum.ZHIHE);
            return StringUtils.isNotEmpty(channel) ? channel
                    : getChannelByCompany(jsonObject, ZHIHE_PAYMENT, sourceChannel, JXZHIHE_OTHER);
        } else {
            String channel = getChannelByMerchId(jsonObject, merchId, CompanyEnum.SHUHE);
            return StringUtils.isNotEmpty(channel) ? channel
                    : getChannelByCompany(jsonObject, SHUHE_PAYMENT, sourceChannel, SHUHE_OTHER);
        }

    }

    /**
     * 根据商户号匹配渠道
     * @param jsonObject
     * @param merchId
     * @param companyEnum
     * @return
     */
    private String getChannelByMerchId(JSONObject jsonObject, String merchId, CompanyEnum companyEnum) {
        JSONObject companyJson = jsonObject.getJSONObject(companyEnum.name());

        for (String key :companyJson.keySet()) {
            if (key.contains(merchId)) {
                return companyJson.getJSONObject(key).getString(BIZ_NAME);
            }
        }

        return "";
    }

    /**
     * 根据公司匹配渠道
     * @param jsonObject
     * @param company
     * @param sourceChannel
     * @param other
     * @return
     */
    private String getChannelByCompany(JSONObject jsonObject, String company, String sourceChannel, String other) {
        JSONObject companyJson = jsonObject.getJSONObject(company);
        JSONObject targetJson = companyJson.getJSONObject(sourceChannel);
        if (Objects.isNull(targetJson)) {
            return companyJson.getJSONObject(other).getString(BIZ_NAME);
        } else {
            return targetJson.getString(BIZ_NAME);
        }
    }

    public void checkKuaiyuFee(KuaiyuFeeRepayBo kuaiyuFeeRepayBo) {
        JSONObject commonWorkOrder = configs.getCommonWorkOrder();
        if (commonWorkOrder.getInteger(KUAIYU_REPAY) == 0) {
            return;
        }
        if (!kuaiyuFeeRepayBo.getUid().startsWith(JXD)) {
            return;
        }
        String orderNo = kuaiyuFeeRepayBo.getOrderNo();
        kuaiyuFeeRepayBo.getStageNos().forEach(v -> checkFeature(kuaiyuFeeRepayBo, orderNo, v));

    }

    /**
     * 校验是否开启
     * @param kuaiyuFeeRepayBo kuaiyuFeeRepayBo
     * @param orderNo orderNo
     * @param stageNo stageNo
     */
    public void checkFeature(KuaiyuFeeRepayBo kuaiyuFeeRepayBo, String orderNo, Integer stageNo) {
        if (featureHubProxy.checkSDKSwitch(kuaiyuFeeRepayBo.getUid())) {
            checkFeatureNew(kuaiyuFeeRepayBo, orderNo, stageNo);
        }else {
            checkFeatureOld(kuaiyuFeeRepayBo, orderNo, stageNo);
        }
    }

    private void checkFeatureOld(KuaiyuFeeRepayBo kuaiyuFeeRepayBo, String orderNo, Integer stageNo) {
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("borrowOrderNo", orderNo);
        paramsMap.put("stageNo", stageNo);
        CommonResponseV2 commonResponseV2 = magicQueryApiService.getValuesV2(orderNo + stageNo
                , Lists.newArrayList(KUAIYU_MAGIC_QUERY_KEY)
                , paramsMap);

        if (Objects.isNull(commonResponseV2)
                || commonResponseV2.getCode() != 200
                || commonResponseV2.getData().isEmpty()
                || commonResponseV2.getData().size() < 1) {
            log.warn("快鱼服务费或担保费请求异常,orderNo:%s,stageNos:%s", orderNo, JSONObject.toJSONString(kuaiyuFeeRepayBo.getStageNos()));
            throw new CjjClientException(12001, "快鱼服务费或担保费请求异常，请核对");
        }

        ComputeInsideValueBo computeInsideValueBo = commonResponseV2.getData().get(KUAIYU_MAGIC_QUERY_KEY);
        if (Objects.isNull(computeInsideValueBo)) {
            log.warn("快鱼服务费或担保费返回为空,orderNo:%s,stageNos:%s", orderNo, JSONObject.toJSONString(kuaiyuFeeRepayBo.getStageNos()));
            throw new CjjClientException(12001, "快鱼服务费或担保费返回为空，请核对");
        }
        boolean serviceFeeSettled = BooleanUtils.isTrue((Boolean) computeInsideValueBo.getValue());
        if (!serviceFeeSettled) {
            throw new CjjClientException(12001, "快鱼服务费或担保费没有成功扣款，请核对");
        }
    }

    private void checkFeatureNew(KuaiyuFeeRepayBo kuaiyuFeeRepayBo, String orderNo, Integer stageNo) {
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("borrowOrderNo", orderNo);
        paramsMap.put("stageNo", stageNo);
        FetchFeatureReq req = FetchFeatureReq.builder()
                .callerInfo(CallerInfoReq.builder()
                        .callerType(CallerTypeEnum.SYSTEM)
                        .callerStatus(CallerStatusEnum.NORMAL_RUN)
                        .build())
                .featureKeyList(Lists.newArrayList(KUAIYU_MAGIC_QUERY_KEY))
                .bizSerial(UUID.randomUUID().toString())
                .param(paramsMap)
                .uid(orderNo + stageNo)
                .build();
        Map<String, FetchFeatureResultResp> respMap = featureHubProxy.getFeatureValue(req);
        Object featureValue = featureHubProxy.getFeatureValue(respMap, KUAIYU_MAGIC_QUERY_KEY);
        if (Objects.isNull(featureValue)) {
            log.warn("快鱼服务费或担保费请求异常,orderNo:[{}],stageNos:[{}]", orderNo, JSON.toJSONString(kuaiyuFeeRepayBo.getStageNos()));
            throw new CjjClientException(12001, "快鱼服务费或担保费请求异常，请核对");
        }
        boolean serviceFeeSettled = BooleanUtils.isTrue((Boolean) featureValue);
        if (!serviceFeeSettled) {
            throw new CjjClientException(12001, "快鱼服务费或担保费没有成功扣款，请核对");
        }
    }

    /**
     * 手机号脱敏方法
     * @param abstr
     * @return
     */
    public String maskPhone(String abstr) {
        if(StringUtils.isEmpty(abstr)) {
            return null;
        }
        String oldPhone = PhoneNumUtil.matchPhone(abstr);
        String phone = StringUtils.isNotBlank(oldPhone) ? desensitization(oldPhone, TuominEnum.PHONE) : null;
        return maskAbstr(abstr, oldPhone, phone);
    }

    private String maskAbstr(String abstr, String oldPhone, String phone){
        if(StringUtils.isBlank(phone)){
            return abstr;
        }
        return abstr.replace(oldPhone, phone);
    }

    /**
     * 脱敏
     * @param parameter
     * @param tuominEnum
     * @return
     */
    public String desensitization(String parameter, TuominEnum tuominEnum) {

        // 银行卡，展示后四位
        // 身份证号，展示前四后四
        // 手机号，只需展示后四位
        //phone 保留前3后4位进行脱敏
        if (StringUtils.isBlank(parameter)) {
            return parameter;
        }
        JSONObject commonWorkOrder = configs.getCommonWorkOrder();
        if (commonWorkOrder.getInteger(TUOMIN) == 0) {
            return parameter;
        }
        if (parameter.contains("**")) {
            return parameter;
        }
        switch (tuominEnum) {
            case MOBILE:
                return StringUtils.leftPad(StringUtils.right(parameter, 4), StringUtils.length(parameter), "*");
            case PHONE:
                return parameter.replaceAll("(\\d{3})\\d*(\\d{4})","$1****$2");
            case CARD_NO:
                // leftPad(要显示的数据，数据的总长度，以什么补位)
                return StringUtils.leftPad(StringUtils.right(parameter, 4), StringUtils.length(parameter), "*");
            case IDCARD:
                return StringUtils.left(parameter, 4).concat(StringUtils.removeStart(StringUtils.leftPad(StringUtils.right(parameter, 4), StringUtils.length(parameter), "*"), "***"));
            default:
                return parameter;
        }
    }


    public String getStrWithTelnum(String param) {
        if (param == null || param.length() <= 0) {
            return null;
        }
        Pattern pattern = Pattern.compile("(1|861)([0-9])\\d{9}$*");
        Matcher matcher = pattern.matcher(param);
        StringBuilder bf = new StringBuilder();
        while (matcher.find()) {
            bf.append(matcher.group()).append(",");
        }
        int len = bf.length();
        if (len > 0) {
            bf.deleteCharAt(len - 1);
        }
        String[] split = bf.toString().split(",");
        if (StringUtils.isNotBlank(split[0])) {

            return StringUtils.replace(param, split[0], desensitization(split[0], TuominEnum.MOBILE));
        }
        return param;
    }


    public RecreateQueryAssetIdResp queryAssetIdList(){
        List<String> list = new ArrayList<>();
        RecreateQueryAssetIdResp assetIdResp = new RecreateQueryAssetIdResp();
        Map<String, FundsPartner> fundsPartnerConfig = configs.getFundsPartnerConfig();
        if(MapUtils.isEmpty(fundsPartnerConfig)){
            return assetIdResp;
        }
        for (Map.Entry<String, FundsPartner> entry : fundsPartnerConfig.entrySet()) {
            FundsPartner fundsPartner = entry.getValue();
            if(fundsPartner.isTotalSwitch()) {
                list.add(fundsPartner.getAssetId());
            }
        }
        assetIdResp.setAssetList(list);
        return assetIdResp;

    }
    public BankInfoResp queryBankInfo(){
       return null;
    }

}
