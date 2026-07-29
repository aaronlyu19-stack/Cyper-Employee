package cn.caijiajia.channelcore.difference.yzf.service;

import static cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant.FILE_TYPE_REPAY;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.csv.QuoteMode;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchDetailFile;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import cn.caijiajia.channelcore.difference.yzf.config.YzfFilePushPropertiesConfig;
import cn.caijiajia.channelcore.difference.yzf.config.YzfFilePushPropertiesConfig.YzfFilePushObj;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.processor.pipeline.YzfFilePushSftpPipeline;
import cn.caijiajia.channelcore.enums.TradeBatchFileTransfer;
import cn.caijiajia.channelcore.enums.TradeBatchProcessStatusEnum;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.CommonPipelineServiceImpl;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchDetailFileService;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchFileService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.localized.TradeBatchDetailFileService;
import cn.caijiajia.channelcore.service.localized.TradeBatchFileService;
import cn.caijiajia.channelcore.utilities.ftp.FtpSupport;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.cloud.service.oss.api.model.ObjectMetadata;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.StrUtil;
import io.micrometer.core.instrument.util.IOUtils;


@Service
public class FilePushDataReadService {
	protected Logger logger = LoggerFactory.getLogger(this.getClass());
    @Value("${caijiajia.aliyun.oss.objStore.bucketName}")
    private String bucketName;
    @Autowired
    private OssService ossService;
    @Autowired
    private ILendBasicService lendBasicServiceImpl;
    @Autowired
    private TradeBatchFileService tradeBatchFileService;
    @Autowired
    private TradeBatchDetailFileService tradeBatchDetailFileService;
    @Autowired
    private CommonPipelineServiceImpl commonPipelineServiceImpl;
    @Autowired
    private YzfFilePushSftpPipeline yzfFilePushSftpPipeline;
    @Autowired
    private ITradeBatchDetailFileService tradeBatchDetailFileServiceImpl;
    @Autowired
    private ITradeBatchFileService tradeBatchFileServiceImpl;   
    @Autowired
    private YzfFilePushPropertiesConfig yzfFilePushPropertiesConfig;
	@Autowired
	private RepayOrderWrapMapper repayOrderWrapMapper;

	private static final String DATE_FORMAT_YYYY_MM_DD="yyyyMMdd";
    
//    @Transactional
    public void filePushSftp (String batchNo, String fileName, String fileType, String channel) 
    		throws RuntimeException{
    	List<TradeBatchFile> tradeBatchFiles = tradeBatchFileServiceImpl
    			                     .findAllByChannelAndFileTypeAndBatchNo(channel, fileType, batchNo);
    	if (tradeBatchFiles.isEmpty()) {
    		logger.info(">>>甜橙金融对账文件为空,忽略! batchNo:{},fileType:{}",new Object[] {batchNo,fileType});
    		return ;
    	} ;
    	if (tradeBatchFiles.size() > 1) logger.warn(">>>警告,甜橙金融对账文件不应该有多个,fileType={},batchNo={}",fileType,batchNo);
    	TradeBatchFile batchFile = tradeBatchFiles.get(0);
    	TradeBatchDetailFile batchDetailFile = tradeBatchDetailFileServiceImpl
    			                   .findAllByChannelAndBatchUuid(channel, batchFile.getFileUuid());
    	if (null == batchDetailFile) {
    		logger.info("甜橙金融对账文件内容为空,忽略! batchNo:{},fileType:{},channel:{}",batchNo,fileType,channel);
    		return ;
    	} ;
    	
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
					logger.error(" io close error ",e);
				}
    		}
    	};
    	
    	JSONArray context = JSONArray.parseArray(contextStr);
    	if (context.isEmpty()) {
    		logger.info(">>JSON序列化对象为空,value:{}",batchDetailFile.getContext());
    		return ;
    	};
       
        //////
        YzfFilePushObj filePush = null ; //当前文件 properties配置
        for (YzfFilePushObj yzfFilePushObj : 
        	yzfFilePushPropertiesConfig.getYzfFilePushList()) {
        	if(yzfFilePushObj.getFileType().equals(fileType)) {
        		filePush = yzfFilePushObj;
        		break ;
        	} ;
		} ;
    	////// SFTP 连接 ..
    	FtpSupport ftpSupport = new SftpCommons();
        try{
          ftpSupport.connect(yzfFilePushPropertiesConfig.getServiceIp(), yzfFilePushPropertiesConfig.getServicePort(), 
        		   yzfFilePushPropertiesConfig.getUser(), yzfFilePushPropertiesConfig.getPws());
           logger.info("打开sftp成功！");
        }catch(RuntimeException e){
             throw e ;
        } ;
		/////插入头
		context.add(0, JSONArray.parseArray(filePush.getFileHead()));
    	Iterator<Object> it = context.iterator() ;
    	int index = 0 ;
    	CSVPrinter csvPrinter = null ;

		String fileDate;
		try {
			fileDate=DateUtil.getDateAddN(batchNo,-1);
		} catch (Exception e) {
			logger.error("解析日期异常." ,e);
			throw new RuntimeException("解析日期异常." ,e);
		}

		String localTempFilePath = String.format("%s/%s",yzfFilePushPropertiesConfig.getTmpfilePath(),
    			String.format(filePush.getToDirectoryFilePrefix(), fileDate));
    	try {
    		BufferedWriter buffer = Files.newBufferedWriter(Paths.get(localTempFilePath),Charset.forName("UTF-8"));
    		while (it.hasNext()) {
        		JSONArray con_data=(JSONArray)it.next() ;
        		//////////
        		Object[] values = con_data.toArray(new Object[con_data.size()-1]);
        		if (index == 0) {
    			    csvPrinter = new CSVPrinter(buffer, CSVFormat.DEFAULT.withQuote(null).withQuoteMode(QuoteMode.ALL_NON_NULL));
        		} ;
        		csvPrinter.printRecord(values);
        		index++ ;
    		} ;
    		csvPrinter.flush();
		} catch (Exception e) {
			logger.error("生成CSV文件异常." ,e);
			throw new RuntimeException("生成CSV文件异常." ,e);
		} ;
    	
        FileInputStream stpPutInp = null;
        File file = new File(localTempFilePath);
		try {
			logger.info("开始上传文件,本地文件:{}",localTempFilePath);
			stpPutInp = new FileInputStream(file);
			String dst = String.format("%s%s",filePush.getToDirectory()
					,String.format(filePush.getToDirectoryFilePrefix(), fileDate));
			ftpSupport.put(stpPutInp, dst);
			logger.info("上传文件成功 dst:{}",dst);
			file.delete();
			stpPutInp.close();
			ftpSupport.disconnect();
		} catch (RuntimeException e) {
			throw e;
		} catch (Exception e) {
			throw new RuntimeException("操作文件异常",e) ;
		}  finally {
			try {
				if (stpPutInp!=null)stpPutInp.close();
			} catch (IOException e) {
				logger.error("关闭流异常",e);
			} ;
			file.delete();
			ftpSupport.disconnect();
		} ;
		/////持久化更新
		TradeBatchFile updatebatchFile = new TradeBatchFile();
		updatebatchFile.setId(batchFile.getId());
		updatebatchFile.setUpdatedAt(new Date());
		updatebatchFile.setProcessStatus(TradeBatchProcessStatusEnum.S.name());
		tradeBatchFileService.updateByPrimaryKeySelective(updatebatchFile);
		
    } ;
    
    @Transactional(transactionManager = "transactionManager")
	public void readFileDataPersistence (String batchNo , String fileOssBuketName ,
			String fileName , String fileType , String ossAddress) throws RuntimeException {
		logger.info(">>>TCJR 解析 batchNo:{}, fileType:{}, buketNam:{}, fileName:{}, ossAddress:{}, ",
				batchNo,fileType,fileOssBuketName,fileName,ossAddress);
		//////
		List<TradeBatchFile> batchList=tradeBatchFileServiceImpl
				.findAllByChannelAndFileTypeAndBatchNo(YzfSystemConstant.RouteName_Code, fileType, batchNo);
		if (!batchList.isEmpty()) {
			logger.info(">>>TCJR 检测到 {},{},{} 已存在! 忽略.",fileType,fileName,batchNo);
			return ;
		}
		
		ObjectListing listing = ossService.listObjects(fileOssBuketName, ossAddress);
		if (listing.getObjectSummaries().isEmpty()) {
			logger.info(">>>TCJR 检测到 {},{} 内容为空! 忽略.",fileOssBuketName,ossAddress);
			return ;
		}
//		if (listing.getObjectSummaries().size() > 10) {
//			String err = StrUtil.format(">>>检测到{},{},size:{} 文件过多>10个 忽略.", fileOssBuketName,ossAddress,
//					listing.getObjectSummaries().size());
//			logger.error(err,new RuntimeException("非法的目录"));
//			return ;
//		}
		List<OSSObjectSummary> ossObjectSummaries = new ArrayList<>();
		for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
			if (ossAddress.equals(ossObjectSummary.getKey())) {
				logger.warn("TCJR 非文件路径舍弃,path={}", ossObjectSummary.getKey());
				continue;
			}
			ossObjectSummaries.add(ossObjectSummary);
		}

		if(CollectionUtils.isEmpty(ossObjectSummaries)){
			logger.warn(">>>TCJR 检测到 {},{} 内容为空!", fileOssBuketName, ossAddress);
		}
		logger.info("TCJR 文件对账文件数量.size={},fileType={}",ossObjectSummaries.size(),fileType);

		List<List<String>> data = new ArrayList<>();
		String contentMd5 = UUID.randomUUID().toString();
		for (OSSObjectSummary ossObjectSummary:listing.getObjectSummaries())
		{
			ObjectMetadata metadata = ossService.getObjectMetadata(ossObjectSummary.getBucketName(),ossObjectSummary.getKey());
			InputStream inputStream = null ;
			Reader reader = null ;
			try {
				logger.info(">>>>>开始下载OSS桶 , bucketName:{},key:{}",ossObjectSummary.getBucketName(),ossObjectSummary.getKey());
				inputStream = ossService.downloadFile(fileOssBuketName,ossObjectSummary.getKey());
				logger.info("TCJR 对账文件OSS fileType={},bucketName={},key={},metadata={}", fileType, ossObjectSummary.getBucketName(), ossObjectSummary.getKey(), JSON.toJSON(metadata));
				reader = new InputStreamReader(inputStream,"UTF-8");
				@SuppressWarnings("resource")
				CSVParser csvParser = new CSVParser(reader
						, CSVFormat.DEFAULT);
				int batchNoIndex = -1 ;
				for (CSVRecord csvRecord : csvParser) {
					////[渠道订单号,借据号,总期数]
					List<String> lineData = new ArrayList<>();
					Iterator<String> lineStr = csvRecord.iterator();
					batchNoIndex = csvRecord.size() - 1 ; // 批次号坐标
					int line_index = 0 ;
					while (lineStr.hasNext()) {
						String lineDataStr = lineStr.next();
					    ////提取 借据号 值
						if (line_index == 0) {
							///根据 借据号 获取第三方订单号
							LendOrder lendOrder = lendBasicServiceImpl.queryByOrderNoAndChannel(lineDataStr, 
									YzfSystemConstant.RouteName_Code);
							lendOrder = Optional.ofNullable(lendOrder).orElse(new LendOrder());
							lineData.add(StringUtils.defaultIfBlank(lendOrder.getSerial(), "未匹配到"));
						} ;
						///// 判断 ‘批次号’ 值是否与今天批次号相等
						if (batchNoIndex!=-1 && line_index == batchNoIndex 
								&& !(batchNo.equals(lineDataStr)))
						{
						    logger.info("{}文件内容批次号{}与当天批次号{}不相等",fileType,lineDataStr,batchNo);
							String logError = String.format("当前第%s行,发现批次号%s,与今天批次号%s不一致。忽略数据", 
									csvRecord.getRecordNumber(),lineDataStr,batchNo);
							logger.error(logError,new RuntimeException("当前行数据不是今天数据"));
							lineData.clear();/// 重置数据
							break ;
						};
						lineData.add(lineDataStr);

						//还款文件 还款单号
						if(FILE_TYPE_REPAY.equals(fileType) && line_index==2){
							String repayOrderNo=this.getRepayOrderNo(lineDataStr);
							lineData.add(repayOrderNo);
						}

						//还款文件 本次还款总金额
						if(FILE_TYPE_REPAY.equals(fileType) && line_index==9){
							int totalPay=this.getPayTotal(lineData);
							lineData.add(String.valueOf(totalPay));
						}
						line_index++ ;
					} ;
					if (!lineData.isEmpty()) {
						 data.add(lineData);
					} ;
				} ;
				reader.close();
				inputStream.close();
			} catch (Exception e) {
				logger.warn("解析文件异常" ,e);
				throw new RuntimeException("解析文件异常",e);
			} finally {
					try {
						if (null!=reader) reader.close();
						if (null!=inputStream) inputStream.close();
					} catch (IOException e) {
						logger.error("关闭流异常",e);
					} ;
			} ;
			if (data.isEmpty()) {
			    logger.info("file path {} 内容为空",ossObjectSummary.getKey());
				continue ;
			} ;

		} ;
		String accountStr = AliyunVaultContext.getAccount() ;
		String osskeyName = StrUtil.format("channelcore/batchfile/TCJR/{}/{}", batchNo,contentMd5);
		try {
			if (!accountStr.equals("default")) {
				AliyunVaultContext.setAccount("default");
			}
			ossService.uploadFile(bucketName, osskeyName, new ByteArrayInputStream(JSONArray.toJSONString(data).getBytes()),
					MediaType.APPLICATION_JSON_VALUE);
		} finally {
			AliyunVaultContext.setAccount(accountStr);
		} ;
		///////
		TradeBatchFile batchFile = new TradeBatchFile();
		batchFile.setAddress(fileOssBuketName+"/"+ossAddress);
		batchFile.setBatchNo(batchNo);
		batchFile.setChannel(YzfSystemConstant.RouteName_Code);
		batchFile.setCreatedAt(new Date());
		batchFile.setUpdatedAt(batchFile.getCreatedAt());
		batchFile.setFileName(fileName);
		batchFile.setFileType(fileType);
		batchFile.setFileUuid(contentMd5);
		batchFile.setProcessStatus(TradeBatchProcessStatusEnum.P.name());//处理中
		batchFile.setFileTransfer(TradeBatchFileTransfer.O.name());//文件是 [输出|输入]
		batchFile.setSuperiorNo(batchFile.getFileUuid());
		tradeBatchFileService.insert(batchFile);
		//////
		TradeBatchDetailFile batchDetail = new TradeBatchDetailFile();
		batchDetail.setBatchNo(batchFile.getBatchNo());
		batchDetail.setBatchUuid(batchFile.getFileUuid());
		batchDetail.setChannel(batchFile.getChannel());
		batchDetail.setCreatedAt(batchFile.getCreatedAt());
		batchDetail.setUpdatedAt(batchFile.getCreatedAt());
		batchDetail.setContext(StrUtil.format("{}:{}",bucketName,osskeyName));
		tradeBatchDetailFileService.insert(batchDetail);

		List<TradeBatchFile> batchFileList = tradeBatchFileServiceImpl
				.findAllByChannelAndFileTypeAndBatchNo(YzfSystemConstant.RouteName_Code, fileType, batchNo);
		if (null == batchFileList || batchFileList.isEmpty()) {
			logger.info(">>> 检测到 fileType:{} 文件为空! batchNo:{} 忽略.",fileType,batchNo);
			return ;
		} ;
		JSONObject facts = new JSONObject();
		facts.put("batchNo", batchNo);facts.put("fileName", fileName);
		facts.put("fileType", fileType);facts.put("channel", YzfSystemConstant.RouteName_Code);
		commonPipelineServiceImpl.pushPipeline(UUID.fastUUID().toString(), facts, yzfFilePushSftpPipeline);
	} ;


    private int getPayTotal(List<String> lineData) {
		//本次本金还款金额
    	int a1=lineData.get(6)==null?0:Integer.valueOf(lineData.get(6));

		//本次利息还款金额
		int a2=lineData.get(7)==null?0:Integer.valueOf(lineData.get(7));

		//本次担保费还款金额
		int a3=lineData.get(8)==null?0:Integer.valueOf(lineData.get(8));

		//本次提前结清手续费还款金额
		int a4=lineData.get(9)==null?0:Integer.valueOf(lineData.get(9));

		//本次罚息还款金额
		int a5=lineData.get(10)==null?0:Integer.valueOf(lineData.get(10));

		//本次滞纳金还款金额
		int a6=lineData.get(11)==null?0:Integer.valueOf(lineData.get(11));

		return a1+a2+a3+a4+a5+a6;

	}

	private String getRepayOrderNo(String innerSerial){
		RepayOrder repayOrder=repayOrderWrapMapper.queryByInnerSerial(innerSerial);
		return repayOrder==null?"未匹配到":repayOrder.getSerial();
	}
	
}
