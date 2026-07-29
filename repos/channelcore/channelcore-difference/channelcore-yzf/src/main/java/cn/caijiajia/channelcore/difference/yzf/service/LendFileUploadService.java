package cn.caijiajia.channelcore.difference.yzf.service;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchDetailFile;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import cn.caijiajia.channelcore.difference.yzf.config.YzfFilePushPropertiesConfig;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.esign.EsignFeignClient;
import cn.caijiajia.channelcore.service.common.batchfile.impl.TradeBatchDetailFileServiceImpl;
import cn.caijiajia.channelcore.service.common.batchfile.impl.TradeBatchFileServiceImpl;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.utilities.ftp.FtpSupport;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.esign.common.bo.SnapshotResponse;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.micrometer.core.instrument.util.IOUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
@Slf4j
public class LendFileUploadService {

    @Autowired
    private OssService ossService;
    @Autowired
    private TradeBatchDetailFileServiceImpl tradeBatchDetailFileServiceImpl;
    @Autowired
    private EsignFeignClient esignFeignClient;
    @Autowired
    private TradeBatchFileServiceImpl tradeBatchFileServiceImpl;
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private YzfFilePushPropertiesConfig yzfFilePushPropertiesConfig;
    @Resource
    private Configs configs;
    @Value("${caijiajia.aliyun.oss.objStore.bucketName}")
    private String bucketName;


    private static final SimpleDateFormat SDF_DATE=new SimpleDateFormat("yyyyMMdd");

    private static final String CONTRACT_UPLOAD_PATH="/upload/huanbei/contract/";


    public void lendFilePushSftp(String batchNo, String fileName, String fileType, String channel) throws RuntimeException{
        log.info("LendFileUploadService lendFilePushSftp doing...batchNo={},fileName={},fileType={},channel={}",
                batchNo,fileName,fileType,channel);

        List<TradeBatchFile> tradeBatchFiles = tradeBatchFileServiceImpl
                .findAllByChannelAndFileTypeAndBatchNo(channel, fileType, batchNo);
        if (tradeBatchFiles.isEmpty()) {
            log.info(">>>甜橙金融对账文件为空,忽略! batchNo:{},fileType:{}",new Object[] {batchNo,fileType});
            return ;
        } ;
        if (tradeBatchFiles.size() > 1) log.warn(">>>警告,甜橙金融对账文件不应该有多个 , fileType:"+fileType+";batchNo:"+batchNo);
        TradeBatchFile batchFile = tradeBatchFiles.get(0);
        TradeBatchDetailFile batchDetailFile = tradeBatchDetailFileServiceImpl
                .findAllByChannelAndBatchUuid(channel, batchFile.getFileUuid());
        if (null == batchDetailFile) {
            log.info("甜橙金融对账文件内容为空,忽略! batchNo:{},fileType:{},channel:{}",new Object[] {batchNo,fileType,channel});
            return ;
        }
//        List context= JSONObject.parseArray(batchDetailFile.getContext());
//        if (context.isEmpty()) {
//            log.info(">>JSON序列化对象为空,value:{}",new Object[] {batchDetailFile.getContext()});
//            return ;
//        };

        ///// 20210726之后context存 “桶:oss路径”
        String contextStr = batchDetailFile.getContext() ;
        if (contextStr.startsWith(bucketName)) {
            String[] contextArray = contextStr.split(":");
            InputStream is = ossService.downloadFile(contextArray[0],
                    contextArray[1]);
            contextStr = IOUtils.toString(is);
            if (is != null) {
                try {
                    is.close();
                } catch (IOException e) {
                    log.error(" io close error ",e);
                }
            }
        }
        JSONArray context = JSONArray.parseArray(contextStr);
        if (context.isEmpty()) {
            log.info(">>JSON序列化对象为空,value:{}",new Object[] {batchDetailFile.getContext()});
            return ;
        }

        Iterator<Object> it = context.iterator();
        List<Map> ordersMap=new ArrayList<>();
        List<String> ordersList=new ArrayList<>();
        while (it.hasNext()) {
            JSONArray data=(JSONArray)it.next() ;
            if(data.size()>0){
                Map map=new HashMap();
                //取订单号
                String inOrderNo=String.valueOf(data.get(1));
                if(ordersList.contains(inOrderNo)){
                    continue;
                }
                // get lendOrder
                log.info("lendFilePushSftp queryByOrderNoAndChannel... inOrderNo={},channel={}",inOrderNo,channel);
                LendOrder lendOrder=lendOrderWrapMapper.queryByOrderNoAndChannel(inOrderNo,channel);
                if(lendOrder!=null){
                    map.put("outOrderNo",data.get(0));
                    map.put("inOrderNo",inOrderNo);
                    map.put("uid",lendOrder.getUid());
                    map.put("channel",channel);
                    map.put("batchNo",batchNo);
                    ordersMap.add(map);
                    ordersList.add(inOrderNo);
                }
            }
        }
        // upload pdf
        this.uploadLendFile(ordersMap,channel);
    }

    //上传文件
    private void uploadLendFile(List<Map> ordersMap,String channel) throws RuntimeException{
        log.info("LendFileUploadService uploadLendFile...ordersMap={}",ordersMap);
        if(CollectionUtils.isNotEmpty(ordersMap)){
//           String date=SDF_DATE.format(new Date());
            // SFTP 连接 ..
            FtpSupport ftpSupport = new SftpCommons();
            try{
                ftpSupport.connect(yzfFilePushPropertiesConfig.getServiceIp(), yzfFilePushPropertiesConfig.getServicePort(),
                        yzfFilePushPropertiesConfig.getUser(), yzfFilePushPropertiesConfig.getPws());
                log.info("打开sftp成功！");
            }catch(RuntimeException e){
                log.error("yzf sftp 连接失败",e);
                throw new RuntimeException("yzf sftp 连接失败",e);
            }

            JSONObject channelParams=configs.getChannelParams().get(channel);
            if(null==channelParams){
                log.warn("签章协议上传渠道:{}不存在..",channel);
                throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR);
            }
            List<String> sceneCodes=JSONArray.parseArray(channelParams.getJSONArray("sceneCodes").toJSONString(),String.class);
            try {
                for(Map map:ordersMap){
                    String batchNo=String.valueOf(map.get("batchNo"));

                    String fileDate;
                    try {
                        fileDate= DateUtil.getDateAddN(batchNo,-1);
                    } catch (Exception e) {
                        log.error("解析日期异常." ,e);
                        throw new RuntimeException("解析日期异常." ,e);
                    }

                    String outOrderNo=String.valueOf(map.get("outOrderNo"));
                    String inOrderNo=String.valueOf(map.get("inOrderNo"));
                    if(CollectionUtils.isNotEmpty(sceneCodes)){
                        for(String sceneCode:sceneCodes){
                            String serial=null;
//                            if(SceneCodeEnum.LOAN_STEP.name().equals(sceneCode)){
//                                serial=inOrderNo;
//                            }
                            // 获取签章协议
                            List<SnapshotResponse> snapshotResponseList=this.getSnapshotsByScene("hb",serial,null,String.valueOf(map.get("uid")),
                                    sceneCode,"api",String.valueOf(map.get("channel")));
                            log.info("uploadLendFile getSnapshotsByScene...inOrderNo={},snapshotResponseList={}",inOrderNo,JSONObject.toJSONString(snapshotResponseList));
                            if(CollectionUtils.isNotEmpty(snapshotResponseList)){
                                String ftpPath=CONTRACT_UPLOAD_PATH+fileDate+"/";
                                ftpSupport.mkdirs(ftpPath);
                                for(SnapshotResponse snapshotResponse:snapshotResponseList){

                                    if(SceneCodeEnum.LOAN_STEP.name().equals(sceneCode)){
                                        Map paramsMap=JSONObject.parseObject(snapshotResponse.getParams(),Map.class);
                                        if(!inOrderNo.equals(snapshotResponse.getBizSerial())
                                                && (paramsMap==null || !inOrderNo.equals(paramsMap.get("contractNoNew")))){
                                            log.info("yzf非本订单协议，忽略...inOrderNo={},snapshotResponse={}",inOrderNo,JSONObject.toJSON(snapshotResponse));
                                            continue;
                                        }
                                    }

                                    String bucketName= snapshotResponse.getBucketName();
                                    if(StringUtils.isEmpty(bucketName)){
                                        log.warn("esign oss bucketName is null.snapshotResponse={}",JSONObject.toJSON(snapshotResponse));
                                        bucketName=configs.getEsignOssBucketName();
                                    }

                                    String filePath=snapshotResponse.getFilePath();
                                    String pdfName=snapshotResponse.getName();
                                    String templateCode=snapshotResponse.getTemplateCode();
                                    InputStream inputStream=null;
                                    try {
                                        inputStream = ossService.downloadFile(bucketName,filePath);
                                        String fileName=ftpPath+outOrderNo+"_"+fileDate+"_"+pdfName+"_"+templateCode+".pdf";
                                        // 采用默认的传输模式：OVERWRITE
                                        ftpSupport.put(inputStream,fileName);
                                        log.info("uploadLendFile 上传成功...fileName={}",fileName);
                                        inputStream.close();
                                    } catch (IOException e) {
                                        log.error("LendFileUploadService uploadLendFile call oss exception.bucketName={},filePath={}",bucketName,filePath,e);
                                        throw new RuntimeException("yzf oss downloadFile or ftpSupport put exception",e);
                                    }finally {
                                        try {
                                            if(null!=inputStream){
                                                inputStream.close();
                                            }
                                        } catch (IOException e) {
                                            log.error("关闭流异常",e);
//                                            throw new RuntimeException("yzf sftp 关闭流异常",e);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                log.error("LendFileUploadService uploadLendFile exception.ordersMap={}",ordersMap,e);
                throw new RuntimeException("yzf sftp upload exception",e);
            }finally {
                ftpSupport.disconnect();
            }
        }
    }


    // 获取文件 oss 信息
    public List<SnapshotResponse> getSnapshotsByScene(String source,String serial,String templateCode,
                         String uid,String sceneCode,String fromApp,String channel){
        return esignFeignClient.snapshotsByScene(source,serial,
                templateCode,uid,sceneCode,fromApp,channel);
    }






}
