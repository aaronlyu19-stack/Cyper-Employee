package cn.caijiajia.fundcore.service.fundcore.clearing.sparkling;

import cn.caijiajia.fundcore.constant.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class SparklingRepayPlanFactory {

    @Autowired
    private List<ISparklingRepayPlanService> supports;

    /**
     * 获取 service
     * @param clearType
     * @return
     */
    public ISparklingRepayPlanService getService(String clearType) {
        try {
            return supports.stream().filter(service -> service.getType().name().equals(clearType)).findFirst().orElse(null);
        } catch (Exception e) {
            log.warn("结算类型错误,{}",clearType,e);
            throw new RuntimeException(ErrorResponse.NOT_SUPPORT_OPERATE_MSG);
        }
    }

}
