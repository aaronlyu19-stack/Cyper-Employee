package cn.caijiajia.accountingoperation.service.impl.abs;

import cn.caijiajia.accountingoperation.bo.abs.*;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.ABS.ABSFileTypeEnum;
import cn.caijiajia.accountingoperation.domain.datahub.CasFAbsData;
import cn.caijiajia.accountingoperation.domain.datahub.CasFAbsDataExample;
import cn.caijiajia.accountingoperation.mapper.DataLoadLogMapper;
import cn.caijiajia.accountingoperation.mapper.datahub.CasFAbsDataMapper;
import cn.caijiajia.accountingoperation.service.abs.IDataLoadingService;
import cn.caijiajia.accountingoperation.util.AccountingOperationUtil;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import java.util.Date;
import java.util.List;

/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/11/27 19:07
 */
@Slf4j
@Service
public class DataLoadingServiceImpl implements IDataLoadingService {
    @Autowired
    private CasFAbsDataMapper casFAbsDataMapper;

    @Autowired
    private DataLoadLogMapper dataLoadLogMapper;

    @Autowired
    private Configs configs;

    @Override
    public LoadDataBo dataLoading(Long lastId, int limit) {
        try {
            CasFAbsDataExample example = new CasFAbsDataExample();
            example.createCriteria().andEtlIdGreaterThan(lastId)
                    .andDeaDatEqualTo(DateUtil.convert2Str(new Date(), DateUtil.DATE_FORMAT_WITH_HYPHEN));
            example.setOrderByClause("etl_id asc limit " + limit);
            List<CasFAbsData> casFAbsDataList = casFAbsDataMapper.selectByExampleWithBLOBs(example);

            if(CollectionUtils.isEmpty(casFAbsDataList)){
                return null;
            }
            List<ABSProcessDataBo> absProcessDataBo =ConvertUtils.convert(casFAbsDataList, bigprdFAbsData -> ABSProcessDataBo.builder()
                    .etlId(bigprdFAbsData.getEtlId())
                    .bathNo(bigprdFAbsData.getBatNo())
                    .bizContext(covertBizContext(bigprdFAbsData.getCon(),bigprdFAbsData.getBizTyp()))
                    .bizType(bigprdFAbsData.getBizTyp()).dealDate(bigprdFAbsData.getDeaDat())
                    .busiSerial(bigprdFAbsData.getBusSer())
                    .build()
                   );
            return LoadDataBo.builder().lastId(casFAbsDataList.get(casFAbsDataList.size()-1).getEtlId()).absProcessDataBoList(absProcessDataBo).build();

        } catch (Exception e) {
            log.error("fail dataLoading", e);
        }
        return null;

    }

    private String covertBizContext(String ordBizContext, String bizType){
        return parse(ordBizContext, bizType);
    }

    private String parse(String ordBizContext, String bizType){
        ABSConfigBo configBo = configs.getAoABSUploadConfig();
        try {
            if (bizType.equals(ABSFileTypeEnum.APPLYINFO.getType())) {
                ABSLoanInfoBo applyInfo = JSON.parseObject(ordBizContext, ABSLoanInfoBo.class);
                applyInfo.setPROJ_ID(configBo.getProjectId());
                applyInfo.setBATCHNO(configBo.getBatchNo());
                applyInfo.setLOANORGNO(configBo.getLoanOrgNo());
                return AccountingOperationUtil.reflect(applyInfo);

            }else if(bizType.equals(ABSFileTypeEnum.PAYSCHEDULEINFO.getType())){
                ABSStagePlanBo stagePlanBo = JSON.parseObject(ordBizContext, ABSStagePlanBo.class);
                stagePlanBo.setPROJ_ID(configBo.getProjectId());
                stagePlanBo.setBATCHNO(configBo.getBatchNo());
                stagePlanBo.setLOANORGNO(configBo.getLoanOrgNo());
                return AccountingOperationUtil.reflect(stagePlanBo);
            }else if(bizType.equals(ABSFileTypeEnum.PAYBACKINFO.getType())){
                ABSRepayInfo repayInfo = JSON.parseObject(ordBizContext, ABSRepayInfo.class);
                repayInfo.setPROJ_ID(configBo.getProjectId());
                repayInfo.setBATCHNO(configBo.getBatchNo());
                repayInfo.setLOANORGNO(configBo.getLoanOrgNo());
                return AccountingOperationUtil.reflect(repayInfo);

            }else if(bizType.equals(ABSFileTypeEnum.BUYBACKINFO.getType())){
                ABSRebackInfo repayInfo = JSON.parseObject(ordBizContext, ABSRebackInfo.class);
                repayInfo.setPROJ_ID(configBo.getProjectId());
                repayInfo.setBATCHNO(configBo.getBatchNo());
                repayInfo.setLOANORGNO(configBo.getLoanOrgNo());
                return AccountingOperationUtil.reflect(repayInfo);
            }
        }catch (Exception e){
            log.error("fail dataLoading parse", e);
        }

        return ordBizContext;

    }

    @Override
    public Long selectTodayLastId(String businessType) {
        Long lastId = dataLoadLogMapper.selectTodayLastId(businessType);
        return lastId;
    }
}
