package cn.caijiajia.channelcore.difference.liantong.service;

import static cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant.FILE_TYPE_LEND;
import static cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant.FILE_TYPE_REPAY;
import static cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant.RouteName_Code;
import static cn.caijiajia.channelcore.utils.DateUtil.getDateTimeForyyyyMMddHHmmss;

import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import cn.caijiajia.channelcore.difference.liantong.entity.webvo.repay.LiantongRepayBO;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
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
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchDetailFile;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import cn.caijiajia.channelcore.difference.liantong.config.LiantongFilePushPropertiesConfig;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.userinfo.LiantongUserLendAndRepayInfo;
import cn.caijiajia.channelcore.difference.liantong.processor.pipeline.LiantongFilePushSftpPipeline;
import cn.caijiajia.channelcore.enums.TradeBatchFileTransfer;
import cn.caijiajia.channelcore.enums.TradeBatchProcessStatusEnum;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.CommonPipelineServiceImpl;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchDetailFileService;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchFileService;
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
public class LiantongFilePushDataService {
	protected Logger logger = LoggerFactory.getLogger(this.getClass());
	@Value("${caijiajia.aliyun.oss.objStore.bucketName}")
	private String bucketName;
	@Autowired
	private OssService ossService;
	@Autowired
	private TradeBatchFileService tradeBatchFileService;
	@Autowired
	private TradeBatchDetailFileService tradeBatchDetailFileService;
	@Autowired
	private CommonPipelineServiceImpl commonPipelineServiceImpl;
	@Autowired
	private LiantongFilePushSftpPipeline liantongFilePushSftpPipeline;
	@Autowired
	private ITradeBatchDetailFileService tradeBatchDetailFileServiceImpl;
	@Autowired
	private ITradeBatchFileService tradeBatchFileServiceImpl;
	@Autowired
	private LiantongFilePushPropertiesConfig liantongFilePushPropertiesConfig;
	@Autowired
	private RepayOrderWrapMapper repayOrderWrapMapper;
	@Autowired
	private LendOrderWrapMapper lendOrderWrapMapper;
	@Autowired
	private LendOrderExtWrapMapper lendOrderExtWrapMapper;

	private static final String DIVIDE_NUM="100";
	public static final String SIMPLE_DATE_TIME_FORMAT_ONE= "yyyyMMddHHmmss";


	/**
	 * 上传文件
	 * @param batchNo
	 * @param fileName
	 * @param fileType
	 * @param channel
	 * @throws RuntimeException
	 */
	@Transactional(transactionManager = "transactionManager")
	public void filePushSftp (String batchNo, String fileName, String fileType, String channel)
			throws RuntimeException{
		List<TradeBatchFile> tradeBatchFiles = tradeBatchFileServiceImpl
				.findAllByChannelAndFileTypeAndBatchNo(channel, fileType, batchNo);
		if (tradeBatchFiles.isEmpty()) {
			logger.info(">>>tradeBatchFile WYD对账文件为空,忽略! batchNo:{},fileType:{}",batchNo,fileType);
			return ;
		} ;
		if(tradeBatchFiles.size() > 1){
			logger.warn(">>>警告,WYD对账文件不应该有多个,fileType:{},batchNo:{}",fileType,batchNo);
		}
		TradeBatchFile batchFile = tradeBatchFiles.get(0);
		TradeBatchDetailFile batchDetailFile = tradeBatchDetailFileServiceImpl
				.findAllByChannelAndBatchUuid(channel, batchFile.getFileUuid());
		if (null == batchDetailFile) {
			logger.info("tradeBatchDetailFile WYD对账文件内容为空,忽略! batchNo:{},fileType:{},channel:{}",batchNo,fileType,channel);
			return ;
		} ;

		String contextStr = batchDetailFile.getContext() ;
		if (contextStr.startsWith(bucketName)) {
			String[] contextArray = contextStr.split(":");
			InputStream is = ossService.downloadFile(contextArray[0],
					contextArray[1]);
			contextStr = IOUtils.toString(is);
			logger.info("wyd contextArray={},contextStr={}",contextArray,contextStr);
			if (is != null) {
				try {
					is.close();
				} catch (IOException e) {
					logger.error(" io close error ",e);
				}
			}
		};

		JSONArray context = JSONArray.parseArray(contextStr);
		logger.info("WYD JSONArray context={}",JSONObject.toJSON(context));
		if (context.isEmpty()) {
			logger.info(">>WYD JSON序列化对象为空,value:{}",batchDetailFile.getContext());
//    		return ;
		};

		//////
		LiantongFilePushPropertiesConfig.LiantongFilePushObj filePush = null ; //当前文件 properties配置
		for (LiantongFilePushPropertiesConfig.LiantongFilePushObj liantongFilePushObj :
				liantongFilePushPropertiesConfig.getLiantongFilePushList()) {
			if(liantongFilePushObj.getFileType().equals(fileType)) {
				filePush = liantongFilePushObj;
				break ;
			} ;
		} ;
		////// SFTP 连接 ..
		FtpSupport ftpSupport = new SftpCommons();
		try{
			ftpSupport.connect(liantongFilePushPropertiesConfig.getServiceIp(), liantongFilePushPropertiesConfig.getServicePort(),
					liantongFilePushPropertiesConfig.getUser(), liantongFilePushPropertiesConfig.getPws());
			logger.info("WYD打开sftp成功！");
		}catch(RuntimeException e){
			logger.error("WYD打开sftp异常",e);
		}

		String fileDate=this.getDateReduce(batchNo);

		//本地临时文件路径
		String localTempFilePath = String.format("%s/%s",liantongFilePushPropertiesConfig.getTmpfilePath(),
				String.format(filePush.getToDirectoryFilePrefix(), fileDate));
		BufferedWriter bufferedWriter=null;
		try {
			Iterator<Object> it = context.iterator() ;
			bufferedWriter = Files.newBufferedWriter(Paths.get(localTempFilePath),Charset.forName("UTF-8"));
			while (it.hasNext()) {
				String lineData=(String)it.next() ;
				logger.info("WYD bufferedWriter lineData={}",lineData);
				bufferedWriter.write(lineData);
				bufferedWriter.newLine();
			}
		} catch (Exception e) {
			logger.error("WYD 生成文件异常." ,e);
			throw new RuntimeException("生成文件异常." ,e);
		} finally {
			try {
				if (bufferedWriter != null) {
					bufferedWriter.close();
				}
			} catch (Exception e) {
				logger.error("关闭bufferedWriter异常." ,e);
			}
		}

		FileInputStream stpPutInp = null;
		File file = new File(localTempFilePath);
		try {
			logger.info("WYD 开始上传文件,本地文件:{}",localTempFilePath);
			stpPutInp = new FileInputStream(file);
			String ftpPath=String.format("%s%s/",filePush.getToDirectory(),fileDate);
			// dst 全路径 带文件格式
			String dst = String.format("%s%s",ftpPath,
					String.format(filePush.getToDirectoryFilePrefix(), fileDate));
			logger.info("WYD file push ftpPath={},dst={}",ftpPath,dst);
			// //创建目录
			ftpSupport.mkdirs(ftpPath);
			ftpSupport.put(stpPutInp, dst);
			logger.info("WYD 上传文件成功 dst:{}",dst);
			file.delete();
			stpPutInp.close();
			ftpSupport.disconnect();
		} catch (RuntimeException e) {
			throw e;
		} catch (Exception e) {
			throw new RuntimeException("WYD 操作文件异常",e) ;
		}  finally {
			try {
				if(stpPutInp!=null){
					stpPutInp.close();
				}
			} catch (IOException e) {
				logger.error("关闭流异常",e);
			}
			file.delete();
			ftpSupport.disconnect();
		} ;
		//持久化更新
		TradeBatchFile updatebatchFile = new TradeBatchFile();
		updatebatchFile.setId(batchFile.getId());
		updatebatchFile.setUpdatedAt(new Date());
		updatebatchFile.setProcessStatus(TradeBatchProcessStatusEnum.S.name());
		tradeBatchFileService.updateByPrimaryKeySelective(updatebatchFile);

	}

	/**
	 * 生成待上传文件
	 * @param batchNo
	 * @param fileOssBuketName
	 * @param fileName
	 * @param fileType
	 * @param ossAddress
	 * @throws RuntimeException
	 */
	@Transactional(transactionManager = "transactionManager")
	public void readFileDataPersistence (String batchNo , String fileOssBuketName ,
										 String fileName , String fileType , String ossAddress) throws RuntimeException {
		logger.info(">>>WYD 解析 batchNo:{}, fileType:{}, buketNam:{}, fileName:{}, ossAddress:{}, ",
				batchNo,fileType,fileOssBuketName,fileName,ossAddress);
		//////
		List<TradeBatchFile> batchList=tradeBatchFileServiceImpl
				.findAllByChannelAndFileTypeAndBatchNo(RouteName_Code, fileType, batchNo);
		if (!batchList.isEmpty()) {
			logger.info(">>>WYD 检测到 {},{},{} 已存在! 忽略.",fileType,fileName,batchNo);
			return ;
		}

		ObjectListing listing = ossService.listObjects(fileOssBuketName, ossAddress);
		if (listing.getObjectSummaries().isEmpty()) {
			logger.warn(">>>WYD 检测到 {},{} 内容为空!",fileOssBuketName,ossAddress);
			return;
		}

		List<OSSObjectSummary> ossObjectSummaries=new ArrayList<>();
		for (OSSObjectSummary ossObjectSummary:listing.getObjectSummaries()) {
			if(ossAddress.equals(ossObjectSummary.getKey())){
				logger.warn("WYD非文件路径舍弃,path={}",ossObjectSummary.getKey());
				continue;
			}
			ossObjectSummaries.add(ossObjectSummary);
		}

		if(CollectionUtils.isEmpty(ossObjectSummaries)){
			logger.warn(">>>WYD 检测到 {},{} 内容为空!", fileOssBuketName, ossAddress);
		}
		logger.info("WYD 文件对账文件数量.size={},fileType={}",ossObjectSummaries.size(),fileType);

		String contentMd5 = UUID.randomUUID().toString();
		List<String> dataList = new ArrayList<>();
		for (OSSObjectSummary ossObjectSummary : ossObjectSummaries) {
			ObjectMetadata metadata = ossService.getObjectMetadata(ossObjectSummary.getBucketName(),ossObjectSummary.getKey());

			InputStream inputStream = null ;
			Reader reader = null ;
			List<String> data = new ArrayList<>();
			try {
				logger.info(">>>>>WYD 开始下载OSS桶 , bucketName:{},key:{}",ossObjectSummary.getBucketName(),ossObjectSummary.getKey());
				inputStream = ossService.downloadFile(fileOssBuketName,ossObjectSummary.getKey());
				reader = new InputStreamReader(inputStream,"UTF-8");
				@SuppressWarnings("resource")
				CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
				logger.info("WYD csvParser.getRecordNumbe={},fileType={}",csvParser.getRecordNumber(),fileType);
				//借款
				if(FILE_TYPE_LEND.equals(fileType)){
					data=this.handleLendData(csvParser,batchNo,fileType);
				}

				//还款
				if(FILE_TYPE_REPAY.equals(fileType)){
					data=this.handleRepayData(csvParser,batchNo,fileType);
				}
				if (CollectionUtils.isNotEmpty(data)) {
					dataList.addAll(data);
				}
				reader.close();
				inputStream.close();
			} catch (Exception e) {
				logger.warn("WYD解析文件异常" ,e);
				throw new RuntimeException("WYD解析文件异常",e);
			} finally {
				try {
					if (null!=reader){
						reader.close();
					}
					if (null!=inputStream){
						inputStream.close();
					}
				} catch (IOException e) {
					logger.error("WYD关闭流异常",e);
				}
			}
		}

		logger.info("WYD 文件对账记录数量.size={},fileType={}",dataList.size(),fileType);

		String accountStr = AliyunVaultContext.getAccount() ;
		String osskeyName = StrUtil.format("channelcore/batchfile/WYD/{}/{}", batchNo,contentMd5);
		try {
			if (!accountStr.equals("default")) {
				AliyunVaultContext.setAccount("default");
			}
			ossService.uploadFile(bucketName, osskeyName, new ByteArrayInputStream(JSONArray.toJSONString(dataList).getBytes()),
					MediaType.APPLICATION_JSON_VALUE);
		} finally {
			AliyunVaultContext.setAccount(accountStr);
		}
		///////
		TradeBatchFile batchFile = new TradeBatchFile();
		batchFile.setAddress(fileOssBuketName+"/"+ossAddress);
		batchFile.setBatchNo(batchNo);
		batchFile.setChannel(LiantongSystemConstant.RouteName_Code);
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
				.findAllByChannelAndFileTypeAndBatchNo(LiantongSystemConstant.RouteName_Code, fileType, batchNo);
		if (null == batchFileList || batchFileList.isEmpty()) {
			logger.info(">>>WYD 检测到 fileType:{} 文件为空! batchNo:{} 忽略.",fileType,batchNo);
			return ;
		} ;
		JSONObject facts = new JSONObject();
		facts.put("batchNo", batchNo);facts.put("fileName", fileName);
		facts.put("fileType", fileType);facts.put("channel", LiantongSystemConstant.RouteName_Code);
		commonPipelineServiceImpl.pushPipeline(UUID.fastUUID().toString(), facts, liantongFilePushSftpPipeline);
	} ;


	/** 借（放）款明细处理 */
	private List<String> handleLendData(CSVParser csvParser	,String batchNo ,String fileType) throws Exception{
		List<String> data = new ArrayList<>();
		// 序号
		int serialNo = 0;
		for (CSVRecord csvRecord : csvParser) {
			logger.info("WYD handleLendData doing...");

			// 明细每行数据
			Object[] lineData = new Object[20];
			Iterator<String> lineStr = csvRecord.iterator();
			// 转list
			List<String> lineList = this.transList(lineStr);
			logger.info("WYD handleRepayData batchNo={},fileType={},lineList={}",batchNo,fileType,lineList);
			// 批次号坐标
			int batchNoIndex = csvRecord.size() - 1;
			if (!(batchNo.equals(lineList.get(batchNoIndex)))) {
				logger.info("WYD {}文件内容批次号{}与当天批次号{}不相等", fileType, lineList.get(batchNoIndex), batchNo);
				String logError = String.format("当前第%s行,发现批次号%s,与今天批次号%s不一致。忽略数据",
						csvRecord.getRecordNumber(), lineList.get(batchNoIndex), batchNo);
				logger.error(logError, new RuntimeException("当前行数据不是今天数据"));
				break;
			}
			String innerLendOrderId=lineList.get(0);
			//用户借还款信息
			LiantongUserLendAndRepayInfo liantongUserLendAndRepayInfo=this.getUserLendAndRepayInfo(innerLendOrderId,"");
			//沃支付借款订单号
			lineData[0] = liantongUserLendAndRepayInfo.getOutLendOrderId();

			//合作方借款订单/借款编号
			lineData[1] = lineList.get(0);

			//状态
			lineData[2] ="S";

			//失败原因
			lineData[3] = "";

			//放款成功/失败时间
			lineData[4] = new SimpleDateFormat(SIMPLE_DATE_TIME_FORMAT_ONE).format(liantongUserLendAndRepayInfo.getLentTime());

			//放款金额
			lineData[5] = NumberUtil.divide(lineList.get(2),DIVIDE_NUM,2);

			//放款银行卡号   liantongUserLendAndRepayInfo.getBankCardNo()    lineList.get(5)
			lineData[6] =liantongUserLendAndRepayInfo.getBankCardNo();

			//分期期数  liantongUserLendAndRepayInfo.getStage()
			lineData[7] = lineList.get(6);

			//资金方编码   liantongUserLendAndRepayInfo.getAssetId()
			lineData[8] =35;

			//还款方式
			//	10-等额本金
			//	20-等额本息
			//	30-先息后本
			//	40-等本等息
			//	50-等额还款
			lineData[9] = "20";

			//分期利率
			lineData[10] = lineList.get(3);

			//利率类型
			//  1=年利率
			//  2=季利率
			//  3=月利率
			//  4=周利率
			//  5=日利率
			//  6=期利率
			lineData[11] = "1";

			//保费费率
			lineData[12] = "0";

			//保费类型
			lineData[13] = "";

			//错误编码(线下约定)
			lineData[14] = "";

			//综合利率
			lineData[15] = "";

			//综合利率类型
			lineData[16] = "";

			//借据类型，区分首借复借
			lineData[17] = "";

			//实际放款资方名称
			lineData[18] = "";

			//一键用信标识
			lineData[19] = "";

			data.add(this.addDelimiter(Arrays.asList(lineData),"|"));
			serialNo++;
		}
		logger.info("WYD 借款文件数据data={}",data);
		List<String> result = new ArrayList<>();

		//首行数据
		List<Object> firstLineData = new ArrayList<>();
		firstLineData.add("D");
		firstLineData.add(this.getDateReduce(batchNo));
		result.add(this.addDelimiter(firstLineData,"|"));
		result.addAll(data);
		//尾行数据
		List<Object> endLineData = new ArrayList<>();
		endLineData.add("end");
		endLineData.add(serialNo);
		result.add(this.addDelimiter(endLineData,"|"));

		logger.info("WYD 借款文件数据result={}",result);
		return result;
	}


	/** 还款明细处理 */
	private List<String> handleRepayData(CSVParser csvParser,String batchNo ,String fileType) throws Exception{
		List<String> data=new ArrayList<>();
		// 序号
		int serialNo=0;
		// 还款明细
		Map<String,LiantongRepayBO> map=this.handlePayData(csvParser,batchNo,fileType);

		Iterator<Map.Entry<String, LiantongRepayBO>> iterator = map.entrySet().iterator();
		while (iterator.hasNext()){
			Map.Entry<String, LiantongRepayBO> entry=iterator.next();
			//还呗还款交易号
			String innerRepaySerial=entry.getKey();
			LiantongRepayBO liantongRepayBO=entry.getValue();

			// 明细每行数据
			Object[] lineData = new Object[8];

			//还呗借款单号
			String innerLendOrderId=liantongRepayBO.getOrderNo();

			//用户借还款信息
			LiantongUserLendAndRepayInfo liantongUserLendAndRepayInfo=this.getUserLendAndRepayInfo(innerLendOrderId,innerRepaySerial);

			//外部借款单号
			String loanNo=liantongUserLendAndRepayInfo.getOutLendOrderId();

			//沃支付还款订单号
			lineData[0]=liantongUserLendAndRepayInfo.getOutRepaySerial();

			//合作方还款单号
			lineData[1]= MD5Util.md5Hex(innerRepaySerial);

			//状态
			lineData[2]="S";

			//失败原因
			lineData[3]="";

			//还款时间
			lineData[4]=liantongRepayBO.getRepayTime();

			//还款模式
			lineData[5]=this.getRepayType(liantongUserLendAndRepayInfo.getRepayFrom());

			//还款总金额
			lineData[6]=liantongRepayBO.getOrderAmount();

			//还款明细
			lineData[7]=JSONObject.toJSONString(this.getRepayInfo(loanNo,liantongRepayBO.getStageInfoList()));

			data.add(this.addDelimiter(Arrays.asList(lineData),"|"));
			serialNo++;
		}
		logger.info("WYD 还款文件数据data={}",data);
		List<String> result = new ArrayList<>();

		//首行数据
		List<Object> firstLineData = new ArrayList<>();
		firstLineData.add("D");
		firstLineData.add(this.getDateReduce(batchNo));
		result.add(this.addDelimiter(firstLineData,"|"));
		result.addAll(data);
		//尾行数据
		List<Object> endLineData = new ArrayList<>();
		endLineData.add("end");
		endLineData.add(serialNo);
		result.add(this.addDelimiter(endLineData,"|"));

		logger.info("WYD 还款文件数据result={}",result);
		return result;
	}

	//处理还款明细
	private Map<String,LiantongRepayBO> handlePayData(CSVParser csvParser,String batchNo,String fileType) throws Exception{
		Map<String,LiantongRepayBO> map=new HashMap();
		for (CSVRecord csvRecord : csvParser) {
			Iterator<String> lineStr = csvRecord.iterator();
			// 转list
			List<String> lineList=this.transList(lineStr);

			logger.info("WYD handleRepayData batchNo={},fileType={},lineList={}",batchNo,fileType,lineList);
			int batchNoIndex = lineList.size() - 1 ; // 批次号坐标

			///// 判断 ‘批次号’ 值是否与今天批次号相等
			if (!(batchNo.equals(lineList.get(batchNoIndex)))) {
				logger.info("WYD {}文件内容批次号{}与当天批次号{}不相等",fileType,lineList.get(batchNoIndex),batchNo);
				String logError = String.format("当前第%s行,发现批次号%s,与今天批次号%s不一致。忽略数据",
						csvRecord.getRecordNumber(),lineList.get(batchNoIndex),batchNo);
				logger.error(logError,new RuntimeException("当前行数据不是今天数据"));
				break ;
			}

			//借款单号
			String orderNo=lineList.get(0);
			//还款单号
			String repayNo=lineList.get(2);
			//
			LiantongRepayBO liantongRepayBO=
					map.get(repayNo)==null?new LiantongRepayBO():map.get(repayNo);

			//内部借款订单号
			liantongRepayBO.setOrderNo(orderNo);
			//内部还款单号
			liantongRepayBO.setInnerRepaySerial(repayNo);
			//还款时间
			liantongRepayBO.setRepayTime(DateUtil.getDateTimeForyyyyMMddHHmmss(lineList.get(3)));
			//当期还款金额
			Integer stageAmount=this.transToInteger(lineList.get(4))
					+this.transToInteger(lineList.get(5))
					+this.transToInteger(lineList.get(6))
					+this.transToInteger(lineList.get(7))
					+this.transToInteger(lineList.get(8))
					+this.transToInteger(lineList.get(9));
			BigDecimal stageAmountByYuan=NumberUtil.divide(String.valueOf(stageAmount),DIVIDE_NUM,2);

			List<LiantongRepayBO.StageInfo> stageInfoList=
					CollectionUtils.isEmpty(liantongRepayBO.getStageInfoList())?new ArrayList<>():liantongRepayBO.getStageInfoList();
			stageInfoList.add(
					LiantongRepayBO.StageInfo.builder()
							.amount(stageAmountByYuan)
							.installmentNo(lineList.get(1))
							.build()
			);
			liantongRepayBO.setStageInfoList(stageInfoList);
			liantongRepayBO.setOrderAmount(
					((liantongRepayBO.getOrderAmount()==null?new BigDecimal(0):liantongRepayBO.getOrderAmount()).add(stageAmountByYuan)).setScale(2)
			);
			map.put(repayNo,liantongRepayBO);
		}
		return map;
	}


	private List<String> transList(Iterator<String> lineStr){
		List<String> list=new ArrayList<>();
		while (lineStr.hasNext()) {
			list.add(lineStr.next());
		}
		return list;
	}


	/**
	 *
	 * @param innerLendOrderNo
	 * @param innerRepaySerial
	 * @return
	 * 			还呗借据流水号   外部借据号
	 * 			还呗还款流水号   外部还款流水号
	 *
	 */
	private LiantongUserLendAndRepayInfo getUserLendAndRepayInfo(String innerLendOrderNo, String innerRepaySerial){
		String channel=RouteName_Code;
		logger.info("WYD getUserLendAndRepayInfo params:innerLendOrderNo={},innerRepaySerial={},channel={}",innerLendOrderNo,innerRepaySerial,channel);
		LiantongUserLendAndRepayInfo liantongUserLendAndRepayInfo= LiantongUserLendAndRepayInfo.builder()
				.innerLendOrderId(innerLendOrderNo)
				.innerRepaySerial(innerRepaySerial)
				.build();

		//借款
		if(StringUtils.isNotEmpty(innerLendOrderNo)){
			LendOrder lendOrder= lendOrderWrapMapper.queryByOrderNoAndChannel(innerLendOrderNo,channel);
			if(lendOrder!=null){
				//用户id
				liantongUserLendAndRepayInfo.setUserNo(lendOrder.getCuid());
				//外部借款订单号
				liantongUserLendAndRepayInfo.setOutLendOrderId(lendOrder.getSerial());
				//银行卡号
				liantongUserLendAndRepayInfo.setBankCardNo(lendOrder.getBankCardNo());
				//期数
				liantongUserLendAndRepayInfo.setStage(lendOrder.getStage());
				//资方id
				LendOrderExt lendOrderExt=lendOrderExtWrapMapper.queryExtBySerialAndChannel(lendOrder.getSerial(),channel);
				liantongUserLendAndRepayInfo.setAssetId(lendOrderExt==null?"":lendOrderExt.getAssetId());
				//放款时间
				liantongUserLendAndRepayInfo.setLentTime(lendOrder.getLentTime());
			}
		}

		// 还款信息
		if(StringUtils.isNotEmpty(innerRepaySerial)){
			RepayOrder repayOrder=repayOrderWrapMapper.queryByInnerSerial(innerRepaySerial);
			if( null!=repayOrder){
				//用户id
				liantongUserLendAndRepayInfo.setUserNo(repayOrder.getCuid());
				//外部还款订单号
				liantongUserLendAndRepayInfo.setOutRepaySerial(repayOrder.getSerial());
				//还款来源
				liantongUserLendAndRepayInfo.setRepayFrom(repayOrder.getRepayFrom());
			}
		}
		logger.info("WYD getUserLendAndRepayInfo vivoUserLendAndRepayInfo={}",JSONObject.toJSON(liantongUserLendAndRepayInfo));
		return liantongUserLendAndRepayInfo;
	}


	private String addDelimiter(List<Object> list,String delimiter){
		String result= StringUtils.join(list.toArray(),delimiter);
		logger.info("WYD 对账文件处理 list:{},delimiter:{},result={}",list,delimiter,result);
		return result;
	}

	/**
	 * 还款明细
	 * @param loanNo 借款单号
	 * @param infoList 分期明细
	 *
	 */
	private List getRepayInfo(String loanNo,List<LiantongRepayBO.StageInfo> infoList){
		Map result=new HashMap();

		result.put("info",infoList);
		result.put("loanNo",loanNo);

		return Arrays.asList(result);
	}


	private Integer transToInteger(String number){
		return StringUtils.isEmpty(number)?0:Integer.valueOf(number);
	}


	//还款模式
	//  0-自动还款
	//  1-主动还款
	private int getRepayType(String repayForm){
		if(RepayWay.MANUAL_REPAY.name().equals(repayForm)){
			return 1;
		}
		return 0;
	}

	private String getDateReduce(String batchNo){
		String date;
		try {
			date=DateUtil.getDateAddN(batchNo,-1);
		} catch (Exception e) {
			logger.error("解析日期异常." ,e);
			throw new RuntimeException("解析日期异常." ,e);
		}
		return date;
	}


}
