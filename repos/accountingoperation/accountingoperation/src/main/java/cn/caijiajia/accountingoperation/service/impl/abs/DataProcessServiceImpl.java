package cn.caijiajia.accountingoperation.service.impl.abs;

import cn.caijiajia.accountingoperation.bo.abs.ABSProcessDataBo;
import cn.caijiajia.accountingoperation.constant.ABS.ABSHandleStatusEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.AbsDataRecord;
import cn.caijiajia.accountingoperation.domain.AbsDataRecordExample;
import cn.caijiajia.accountingoperation.domain.DataLoadLog;
import cn.caijiajia.accountingoperation.mapper.AbsDataRecordMapper;
import cn.caijiajia.accountingoperation.mapper.DataLoadLogMapper;
import cn.caijiajia.accountingoperation.service.abs.IDataLoadingService;
import cn.caijiajia.accountingoperation.service.abs.IDataProcessService;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.framework.global.GlobalConstants;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/11/28 11:12
 */
@Service
@Slf4j
public class DataProcessServiceImpl implements IDataProcessService{
    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private AbsDataRecordMapper absDataRecordMapper;

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.loan}")
    private String bucketName;

    @Autowired
    private DataLoadLogMapper dataLoadLogMapper;

    @Autowired
    private AbsDealDao absDealDao;

    @Autowired
    private IDataLoadingService dataLoadingService;

    @Override
    public void batchInsert(List<ABSProcessDataBo> absProcessDataBos, Long lastId) {
        DataLoadLog dataLoadLog = new DataLoadLog();
        dataLoadLog.setLastId(lastId);
        dataLoadLog.setBusinessType(Constants.ABS_DATA_LOAN);
        if(CollectionUtils.isNotEmpty(absProcessDataBos)){
            List<AbsDataRecord> list = ConvertUtils.convert(absProcessDataBos, absProcessDataBo -> {
                AbsDataRecord absDataRecord = new AbsDataRecord();
                modelMapper.map(absProcessDataBo,absDataRecord);
                absDataRecord.setHandleStatus(ABSHandleStatusEnum.INIT.name());
                return absDataRecord;
            });
            absDealDao.saveDataAndLog(list,dataLoadLog);
        }else{
            dataLoadLogMapper.insertSelective(dataLoadLog);
        }
    }

    @Override
    public void dealABSFileInfo(String dealDate, String bizType, int limit, String fileName, String okFileName) {
        //1. 分批抽取数据
        Long lastId = dataLoadingService.selectTodayLastId(bizType);
        if(lastId != null){
            return;
        }
        lastId = (lastId== null ? Long.valueOf(0) : lastId);
        List<AbsDataRecord> loanInfoList = selectLoanInfoList(dealDate, bizType, limit, lastId, ABSHandleStatusEnum.INIT.name());
        List<AbsDataRecord> loanInfoColList = selectLoanInfoList(dealDate, bizType+"Col", limit, lastId, ABSHandleStatusEnum.INIT.name());
        if(CollectionUtils.isEmpty(loanInfoList)){
            String outContext = "";
            String outContextOK = "nums=0\n" +
                    "totalamount=0";
            uploadFile(outContext, outContextOK, fileName, okFileName, dealDate);
            dataLoadLogMapper.insertSelective(buildDataLoadLog(lastId,bizType));
            return;

        }
        StringBuffer asbContext = new StringBuffer();
        String lineSep = System.getProperty("line.separator");
        AtomicReference<Boolean> firstRow = new AtomicReference<>(true);
        while(CollectionUtils.isNotEmpty(loanInfoList)){
            lastId = loanInfoList.get(loanInfoList.size()-1).getId();
            //updateRecordStatus(loanInfoList, ABSHandleStatusEnum.HANDLING.name());
            loanInfoList.forEach(item-> {
                if(firstRow.get()){
                    asbContext.append(item.getBizContext());
                    firstRow.set(false);
                }else {
                    asbContext.append(lineSep).append(item.getBizContext());
                }
            });

            loanInfoList = selectLoanInfoList(dealDate, bizType, limit, lastId, ABSHandleStatusEnum.INIT.name());

        }
        try {

            String totalCollect = loanInfoColList.get(0).getBizContext().replace("~@~",lineSep);
            uploadFile(asbContext.toString(), totalCollect, fileName, okFileName, dealDate);
        }catch (Exception e){
            log.warn("上传{}异常:", bizType, e);
            return;
        }

        //更新状态成功
        absDealDao.saveAndUpdateDataLog(dealDate, bizType, ABSHandleStatusEnum.INIT.name(), ABSHandleStatusEnum.SUCCESS.name(), buildDataLoadLog(lastId,bizType));
    }

    private DataLoadLog buildDataLoadLog(Long lastId, String bizType){
        DataLoadLog dataLoadLog = new DataLoadLog();
        dataLoadLog.setLastId(lastId);
        dataLoadLog.setBusinessType(bizType);
        return dataLoadLog;
    }

    private void uploadFile(String dataContext, String okContext, String fileName, String okFileName, String dealDate){
        InputStream context  =  new ByteArrayInputStream(dataContext.getBytes(GlobalConstants.DEFAULT_CHARSET));
        s3Service.uploadFile(bucketName, Constants.ABS_PRE + dealDate, fileName, context, null);
        InputStream inputStream  =  new ByteArrayInputStream(okContext.getBytes(GlobalConstants.DEFAULT_CHARSET));
        s3Service.uploadFile(bucketName, Constants.ABS_PRE + dealDate, okFileName, inputStream, null);

    }

    public List<AbsDataRecord> selectLoanInfoList(String dealDate, String bizType, int limit, Long lastId, String handleStatus) {
        AbsDataRecordExample example = new AbsDataRecordExample();
        example.createCriteria().andIdGreaterThan(lastId)
                .andBizTypeEqualTo(bizType)
                .andDealDateEqualTo(dealDate)
                .andHandleStatusEqualTo(handleStatus);
        example.setOrderByClause("id asc limit " + limit);
        List<AbsDataRecord> list = absDataRecordMapper.selectByExampleWithBLOBs(example);
        return list;
    }
}
