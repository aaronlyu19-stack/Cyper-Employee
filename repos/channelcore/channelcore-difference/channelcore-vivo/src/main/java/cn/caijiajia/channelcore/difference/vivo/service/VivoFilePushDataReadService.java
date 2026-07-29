package cn.caijiajia.channelcore.difference.vivo.service;

import static cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant.FILE_TYPE_LEND;
import static cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant.FILE_TYPE_REPAY;
import static cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant.FILE_TYPE_REPAY_PLAN;
import static cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant.RouteName_Code;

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
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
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
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchDetailFile;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import cn.caijiajia.channelcore.difference.vivo.config.VivoFilePushPropertiesConfig;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.userinfo.VivoUserLendAndRepayInfo;
import cn.caijiajia.channelcore.difference.vivo.processor.pipeline.VivoFilePushSftpPipeline;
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
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.cloud.service.oss.api.model.ObjectMetadata;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.StrUtil;
import io.micrometer.core.instrument.util.IOUtils;


@Service
public class VivoFilePushDataReadService {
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
    private VivoFilePushSftpPipeline vivoFilePushSftpPipeline;
    @Autowired
    private ITradeBatchDetailFileService tradeBatchDetailFileServiceImpl;
    @Autowired
    private ITradeBatchFileService tradeBatchFileServiceImpl;
    @Autowired
    private VivoFilePushPropertiesConfig vivoFilePushPropertiesConfig;
	@Autowired
	private RepayOrderWrapMapper repayOrderWrapMapper;
	@Autowired
	private LendOrderWrapMapper lendOrderWrapMapper;

	private static final String DIVIDE_NUM="100";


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
    		logger.info(">>>tradeBatchFile VIVO对账文件为空,忽略! batchNo:{},fileType:{}",new Object[] {batchNo,fileType});
    		return ;
    	} ;
    	if (tradeBatchFiles.size() > 1) logger.warn(">>>警告,VIVO对账文件不应该有多个 , fileType:"+fileType+";batchNo:"+batchNo);
    	TradeBatchFile batchFile = tradeBatchFiles.get(0);
    	TradeBatchDetailFile batchDetailFile = tradeBatchDetailFileServiceImpl
    			                   .findAllByChannelAndBatchUuid(channel, batchFile.getFileUuid());
    	if (null == batchDetailFile) {
    		logger.info("tradeBatchDetailFile VIVO对账文件内容为空,忽略! batchNo:{},fileType:{},channel:{}",new Object[] {batchNo,fileType,channel});
    		return ;
    	} ;

    	String contextStr = batchDetailFile.getContext() ;
    	if (contextStr.startsWith(bucketName)) {
    		String[] contextArray = contextStr.split(":");
    		InputStream is = ossService.downloadFile(contextArray[0],
    				                contextArray[1]);
    		contextStr = IOUtils.toString(is);
			logger.info("vivo contextArray={},contextStr={}",contextArray,contextStr);
    		if (is != null) {
    			try {
					is.close();
				} catch (IOException e) {
					logger.error(" io close error ",e);
				}
    		}
    	};

    	JSONArray context = JSONArray.parseArray(contextStr);
    	logger.info("vivo JSONArray context={}",JSONObject.toJSONString(context));
    	if (context.isEmpty()) {
    		logger.info(">>VIVO JSON序列化对象为空,value:{}",new Object[] {batchDetailFile.getContext()});
//    		return ;
    	};

        //////
		VivoFilePushPropertiesConfig.VivoFilePushObj filePush = null ; //当前文件 properties配置
        for (VivoFilePushPropertiesConfig.VivoFilePushObj vivoFilePushObj :
        	vivoFilePushPropertiesConfig.getVivoFilePushList()) {
        	if(vivoFilePushObj.getFileType().equals(fileType)) {
        		filePush = vivoFilePushObj;
        		break ;
        	} ;
		} ;
    	////// SFTP 连接 ..
    	FtpSupport ftpSupport = new SftpCommons();
        try{
          ftpSupport.connect(vivoFilePushPropertiesConfig.getServiceIp(), vivoFilePushPropertiesConfig.getServicePort(),
				  vivoFilePushPropertiesConfig.getUser(), vivoFilePushPropertiesConfig.getPws());
           logger.info("打开sftp成功！");
        }catch(RuntimeException e){
             throw e ;
        } ;

		String fileDate;
		try {
			fileDate=DateUtil.getDateAddN(batchNo,-1);
		} catch (Exception e) {
			logger.error("解析日期异常." ,e);
			throw new RuntimeException("解析日期异常." ,e);
		}

		//本地临时文件路径
		String localTempFilePath = String.format("%s/%s",vivoFilePushPropertiesConfig.getTmpfilePath(),
    			String.format(filePush.getToDirectoryFilePrefix(), fileDate));
		BufferedWriter bufferedWriter=null;
		try {
			Iterator<Object> it = context.iterator() ;
    		bufferedWriter = Files.newBufferedWriter(Paths.get(localTempFilePath),Charset.forName("UTF-8"));
    		while (it.hasNext()) {
    			//
				String lineData=(String)it.next() ;
				logger.info("vivo bufferedWriter lineData={}",lineData);
				bufferedWriter.write(lineData);
				bufferedWriter.newLine();
    		}
		} catch (Exception e) {
			logger.error("VIVO 生成文件异常." ,e);
			throw new RuntimeException("生成文件异常." ,e);
		} finally {
			try {
				if (bufferedWriter != null) {
					bufferedWriter.close();
				}
			} catch (Exception e) {
				logger.error("关闭bufferedWriter异常." ,e);
//				throw new RuntimeException("关闭bufferedWriter异常." ,e);
			}
		}

        FileInputStream stpPutInp = null;
        File file = new File(localTempFilePath);
		try {
			logger.info("VIVO 开始上传文件,本地文件:{}",localTempFilePath);
			stpPutInp = new FileInputStream(file);
			String ftpPath=String.format("%s%s%s",filePush.getToDirectory(),
					fileDate.substring(0,4)+"/",fileDate.substring(4,8)+"/");
			// dst 全路径 带文件格式
			String dst = String.format("%s%s",ftpPath,
					String.format(filePush.getToDirectoryFilePrefix(), fileDate));
			logger.info("vivo lendFile upload ftpPath={},dst={}",ftpPath,dst);
			// //创建目录
			ftpSupport.mkdirs(ftpPath);
			ftpSupport.put(stpPutInp, dst);
			logger.info("VIVO 上传文件成功 dst:{}",dst);
			file.delete();
			stpPutInp.close();
			ftpSupport.disconnect();
		} catch (RuntimeException e) {
			throw e;
		} catch (Exception e) {
			throw new RuntimeException("VIVO 操作文件异常",e) ;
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

    } ;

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
		logger.info(">>>vivo 解析 batchNo:{}, fileType:{}, buketNam:{}, fileName:{}, ossAddress:{}, ",
				batchNo,fileType,fileOssBuketName,fileName,ossAddress);
		//////
		List<TradeBatchFile> batchList=tradeBatchFileServiceImpl
				.findAllByChannelAndFileTypeAndBatchNo(VivoSystemConstant.RouteName_Code, fileType, batchNo);
		if (!batchList.isEmpty()) {
			logger.info(">>>vivo 检测到 {},{},{} 已存在! 忽略.",fileType,fileName,batchNo);
			return ;
		}

		ObjectListing listing = ossService.listObjects(fileOssBuketName, ossAddress);
		if (listing.getObjectSummaries().isEmpty()) {
			logger.info(">>>vivo 检测到 {},{} 内容为空!",fileOssBuketName,ossAddress);
		}
		if (listing.getObjectSummaries().size() > 10) {
			logger.error(">>>vivo 检测到 "+fileOssBuketName+","+ossAddress+" ,size:"+listing.getObjectSummaries().size() +" 文件过多>10个 忽略.", new RuntimeException("非法的目录"));
			return ;
		}

		List<OSSObjectSummary> ossObjectSummaries=new ArrayList<>();
		for (OSSObjectSummary ossObjectSummary:listing.getObjectSummaries()) {
			if(ossAddress.equals(ossObjectSummary.getKey())){
				logger.warn("vivo 非文件路径舍弃,path={}",ossObjectSummary.getKey());
				continue;
			}
			ossObjectSummaries.add(ossObjectSummary);
		}

		if(CollectionUtils.isEmpty(ossObjectSummaries)){
			logger.warn(">>>vivo 检测到 {},{} 内容为空!", fileOssBuketName, ossAddress);
		}
		logger.info("vivo 文件对账文件数量.size={},fileType={}",ossObjectSummaries.size(),fileType);

		String contentMd5 = UUID.randomUUID().toString();
		List<String> dataList = Lists.newArrayList();
		for (OSSObjectSummary ossObjectSummary:ossObjectSummaries) {
			ObjectMetadata metadata = ossService.getObjectMetadata(ossObjectSummary.getBucketName(),ossObjectSummary.getKey());
			InputStream inputStream = null ;
			Reader reader = null ;
			List<String> data = new ArrayList<>();
			try {
				logger.info(">>>>>开始下载OSS桶 , bucketName:{},key:{}",ossObjectSummary.getBucketName(),ossObjectSummary.getKey());
				inputStream = ossService.downloadFile(fileOssBuketName,ossObjectSummary.getKey());
				reader = new InputStreamReader(inputStream,"UTF-8");
				@SuppressWarnings("resource")
				CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
				logger.info("vivo csvParser.getRecordNumbe={},fileType={}",csvParser.getRecordNumber(),fileType);
				//借款
				if(FILE_TYPE_LEND.equals(fileType)){
					data=this.handleLendData(csvParser,batchNo,fileType);
				}

				//还款
				if(FILE_TYPE_REPAY.equals(fileType)){
					data=this.handleRepayData(csvParser,batchNo,fileType);
				}

				//逾期还款计划
				if(FILE_TYPE_REPAY_PLAN.equals(fileType)){
					data=this.handleRepayPlanData(csvParser,batchNo,fileType);
				}

				if(CollectionUtils.isNotEmpty(data)){
					dataList.addAll(data);
				}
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
					}
			}
		}

		logger.info("vivo 文件对账记录数量.size={},fileType={}",dataList.size(),fileType);

        String accountStr = AliyunVaultContext.getAccount() ;
        String osskeyName = StrUtil.format("channelcore/batchfile/VIVO/{}/{}", batchNo,contentMd5);
        try {
            if (!accountStr.equals("default")) {
                AliyunVaultContext.setAccount("default");
            }
            ossService.uploadFile(bucketName, osskeyName, new ByteArrayInputStream(JSON.toJSONString(dataList).getBytes()),
                    MediaType.APPLICATION_JSON_VALUE);
        } finally {
            AliyunVaultContext.setAccount(accountStr);
        }
        ///////
        TradeBatchFile batchFile = new TradeBatchFile();
        batchFile.setAddress(fileOssBuketName+"/"+ossAddress);
        batchFile.setBatchNo(batchNo);
        batchFile.setChannel(VivoSystemConstant.RouteName_Code);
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
				.findAllByChannelAndFileTypeAndBatchNo(VivoSystemConstant.RouteName_Code, fileType, batchNo);
		if (null == batchFileList || batchFileList.isEmpty()) {
			logger.info(">>> 检测到 fileType:{} 文件为空! batchNo:{} 忽略.",fileType,batchNo);
			return ;
		} ;
		JSONObject facts = new JSONObject();
		facts.put("batchNo", batchNo);facts.put("fileName", fileName);
		facts.put("fileType", fileType);facts.put("channel", VivoSystemConstant.RouteName_Code);
		commonPipelineServiceImpl.pushPipeline(UUID.fastUUID().toString(), facts, vivoFilePushSftpPipeline);
	}




    //借（放）款明细处理
	private List<String> handleLendData(CSVParser csvParser	,String batchNo ,String fileType) throws Exception{
		List<String> data = new ArrayList<>();
		// 序号
		int serialNo = 1;
		//借款总金额
		int lendSum = 0;
		for (CSVRecord csvRecord : csvParser) {
		    logger.info("vivo handleLendData doing...");
			// 明细每行数据
			Object[] lineData = new Object[5];
			Iterator<String> lineStr = csvRecord.iterator();
			// 转list
			List<String> lineList = this.transList(lineStr);

			// 批次号坐标
			int batchNoIndex = csvRecord.size() - 1;
			if (!(batchNo.equals(lineList.get(batchNoIndex)))) {
				logger.info("{}文件内容批次号{}与当天批次号{}不相等", fileType, lineList.get(batchNoIndex), batchNo);
				String logError = String.format("当前第%s行,发现批次号%s,与今天批次号%s不一致。忽略数据",
						csvRecord.getRecordNumber(), lineList.get(batchNoIndex), batchNo);
				logger.error(logError, new RuntimeException("当前行数据不是今天数据"));
				break;
			}
			//序号
			lineData[0] = serialNo;

			//借款申请编号
			lineData[1] = lineList.get(0);

			//借款金额
			lineData[2] =NumberUtil.divide(lineList.get(1),DIVIDE_NUM,2);
			lendSum += this.transToInteger(lineList.get(1));

			//利息
			lineData[3] = NumberUtil.divide(lineList.get(2),DIVIDE_NUM,2);

			//借款时间
			lineData[4] = DateUtil.getDateTimeForyyyyMMddHHmmss(lineList.get(3));

			data.add(this.addDelimiter(Arrays.asList(lineData),"|"));
			serialNo++;
		}
		logger.info("vivo借款文件数据data={}",data);
		List<String> result = new ArrayList<>();
		if(CollectionUtils.isNotEmpty(data)){
			//首行数据
			List<Object> firstLineData = new ArrayList<>();
			firstLineData.add(serialNo-1);
			firstLineData.add(NumberUtil.divide(String.valueOf(lendSum),DIVIDE_NUM,2));
			result.add(this.addDelimiter(firstLineData,"|"));
			result.addAll(data);
		}
		logger.info("vivo借款文件数据result={}",result);
		return result;
	}


	//还款明细处理
	private List<String> handleRepayData(CSVParser csvParser,String batchNo ,String fileType) throws Exception{
		List<String> data=new ArrayList<>();
		// 序号
		int serialNo=1;

		//实收总额
		int realSum=0;

		//全部实收本金
		int realPrincipal=0;

		//全部实收利息
		int realInterest=0;

		//全部实收罚息
		int realPenalty=0;

		//全部实收手续费
		int realCommission=0;

		//全部实收其他费用
		int realOther=0;

		//全部实际减免金额
		int punishment=0;

		//全部实际减免本金
		int punishmentPrincipal=0;

		//全部实际减免利息
		int punishmentInterest=0;

		//全部实际减免罚息
		int punishmentPenalty=0;

		//全部实际减免手续费
		int punishmentCommission=0;

		//全部实际减免其他费用
		int punishmentOther=0;


		for (CSVRecord csvRecord : csvParser) {
			// 明细每行数据
			Object[] lineData = new Object[25];
			Iterator<String> lineStr = csvRecord.iterator();
			// 转list
			List<String> lineList=this.transList(lineStr);
			logger.info("vivo handleRepayData batchNo={},fileType={},lineList={}",batchNo,fileType,lineList);
			int batchNoIndex = lineList.size() - 1 ; // 批次号坐标

			///// 判断 ‘批次号’ 值是否与今天批次号相等
			if (!(batchNo.equals(lineList.get(batchNoIndex)))) {
				logger.info("{}文件内容批次号{}与当天批次号{}不相等",fileType,lineList.get(batchNoIndex),batchNo);
				String logError = String.format("当前第%s行,发现批次号%s,与今天批次号%s不一致。忽略数据",
						csvRecord.getRecordNumber(),lineList.get(batchNoIndex),batchNo);
				logger.error(logError,new RuntimeException("当前行数据不是今天数据"));
				break ;
			}

			String innerLendOrderId=lineList.get(0);
			String innerRepaySerial=lineList.get(3);
			//用户借还款信息
			VivoUserLendAndRepayInfo vivoUserLendAndRepayInfo=this.getUserLendAndRepayInfo(innerLendOrderId,innerRepaySerial,RouteName_Code);

			//序号
			lineData[0]=serialNo;

			//还款时间 yyyyMMDDHHmmss
			lineData[1]=DateUtil.getDateTimeForyyyyMMddHHmmss(lineList.get(4));

				//vivo借据流水号
			lineData[2]=vivoUserLendAndRepayInfo.getOutLendOrderId();

				//合作方借据流水号
			lineData[3]=innerLendOrderId;

				//借款期数
			lineData[4]=lineList.get(1);

				//还款期数
			lineData[5]=lineList.get(2);

				//交易类型
			lineData[6]=lineList.get(5);

				//还款类型
			lineData[7]=lineList.get(6);


			///////////// 实收 ////////////////
				/** 实收总额=
					本次实际本金还款金额
					+本次实际利息还款金额
					+本次实际担保费还款金额
					+本次实际提前结清手续费还款金额
					+本次实际罚息还款金额
					+本次实际滞纳金还款金额

				*/
			Integer item_1=
					this.transToInteger(lineList.get(7))
					+this.transToInteger(lineList.get(8))
					+this.transToInteger(lineList.get(9))
					+this.transToInteger(lineList.get(10))
					+this.transToInteger(lineList.get(11))
					+this.transToInteger(lineList.get(12));
			//实收总额 =本金+利息+罚息+手续费
			lineData[8]=NumberUtil.divide(String.valueOf(item_1),DIVIDE_NUM,2);
			realSum+=item_1;

				//实收本金
			lineData[9]=NumberUtil.divide(lineList.get(7),DIVIDE_NUM,2);
			realPrincipal+=this.transToInteger(lineList.get(7));

				//实收利息
			lineData[10]=NumberUtil.divide(lineList.get(8),DIVIDE_NUM,2);
			realInterest+=this.transToInteger(lineList.get(8));

				//实收罚息
			lineData[11]=NumberUtil.divide(lineList.get(11),DIVIDE_NUM,2);
			realPenalty+=this.transToInteger(lineList.get(11));

				//实收手续费
			lineData[12]=NumberUtil.divide(lineList.get(10),DIVIDE_NUM,2);
			realCommission+=this.transToInteger(lineList.get(10));

				//实收其他费用 = 本次实际担保费还款金额+本次实际滞纳金还款金额
			Integer item_2=
					this.transToInteger(lineList.get(9))
					+this.transToInteger(lineList.get(12));
			lineData[13]=NumberUtil.divide(String.valueOf(item_2),DIVIDE_NUM,2);
			realOther+=item_2;


			///////////// 减免 ////////////////
				//实际减免金额
			Integer item_3=
					this.transToInteger(lineList.get(13))
					+this.transToInteger(lineList.get(14))
					+this.transToInteger(lineList.get(15))
					+this.transToInteger(lineList.get(16))
					+this.transToInteger(lineList.get(17))
					+this.transToInteger(lineList.get(18))
					+this.transToInteger(lineList.get(19))
					+this.transToInteger(lineList.get(20))
					+this.transToInteger(lineList.get(21))
					+this.transToInteger(lineList.get(22))
					+this.transToInteger(lineList.get(23))
					+this.transToInteger(lineList.get(24));
			lineData[14]=NumberUtil.divide(String.valueOf(item_3),DIVIDE_NUM,2);
			punishment+=item_3;

				//实际减免本金
			Integer item_4=
					this.transToInteger(lineList.get(13))
					+this.transToInteger(lineList.get(19));
			lineData[15]=NumberUtil.divide(String.valueOf(item_4),DIVIDE_NUM,2);
			punishmentPrincipal+=item_4;

				//实际减免利息
			Integer item_5=
					this.transToInteger(lineList.get(14))
					+this.transToInteger(lineList.get(20));
			lineData[16]=NumberUtil.divide(String.valueOf(item_5),DIVIDE_NUM,2);
			punishmentInterest+=item_5;

				//实际减免罚息
			Integer item_6=
					this.transToInteger(lineList.get(17))
					+this.transToInteger(lineList.get(23));
			lineData[17]=NumberUtil.divide(String.valueOf(item_6),DIVIDE_NUM,2);
			punishmentPenalty+=item_6;

				//实际减免手续费
			Integer item_7=
					this.transToInteger(lineList.get(16))
					+this.transToInteger(lineList.get(22));
			lineData[18]=NumberUtil.divide(String.valueOf(item_7),DIVIDE_NUM,2);
			punishmentCommission+=item_7;

				//实际减免其他费用
			Integer item_8=
					this.transToInteger(lineList.get(15))
					+this.transToInteger(lineList.get(21))
					+this.transToInteger(lineList.get(18))
					+this.transToInteger(lineList.get(24));
			lineData[19]=NumberUtil.divide(String.valueOf(item_8),DIVIDE_NUM,2);
			punishmentOther+=item_8;

			//溢缴款
			lineData[20]=NumberUtil.divide(String.valueOf(0),DIVIDE_NUM,2);

			//vivo用户id
			lineData[21]=vivoUserLendAndRepayInfo.getOpenIId();

			//合作方银行卡id
			lineData[22]=null;

			//vivo还款流水号
			//批扣、线下还款场景，填写合作方还款流水号
			if(lineList.get(6).equals("00")){
				lineData[23]=vivoUserLendAndRepayInfo.getOutRepaySerial();
			}else {
				lineData[23]=innerRepaySerial;
			}

			//合作方还款流水号
			lineData[24]=innerRepaySerial;

			serialNo++;

			data.add(this.addDelimiter(Arrays.asList(lineData),"|"));

		}
		List<String> result=new ArrayList<>();
		if(CollectionUtils.isNotEmpty(data)){
			//文件头 数据
			Object[] firstLineData = new Object[14];
			firstLineData[0]=serialNo-1;

			//全部实收
			//实收总额
			firstLineData[1]=NumberUtil.divide(String.valueOf(realSum),DIVIDE_NUM,2);

			//全部实收本金
			firstLineData[2]=NumberUtil.divide(String.valueOf(realPrincipal),DIVIDE_NUM,2);

			//全部实收利息
			firstLineData[3]=NumberUtil.divide(String.valueOf(realInterest),DIVIDE_NUM,2);

			//全部实收罚息
			firstLineData[4]=NumberUtil.divide(String.valueOf(realPenalty),DIVIDE_NUM,2);

			//全部实收手续费
			firstLineData[5]=NumberUtil.divide(String.valueOf(realCommission),DIVIDE_NUM,2);

			//全部实收其他费用
			firstLineData[6]=NumberUtil.divide(String.valueOf(realOther),DIVIDE_NUM,2);


			//全部减免
			//全部实际减免金额
			firstLineData[7]=NumberUtil.divide(String.valueOf(punishment),DIVIDE_NUM,2);

			//全部实际减免本金
			firstLineData[8]=NumberUtil.divide(String.valueOf(punishmentPrincipal),DIVIDE_NUM,2);

			//全部实际减免利息
			firstLineData[9]=NumberUtil.divide(String.valueOf(punishmentInterest),DIVIDE_NUM,2);

			//全部实际减免罚息
			firstLineData[10]=NumberUtil.divide(String.valueOf(punishmentPenalty),DIVIDE_NUM,2);

			//全部实际减免手续费
			firstLineData[11]=NumberUtil.divide(String.valueOf(punishmentCommission),DIVIDE_NUM,2);

			//全部实际减免其他费用
			firstLineData[12]=NumberUtil.divide(String.valueOf(punishmentOther),DIVIDE_NUM,2);

			//溢缴款
			firstLineData[13]=NumberUtil.divide(String.valueOf(0),DIVIDE_NUM,2);

			result.add(this.addDelimiter(Arrays.asList(firstLineData),"|"));
			result.addAll(data);
		}
		return result;
	}


	//逾期还款计划处理
	private List<String> handleRepayPlanData(CSVParser csvParser,String batchNo ,String fileType) throws Exception{
		List<String> result=new ArrayList<>();
		//
		for (CSVRecord csvRecord : csvParser) {
			Object[] lineData = new Object[29];
			Iterator<String> lineStr = csvRecord.iterator();
			// 转list
			List<String> lineList=this.transList(lineStr);

			int batchNoIndex = lineList.size() - 1 ; // 批次号坐标
			//
			if (!(batchNo.equals(lineList.get(batchNoIndex)))) {
				logger.info("{}文件内容批次号{}与当天批次号{}不相等",fileType,lineList.get(batchNoIndex),batchNo);
				String logError = String.format("当前第%s行,发现批次号%s,与今天批次号%s不一致。忽略数据",
						csvRecord.getRecordNumber(),lineList.get(batchNoIndex),batchNo);
				logger.error(logError,new RuntimeException("当前行数据不是今天数据"));
				break ;
			}

			String innerLendOrderId=lineList.get(0);
			//用户借还款信息
			VivoUserLendAndRepayInfo vivoUserLendAndRepayInfo=this.getUserLendAndRepayInfo(innerLendOrderId,null,RouteName_Code);


			//用户id
			lineData[0]=vivoUserLendAndRepayInfo.getOpenIId();

			//vivo借据流水号
			lineData[1]=vivoUserLendAndRepayInfo.getOutLendOrderId();

			//总期数
			lineData[2]=lineList.get(1);

			//当期期数
			lineData[3]=lineList.get(2);

			//vivo方应还=客户账应还-客户账优惠
			//vivo方减免= 客户账优惠+ 客户账调减
			//应还总金额
			lineData[4]=NumberUtil.divide(String.valueOf(
							this.transToInteger(lineList.get(6))
							+this.transToInteger(lineList.get(7))
							+this.transToInteger(lineList.get(8))
							+this.transToInteger(lineList.get(9))
							+this.transToInteger(lineList.get(10))
							+this.transToInteger(lineList.get(11))

									-this.transToInteger(lineList.get(18))
									-this.transToInteger(lineList.get(19))
									-this.transToInteger(lineList.get(20))
									-this.transToInteger(lineList.get(21))
									-this.transToInteger(lineList.get(22))
									-this.transToInteger(lineList.get(23))
			),DIVIDE_NUM,2);


			//实还总金额
			lineData[5]=NumberUtil.divide(String.valueOf(
							this.transToInteger(lineList.get(12))
							+this.transToInteger(lineList.get(13))
							+this.transToInteger(lineList.get(14))
							+this.transToInteger(lineList.get(15))
							+this.transToInteger(lineList.get(16))
							+this.transToInteger(lineList.get(17))
			),DIVIDE_NUM,2);


			//减免总金额
			lineData[6]=
					NumberUtil.divide(String.valueOf(
									this.transToInteger(lineList.get(18))
									+this.transToInteger(lineList.get(19))
									+this.transToInteger(lineList.get(20))
									+this.transToInteger(lineList.get(21))
									+this.transToInteger(lineList.get(22))
									+this.transToInteger(lineList.get(23))

									+this.transToInteger(lineList.get(24))
									+this.transToInteger(lineList.get(25))
									+this.transToInteger(lineList.get(26))
									+this.transToInteger(lineList.get(27))
									+this.transToInteger(lineList.get(28))
									+this.transToInteger(lineList.get(29))
					),DIVIDE_NUM,2);

			//应还本金金额
			lineData[7]=NumberUtil.divide(String.valueOf(
					this.transToInteger(lineList.get(6))-this.transToInteger(lineList.get(18))
				),DIVIDE_NUM,2);

			//实还本金金额
			lineData[8]=NumberUtil.divide(lineList.get(12),DIVIDE_NUM,2);

			//减免本金金额
			lineData[9]=
					NumberUtil.divide(String.valueOf(
							this.transToInteger(lineList.get(18))
							+this.transToInteger(lineList.get(24))
					),DIVIDE_NUM,2);

			//应还利息金额
			lineData[10]=NumberUtil.divide(String.valueOf(
					this.transToInteger(lineList.get(7))-this.transToInteger(lineList.get(19))
			),DIVIDE_NUM,2);

			//实还利息金额
			lineData[11]=NumberUtil.divide(lineList.get(13),DIVIDE_NUM,2);

			//减免利息金额
			lineData[12]=
					NumberUtil.divide(String.valueOf(
							this.transToInteger(lineList.get(19))
							+this.transToInteger(lineList.get(25))
					),DIVIDE_NUM,2);

			//应还罚息金额
			lineData[13]=NumberUtil.divide(String.valueOf(
					this.transToInteger(lineList.get(10))-this.transToInteger(lineList.get(22)))
					,DIVIDE_NUM,2);

			//实还罚息金额
			lineData[14]=NumberUtil.divide(lineList.get(16),DIVIDE_NUM,2);

			//减免罚息金额
			lineData[15]=
					NumberUtil.divide(String.valueOf(
							this.transToInteger(lineList.get(22))
							+this.transToInteger(lineList.get(28))
					),DIVIDE_NUM,2);

			//应还手续费
			lineData[16]=NumberUtil.divide(String.valueOf(
					this.transToInteger(lineList.get(9))-this.transToInteger(lineList.get(21)))
					,DIVIDE_NUM,2);

			//实还手续费
			lineData[17]=NumberUtil.divide(lineList.get(15),DIVIDE_NUM,2);

			//减免手续费
			lineData[18]=
					NumberUtil.divide(String.valueOf(
							this.transToInteger(lineList.get(21))
							+this.transToInteger(lineList.get(27))
					),DIVIDE_NUM,2);

			//应还其他费用
			lineData[19]=NumberUtil.divide(String.valueOf(
							this.transToInteger(lineList.get(8))
							+this.transToInteger(lineList.get(11))
					-this.transToInteger(lineList.get(20))
					-this.transToInteger(lineList.get(23))
			),DIVIDE_NUM,2);

			//实还其他费用
			lineData[20]=NumberUtil.divide(String.valueOf(
							this.transToInteger(lineList.get(14))
							+this.transToInteger(lineList.get(17))
			),DIVIDE_NUM,2);


			//减免其他费用
			lineData[21]=NumberUtil.divide(String.valueOf(
							this.transToInteger(lineList.get(20))
							+this.transToInteger(lineList.get(23))
							+this.transToInteger(lineList.get(26))
							+this.transToInteger(lineList.get(29))
			),DIVIDE_NUM,2);

			//溢缴款
			lineData[22]=NumberUtil.divide(String.valueOf(0),DIVIDE_NUM,2);;

			//还清标识
			lineData[23]=lineList.get(5);

			//实际结清时间
			lineData[24]=null;

			//账单日
			lineData[25]=null;

			//还款日期
			lineData[26]=DateUtil.getDateForyyyyMMdd(lineList.get(3));

			//实际还款时间
			lineData[27]=null;

			//还款状态
			lineData[28]=lineList.get(4);

			result.add(this.addDelimiter(Arrays.asList(lineData),","));

		}

		return result;
	}


	private List<String> transList(Iterator<String> lineStr){
		List<String> list=new ArrayList<>();
		while (lineStr.hasNext()) {
			list.add(lineStr.next());
		}
		return list;
	}


	private Integer transToInteger(String number){
		return Integer.valueOf(number);
	}


	/**
	 *
	 * @param innerLendOrderNo
	 * @param innerRepaySerial
	 * @return
	 * 			还呗借据流水号 openId   外部借据号
	 * 			还呗还款流水号   vivo还款流水号
	 *
	 */
	private VivoUserLendAndRepayInfo getUserLendAndRepayInfo(String innerLendOrderNo,String innerRepaySerial,String channel){
		logger.info("vivo getUserLendAndRepayInfo params:innerLendOrderNo={},innerRepaySerial={},channel={}",innerLendOrderNo,innerRepaySerial,channel);

		VivoUserLendAndRepayInfo vivoUserLendAndRepayInfo= VivoUserLendAndRepayInfo.builder()
				.innerLendOrderId(innerLendOrderNo)
				.innerRepaySerial(innerRepaySerial)
				.build();

		//借款
		if(StringUtils.isNotEmpty(innerLendOrderNo)){
			LendOrder lendOrder= lendOrderWrapMapper.queryByOrderNoAndChannel(innerLendOrderNo,channel);
			if(lendOrder!=null){
				//用户id
				vivoUserLendAndRepayInfo.setOpenIId(lendOrder.getCuid());
				//外部借款订单号
				vivoUserLendAndRepayInfo.setOutLendOrderId(lendOrder.getSerial());
			}
		}

		// 还款信息
		if(StringUtils.isNotEmpty(innerRepaySerial)){
			RepayOrder repayOrder=repayOrderWrapMapper.queryByInnerSerial(innerRepaySerial);
			if( null!=repayOrder){
				//用户id
				vivoUserLendAndRepayInfo.setOpenIId(repayOrder.getCuid());
				//外部还款订单号
				vivoUserLendAndRepayInfo.setOutRepaySerial(repayOrder.getSerial());
			}
		}
		logger.info("vivo getUserLendAndRepayInfo vivoUserLendAndRepayInfo={}",JSONObject.toJSON(vivoUserLendAndRepayInfo));
		return vivoUserLendAndRepayInfo;
	}


	private String addDelimiter(List<Object> list,String delimiter){
		String result= StringUtils.join(list.toArray(),delimiter);
		logger.info("VIVO 对账文件处理 list:{},delimiter:{},result={}",list,delimiter,result);
		return result;
	}




}
