package cn.caijiajia.fundcore.service.fundcore.esign.recharge;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.CommonEsignRechargeBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 协议回灌文件下载
 */
@Slf4j
@Service
public class ContractRechargeFileDownloadProcess extends AutoNameProcess<CommonEsignRechargeBo> {

    @Autowired
    private ContractRechageFileOperateService contractRechageFileOperateService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private Configs configs;
    @Autowired
    protected RedisSerivce redisSerivce;


    @Override
    protected ProcessResult doProcess(ProcessContext<CommonEsignRechargeBo> processContext, CommonEsignRechargeBo commonEsignRechargeBo) {
        //1.判断OSS上是否存在该文件
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(commonEsignRechargeBo.getStageOrderNo());
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        boolean isExistFile = contractRechageFileOperateService.doesObjectExist(commonEsignRechargeBo,stageOrder,creditInfo);
        //OSS上存在文件，直接根据协议模板回灌
        if(isExistFile){
            return createSuccessProcessResult();
        }

        List<CommonEsignRechargeBo.TemplateCodeConfig> templateCodeConfigs =
                Optional.ofNullable(configs.getContractRechargeConf())
                .map(v->v.get(commonEsignRechargeBo.getBank()))
                        .map(v->v.get("templateCodeConfigs"))
                        .filter(Objects::nonNull)
                        .map(JSON::toJSONString)
                        .map(v->JSON.parseArray(v, CommonEsignRechargeBo.TemplateCodeConfig.class))
                        .orElse(null);
        if(CollectionUtils.isNotEmpty(templateCodeConfigs)){
            templateCodeConfigs.stream()
                    .filter(templateCodeConfig -> commonEsignRechargeBo.getContractTemplateCode().equals(templateCodeConfig.getTemplateCode()))
                    .findFirst()
                    .ifPresent(commonEsignRechargeBo::setTemplateCodeConfig);
            //指定日期优先
            if(StringUtils.isNotBlank(commonEsignRechargeBo.getBizDate())){
                Date bizDate = DateUtils.stringToDate(commonEsignRechargeBo.getBizDate(), DateStyle.YYYYMMDD);
                contractRechageFileOperateService.transferFile(commonEsignRechargeBo, bizDate,bizDate,stageOrder);
            }else{
                //拉取[放款日-1,放款日+7]的文件
                DateTime begin = new DateTime(stageOrder.getBizDate()).plusDays(-1);
                contractRechageFileOperateService.transferFile(commonEsignRechargeBo,begin.toDate(),convertEndDateTime(begin,getPlusDay()),stageOrder);
            }
            String pausedKey = redisSerivce.setBizFlowPausedTime(commonEsignRechargeBo.getContractRechargePausedRedisKey(), commonEsignRechargeBo.getBank(), processContext.getBizSerial(), BizSupportEnum.CONTRACT_RECHARGE.name());
            commonEsignRechargeBo.setContractRechargePausedRedisKey(pausedKey);
        }else{
            log.info("ContractRechargeFileDownloadProcess-{}未添加对应的配置",commonEsignRechargeBo.getBank());
        }

        return createSuccessProcessResult();
    }


    /**
     * 获取动态配置时间区间天数，默认为7天
     *
     * @return 时间区间天数
     */
    public Integer getPlusDay() {
        Integer plusDay = Optional.ofNullable(configs.getContractRechargeConf()).
                map(v->v.get("DEFAULT")).map(t->t.get("plusDay")).map(Objects::toString).map(Integer::parseInt).orElse(null);
        if (plusDay == null) {
            plusDay = 7;
        }
        return plusDay;
    }

    /**
     * 默认拉取[放款日-1，D+7]的文件
     *
     * @param begin
     * @param plusDay
     * @return
     */
    private Date convertEndDateTime(DateTime begin,Integer plusDay){
        DateTime endDate = begin.plusDays(plusDay);
        if(endDate.isAfter(DateTime.now())){
            return DateTime.now().toDate();
        }
        return endDate.toDate();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}