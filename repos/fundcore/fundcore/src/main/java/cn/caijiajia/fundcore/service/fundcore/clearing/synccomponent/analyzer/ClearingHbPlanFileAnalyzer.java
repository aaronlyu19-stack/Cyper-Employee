package cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.analyzer;

import cn.caijiajia.fundcore.bo.clearing.ClearingFileComponentChangeBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanAmountItemBo;
import cn.caijiajia.fundcore.bo.job.ClearingSyncComponentBo;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingFileHelper;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 *  @desc  ：同步 客账还款计划数据
 *  @auth  ：mickey 
 *  @date  ：2023/2/14
 **/
@Slf4j
@Component
public class ClearingHbPlanFileAnalyzer {

    @Autowired
    private ClearingFileHelper clearingFileHelper;
    @Autowired
    private ClearingConfigs clearingConfigs;

    private final static String FILE_SEPARATOR = System.getProperty("file.separator");
    private final static String CONTENT_SEPARATOR = ",";

    public List<ClearingFileComponentChangeBo> readFileAndAnalyze(ClearingSyncComponentBo clearingSyncComponentBo) {
        try {
            List<String> contentList = listContent(clearingSyncComponentBo);
            return analyze(contentList);
        } catch (Exception e) {
            log.warn("二清罚息文件获取异常,{}", JSON.toJSONString(clearingSyncComponentBo), e);
            throw e;
        }

    }

    private List<ClearingFileComponentChangeBo> analyze(List<String> contentList) {

        return contentList.stream().map(content -> {
            ClearingFileComponentChangeBo bo = new ClearingFileComponentChangeBo();
            if (StringUtils.isEmpty(content)) {
                return null;
            }
            List<String> lineContent = Lists.newArrayList(Splitter.on(CONTENT_SEPARATOR).split(content));
            bo.setStageOrderNo(lineContent.get(0));
            bo.setStageNo(lineContent.get(1));
            bo.setDueAmountItem(RepayPlanAmountItemBo.builder()
                    .principal(checkOrDefault(lineContent.get(3)))
                    .interest(checkOrDefault(lineContent.get(4)))
                    .penalty(checkOrDefault(lineContent.get(5)))
                    .breachOverdue(checkOrDefault(lineContent.get(6)))
                    .breachEarlySettle(checkOrDefault(lineContent.get(7)))
                    .reduAmount(checkOrDefault(lineContent.get(8)))
                    .build());

            return bo;

        }).filter(bo -> bo != null).collect(Collectors.toList());
    }


    protected static Integer checkOrDefault(String val) {
        return StringUtils.isEmpty(val) ? 0 : Integer.parseInt(val);
    }

    private final static String OSS_BIG_DATA_BUCKET = "lattebank-bigdata-dp-ads-app-fundcore";
    private final static String OSS_BIG_DATA_PATH = "ads_app_fundcore.db/ads_app_fundcore_%s_hb_plan/ds=%s/";
    /**
     * "ossBucket": "lattebank-bigdata-dp-ads-app-fundcore", "ossPath": "ads_app_fundcore.db/ads_app_fundcore_zrtrust_hb_plan/ds=%s/"
     * @param clearingSyncComponentBo
     * @return
     */
    private List<String> listContent(ClearingSyncComponentBo clearingSyncComponentBo) {
        String bank = clearingSyncComponentBo.getBank().toLowerCase();
        String syncDate = clearingSyncComponentBo.getSyncDate();
        String bucket = Optional.ofNullable(clearingSyncComponentBo.getBucket()).orElse(OSS_BIG_DATA_BUCKET);
        String path = String.format(Optional.ofNullable(clearingSyncComponentBo.getPath()).orElse(OSS_BIG_DATA_PATH), bank, syncDate);
        return clearingFileHelper.readFile(bucket, path);
    }

}
