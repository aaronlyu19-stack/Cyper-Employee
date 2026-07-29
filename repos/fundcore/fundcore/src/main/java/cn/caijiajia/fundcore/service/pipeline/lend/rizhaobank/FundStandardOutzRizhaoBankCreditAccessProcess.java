package cn.caijiajia.fundcore.service.pipeline.lend.rizhaobank;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 日照个性化流程
 * desc：一个输入项的结果作为另一个输入项的参数进行取数
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_BEFORE_PERSONALIZATION)
public class FundStandardOutzRizhaoBankCreditAccessProcess extends AutoNameProcess<LendTransBo> {

    private static final String LOCATION = "lendLocation";
    private static final String PROVINCE = "山东省";

    private static final String TYPE = "5";

    @Autowired
    private IObtainDataService obtainDataService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            JSONObject dataJson = lendTransBo.getDataJson();
            List<String> locations = (List) dataJson.get(LOCATION);
            log.info("location-{}",locations);
            if (CollectionUtils.isEmpty(locations)) {
                return createSuccessProcessResult();
            }
            String residence = locations.stream().filter(location -> location.indexOf(PROVINCE) != -1)
                    .findFirst().orElse("");
            JSONObject object = new JSONObject();
            object.put("parseValue",residence);
            JSONObject data = obtainDataService.obtainDate(lendTransBo.getBank(),ObtainTypeEnum.CREDIT,object);
            log.info("手填居住地转code码{}",data);
            lendTransBo.getDataJson().putAll(data);
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("手填居住地转code码失败！{}", e);
            return createSuccessProcessResult();
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
