package cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.analyzer;

import cn.caijiajia.fundcore.bo.clearing.ClearingFileComponentChangeBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanAmountItemBo;
import cn.caijiajia.fundcore.bo.job.ClearingSyncComponentBo;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingFileHelper;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2022/3/14
 * @desc 二清罚息文件 解析器
 **/
@Slf4j
@Component
public class ClearingFxFileAnalyzer {

    @Autowired
    private ClearingFileHelper clearingFileHelper;
    @Autowired
    private ClearingConfigs clearingConfigs;

    private final static String FILE_SEPARATOR = System.getProperty("file.separator");
    private final static String CONTENT_SEPARATOR = "|";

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
                    .principal(MoneyUtil.yuan2Fen(lineContent.get(3)))
                    .interest(MoneyUtil.yuan2Fen(lineContent.get(4)))
                    .penalty(MoneyUtil.yuan2Fen(lineContent.get(5)))
                    .build());

            return bo;

        }).filter(bo -> bo != null).collect(Collectors.toList());
    }

    private List<String> listContent(ClearingSyncComponentBo clearingSyncComponentBo) {
        String bank = clearingSyncComponentBo.getBank().toLowerCase();
        String syncDate = clearingSyncComponentBo.getSyncDate();
        String bucket = clearingConfigs.getGetFxFileBucket();
        String path = String.join(FILE_SEPARATOR,bank, clearingSyncComponentBo.getMiddlePath(), syncDate);
        return clearingFileHelper.readFile(bucket, path);
    }
}