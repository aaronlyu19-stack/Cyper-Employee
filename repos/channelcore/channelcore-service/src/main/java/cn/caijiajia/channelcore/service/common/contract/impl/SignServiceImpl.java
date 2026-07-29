package cn.caijiajia.channelcore.service.common.contract.impl;


import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.SignUrlResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.integration.http.feign.esign.EsignFeignClient;
import cn.caijiajia.channelcore.service.common.contract.ISignService;
import cn.caijiajia.channelcore.service.common.cryptography.JWTService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.esign.common.bo.SnapshotResponse;
import cn.hutool.core.net.URLEncoder;
import com.alibaba.fastjson.JSONObject;
import com.amazonaws.util.IOUtils;
import com.google.common.collect.Maps;
import com.itextpdf.text.Document;
import com.itextpdf.text.pdf.PdfStream;
import com.itextpdf.text.pdf.PdfWriter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.charset.Charset;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class SignServiceImpl implements ISignService {

    @Autowired
    private EsignFeignClient esignFeignClient;
    @Autowired
    private OssService ossService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    private static final String SHOW_SIGN_URL_PREFIX = "/channelcore/sign/%s/content?bucketName=%s&filePath=%s";
    private static final String SHOW_SIGN_URL_PREFIX_WITH_AUTH = "/channelcore/sign/%s/content/v2";
    private static final String REDIS_KEY_PREFIX="channelcore:sign_";

    @Resource
    private Configs configs;
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Autowired
    private JWTService jwtService;

    /**
     * 获取用户签章协议列表
     * @param channel
     * @param inOrderNo
     * @return
     */
    @Override
    public List<SignUrlResponse.SignVo> getSignInfos(String channel, String inOrderNo){
        LendOrder lendOrder=lendOrderWrapMapper.queryByOrderNoAndChannel(inOrderNo,channel);
        if(lendOrder==null || StringUtils.isEmpty(lendOrder.getUid())){
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(),"借款订单不存在");
        }
        Map<String,List<SignUrlResponse.SignVo>> signsMap=this.getSceneSigns(channel,inOrderNo);
        List<SignUrlResponse.SignVo> signVos=new ArrayList<>();
        if(MapUtils.isNotEmpty(signsMap)){
            Iterator<Map.Entry<String,List<SignUrlResponse.SignVo>>> iterator=signsMap.entrySet().iterator();
            while (iterator.hasNext()){
                Map.Entry<String,List<SignUrlResponse.SignVo>> signMap=iterator.next();
                signVos.addAll(signMap.getValue());
            }
        }
        return signVos;
    }


    /**
     * 在线pdf 预览
     * @param response
     * @param bucketName
     * @param filePath
     * @throws Exception
     */
    @Override
    public void getSignForPdf(HttpServletResponse response,String bucketName,String filePath){
        response.setContentType("application/pdf;charset=UTF-8");
        response.setHeader("Access-Control-Allow-Headers", "*");
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE");
        response.setHeader("Access-Control-Expose-Headers", "Accept-Ranges, Content-Encoding, Content-Length, Content-Rang");

        InputStream inputStream=null;
        OutputStream outputStream =null;
        File foFile=null;
        InputStream ossInputStream=null;
        try {
            ossInputStream = ossService.downloadFile(bucketName,filePath);
            String localTempFilePath = System.getProperty("user.dir")+"/" +UUID.randomUUID().toString()+".pdf";
            log.info("签章协议pdf预览 localTempFilePath={}",localTempFilePath);
            foFile=new File(localTempFilePath);
            FileOutputStream fo = new FileOutputStream(foFile);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            for(int i;(i=ossInputStream.read())!=-1;)
            {
                baos.write(i);
            }
            baos.flush();
            Document doc = new Document();
            PdfStream pdfStream=new PdfStream(baos.toByteArray());
            PdfWriter pw =PdfWriter.getInstance(doc, fo);
            pdfStream.toPdf(pw,fo);
            pw.flush();
            baos.close();
            pw.close();
            fo.close();
            ossInputStream.close();

            // 从本地读取pdf
            File fileReadPdf=new File(localTempFilePath);
            inputStream=new FileInputStream(fileReadPdf);

            outputStream = response.getOutputStream();
            byte[] b = new byte[1024];
            while ((inputStream.read(b))!=-1) {
                outputStream.write(b);
            }
            outputStream.flush();
            inputStream.close();
            outputStream.close();

            log.info("获取签章协议pdf内容成功...bucketName={},filePath={}",bucketName,filePath);
        } catch (Exception e) {
            log.error("获取签章协议pdf内容异常...bucketName={},filePath={}",bucketName,filePath,e);
            throw new RuntimeException("获取签章协议pdf内容异常",e);
        }finally {

            try {
                if(foFile!=null && foFile.exists()){
                    foFile.delete();
                }
            } catch (Exception e) {
                log.error("本地文件删除异常",e);
            }

            try {
                if(null!=inputStream){
                    inputStream.close();
                }
            } catch (IOException e) {
                log.error("关闭inputStream异常",e);
            }

            try {
                if(null!=outputStream){
                    outputStream.close();
                }
            } catch (IOException e) {
                log.error("关闭outputStream异常",e);
            }

            try {
                if(null!=ossInputStream){
                    ossInputStream.close();
                }
            } catch (IOException e) {
                log.error("关闭ossInputStream异常",e);
            }

        }

    }

    @Override
    public void getSignForPdfWithAuth(HttpServletResponse response, String channel, String token) {
        response.setContentType("application/pdf;charset=UTF-8");
        response.setHeader("Access-Control-Allow-Headers", "*");
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE");
        response.setHeader("Access-Control-Expose-Headers", "Accept-Ranges, Content-Encoding, Content-Length, Content-Rang");

        InputStream inputStream = null;
        OutputStream outputStream = null;
        File foFile = null;
        InputStream ossInputStream = null;
        try {
            final Map<String, Object> bizData = jwtService.verifyToken(channel, token);
            final String bucketName = bizData.get("bucketName").toString();
            final String filePath = bizData.get("filePath").toString();
            log.info("在线pdf预览 doing...channel={},bucketName={},filePath={}", channel, bucketName, filePath);
            ossInputStream = ossService.downloadFile(bucketName, filePath);
            String localTempFilePath = System.getProperty("user.dir") + "/" + UUID.randomUUID().toString() + ".pdf";
            log.info("签章协议pdf预览 localTempFilePath={}", localTempFilePath);
            foFile = new File(localTempFilePath);
            FileOutputStream fo = new FileOutputStream(foFile);
            Document doc = new Document();
            PdfStream pdfStream = new PdfStream(IOUtils.toByteArray(ossInputStream));
            PdfWriter pw = PdfWriter.getInstance(doc, fo);
            pdfStream.toPdf(pw, fo);
            pw.flush();
            pw.close();
            fo.close();
            ossInputStream.close();
            // 从本地读取pdf
            File fileReadPdf = new File(localTempFilePath);
            inputStream = new FileInputStream(fileReadPdf);
            outputStream = response.getOutputStream();
            outputStream.write(IOUtils.toByteArray(inputStream));
            outputStream.flush();
            inputStream.close();
            outputStream.close();
            log.info("获取签章协议pdf内容成功...bucketName={},filePath={}", bucketName, filePath);
        } catch (Exception e) {
            log.error("获取签章协议pdf内容异常...channel={},token={}", channel, token, e);
            this.pdfError(response);
        } finally {
            try {
                if (foFile != null && foFile.exists()) {
                    if(!foFile.delete()) {
                        log.error("本地文件删除异常");
                    }
                }
            } catch (Exception e) {
                log.error("本地文件删除异常", e);
            }
            try {
                if (null != inputStream) {
                    inputStream.close();
                }
            } catch (IOException e) {
                log.error("关闭inputStream异常", e);
            }
            try {
                if (null != outputStream) {
                    outputStream.close();
                }
            } catch (IOException e) {
                log.error("关闭outputStream异常", e);
            }
            try {
                if (null != ossInputStream) {
                    ossInputStream.close();
                }
            } catch (IOException e) {
                log.error("关闭ossInputStream异常", e);
            }
        }
    }

    /**
     * pdf错误处理
     * @param response http响应
     */
    private void pdfError(HttpServletResponse response) {
        ClassPathResource classPathResource = new ClassPathResource("contract/404.pdf");
        try (final InputStream inputStream = classPathResource.getInputStream()) {
            response.getOutputStream().write(IOUtils.toByteArray(inputStream));
        } catch (Exception e) {
            throw new RuntimeException("获取签章协议pdf内容异常",e);
        }
    }


    // 获取文件信息（文件oss路径、文件名等）
    public List<SnapshotResponse> getSnapshotsByScene(String source, String serial, String templateCode,
                                                      String uid, String sceneCode, String fromApp, String channel){
        return esignFeignClient.snapshotsByScene(source,serial,
                templateCode,uid,sceneCode,fromApp,channel);
    }

    /**
     * 增加需要验签url
     * 通过开关切换
     *
     * @param uid
     * @param channel
     * @param bucketName
     * @param filePath
     * @return
     */
    @SneakyThrows
    private String buildUrl(String channel, String bucketName, String filePath, String uid) {
        final boolean inGray = configsUtil.commonInGray(CommonGraySwitch.AUTH_FETCH_SIGN, channel, uid);
        if (inGray) {
            // 生成token
            Map<String, Object> bizData = Maps.newHashMap();
            bizData.put("uid", uid);
            bizData.put("bucketName", bucketName);
            bizData.put("filePath", filePath);
            String token = jwtService.generateToken(channel, bizData);
            // 生成链接
            return UriComponentsBuilder.fromPath(String.format(SHOW_SIGN_URL_PREFIX_WITH_AUTH, channel))
                    .queryParam("p_t", URLEncoder.createDefault().encode(token, Charset.defaultCharset()))
                    .toUriString();
        } else {
            return String.format(SHOW_SIGN_URL_PREFIX, channel, bucketName, filePath);
        }
    }


    /**
     * 电子签章协议下载
     * @param channel
     * @param uid
     * @param contractNo
     * @param sceneCode
     * @param orderNo
     *
     */
    @Override
    public String contractDownLoad(String channel,String uid,String contractNo,String sceneCode,String orderNo) {
        List<SnapshotResponse> snapshotResponseList = this.getSnapshotsByScene("hb", null, contractNo, uid,
                sceneCode, "api", channel);
        if (CollectionUtils.isEmpty(snapshotResponseList)) {
            log.warn("电子签章未查询到协议.channel={},orderNo={},uid={},contractNo={},sceneCode={}",channel,orderNo,uid,contractNo,sceneCode);
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "未查询到协议");
        }
        String encoded ;
        SnapshotResponse response = null;

        if (SceneCodeEnum.APPLY_STEP.name().equals(sceneCode)) {
            response = snapshotResponseList.get(0);
        }

        if (SceneCodeEnum.BINDCARD_STEP.name().equals(sceneCode)) {
            LendOrder lendOrder=lendOrderWrapMapper.queryByOrderNoAndChannel(orderNo,channel);
            if (lendOrder==null || StringUtils.isEmpty(lendOrder.getBankCardNo())) {
                log.warn("电子签章未匹配到银行卡.channel={},orderNo={},uid={},contractNo={},sceneCode={},lendOrder={}",channel,orderNo,uid,contractNo,sceneCode,JSONObject.toJSON(lendOrder));
                throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "未匹配到银行卡");
            }
            String cardNo = lendOrder.getBankCardNo();
            for (SnapshotResponse snapshotResponse : snapshotResponseList) {
                Map paramsMap = JSONObject.parseObject(snapshotResponse.getParams(), Map.class);
                if ((paramsMap != null && cardNo.equals(paramsMap.get("cardNo")))) {
                    response = snapshotResponse;
                    break;
                }
            }
        }

        if (SceneCodeEnum.LOAN_STEP.name().equals(sceneCode)) {
            for (SnapshotResponse snapshotResponse : snapshotResponseList) {
                Map paramsMap = JSONObject.parseObject(snapshotResponse.getParams(), Map.class);
                if (orderNo.equals(snapshotResponse.getBizSerial())
                        || (paramsMap != null && orderNo.equals(paramsMap.get("contractNoNew")))) {
                    response = snapshotResponse;
                    break;
                }
            }
        }

        if (response==null) {
            log.warn("电子签章未匹配到协议.channel={},orderNo={},uid={},contractNo={},sceneCode={}",channel,orderNo,uid,contractNo,sceneCode);
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "未匹配到协议");
        }

        try {
            String bucketName= response.getBucketName();
            if(StringUtils.isEmpty(bucketName)){
                log.warn("esign oss bucketName is null.snapshotResponse={}",JSONObject.toJSON(response));
                bucketName=configs.getEsignOssBucketName();
            }
            InputStream ossInputStream = ossService.downloadFile(
                    bucketName,
                    response.getFilePath());
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            for (int i; (i = ossInputStream.read()) != -1; ) {
                baos.write(i);
            }
            //Base64 加密
            byte[] bytes = baos.toByteArray();
            encoded = Base64.getEncoder().encodeToString(bytes);
            baos.close();
            ossInputStream.close();
        } catch (IOException e) {
            log.error("电子签章协议下载异常.channel={},orderNo={},uid={},contractNo={},snapshotResponseList={}",channel,orderNo,uid,contractNo,
                    JSONObject.toJSON(snapshotResponseList), e);
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "协议下载异常");
        }

        return encoded;
    }

    /**
     * 根据场景获取用户签章协议列表
     * @param channel 渠道标识
     * @param inOrderNo 借款订单号
     * @return 返回一个Map，其中key为场景码，value为该场景下的签章列表
     * @throws BizException 如果借款订单不存在，则抛出业务异常
     */
    @Override
    public Map<String,List<SignUrlResponse.SignVo>> getSceneSigns(String channel,String inOrderNo){
        boolean contractSignV2 = configsUtil.commonInGray(CommonGraySwitch.CONTRACT_SIGN_V2, channel,null);
        if(BooleanUtils.isTrue(contractSignV2)){
            return getSceneSignsV2(channel,inOrderNo);
        }
        LendOrder lendOrder=lendOrderWrapMapper.queryByOrderNoAndChannel(inOrderNo,channel);
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(inOrderNo);
        if(lendOrder==null || StringUtils.isEmpty(lendOrder.getUid()) || lendOrderExt == null){
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(),"借款订单不存在");
        }
        Map<String,List<SignUrlResponse.SignVo>> signsMap=new HashMap<>();
        //redis 缓存
//        String redisKey=REDIS_KEY_PREFIX+channel+"_"+inOrderNo;
//        DefaultStringRedisTemplate redisTemp = (DefaultStringRedisTemplate)redisClientService.getRedisOps();
//        String value = redisTemp.opsForValue().get(redisKey);
//        if(StringUtils.isNotEmpty(value)){
//            return JSONObject.parseArray(value,SignUrlResponse.SignVo.class);
//        }

        String uid=lendOrder.getUid();
        final ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        final List<String> sceneCodes = channelConfig.getContractConfig().getSceneCodes();
        String signUrlPrefix = channelConfig.getContractConfig().getSignUrlPrefix();
        for(String sceneCode:sceneCodes) {
            List<SignUrlResponse.SignVo> signVos=new ArrayList<>();
            // 获取签章协议
            List<SnapshotResponse> snapshotResponseList = this.getSnapshotsByScene("hb", null, null,uid,
                    sceneCode, "api", channel);
            log.info("获取用户签章协议列表 call getSnapshotsByScene...inOrderNo={},uid={},snapshotResponseList={}", inOrderNo, uid, JSONObject.toJSONString(snapshotResponseList));
            if (CollectionUtils.isNotEmpty(snapshotResponseList)) {
                for (SnapshotResponse snapshotResponse : snapshotResponseList) {
                    Map paramsMap = JSONObject.parseObject(snapshotResponse.getParams(), Map.class);
                    //借款环节 签章协议 ，根据订单过滤
                    if(SceneCodeEnum.LOAN_STEP.name().equals(sceneCode)){
                        if(!inOrderNo.equals(snapshotResponse.getBizSerial())
                                && (paramsMap==null || !inOrderNo.equals(paramsMap.get("contractNoNew")))){
                            log.info("签章协议-非本订单协议，忽略...inOrderNo={},snapshotResponse={}",inOrderNo,JSONObject.toJSON(snapshotResponse));
                            continue;
                        }
                        // 非小贷订单过滤小贷协议
                        if (configsUtil.skipFocusContract(lendOrderExt.getBank(), snapshotResponse.getTemplateCode())) {
                            log.info("非小贷订单过滤小贷协议，忽略...inOrderNo={},snapshotResponse={}",inOrderNo,JSONObject.toJSON(snapshotResponse));
                            continue;
                        }
                    }

                    SignUrlResponse.SignVo signVo=SignUrlResponse.SignVo.builder()
                            .title(snapshotResponse.getName())
                            .url(signUrlPrefix+this.buildUrl(channel,snapshotResponse.getBucketName(),snapshotResponse.getFilePath(),uid))
                            .templateCode(snapshotResponse.getTemplateCode())
                            .build();
                    signVos.add(signVo);
                }
                signsMap.put(sceneCode,signVos);
            }
        }
        return signsMap;
    }


    /**
     * 根据场景获取用户签章协议列表。
     * 该方法用于根据渠道和订单号查询相应的借款订单和扩展信息，然后根据配置的场景代码生成对应的签章URL列表。
     * 如果查询不到借款订单或订单中用户UID为空，或者查询不到扩展信息，则抛出异常。
     * 对于每个场景代码，根据其类型调用不同的方法生成签章URL列表，并将结果存储在一个映射中，其中键为场景代码，值为签章URL列表。
     *
     * @param channel 渠道标识，用于查询特定渠道的配置和数据。
     * @param inOrderNo 借款订单号，用于查询借款订单和扩展信息。
     * @return 返回一个映射，其中包含每个场景代码对应的签章URL列表。
     * @throws BizException 如果查询不到借款订单或订单中用户UID为空，或者查询不到扩展信息，则抛出此异常。
     */
    /**
     * 用户签章协议列表by场景
     */
    private Map<String,List<SignUrlResponse.SignVo>> getSceneSignsV2(String channel,String inOrderNo){
        // 根据订单号和渠道查询借款订单信息
        LendOrder lendOrder=lendOrderWrapMapper.queryByOrderNoAndChannel(inOrderNo,channel);
        // 根据订单号查询借款订单扩展信息
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(inOrderNo);
        // 检查借款订单和扩展信息是否存在，如果不存在或UID为空，则抛出异常
        if(lendOrder==null || StringUtils.isEmpty(lendOrder.getUid()) || lendOrderExt == null){
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(),"借款订单不存在");
        }
        // 初始化存储签章URL列表的映射
        Map<String,List<SignUrlResponse.SignVo>> signsMap=new HashMap<>();

        // 获取用户UID
        String uid=lendOrder.getUid();
        // 根据渠道获取渠道配置，包括合同配置信息
        final ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        // 获取渠道配置中的场景代码列表
        final List<String> sceneCodes = channelConfig.getContractConfig().getSceneCodes();
        // 获取渠道配置中的签章URL前缀
        String signUrlPrefix = channelConfig.getContractConfig().getSignUrlPrefix();
        // 遍历场景代码列表
        for(String sceneCode:sceneCodes) {
            // 根据场景代码生成签章URL列表
            List<SignUrlResponse.SignVo> signVos;
            // 根据场景代码类型，调用不同的方法生成签章URL列表
            if(SceneCodeEnum.APPLY_STEP.name().equals(sceneCode)){
                // 如果是申请步骤场景代码，则查询用户申请信息并调用相应方法生成签章URL列表
                UserApply userApply = userApplyWrapMapper.getUserApply(uid, channel);
                if(Objects.isNull(userApply)){
                    throw new BizException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode(),"授信信息不存在");
                }
                signVos = signUrlByApplyStep(sceneCode,channel,signUrlPrefix,uid,userApply.getLawid());
            }else if(SceneCodeEnum.LOAN_STEP.name().equals(sceneCode)){
                // 如果是贷款步骤场景代码，则使用借款订单扩展信息生成签章URL列表
                signVos = signUrlByLoanStep(sceneCode,channel,signUrlPrefix,lendOrderExt);
            }else {
                // 对于其他场景代码，直接调用相应方法生成签章URL列表
                signVos = signUrlByScene(sceneCode,channel,signUrlPrefix,uid);
            }
            // 如果生成的签章URL列表不为空，则将其添加到映射中
            if(CollectionUtils.isNotEmpty(signVos)){
                signsMap.put(sceneCode,signVos);
            }
        }
        // 返回包含所有场景代码签章URL列表的映射
        return signsMap;
    }


    private List<SignUrlResponse.SignVo> signUrlByScene(String sceneCode,String channel,String signUrlPrefix,String uid) {
        List<SignUrlResponse.SignVo> signVos=new ArrayList<>();
        // 获取签章协议
        List<SnapshotResponse> snapshotResponseList = this.getSnapshotsByScene("hb", null, null,uid,
                sceneCode, "api", channel);
        log.info("获取用户签章协议列表 sceneCode={},uid={},snapshotResponseList={}", sceneCode, uid, JSONObject.toJSONString(snapshotResponseList));
        if(CollectionUtils.isNotEmpty(snapshotResponseList)){
            snapshotResponseList.forEach(snapshotResponse -> {
                signVos.add(buildSignVo(snapshotResponse,signUrlPrefix,channel, uid));
            });
        }
        return signVos;
    }

    private List<SignUrlResponse.SignVo> signUrlByApplyStep(String sceneCode,String channel,String signUrlPrefix,String uid,String lawId){

        List<SignUrlResponse.SignVo> signVos=new ArrayList<>();
        // 获取签章协议
        List<SnapshotResponse> snapshotResponseList = this.getSnapshotsByScene("hb", null, null,uid,
                sceneCode, "api", channel);
        log.info("获取用户签章协议列表 sceneCode={},uid={},snapshotResponseList={}", sceneCode, uid, JSONObject.toJSONString(snapshotResponseList));
        if(CollectionUtils.isNotEmpty(snapshotResponseList)){
            List<SnapshotResponse> filterByLawId = snapshotResponseList.stream().filter(snapshotResponse -> lawId.equals(snapshotResponse.getBizSerial())).collect(Collectors.toList());
            if(CollectionUtils.isNotEmpty(filterByLawId)){
                filterByLawId.forEach(snapshotResponse -> signVos.add(buildSignVo(snapshotResponse,signUrlPrefix,channel, uid)));
            }else{
                snapshotResponseList.forEach(snapshotResponse -> signVos.add(buildSignVo(snapshotResponse,signUrlPrefix,channel, uid)));
            }
        }
        return signVos;
    }

    private SignUrlResponse.SignVo buildSignVo(SnapshotResponse snapshotResponse,String signUrlPrefix,String channel, String uid){
        return SignUrlResponse.SignVo.builder()
                .title(snapshotResponse.getName())
                .url(signUrlPrefix+this.buildUrl(channel,snapshotResponse.getBucketName(),snapshotResponse.getFilePath(), uid))
                .templateCode(snapshotResponse.getTemplateCode())
                .build();
    }

    private List<SignUrlResponse.SignVo> signUrlByLoanStep(String sceneCode,String channel,String signUrlPrefix,LendOrderExt lendOrderExt){

        List<SignUrlResponse.SignVo> signVos=new ArrayList<>();
        // 获取签章协议
        List<SnapshotResponse> snapshotResponseList = this.getSnapshotsByScene("hb", lendOrderExt.getOrderNo(),
                null,lendOrderExt.getUid(), sceneCode, "api", channel);
        log.info("获取用户签章协议列表 sceneCode={},orderNo={},snapshotResponseList={}", sceneCode, lendOrderExt.getOrderNo(), JSONObject.toJSONString(snapshotResponseList));
        if(CollectionUtils.isNotEmpty(snapshotResponseList)){
            for (SnapshotResponse snapshotResponse : snapshotResponseList) {
                Map paramsMap = JSONObject.parseObject(snapshotResponse.getParams(), Map.class);
                if(!lendOrderExt.getOrderNo().equals(snapshotResponse.getBizSerial())
                        && (paramsMap==null || !lendOrderExt.getOrderNo().equals(paramsMap.get("contractNoNew")))){
                    log.info("签章协议-非本订单协议，忽略...inOrderNo={},snapshotResponse={}",lendOrderExt.getOrderNo(),JSONObject.toJSON(snapshotResponse));
                    continue;
                }
                // 非小贷订单过滤小贷协议
                if (configsUtil.skipFocusContract(lendOrderExt.getBank(), snapshotResponse.getTemplateCode())) {
                    log.info("非小贷订单过滤小贷协议，忽略...inOrderNo={},snapshotResponse={}",lendOrderExt.getOrderNo(),JSONObject.toJSON(snapshotResponse));
                    continue;
                }
                signVos.add(buildSignVo(snapshotResponse,signUrlPrefix,channel, lendOrderExt.getUid()));
            }

        }
        return signVos;
    }
}
